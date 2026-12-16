package com.example.util

import android.content.Context
import android.net.Uri
import android.util.Base64
import android.util.LruCache
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.BaseDataSource
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultDataSource
import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InterruptedIOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.math.min

private data class BlobStreamMeta(
    val totalChunks: Int,
    val totalBytes: Long,
    val chunkSize: Long
)

private object BlobChunkCache {
    private const val DEFAULT_CHUNK_SIZE = 480_000L
    private const val MAX_DISK_CACHE_BYTES = 90L * 1024L * 1024L
    private const val FETCH_TIMEOUT_SEC = 18L

    private val metaMap = ConcurrentHashMap<String, BlobStreamMeta>()
    private val chunkLocks = ConcurrentHashMap<String, Any>()
    private val metaLocks = ConcurrentHashMap<String, Any>()
    private val prefetchScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activePrefetches = ConcurrentHashMap.newKeySet<String>()

    private val memoryCache = object : LruCache<String, ByteArray>(8 * 1024 * 1024) {
        override fun sizeOf(key: String, value: ByteArray): Int = value.size
    }

    fun extractBlobId(uri: Uri?): String {
        val raw = uri?.toString().orEmpty().trim()
        if (!raw.startsWith("firestore://video_blobs/")) return ""
        return raw.removePrefix("firestore://video_blobs/").substringBefore("?").trim()
    }

    private fun blobDir(context: Context, blobId: String): File {
        val root = File(context.applicationContext.cacheDir, "reel_stream")
        return File(root, blobId).apply { if (!exists()) mkdirs() }
    }

    private fun pruneDiskCacheIfNeeded(context: Context) {
        val root = File(context.applicationContext.cacheDir, "reel_stream")
        if (!root.exists()) return
        val dirs = root.listFiles()?.toList().orEmpty()
        var total = 0L
        val sized = dirs.map { dir ->
            val dirSize = dir.listFiles()?.sumOf { it.length() } ?: 0L
            total += dirSize
            Triple(dir, dir.lastModified(), dirSize)
        }
        if (total <= MAX_DISK_CACHE_BYTES) return
        var remaining = total
        sized.sortedBy { it.second }.forEach { (dir, _, sz) ->
            if (remaining <= (MAX_DISK_CACHE_BYTES * 2L / 3L)) return
            runCatching { dir.deleteRecursively() }
            remaining -= sz
        }
    }

    fun getOrLoadMetaBlocking(context: Context, db: FirebaseFirestore, blobId: String): BlobStreamMeta {
        metaMap[blobId]?.let { return it }
        val lock = metaLocks.computeIfAbsent(blobId) { Any() }
        synchronized(lock) {
            metaMap[blobId]?.let { return it }

            val dir = blobDir(context, blobId)
            val metaFile = File(dir, "meta.txt")
            if (metaFile.exists()) {
                val parts = runCatching { metaFile.readText().trim().split(",") }.getOrNull()
                if (parts != null && parts.size == 3) {
                    val tc = parts[0].toIntOrNull() ?: 0
                    val tb = parts[1].toLongOrNull() ?: 0L
                    val cs = parts[2].toLongOrNull() ?: DEFAULT_CHUNK_SIZE
                    if (tc > 0 && tb > 0L && cs > 0L) {
                        val loaded = BlobStreamMeta(tc, tb, cs)
                        metaMap[blobId] = loaded
                        return loaded
                    }
                }
            }

            val snap = try {
                runCatching {
                    Tasks.await(
                        db.collection("video_blobs").document(blobId).get(Source.CACHE),
                        4L,
                        TimeUnit.SECONDS
                    )
                }.getOrNull()?.takeIf { it.exists() }
                    ?: Tasks.await(
                        db.collection("video_blobs").document(blobId).get(),
                        FETCH_TIMEOUT_SEC,
                        TimeUnit.SECONDS
                    )
            } catch (ie: InterruptedException) {
                Thread.currentThread().interrupt()
                throw InterruptedIOException("Interrupted while loading reel metadata")
            } catch (e: Exception) {
                throw IOException("تعذر جلب بيانات الفيديو", e)
            }

            if (!snap.exists()) {
                throw IOException("تعذر العثور على بيانات الفيديو")
            }
            val totalChunks = (snap.getLong("totalChunks") ?: 0L).toInt().coerceAtLeast(1)
            val totalBytes = (snap.getLong("totalBytes") ?: 0L).coerceAtLeast(0L)
            val storedChunkSize = (snap.getLong("chunkSize") ?: DEFAULT_CHUNK_SIZE).coerceAtLeast(1L)

            val resolvedMeta = BlobStreamMeta(
                totalChunks = totalChunks,
                totalBytes = totalBytes,
                chunkSize = storedChunkSize
            )
            if (totalBytes > 0L) {
                metaMap[blobId] = resolvedMeta
                runCatching {
                    metaFile.writeText("${resolvedMeta.totalChunks},${resolvedMeta.totalBytes},${resolvedMeta.chunkSize}")
                }
            }
            return resolvedMeta
        }
    }

    fun getOrLoadChunkBlocking(
        context: Context,
        db: FirebaseFirestore,
        blobId: String,
        chunkIndex: Int
    ): ByteArray {
        val cacheKey = "${blobId}_$chunkIndex"
        memoryCache.get(cacheKey)?.let { return it }

        val lock = chunkLocks.computeIfAbsent(cacheKey) { Any() }
        synchronized(lock) {
            memoryCache.get(cacheKey)?.let { return it }

            val dir = blobDir(context, blobId)
            dir.setLastModified(System.currentTimeMillis())
            val chunkFile = File(dir, "chunk_$chunkIndex.bin")
            if (chunkFile.exists() && chunkFile.length() > 0L) {
                val diskBytes = runCatching { chunkFile.readBytes() }.getOrNull()
                if (diskBytes != null && diskBytes.isNotEmpty()) {
                    memoryCache.put(cacheKey, diskBytes)
                    return diskBytes
                }
            }

            val chunkDocRef = db.collection("video_blobs")
                .document(blobId)
                .collection("chunks")
                .document(chunkIndex.toString())
            val snap = try {
                runCatching {
                    Tasks.await(chunkDocRef.get(Source.CACHE), 4L, TimeUnit.SECONDS)
                }.getOrNull()?.takeIf { it.exists() }
                    ?: Tasks.await(chunkDocRef.get(), FETCH_TIMEOUT_SEC, TimeUnit.SECONDS)
            } catch (ie: InterruptedException) {
                Thread.currentThread().interrupt()
                throw InterruptedIOException("Interrupted while loading reel chunk")
            } catch (e: Exception) {
                throw IOException("تعذر تحميل جزء الفيديو $chunkIndex", e)
            }

            if (!snap.exists()) {
                throw IOException("الجزء المطلوب من الفيديو غير متوفر ($chunkIndex)")
            }
            val b64 = snap.getString("dataBase64").orEmpty()
            if (b64.isBlank()) {
                throw IOException("بيانات الجزء $chunkIndex فارغة")
            }
            val decoded = Base64.decode(b64, Base64.NO_WRAP)

            // Write atomically to disk cache
            runCatching {
                val tmp = File(dir, "chunk_${chunkIndex}.tmp")
                FileOutputStream(tmp).use { fos ->
                    fos.write(decoded)
                    fos.flush()
                }
                if (chunkFile.exists()) chunkFile.delete()
                if (!tmp.renameTo(chunkFile)) {
                    tmp.copyTo(chunkFile, overwrite = true)
                    tmp.delete()
                }
                pruneDiskCacheIfNeeded(context)
            }

            // Refine chunkSize if chunk 0 had a custom size and totalChunks > 1
            if (chunkIndex == 0 && decoded.isNotEmpty()) {
                metaMap[blobId]?.let { existing ->
                    if (existing.totalChunks > 1 && existing.chunkSize != decoded.size.toLong()) {
                        val refined = existing.copy(chunkSize = decoded.size.toLong())
                        metaMap[blobId] = refined
                        runCatching {
                            File(dir, "meta.txt").writeText(
                                "${refined.totalChunks},${refined.totalBytes},${refined.chunkSize}"
                            )
                        }
                    }
                }
            }

            memoryCache.put(cacheKey, decoded)
            return decoded
        }
    }

    fun prefetchChunkAsync(context: Context, db: FirebaseFirestore, blobId: String, chunkIndex: Int, totalChunks: Int) {
        if (chunkIndex < 0 || chunkIndex >= totalChunks) return
        val cacheKey = "${blobId}_$chunkIndex"
        if (memoryCache.get(cacheKey) != null) return
        val chunkFile = File(blobDir(context, blobId), "chunk_$chunkIndex.bin")
        if (chunkFile.exists() && chunkFile.length() > 0L) return
        if (!activePrefetches.add(cacheKey)) return
        prefetchScope.launch {
            try {
                getOrLoadChunkBlocking(context.applicationContext, db, blobId, chunkIndex)
            } catch (_: Exception) {
            } finally {
                activePrefetches.remove(cacheKey)
            }
        }
    }
}

@OptIn(UnstableApi::class)
class FirestoreBlobDataSource(
    context: Context,
    private val db: FirebaseFirestore
) : BaseDataSource(/* isNetwork = */ true) {
    private val appContext = context.applicationContext
    private var activeUri: Uri? = null
    private var blobId: String = ""
    private var streamMeta: BlobStreamMeta? = null
    private var readPosition: Long = 0L
    private var bytesRemaining: Long = C.LENGTH_UNSET.toLong()
    private var opened = false

    @Throws(IOException::class)
    override fun open(dataSpec: DataSpec): Long {
        transferInitializing(dataSpec)
        val uri = dataSpec.uri
        val id = BlobChunkCache.extractBlobId(uri)
        if (id.isBlank()) {
            throw IOException("معرف الفيديو غير صالح")
        }

        val meta = BlobChunkCache.getOrLoadMetaBlocking(appContext, db, id)
        // Warm chunk 0 if needed to lock exact chunkSize on multi-chunk MP4s when seeking straight to tail (moov)
        if (meta.totalChunks > 1 && dataSpec.position > 0L) {
            BlobChunkCache.getOrLoadChunkBlocking(appContext, db, id, 0)
        }
        val refinedMeta = BlobChunkCache.getOrLoadMetaBlocking(appContext, db, id)

        activeUri = uri
        blobId = id
        streamMeta = refinedMeta
        readPosition = dataSpec.position.coerceAtLeast(0L)

        val totalBytes = refinedMeta.totalBytes
        if (totalBytes > 0L && readPosition > totalBytes) {
            throw IOException("EOF out of range")
        }

        bytesRemaining = when {
            dataSpec.length != C.LENGTH_UNSET.toLong() -> dataSpec.length
            totalBytes > 0L -> (totalBytes - readPosition).coerceAtLeast(0L)
            else -> C.LENGTH_UNSET.toLong()
        }

        opened = true
        transferStarted(dataSpec)
        return bytesRemaining
    }

    @Throws(IOException::class)
    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (length == 0) return 0
        if (bytesRemaining == 0L) return C.RESULT_END_OF_INPUT
        val meta = streamMeta ?: return C.RESULT_END_OF_INPUT

        val chunkIdx = (readPosition / meta.chunkSize).toInt()
        if (chunkIdx < 0 || chunkIdx >= meta.totalChunks) {
            return C.RESULT_END_OF_INPUT
        }

        val chunkBytes = BlobChunkCache.getOrLoadChunkBlocking(appContext, db, blobId, chunkIdx)
        val inChunkOffset = (readPosition % meta.chunkSize).toInt()
        if (inChunkOffset >= chunkBytes.size) {
            return C.RESULT_END_OF_INPUT
        }

        val availableInChunk = chunkBytes.size - inChunkOffset
        val cappedBySpec = if (bytesRemaining == C.LENGTH_UNSET.toLong()) {
            availableInChunk
        } else {
            min(availableInChunk.toLong(), bytesRemaining).toInt()
        }
        val bytesToCopy = min(length, cappedBySpec)
        if (bytesToCopy <= 0) return C.RESULT_END_OF_INPUT

        System.arraycopy(chunkBytes, inChunkOffset, buffer, offset, bytesToCopy)
        readPosition += bytesToCopy.toLong()
        if (bytesRemaining != C.LENGTH_UNSET.toLong()) {
            bytesRemaining -= bytesToCopy.toLong()
        }
        bytesTransferred(bytesToCopy)

        // Opportunistically pre-load the next chunk so TikTok playback stays uninterrupted on weak 3G/4G
        BlobChunkCache.prefetchChunkAsync(appContext, db, blobId, chunkIdx + 1, meta.totalChunks)
        return bytesToCopy
    }

    override fun getUri(): Uri? = activeUri

    override fun close() {
        activeUri = null
        if (opened) {
            opened = false
            transferEnded()
        }
    }
}

@OptIn(UnstableApi::class)
class MimoVideoDataSourceFactory(
    context: Context,
    private val db: FirebaseFirestore?
) : DataSource.Factory {
    private val appContext = context.applicationContext
    private val defaultFactory = DefaultDataSource.Factory(appContext)

    override fun createDataSource(): DataSource {
        val upstreamDefault = defaultFactory.createDataSource()
        val firestoreDb = db ?: return upstreamDefault
        val blobDataSource = FirestoreBlobDataSource(appContext, firestoreDb)
        return object : DataSource {
            private var delegate: DataSource? = null

            override fun addTransferListener(transferListener: androidx.media3.datasource.TransferListener) {
                upstreamDefault.addTransferListener(transferListener)
                blobDataSource.addTransferListener(transferListener)
            }

            override fun open(dataSpec: DataSpec): Long {
                val chosen = if (dataSpec.uri.scheme.equals("firestore", ignoreCase = true)) {
                    blobDataSource
                } else {
                    upstreamDefault
                }
                delegate = chosen
                return chosen.open(dataSpec)
            }

            override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
                return delegate?.read(buffer, offset, length) ?: C.RESULT_END_OF_INPUT
            }

            override fun getUri(): Uri? = delegate?.uri

            override fun getResponseHeaders(): MutableMap<String, MutableList<String>> {
                return delegate?.responseHeaders ?: mutableMapOf()
            }

            override fun close() {
                runCatching { delegate?.close() }
                delegate = null
            }
        }
    }
}

object FirestoreBlobPrefetcher {
    suspend fun prefetchReelHeadAndTail(
        context: Context,
        db: FirebaseFirestore,
        rawVideoUrl: String
    ) = withContext(Dispatchers.IO) {
        val clean = rawVideoUrl.trim()
        if (!clean.startsWith("firestore://video_blobs/")) return@withContext
        val blobId = clean.removePrefix("firestore://video_blobs/").substringBefore("?").trim()
        if (blobId.isBlank()) return@withContext

        runCatching {
            val dir = File(File(context.applicationContext.cacheDir, "reel_stream"), blobId).apply {
                if (!exists()) mkdirs()
            }
            val metaFile = File(dir, "meta.txt")
            val cachedTotalChunks = if (metaFile.exists()) {
                metaFile.readText().trim().split(",").getOrNull(0)?.toIntOrNull()?.takeIf { it > 0 }
            } else null

            val totalChunks = if (cachedTotalChunks != null) {
                cachedTotalChunks
            } else {
                val docRef = db.collection("video_blobs").document(blobId)
                val metaSnap = runCatching { docRef.get(Source.CACHE).await() }
                    .getOrNull()?.takeIf { it.exists() }
                    ?: docRef.get().await()
                if (!metaSnap.exists()) return@runCatching
                val tc = (metaSnap.getLong("totalChunks") ?: 1L).toInt().coerceAtLeast(1)
                val totalBytes = (metaSnap.getLong("totalBytes") ?: 0L).coerceAtLeast(0L)
                val chunkSize = (metaSnap.getLong("chunkSize") ?: 480_000L).coerceAtLeast(1L)
                if (totalBytes > 0L) {
                    metaFile.writeText("$tc,$totalBytes,$chunkSize")
                }
                tc
            }

            // Prefetch chunk 0 (start of video) + last chunk (MP4 moov atom if placed at EOF)
            BlobChunkCache.prefetchChunkAsync(context.applicationContext, db, blobId, 0, totalChunks)
            if (totalChunks > 1) {
                BlobChunkCache.prefetchChunkAsync(context.applicationContext, db, blobId, totalChunks - 1, totalChunks)
            }
        }
    }
}

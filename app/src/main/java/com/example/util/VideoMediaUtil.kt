package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import android.util.Base64
import java.nio.ByteBuffer
import androidx.annotation.OptIn
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Presentation
import androidx.media3.transformer.Composition
import androidx.media3.transformer.DefaultEncoderFactory
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import androidx.media3.transformer.VideoEncoderSettings
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.coroutines.resume

enum class VideoCompressionPreset(
    val labelAr: String,
    val descriptionAr: String,
    val shortSidePx: Int,
    val targetBitrateBps: Int,
    val maxDurationSec: Long
) {
    DATA_SAVER(
        labelAr = "توفير ذكي 480p",
        descriptionAr = "حجم خفيف جداً وسريع الرفع والمشاهدة",
        shortSidePx = 480,
        targetBitrateBps = 550_000,
        maxDurationSec = 120L
    ),
    HD_LESSON(
        labelAr = "جودة عالية 720p",
        descriptionAr = "ممتاز لقراءة السبورة والشروحات الواضحة",
        shortSidePx = 720,
        targetBitrateBps = 1_350_000,
        maxDurationSec = 120L
    )
}

data class VideoMetadata(
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val originalBytes: Long
) {
    val durationSec: Long
        get() = ((durationMs + 500L) / 1000L).coerceAtLeast(1L)
}

data class CompressedVideoResult(
    val outputFile: File,
    val thumbnailBase64: String,
    val thumbnailBitmap: Bitmap?,
    val durationSec: Long,
    val originalBytes: Long,
    val compressedBytes: Long,
    val width: Int,
    val height: Int,
    val preset: VideoCompressionPreset
) {
    val savedPercent: Int
        get() = if (originalBytes > compressedBytes && originalBytes > 0L) {
            (((originalBytes - compressedBytes) * 100L) / originalBytes).toInt().coerceIn(1, 99)
        } else 0
}

data class ReelModerationEvidence(
    val frames: List<Bitmap>,
    val audioBytes: ByteArray?,
    val audioMimeType: String = "audio/mp4"
) {
    fun recycleFrames() {
        frames.forEach { bmp ->
            runCatching {
                if (!bmp.isRecycled) bmp.recycle()
            }
        }
    }
}

fun formatFileSizeAr(bytes: Long): String {
    if (bytes <= 0L) return "0 KB"
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1.0) {
        String.format(Locale.US, "%.1f MB", mb)
    } else {
        "${(bytes / 1024L).coerceAtLeast(1L)} KB"
    }
}

fun formatDurationSeconds(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val mins = safe / 60L
    val secs = safe % 60L
    return String.format(Locale.US, "%d:%02d", mins, secs)
}

private fun resolveUriBytes(context: Context, uri: Uri): Long {
    val queried = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (idx >= 0 && cursor.moveToFirst() && !cursor.isNull(idx)) {
                cursor.getLong(idx)
            } else 0L
        } ?: 0L
    }.getOrDefault(0L)
    if (queried > 0L) return queried
    return runCatching {
        context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length.coerceAtLeast(0L) } ?: 0L
    }.getOrDefault(0L)
}

suspend fun inspectVideoMetadata(context: Context, uri: Uri): VideoMetadata = withContext(Dispatchers.IO) {
    val retriever = MediaMetadataRetriever()
    try {
        retriever.setDataSource(context, uri)
        val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            ?.toLongOrNull() ?: 0L
        val rawW = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
            ?.toIntOrNull() ?: 0
        val rawH = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
            ?.toIntOrNull() ?: 0
        val rotation = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)
            ?.toIntOrNull() ?: 0
        val (w, h) = if (rotation == 90 || rotation == 270) rawH to rawW else rawW to rawH
        val sizeBytes = resolveUriBytes(context, uri)
        VideoMetadata(
            durationMs = durationMs,
            width = w,
            height = h,
            originalBytes = sizeBytes
        )
    } catch (_: Exception) {
        VideoMetadata(durationMs = 0L, width = 0, height = 0, originalBytes = resolveUriBytes(context, uri))
    } finally {
        runCatching { retriever.release() }
    }
}

suspend fun extractVideoThumbnail(
    context: Context,
    sourceUri: Uri,
    maxDimension: Int = 540,
    targetBytes: Int = 55_000
): Pair<String, Bitmap?> = withContext(Dispatchers.IO) {
    val retriever = MediaMetadataRetriever()
    try {
        retriever.setDataSource(context, sourceUri)
        val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            ?.toLongOrNull() ?: 0L
        val frameTimeUs = (durationMs.coerceAtLeast(1000L) * 150L).coerceAtMost(2_000_000L)
        val rawFrame = retriever.getFrameAtTime(frameTimeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            ?: retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            ?: return@withContext "" to null

        val scale = minOf(
            maxDimension.toFloat() / rawFrame.width.coerceAtLeast(1),
            maxDimension.toFloat() / rawFrame.height.coerceAtLeast(1),
            1f
        )
        val scaled = if (scale < 1f) {
            val targetW = (rawFrame.width * scale).toInt().coerceAtLeast(1)
            val targetH = (rawFrame.height * scale).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(rawFrame, targetW, targetH, true).also {
                if (it !== rawFrame) rawFrame.recycle()
            }
        } else {
            rawFrame
        }

        val baos = ByteArrayOutputStream()
        var quality = 78
        scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
        while (baos.size() > targetBytes && quality > 26) {
            baos.reset()
            quality -= 10
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
        }
        val b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
        b64 to scaled
    } catch (_: Exception) {
        "" to null
    } finally {
        runCatching { retriever.release() }
    }
}

suspend fun extractReelModerationEvidence(
    context: Context,
    sourceUri: Uri,
    maxDimension: Int = 512
): ReelModerationEvidence = withContext(Dispatchers.IO) {
    val frames = extractThreeFramesInternal(maxDimension) { retriever ->
        retriever.setDataSource(context, sourceUri)
    }
    val audioBytes = extractAudioClipBytesInternal(context.cacheDir) { extractor ->
        extractor.setDataSource(context, sourceUri, null)
    }
    ReelModerationEvidence(frames = frames, audioBytes = audioBytes, audioMimeType = "audio/mp4")
}

suspend fun extractReelModerationEvidence(
    sourceFile: File,
    cacheDir: File,
    maxDimension: Int = 512
): ReelModerationEvidence = withContext(Dispatchers.IO) {
    val frames = extractThreeFramesInternal(maxDimension) { retriever ->
        retriever.setDataSource(sourceFile.absolutePath)
    }
    val audioBytes = extractAudioClipBytesInternal(cacheDir) { extractor ->
        extractor.setDataSource(sourceFile.absolutePath)
    }
    ReelModerationEvidence(frames = frames, audioBytes = audioBytes, audioMimeType = "audio/mp4")
}

private fun extractThreeFramesInternal(
    maxDimension: Int,
    bindSource: (MediaMetadataRetriever) -> Unit
): List<Bitmap> {
    val retriever = MediaMetadataRetriever()
    val result = mutableListOf<Bitmap>()
    return try {
        bindSource(retriever)
        val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            ?.toLongOrNull() ?: 0L
        val timePositionsUs = if (durationMs > 900L) {
            listOf(
                (durationMs * 100L), // ~10%
                (durationMs * 500L), // ~50%
                (durationMs * 900L)  // ~90%
            )
        } else {
            listOf(0L)
        }
        for (timeUs in timePositionsUs) {
            val raw = retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST)
                ?: continue
            val scale = minOf(
                maxDimension.toFloat() / raw.width.coerceAtLeast(1),
                maxDimension.toFloat() / raw.height.coerceAtLeast(1),
                1f
            )
            val scaled = if (scale < 1f) {
                val tw = (raw.width * scale).toInt().coerceAtLeast(1)
                val th = (raw.height * scale).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(raw, tw, th, true).also {
                    if (it !== raw) raw.recycle()
                }
            } else {
                raw
            }
            result.add(scaled)
        }
        result
    } catch (_: Exception) {
        result
    } finally {
        runCatching { retriever.release() }
    }
}

private fun extractAudioClipBytesInternal(
    cacheDir: File,
    bindSource: (MediaExtractor) -> Unit
): ByteArray? {
    val extractor = MediaExtractor()
    val tempAudio = File(cacheDir, "reel_mod_audio_${System.currentTimeMillis()}.m4a")
    var muxer: MediaMuxer? = null
    var muxerStarted = false
    return try {
        bindSource(extractor)
        var audioTrackIndex = -1
        for (i in 0 until extractor.trackCount) {
            val format = extractor.getTrackFormat(i)
            val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
            if (mime.startsWith("audio/")) {
                audioTrackIndex = i
                break
            }
        }
        if (audioTrackIndex < 0) return null

        extractor.selectTrack(audioTrackIndex)
        val audioFormat = extractor.getTrackFormat(audioTrackIndex)
        muxer = MediaMuxer(tempAudio.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        val muxAudioTrack = muxer.addTrack(audioFormat)
        muxer.start()
        muxerStarted = true

        val maxBuffer = if (audioFormat.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
            audioFormat.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE).coerceIn(64 * 1024, 512 * 1024)
        } else {
            256 * 1024
        }
        val buffer = ByteBuffer.allocate(maxBuffer)
        val info = MediaCodec.BufferInfo()
        val maxAudioUs = 20_000_000L
        var bytesWritten = 0

        while (true) {
            val sampleSize = extractor.readSampleData(buffer, 0)
            if (sampleSize < 0) break
            val ptsUs = extractor.sampleTime
            if (ptsUs > maxAudioUs || bytesWritten + sampleSize > 550_000) break
            info.offset = 0
            info.size = sampleSize
            info.presentationTimeUs = ptsUs
            info.flags = extractor.sampleFlags
            muxer.writeSampleData(muxAudioTrack, buffer, info)
            bytesWritten += sampleSize
            extractor.advance()
        }
        runCatching { if (muxerStarted) muxer.stop() }
        muxerStarted = false
        runCatching { muxer.release() }
        muxer = null

        if (bytesWritten > 0 && tempAudio.exists() && tempAudio.length() in 512L..650_000L) {
            tempAudio.readBytes()
        } else {
            null
        }
    } catch (_: Exception) {
        null
    } finally {
        runCatching { if (muxerStarted) muxer?.stop() }
        runCatching { muxer?.release() }
        runCatching { extractor.release() }
        runCatching { tempAudio.delete() }
    }
}

@OptIn(UnstableApi::class)
private suspend fun runSingleMedia3Pass(
    context: Context,
    sourceUri: Uri,
    meta: VideoMetadata,
    preset: VideoCompressionPreset,
    forceAacAudio: Boolean,
    outputFile: File,
    onProgress: (Float) -> Unit
): Result<File> = withContext(Dispatchers.Main) {
    if (outputFile.exists()) outputFile.delete()
    suspendCancellableCoroutine<Result<File>> { cont ->
        val mainHandler = Handler(Looper.getMainLooper())
        val progressHolder = ProgressHolder()
        var isStopped = false

        val targetHeightPx: Int? = when {
            meta.width <= 0 || meta.height <= 0 -> preset.shortSidePx
            minOf(meta.width, meta.height) <= preset.shortSidePx -> null
            meta.height > meta.width -> {
                val scaledH = (meta.height.toLong() * preset.shortSidePx / meta.width.coerceAtLeast(1)).toInt()
                (scaledH.coerceIn(preset.shortSidePx, 1920) and 1.inv())
            }
            else -> (preset.shortSidePx and 1.inv())
        }
        val videoEffects: List<Effect> = if (targetHeightPx != null) {
            listOf(Presentation.createForHeight(targetHeightPx))
        } else {
            emptyList()
        }

        val editedItem = EditedMediaItem.Builder(MediaItem.fromUri(sourceUri))
            .setEffects(Effects(emptyList(), videoEffects))
            .build()

        val encoderFactory = DefaultEncoderFactory.Builder(context)
            .setRequestedVideoEncoderSettings(
                VideoEncoderSettings.Builder()
                    .setBitrate(preset.targetBitrateBps)
                    .build()
            )
            .setEnableFallback(true)
            .build()

        lateinit var transformer: Transformer
        lateinit var pollRunnable: Runnable

        pollRunnable = Runnable {
            if (!isStopped && cont.isActive) {
                val state = runCatching { transformer.getProgress(progressHolder) }
                    .getOrDefault(Transformer.PROGRESS_STATE_NOT_STARTED)
                if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                    onProgress((progressHolder.progress / 100f).coerceIn(0.02f, 0.99f))
                }
                mainHandler.postDelayed(pollRunnable, 200L)
            }
        }

        val listener = object : Transformer.Listener {
            override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                isStopped = true
                mainHandler.removeCallbacks(pollRunnable)
                onProgress(1f)
                if (cont.isActive) {
                    cont.resume(Result.success(outputFile))
                }
            }

            override fun onError(
                composition: Composition,
                exportResult: ExportResult,
                exportException: ExportException
            ) {
                isStopped = true
                mainHandler.removeCallbacks(pollRunnable)
                runCatching { outputFile.delete() }
                if (cont.isActive) {
                    cont.resume(
                        Result.failure(
                            IllegalStateException(
                                exportException.localizedMessage
                                    ?: "تعذر ضغط هذا الفيديو على جهازك، جرب اختيار مقطع آخر"
                            )
                        )
                    )
                }
            }
        }

        val builder = Transformer.Builder(context)
            .setLooper(Looper.getMainLooper())
            .setVideoMimeType(MimeTypes.VIDEO_H264)
            .setEncoderFactory(encoderFactory)
            .addListener(listener)
        if (forceAacAudio) {
            builder.setAudioMimeType(MimeTypes.AUDIO_AAC)
        }
        transformer = builder.build()

        cont.invokeOnCancellation {
            isStopped = true
            mainHandler.post {
                mainHandler.removeCallbacks(pollRunnable)
                runCatching { transformer.cancel() }
                runCatching { outputFile.delete() }
            }
        }

        try {
            transformer.start(editedItem, outputFile.absolutePath)
            mainHandler.postDelayed(pollRunnable, 200L)
        } catch (e: Exception) {
            isStopped = true
            mainHandler.removeCallbacks(pollRunnable)
            runCatching { outputFile.delete() }
            if (cont.isActive) {
                cont.resume(Result.failure(e))
            }
        }
    }
}

@OptIn(UnstableApi::class)
suspend fun compressVideoWithMedia3(
    context: Context,
    sourceUri: Uri,
    preset: VideoCompressionPreset,
    onProgress: (Float) -> Unit
): Result<CompressedVideoResult> {
    val meta = inspectVideoMetadata(context, sourceUri)
    if (meta.durationMs > preset.maxDurationSec * 1000L) {
        return Result.failure(
            IllegalArgumentException("الحد الأقصى لطول الفيديو هو ${preset.maxDurationSec} ثانية (دقيقتان)")
        )
    }

    val (thumbB64, thumbBmp) = extractVideoThumbnail(context, sourceUri)
    val outputDir = File(context.cacheDir, "compressed_uploads").apply {
        if (!exists()) mkdirs()
        // Prune old temp uploads > 2 hours
        listFiles()?.forEach { old ->
            if (System.currentTimeMillis() - old.lastModified() > 2 * 60 * 60 * 1000L) {
                runCatching { old.delete() }
            }
        }
    }
    var activePreset = preset
    var outputFile = File(outputDir, "mimo_vid_${System.currentTimeMillis()}.mp4")
    var exportResult = runSingleMedia3Pass(
        context = context,
        sourceUri = sourceUri,
        meta = meta,
        preset = activePreset,
        forceAacAudio = true,
        outputFile = outputFile,
        onProgress = onProgress
    )

    // Retry pass without forcing audio mime type (handles silent/incompatible-audio clips)
    if (exportResult.isFailure) {
        outputFile = File(outputDir, "mimo_vid_${System.currentTimeMillis()}_na.mp4")
        exportResult = runSingleMedia3Pass(
            context = context,
            sourceUri = sourceUri,
            meta = meta,
            preset = activePreset,
            forceAacAudio = false,
            outputFile = outputFile,
            onProgress = onProgress
        )
    }

    // Auto-downgrade HD_LESSON -> DATA_SAVER if compressed output exceeds safe Firestore chunk ceiling
    if (exportResult.isSuccess &&
        outputFile.length() > 10_400_000L &&
        activePreset == VideoCompressionPreset.HD_LESSON
    ) {
        runCatching { outputFile.delete() }
        activePreset = VideoCompressionPreset.DATA_SAVER
        outputFile = File(outputDir, "mimo_vid_${System.currentTimeMillis()}_ds.mp4")
        exportResult = runSingleMedia3Pass(
            context = context,
            sourceUri = sourceUri,
            meta = meta,
            preset = activePreset,
            forceAacAudio = false,
            outputFile = outputFile,
            onProgress = onProgress
        )
    }

    // Fallback: direct stream copy if Media3 failed on device & source is already compact <= 10.4 MB
    if (exportResult.isFailure && meta.originalBytes in 1L..10_400_000L) {
        val fallbackFile = File(outputDir, "mimo_vid_${System.currentTimeMillis()}_raw.mp4")
        val copied = withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(fallbackFile).use { output ->
                        input.copyTo(output)
                    }
                }
                fallbackFile.exists() && fallbackFile.length() > 0L
            }.getOrDefault(false)
        }
        if (copied) {
            onProgress(1f)
            outputFile = fallbackFile
            exportResult = Result.success(fallbackFile)
        } else {
            runCatching { fallbackFile.delete() }
        }
    }

    return exportResult.mapCatching { file ->
        val outMeta = withContext(Dispatchers.IO) {
            val r = MediaMetadataRetriever()
            try {
                r.setDataSource(file.absolutePath)
                val durMs = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: meta.durationMs
                val w = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                    ?.toIntOrNull() ?: meta.width
                val h = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                    ?.toIntOrNull() ?: meta.height
                Triple(durMs, w, h)
            } finally {
                runCatching { r.release() }
            }
        }
        val compressedBytes = file.length()
        require(compressedBytes > 0L) { "الملف المضغوط فارغ" }
        CompressedVideoResult(
            outputFile = file,
            thumbnailBase64 = thumbB64,
            thumbnailBitmap = thumbBmp,
            durationSec = ((outMeta.first + 500L) / 1000L).coerceAtLeast(meta.durationSec),
            originalBytes = meta.originalBytes.coerceAtLeast(compressedBytes),
            compressedBytes = compressedBytes,
            width = outMeta.second,
            height = outMeta.third,
            preset = activePreset
        )
    }
}

suspend fun resolvePlayableVideoUri(
    context: Context,
    db: FirebaseFirestore,
    rawVideoUrl: String
): Result<String> = withContext(Dispatchers.IO) {
    val cleanUrl = rawVideoUrl.trim()
    if (cleanUrl.isBlank()) {
        return@withContext Result.failure(IllegalArgumentException("رابط الفيديو غير متوفر"))
    }
    if (cleanUrl.startsWith("https://", ignoreCase = true) ||
        cleanUrl.startsWith("http://", ignoreCase = true) ||
        cleanUrl.startsWith("file://", ignoreCase = true) ||
        cleanUrl.startsWith("content://", ignoreCase = true)
    ) {
        return@withContext Result.success(cleanUrl)
    }
    if (cleanUrl.startsWith("firestore://video_blobs/")) {
        val blobId = cleanUrl.removePrefix("firestore://video_blobs/").trim()
        if (blobId.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("معرف الفيديو غير صالح"))
        }
        return@withContext try {
            val cacheDir = File(context.cacheDir, "reels_cache").apply {
                if (!exists()) mkdirs()
            }
            val targetFile = File(cacheDir, "$blobId.mp4")
            if (targetFile.exists() && targetFile.length() > 0L) {
                targetFile.setLastModified(System.currentTimeMillis())
                return@withContext Result.success(Uri.fromFile(targetFile).toString())
            }

            // Prune oldest cached videos if cache exceeds 60 MB
            val allCached = cacheDir.listFiles()?.toList().orEmpty()
            val totalCachedBytes = allCached.sumOf { it.length() }
            if (totalCachedBytes > 60L * 1024L * 1024L) {
                allCached.sortedBy { it.lastModified() }.take(allCached.size / 2).forEach {
                    runCatching { it.delete() }
                }
            }

            val chunksSnap = db.collection("video_blobs")
                .document(blobId)
                .collection("chunks")
                .orderBy("index", Query.Direction.ASCENDING)
                .get()
                .await()

            if (chunksSnap.isEmpty) {
                return@withContext Result.failure(IllegalStateException("تعذر العثور على بيانات الفيديو"))
            }

            val tempFile = File(cacheDir, "$blobId.tmp")
            FileOutputStream(tempFile).use { fos ->
                for (doc in chunksSnap.documents) {
                    val b64 = doc.getString("dataBase64").orEmpty()
                    if (b64.isNotEmpty()) {
                        val decoded = Base64.decode(b64, Base64.NO_WRAP)
                        fos.write(decoded)
                    }
                }
                fos.flush()
            }
            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }
            Result.success(Uri.fromFile(targetFile).toString())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    Result.success(cleanUrl)
}

package com.example.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Base64
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

private val decodedBitmapCache = object : LruCache<String, ImageBitmap>(24 * 1024 * 1024) {
    override fun sizeOf(key: String, value: ImageBitmap): Int {
        // RGB_565 uses 2 bytes per pixel instead of 4 bytes (ARGB_8888)
        return (value.width * value.height * 2).coerceAtLeast(1)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
private val imageDecodeDispatcher = Dispatchers.IO.limitedParallelism(2)

private fun base64CacheKey(base64: String, maxDecodeDim: Int): String {
    val len = base64.length
    val mid = base64[len / 2]
    val q1 = base64[len / 4]
    val q3 = base64[(len * 3) / 4]
    return "${maxDecodeDim}_${len}_${q1}${mid}${q3}_${base64.take(16)}_${base64.takeLast(16)}"
}

private fun calculateInSampleSize(width: Int, height: Int, reqSize: Int): Int {
    var inSampleSize = 1
    if (height > reqSize || width > reqSize) {
        val halfHeight = height / 2
        val halfWidth = width / 2
        while (halfHeight / inSampleSize >= reqSize && halfWidth / inSampleSize >= reqSize) {
            inSampleSize *= 2
        }
    }
    return inSampleSize.coerceAtLeast(1)
}

enum class ImageCompressionPreset(
    val labelAr: String,
    val maxDimension: Int,
    val targetBytes: Int,
    val startQuality: Int,
    val minQuality: Int
) {
    BALANCED(
        labelAr = "ضغط ذكي متوازن",
        maxDimension = 800,
        targetBytes = 46_000,
        startQuality = 74,
        minQuality = 28
    ),
    HIGH_SAVING(
        labelAr = "ضغط فائق لتوفير البيانات",
        maxDimension = 580,
        targetBytes = 28_000,
        startQuality = 62,
        minQuality = 22
    ),
    MULTI_LIGHT(
        labelAr = "خفيف للصور المتعددة",
        maxDimension = 640,
        targetBytes = 22_000,
        startQuality = 64,
        minQuality = 22
    ),
    AVATAR(
        labelAr = "صورة ملف شخصي عالية الوضوح",
        maxDimension = 256,
        targetBytes = 14_000,
        startQuality = 78,
        minQuality = 28
    ),
    AD_HD(
        labelAr = "جودة فائقة للإعلانات",
        maxDimension = 1024,
        targetBytes = 75_000,
        startQuality = 82,
        minQuality = 35
    )
}

data class CompressedImageResult(
    val base64: String,
    val bitmap: Bitmap,
    val originalBytes: Long,
    val compressedBytes: Int,
    val width: Int,
    val height: Int
) {
    val savedPercent: Int
        get() = if (originalBytes > compressedBytes && originalBytes > 0L) {
            (((originalBytes - compressedBytes) * 100L) / originalBytes).toInt().coerceIn(1, 99)
        } else 0

    fun formattedSummaryAr(): String {
        val kb = (compressedBytes / 1024).coerceAtLeast(1)
        return if (savedPercent > 0) {
            "تم الضغط: ${kb} KB (توفير ${savedPercent}% • ${width}×${height})"
        } else {
            "مضغوطة: ${kb} KB • ${width}×${height}"
        }
    }
}

private fun resolveOriginalFileBytes(context: Context, uri: Uri): Long {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (idx >= 0 && cursor.moveToFirst() && !cursor.isNull(idx)) {
                cursor.getLong(idx)
            } else 0L
        } ?: 0L
    }.getOrDefault(0L).let { queried ->
        if (queried > 0L) queried
        else runCatching {
            context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length.coerceAtLeast(0L) } ?: 0L
        }.getOrDefault(0L)
    }
}

private fun resolveExifRotationDegrees(context: Context, uri: Uri): Int {
    return runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val exif = ExifInterface(stream)
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90
                ExifInterface.ORIENTATION_ROTATE_180 -> 180
                ExifInterface.ORIENTATION_ROTATE_270 -> 270
                else -> 0
            }
        } ?: 0
    }.getOrDefault(0)
}

private fun compressBitmapToTarget(
    source: Bitmap,
    preset: ImageCompressionPreset,
    originalBytesHint: Long = 0L
): CompressedImageResult? {
    val scale = minOf(
        preset.maxDimension.toFloat() / source.width,
        preset.maxDimension.toFloat() / source.height,
        1f
    )
    val targetW = (source.width * scale).toInt().coerceAtLeast(1)
    val targetH = (source.height * scale).toInt().coerceAtLeast(1)
    var current = if (targetW == source.width && targetH == source.height) {
        source
    } else {
        Bitmap.createScaledBitmap(source, targetW, targetH, true).also {
            if (it !== source) source.recycle()
        }
    }

    val baos = ByteArrayOutputStream()
    var b64 = ""
    val maxB64Limit = when (preset) {
        ImageCompressionPreset.MULTI_LIGHT -> 55_000
        ImageCompressionPreset.AVATAR -> 24_000
        ImageCompressionPreset.AD_HD -> 130_000
        ImageCompressionPreset.HIGH_SAVING -> 65_000
        else -> 95_000
    }
    for (attempt in 0..4) {
        var quality = preset.startQuality
        baos.reset()
        current.compress(Bitmap.CompressFormat.JPEG, quality, baos)
        while (baos.size() > preset.targetBytes && quality > preset.minQuality) {
            baos.reset()
            quality = (quality - 10).coerceAtLeast(preset.minQuality)
            current.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            if (quality == preset.minQuality) break
        }
        val bytes = baos.toByteArray()
        b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
        if (b64.length <= maxB64Limit) {
            val estimatedOrig = if (originalBytesHint > 0L) originalBytesHint else (current.width * current.height * 3L)
            return CompressedImageResult(
                base64 = b64,
                bitmap = current,
                originalBytes = estimatedOrig,
                compressedBytes = bytes.size,
                width = current.width,
                height = current.height
            )
        }
        val nextW = (current.width * 0.72f).toInt().coerceAtLeast(140)
        val nextH = (current.height * 0.72f).toInt().coerceAtLeast(140)
        val smaller = Bitmap.createScaledBitmap(current, nextW, nextH, true)
        if (smaller !== current) {
            current.recycle()
            current = smaller
        }
    }

    val finalBytes = baos.toByteArray()
    return if (b64.length <= 215_000) {
        val estimatedOrig = if (originalBytesHint > 0L) originalBytesHint else (current.width * current.height * 3L)
        CompressedImageResult(
            base64 = b64,
            bitmap = current,
            originalBytes = estimatedOrig,
            compressedBytes = finalBytes.size,
            width = current.width,
            height = current.height
        )
    } else null
}

suspend fun compressImageWithStats(
    context: Context,
    uri: Uri,
    preset: ImageCompressionPreset = ImageCompressionPreset.BALANCED
): CompressedImageResult? = withContext(Dispatchers.IO) {
    try {
        val originalBytes = resolveOriginalFileBytes(context, uri)
        val rotationDegrees = resolveExifRotationDegrees(context, uri)

        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val openedBounds = context.contentResolver.openInputStream(uri) ?: return@withContext null
        openedBounds.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        }
        if (boundsOptions.outWidth <= 0 || boundsOptions.outHeight <= 0) {
            return@withContext null
        }

        val sampleSize = calculateInSampleSize(
            boundsOptions.outWidth,
            boundsOptions.outHeight,
            preset.maxDimension
        )

        var sampled = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(
                stream,
                null,
                BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
            )
        }
        if (sampled == null) {
            sampled = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(
                    stream,
                    null,
                    BitmapFactory.Options().apply {
                        inSampleSize = sampleSize
                        inPreferredConfig = Bitmap.Config.ARGB_8888
                    }
                )
            }
        }
        if (sampled == null) return@withContext null

        val upright = if (rotationDegrees != 0) {
            val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
            Bitmap.createBitmap(sampled, 0, 0, sampled.width, sampled.height, matrix, true).also {
                if (it !== sampled) sampled.recycle()
            }
        } else {
            sampled
        }

        compressBitmapToTarget(upright, preset, originalBytes)
    } catch (_: Exception) {
        null
    }
}

suspend fun recompressBase64Image(
    base64: String,
    preset: ImageCompressionPreset
): CompressedImageResult? = withContext(Dispatchers.IO) {
    if (base64.isBlank()) return@withContext null
    try {
        val rawBytes = Base64.decode(base64, Base64.DEFAULT)
        val bmp = ByteArrayInputStream(rawBytes).use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.RGB_565
            })
        } ?: return@withContext null
        compressBitmapToTarget(bmp, preset, rawBytes.size.toLong())
    } catch (_: Exception) {
        null
    }
}

suspend fun compressMultipleImages(
    context: Context,
    uris: List<Uri>,
    preset: ImageCompressionPreset = ImageCompressionPreset.MULTI_LIGHT,
    maxImages: Int = 4
): List<CompressedImageResult> = withContext(Dispatchers.IO) {
    uris.distinct().take(maxImages).mapNotNull { uri ->
        compressImageWithStats(context, uri, preset)
    }
}

suspend fun encodeCompressedImage(
    context: Context,
    uri: Uri,
    maxDimension: Int = 720
): Pair<String, Bitmap>? {
    val preset = if (maxDimension <= 680) ImageCompressionPreset.HIGH_SAVING else ImageCompressionPreset.BALANCED
    val res = compressImageWithStats(context, uri, preset) ?: return null
    return res.base64 to res.bitmap
}

fun decodeBase64Bitmap(base64: String, maxDecodeDim: Int = 1080): Bitmap? {
    if (base64.isBlank()) return null
    return try {
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        if (bytes.isEmpty()) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val sampleSize = if (bounds.outWidth > 0 && bounds.outHeight > 0) {
            calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDecodeDim)
        } else 1
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
    } catch (_: Exception) {
        null
    }
}

@Composable
fun rememberAsyncBase64Bitmap(
    base64: String,
    maxDecodeDim: Int = 720
): ImageBitmap? {
    if (base64.isBlank()) return null
    val safeDim = maxDecodeDim.coerceIn(64, 1440)
    val cacheKey = remember(base64, safeDim) { base64CacheKey(base64, safeDim) }
    val cached = remember(cacheKey) { decodedBitmapCache.get(cacheKey) }
    if (cached != null) return cached
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = cacheKey) {
        value = withContext(imageDecodeDispatcher) {
            decodedBitmapCache.get(cacheKey)
                ?: decodeBase64Bitmap(base64, maxDecodeDim = safeDim)?.asImageBitmap()?.also { img ->
                    decodedBitmapCache.put(cacheKey, img)
                }
        }
    }
    return bitmap
}

suspend fun saveBase64ImageToGallery(
    context: Context,
    base64: String,
    filePrefix: String = "MIMO_DZ"
): Result<String> = withContext(Dispatchers.IO) {
    try {
        if (base64.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("لا توجد صورة صالحة للحفظ"))
        }
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        if (bytes.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("بيانات الصورة فارغة"))
        }
        val fileName = "${filePrefix}_${System.currentTimeMillis()}.jpg"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/MIMO DZ")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return@withContext Result.failure(IllegalStateException("تعذر إنشاء ملف في المعرض"))
            try {
                resolver.openOutputStream(uri)?.use { out ->
                    out.write(bytes)
                } ?: return@withContext Result.failure(IllegalStateException("تعذر فتح مسار الحفظ"))
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            } catch (e: Exception) {
                resolver.delete(uri, null, null)
                throw e
            }
            Result.success("تم حفظ الصورة في المعرض (Pictures/MIMO DZ)")
        } else {
            @Suppress("DEPRECATION")
            val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            val appDir = File(picturesDir, "MIMO DZ")
            if (!appDir.exists()) appDir.mkdirs()
            val outFile = File(appDir, fileName)
            FileOutputStream(outFile).use { it.write(bytes) }
            MediaScannerConnection.scanFile(context, arrayOf(outFile.absolutePath), arrayOf("image/jpeg"), null)
            Result.success("تم حفظ الصورة في المعرض")
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}

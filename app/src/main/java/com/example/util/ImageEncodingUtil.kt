package com.example.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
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
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

private val decodedBitmapCache = object : LruCache<String, ImageBitmap>(24 * 1024 * 1024) {
    override fun sizeOf(key: String, value: ImageBitmap): Int {
        return (value.width * value.height * 4).coerceAtLeast(1)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
private val imageDecodeDispatcher = Dispatchers.IO.limitedParallelism(2)

private fun base64CacheKey(base64: String): String {
    return "${base64.length}_${base64.hashCode()}_${base64.takeLast(16)}"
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

suspend fun encodeCompressedImage(
    context: Context,
    uri: Uri,
    maxDimension: Int = 720
): Pair<String, Bitmap>? = withContext(Dispatchers.IO) {
    try {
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
            maxDimension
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

        val scale = minOf(
            maxDimension.toFloat() / sampled.width,
            maxDimension.toFloat() / sampled.height,
            1f
        )
        val targetW = (sampled.width * scale).toInt().coerceAtLeast(1)
        val targetH = (sampled.height * scale).toInt().coerceAtLeast(1)
        var current = if (targetW == sampled.width && targetH == sampled.height) {
            sampled
        } else {
            Bitmap.createScaledBitmap(sampled, targetW, targetH, true).also {
                if (it !== sampled) sampled.recycle()
            }
        }

        val baos = ByteArrayOutputStream()
        var b64 = ""
        for (attempt in 0..3) {
            var quality = 74
            baos.reset()
            current.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            while (baos.size() > 95_000 && quality > 30) {
                baos.reset()
                quality -= 12
                current.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            }
            b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
            if (b64.length <= 205_000) {
                return@withContext b64 to current
            }
            val nextW = (current.width * 0.75f).toInt().coerceAtLeast(160)
            val nextH = (current.height * 0.75f).toInt().coerceAtLeast(160)
            val smaller = Bitmap.createScaledBitmap(current, nextW, nextH, true)
            if (smaller !== current) {
                current.recycle()
                current = smaller
            }
        }

        if (b64.length <= 215_000) b64 to current else null
    } catch (_: Exception) {
        null
    }
}

fun decodeBase64Bitmap(base64: String): Bitmap? {
    if (base64.isBlank()) return null
    return try {
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        val options = BitmapFactory.Options().apply {
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
    } catch (_: Exception) {
        null
    }
}

@Composable
fun rememberAsyncBase64Bitmap(base64: String): ImageBitmap? {
    if (base64.isBlank()) return null
    val cacheKey = remember(base64) { base64CacheKey(base64) }
    val cached = remember(cacheKey) { decodedBitmapCache.get(cacheKey) }
    if (cached != null) return cached
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = cacheKey) {
        value = withContext(imageDecodeDispatcher) {
            decodedBitmapCache.get(cacheKey)
                ?: decodeBase64Bitmap(base64)?.asImageBitmap()?.also { img ->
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

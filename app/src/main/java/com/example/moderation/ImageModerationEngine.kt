package com.example.moderation

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.util.Base64
import com.example.model.ModerationDecision
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

enum class ImageSafetyDecision(val labelAr: String) {
    SAFE("آمنة"),
    UNCERTAIN("غير مؤكدة (للمراجعة)"),
    UNSAFE("غير آمنة (مرفوضة)");

    fun toModerationDecision(): ModerationDecision = when (this) {
        SAFE -> ModerationDecision.SAFE
        UNCERTAIN -> ModerationDecision.SUSPICIOUS
        UNSAFE -> ModerationDecision.REJECTED
    }
}

data class ImageModerationResult(
    val decision: ImageSafetyDecision,
    val skinRatio: Float,
    val centralSkinRatio: Float,
    val reasonAr: String,
    val disclaimerAr: String = DEFAULT_DISCLAIMER
) {
    companion object {
        const val DEFAULT_DISCLAIMER =
            "ملاحظة: الفحص التلقائي للصور يساعد على الحماية لكنه لا يضمن اكتشاف 100% من جميع أنواع المحتوى غير المناسب."
    }
}

/**
 * محرك فحص صور محلي مجاني 100% دون أي API مدفوع.
 * يحلّل الصورة قبل عرضها عبر نموذج YCbCr + HSV لاكتشاف التعرّي العالي الكثافة
 * وتصنيف الصور إلى آمنة / غير مؤكدة (تُحجز للمراجعة) / غير آمنة (تُرفض فوراً).
 */
object ImageModerationEngine {

    private const val ANALYSIS_MAX_DIM = 96

    fun analyzeBase64(imageBase64: String): ImageModerationResult {
        if (imageBase64.isBlank()) {
            return ImageModerationResult(
                decision = ImageSafetyDecision.SAFE,
                skinRatio = 0f,
                centralSkinRatio = 0f,
                reasonAr = ""
            )
        }
        var tempBitmap: Bitmap? = null
        return try {
            val cleanBase64 = if (imageBase64.startsWith("data:", ignoreCase = true) && imageBase64.contains(",")) {
                imageBase64.substringAfter(",")
            } else {
                imageBase64
            }
            val bytes = Base64.decode(cleanBase64, Base64.DEFAULT)
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, boundsOpts)
            if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) {
                return ImageModerationResult(
                    decision = ImageSafetyDecision.UNCERTAIN,
                    skinRatio = 0f,
                    centralSkinRatio = 0f,
                    reasonAr = "تعذر تحليل بنية الصورة، لذا تم تحويلها للمراجعة اليدوية قبل العرض."
                )
            }

            var sampleSize = 1
            while ((boundsOpts.outWidth / sampleSize) > ANALYSIS_MAX_DIM * 2 ||
                (boundsOpts.outHeight / sampleSize) > ANALYSIS_MAX_DIM * 2
            ) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            tempBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
                ?: return ImageModerationResult(
                    decision = ImageSafetyDecision.UNCERTAIN,
                    skinRatio = 0f,
                    centralSkinRatio = 0f,
                    reasonAr = "تم إرسال الصورة للمراجعة الإدارية قبل إظهارها للمستلم."
                )

            val w = tempBitmap.width.coerceAtLeast(1)
            val h = tempBitmap.height.coerceAtLeast(1)
            val pixels = IntArray(w * h)
            tempBitmap.getPixels(pixels, 0, w, 0, 0, w, h)
            analyzePixelBuffer(pixels, w, h)
        } catch (_: Throwable) {
            ImageModerationResult(
                decision = ImageSafetyDecision.UNCERTAIN,
                skinRatio = 0f,
                centralSkinRatio = 0f,
                reasonAr = "تم إرسال الصورة للمراجعة الإدارية قبل إظهارها للمستلم."
            )
        } finally {
            try {
                if (tempBitmap != null && !tempBitmap.isRecycled) {
                    tempBitmap.recycle()
                }
            } catch (_: Throwable) {
            }
        }
    }

    /**
     * خوارزمية خالصة لتحليل مصفوفة البكسلات ARGB (قابلة للاختبار مباشرة عبر JUnit و Robolectric).
     */
    fun analyzePixelBuffer(pixels: IntArray, width: Int, height: Int): ImageModerationResult {
        if (pixels.isEmpty() || width <= 0 || height <= 0) {
            return ImageModerationResult(
                decision = ImageSafetyDecision.SAFE,
                skinRatio = 0f,
                centralSkinRatio = 0f,
                reasonAr = ""
            )
        }

        var skinCount = 0
        var centralCount = 0
        var centralSkinCount = 0
        var highSaturationVarCount = 0
        var prevLuma = -1

        val cMinX = (width * 0.2f).toInt()
        val cMaxX = (width * 0.8f).toInt()
        val cMinY = (height * 0.2f).toInt()
        val cMaxY = (height * 0.8f).toInt()

        for (y in 0 until height) {
            for (x in 0 until width) {
                val pixel = pixels[y * width + x]
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF

                val luma = (0.299f * r + 0.587f * g + 0.114f * b).toInt()
                if (prevLuma >= 0 && abs(luma - prevLuma) > 28) {
                    highSaturationVarCount++
                }
                prevLuma = luma

                val inCenter = x in cMinX..cMaxX && y in cMinY..cMaxY
                if (inCenter) centralCount++

                if (isSkinPixel(r, g, b)) {
                    skinCount++
                    if (inCenter) centralSkinCount++
                }
            }
        }

        val total = pixels.size.toFloat().coerceAtLeast(1f)
        val skinRatio = skinCount / total
        val centralSkinRatio = if (centralCount > 0) centralSkinCount / centralCount.toFloat() else 0f
        val detailVariance = highSaturationVarCount / total

        // إذا كانت الصورة ذات تباين نصي/ورقي عالٍ ولا يغلب عليها لون الجلد المتصل، فهي آمنة
        if (skinRatio < 0.28f && centralSkinRatio < 0.34f) {
            return ImageModerationResult(
                decision = ImageSafetyDecision.SAFE,
                skinRatio = skinRatio,
                centralSkinRatio = centralSkinRatio,
                reasonAr = ""
            )
        }

        // كشف كثافة جلد عالية جداً ومتركزة في المنتصف (تعرٍ محتمل بدرجة عالية)
        val looksExplicit = (skinRatio >= 0.56f && centralSkinRatio >= 0.62f && detailVariance < 0.25f) ||
            (skinRatio >= 0.68f && centralSkinRatio >= 0.55f)

        return if (looksExplicit) {
            ImageModerationResult(
                decision = ImageSafetyDecision.UNSAFE,
                skinRatio = skinRatio,
                centralSkinRatio = centralSkinRatio,
                reasonAr = "عذراً، تم رفض الصورة لأن الفحص التلقائي صنّفها كمحتوى غير مناسب أو مخل بالآداب."
            )
        } else {
            ImageModerationResult(
                decision = ImageSafetyDecision.UNCERTAIN,
                skinRatio = skinRatio,
                centralSkinRatio = centralSkinRatio,
                reasonAr = "تم وضع الصورة قيد المراجعة الإدارية لأنها مصنفة كحالة غير مؤكدة، ولن تظهر للمستلم إلا بعد الموافقة."
            )
        }
    }

    private fun isSkinPixel(r: Int, g: Int, b: Int): Boolean {
        // نموذج YCbCr + RGB القياسي لاكتشاف درجات البشرة المتنوعة مع تقليل إيجابيات الورق/الرمال
        if (r <= 60 || g <= 35 || b <= 20) return false
        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        if ((maxC - minC) <= 15) return false
        if (abs(r - g) <= 12) return false
        if (r <= g || r <= b) return false

        val y = 0.299f * r + 0.587f * g + 0.114f * b
        val cb = 128f - 0.168736f * r - 0.331264f * g + 0.5f * b
        val cr = 128f + 0.5f * r - 0.418688f * g - 0.081312f * b

        return y > 65f && cb in 77f..127f && cr in 133f..176f
    }

    fun decodeColorArgbForTest(colorInt: Int): Int = Color.argb(
        Color.alpha(colorInt),
        Color.red(colorInt),
        Color.green(colorInt),
        Color.blue(colorInt)
    )
}

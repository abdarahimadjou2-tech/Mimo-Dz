package com.example.moderation

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class AiModerationVerdict(
    val safe: Boolean,
    val reason: String,
    val modelUsed: String = "",
    val isServiceFailure: Boolean = false,
    val errorMessage: String? = null
)

object GeminiModerationService {
    private const val TAG = "GeminiModerator"
    private const val PRIMARY_MODEL = "gemini-4-hydrogen"
    private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
    private const val PRIMARY_TIMEOUT_MS = 25_000L
    private const val FALLBACK_TIMEOUT_MS = 35_000L

    private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
    private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
    private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
        "unavailable",
        "overloaded",
        "high demand",
        "resource exhausted",
        "resource_exhausted",
        "quota",
        "rate limit",
        "too many requests",
        "deadline exceeded"
    )

    private val verdictSchema: Schema = Schema.obj(
        properties = mapOf(
            "safe" to Schema.boolean(
                description = "true if educational or respectful and free of violations; false otherwise"
            ),
            "reason" to Schema.string(
                description = "Brief explanation in clear Arabic describing why content was approved or rejected"
            )
        )
    )

    private val moderatorSystemInstruction: Content = content {
        text(
            """
            You are the strict AI Content Moderator for MIMO DZ, an Algerian educational community platform for students (CEM/Lycee/BAC) and teachers.
            Analyze user text (in Algerian Darija Arabic, Arabizi/Latinized Darija, Modern Standard Arabic, or French), images, voice notes, and Reels videos.
            Reject content (safe = false) ONLY when it violates community safety:
            1) Algerian phone numbers (05xx, 06xx, 07xx, +213) written or spoken directly or obfuscated with digits, symbols, keycap emojis, Arabic-Indic numerals, or words (e.g., صفر خمسة/ستة/سبعة, زيرو سيس, zero six/cinq/sept).
            2) External links, social handles, or off-platform recruitment (http/https/www, Telegram t.me, WhatsApp wa.me, Snap, Insta, disguised dot links).
            3) Incitement, calls for school/exam strikes, boycotts, riots, closing schools, vandalism, or "annee blanche" (e.g., اضراب، غريف، مقاطعة الدراسة، سنة بيضاء، غلق الثانويات، حرق، شغب، تحريض).
            4) Profanity, insults, hate speech, harassment, bullying, threats, violence, weapons, gore, drugs (e.g., زطلة، ليريكا، مخدرات), or exam leak fraud/cheating ("sujet bac fuite", "بيع سوجي").
            5) Coded, obfuscated, or encrypted evasion: Persian/Cyrillic/Greek homoglyphs, separated letters, star/symbol masking, reversed words, or Base64/Hex encoded messages hiding violations.
            6) Inappropriate sexual/adult visuals or text, and non-educational commercial spam ads/scams.
            Approve (safe = true) normal Algerian student/teacher educational discussions, math/physics formulas, numbers in exercises/dates/book prices when NOT a phone number, legitimate history lessons (e.g., إضراب الثمانية أيام 1957، ثورة التحرير، اضطراب كهربائي), polite greetings ("salam", "rabi ywafak", "sahit", "khoya"), exam preparation questions, and study notes.
            Always respond strictly matching the JSON schema {"safe": boolean, "reason": "string"} with a clear Arabic reason.
            """.trimIndent()
        )
    }

    private fun buildModelConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = verdictSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = buildModelConfig(ThinkingLevel.LOW),
            systemInstruction = moderatorSystemInstruction
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = buildModelConfig(ThinkingLevel.MINIMAL),
            systemInstruction = moderatorSystemInstruction
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun executeWithFallback(
        prompt: Content
    ): Pair<String, String> {
        try {
            val text = withTimeout(PRIMARY_TIMEOUT_MS) {
                val buffer = StringBuilder()
                primaryModel.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            }
            return text to PRIMARY_MODEL
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model $PRIMARY_MODEL timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model $PRIMARY_MODEL hit transient error; falling back to $FALLBACK_MODEL", e)
        }

        val fallbackText = withTimeout(FALLBACK_TIMEOUT_MS) {
            val buffer = StringBuilder()
            fallbackModel.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }
        return fallbackText to FALLBACK_MODEL
    }

    private suspend fun evaluatePrompt(prompt: Content): AiModerationVerdict = withContext(Dispatchers.IO) {
        try {
            val (jsonText, modelUsed) = executeWithFallback(prompt)
            if (jsonText.isBlank()) {
                return@withContext AiModerationVerdict(
                    safe = false,
                    reason = "تعذر الحصول على استجابة من نموذج الرقابة الذكية.",
                    modelUsed = modelUsed,
                    isServiceFailure = true,
                    errorMessage = "Empty JSON response from $modelUsed"
                )
            }
            val parsed = JSONObject(jsonText)
            val isSafe = parsed.optBoolean("safe", false)
            val reason = parsed.optString("reason", "").trim()
                .ifBlank { if (isSafe) "المحتوى تعليمي وآمن." else "تم رصد محتوى مخالف لمعايير المنصة." }
            AiModerationVerdict(
                safe = isSafe,
                reason = reason,
                modelUsed = modelUsed,
                isServiceFailure = false,
                errorMessage = null
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI moderation timed out after fallback", e)
            AiModerationVerdict(
                safe = false,
                reason = "انتهت مهلة الاتصال بخدمة الرقابة الذكية، يرجى المحاولة مجدداً.",
                isServiceFailure = true,
                errorMessage = e.localizedMessage ?: "Timeout"
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI moderation failed", e)
            AiModerationVerdict(
                safe = false,
                reason = e.localizedMessage ?: "تعذر إتمام الفحص عبر الذكاء الاصطناعي.",
                isServiceFailure = true,
                errorMessage = e.localizedMessage ?: e::class.java.simpleName
            )
        }
    }

    suspend fun moderateText(
        text: String,
        contextLabel: String
    ): AiModerationVerdict {
        val cleaned = text.trim()
        if (cleaned.isBlank()) {
            return AiModerationVerdict(safe = true, reason = "نص فارغ")
        }
        val prompt = content {
            text(
                """
                Context: $contextLabel
                Inspect carefully for Darija/Arabic/French profanity, bullying, incitement to school strikes/riots/boycotts, drugs/weapons, cheating leaks, phone numbers (digits or spoken words), external links, or coded/obfuscated/encoded text (homoglyphs, spaced letters, reversed words, Base64/Hex).
                User message/comment/post to moderate:
                $cleaned
                
                Return JSON {"safe": boolean, "reason": "Arabic string"}.
                """.trimIndent()
            )
        }
        return evaluatePrompt(prompt)
    }

    suspend fun moderateImageBase64(
        imageBase64: String,
        caption: String = "",
        contextLabel: String = "صورة مرفوعة"
    ): AiModerationVerdict {
        val bitmap = withContext(Dispatchers.Default) {
            decodeAndDownscaleBitmap(imageBase64, maxDim = 640)
        } ?: return AiModerationVerdict(
            safe = false,
            reason = "تعذر قراءة بيانات الصورة للفحص."
        )
        return moderateImageBitmap(bitmap, caption, contextLabel)
    }

    suspend fun moderateImageBitmap(
        bitmap: Bitmap,
        caption: String = "",
        contextLabel: String = "صورة مرفوعة"
    ): AiModerationVerdict {
        val scaled = withContext(Dispatchers.Default) {
            scaleDownBitmap(bitmap, maxDim = 640)
        }
        val prompt = content {
            text(
                """
                Context: $contextLabel
                Inspect this image carefully (and caption if provided: "${caption.take(300)}").
                Confirm it is educational or appropriate (class notes, exercises, blackboards, study diagrams, respectful portraits/avatars) and contains NO violence, gore, weapons, drugs, strike/incitement banners, leaked exam papers, inappropriate/adult visuals, visible or disguised phone numbers (05/06/07), spam QR/links, or commercial ads.
                Return JSON {"safe": boolean, "reason": "Arabic string"}.
                """.trimIndent()
            )
            image(scaled)
        }
        return evaluatePrompt(prompt)
    }

    suspend fun moderateVoiceBase64(
        audioBase64: String,
        caption: String = "",
        contextLabel: String = "رسالة صوتية"
    ): AiModerationVerdict {
        val rawBytes = runCatching {
            Base64.decode(audioBase64.trim(), Base64.DEFAULT)
        }.getOrNull() ?: return AiModerationVerdict(
            safe = false,
            reason = "ملف الصوت غير صالح للفحص."
        )
        if (rawBytes.isEmpty()) {
            return AiModerationVerdict(safe = false, reason = "التسجيل الصوتي فارغ.")
        }
        val prompt = content {
            text(
                """
                Context: $contextLabel
                Listen carefully to the entire Algerian voice note (Darija Arabic, Modern Standard Arabic, or French). Caption: "${caption.take(200)}".
                Check strictly for:
                - Profanity, insults, bullying, threats, harassment, or sexual remarks
                - Incitement to school strikes, boycotts, riots, or violence
                - Drugs, weapons, or exam cheating/leaks
                - Spoken or spelled Algerian phone numbers (صفر خمسة/ستة/سبعة، زيرو سيس، zero cinq/six/sept, +213) or external Telegram/WhatsApp promotions
                Normal educational discussion, study questions, or greetings are safe = true.
                Return JSON {"safe": boolean, "reason": "Arabic string"}.
                """.trimIndent()
            )
            inlineData(rawBytes, "audio/mp4")
        }
        return evaluatePrompt(prompt)
    }

    suspend fun moderateReelVideo(
        frames: List<Bitmap>,
        audioBytes: ByteArray?,
        audioMimeType: String = "audio/mp4",
        title: String = "",
        caption: String = "",
        subjectTag: String = ""
    ): AiModerationVerdict {
        if (frames.isEmpty() && (audioBytes == null || audioBytes.isEmpty())) {
            return moderateText("$title\n$caption", "ريلز تعليمي ($subjectTag)")
        }
        val scaledFrames = withContext(Dispatchers.Default) {
            frames.take(3).map { scaleDownBitmap(it, maxDim = 512) }
        }
        val safeAudio = audioBytes?.takeIf { it.isNotEmpty() && it.size <= 4_000_000 }
        val prompt = content {
            text(
                """
                Context: Educational Reel Video upload ($subjectTag).
                Title: "${title.take(150)}"
                Caption: "${caption.take(400)}"
                Inspect ALL 3 extracted frames (beginning, middle, end) and the audio track (if attached).
                Verify that BOTH visuals (text on screen, banners, gestures) and speech (Darija/Arabic/French) are educational or appropriate and contain NO profanity, insults, incitement to school strikes/riots/boycotts, violence, weapons, drugs, adult content, commercial spam ads, or visible/spoken phone numbers (05/06/07, zero six) or external Telegram/WhatsApp links.
                Return JSON {"safe": boolean, "reason": "Arabic string"}.
                """.trimIndent()
            )
            scaledFrames.forEach { frame ->
                image(frame)
            }
            if (safeAudio != null) {
                inlineData(safeAudio, audioMimeType)
            }
        }
        return evaluatePrompt(prompt)
    }

    private fun decodeAndDownscaleBitmap(base64: String, maxDim: Int): Bitmap? {
        return runCatching {
            val clean = base64.substringAfter("base64,", base64).trim()
            val bytes = Base64.decode(clean, Base64.DEFAULT)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            var sampleSize = 1
            val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
            if (maxSide > maxDim) {
                while (maxSide / (sampleSize * 2) >= maxDim) {
                    sampleSize *= 2
                }
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts) ?: return null
            scaleDownBitmap(bmp, maxDim)
        }.getOrNull()
    }

    private fun scaleDownBitmap(bmp: Bitmap, maxDim: Int): Bitmap {
        val w = bmp.width
        val h = bmp.height
        val maxSide = maxOf(w, h)
        if (maxSide <= maxDim || maxSide <= 0) return bmp
        val ratio = maxDim.toFloat() / maxSide.toFloat()
        val newW = (w * ratio).toInt().coerceAtLeast(1)
        val newH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bmp, newW, newH, true)
    }
}

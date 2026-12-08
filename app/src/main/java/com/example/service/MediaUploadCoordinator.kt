package com.example.service

import android.content.Context
import android.net.Uri
import com.example.R
import com.example.data.FirestoreRepository
import com.example.data.ModerationGateOutcome
import com.example.data.QueuedForModerationNotice
import com.example.model.ModerationSourceLocation
import com.example.model.UserProfile
import com.example.moderation.ImageModerationEngine
import com.example.moderation.ImageSafetyDecision
import com.example.util.AppNotificationHelper
import com.example.util.CompressedVideoResult
import com.example.util.VideoCompressionPreset
import com.example.util.compressVideoWithMedia3
import com.example.util.extractReelModerationEvidence
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class BackgroundUploadState(
    val jobId: String,
    val title: String,
    val phaseLabelAr: String,
    val progress: Float,
    val isReel: Boolean,
    val isRunning: Boolean,
    val completedSuccess: Boolean = false,
    val errorMessage: String? = null
)

data class VideoPublishRequest(
    val jobId: String,
    val author: UserProfile,
    val subjectTag: String,
    val title: String,
    val postType: String,
    val content: String,
    val targetCohortKey: String,
    val sourceUri: Uri,
    val preset: VideoCompressionPreset,
    val precompressedResult: CompressedVideoResult? = null,
    val publishAsReel: Boolean = true,
    val pollQuestion: String = "",
    val pollOptions: List<String> = emptyList(),
    val pollCorrectIndex: Int = -1
)

object MediaUploadCoordinator {
    private val coordinatorScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow<BackgroundUploadState?>(null)
    val state: StateFlow<BackgroundUploadState?> = _state.asStateFlow()

    fun enqueueVideoPost(context: Context, request: VideoPublishRequest) {
        val appContext = context.applicationContext
        val displayTitle = request.title.ifBlank { request.subjectTag.ifBlank { "فيديو تعليمي" } }
        _state.value = BackgroundUploadState(
            jobId = request.jobId,
            title = displayTitle,
            phaseLabelAr = if (request.publishAsReel) {
                "جاري تحضير ونشر الريلز..."
            } else {
                "جاري تحضير ونشر الفيديو..."
            },
            progress = 0.02f,
            isReel = request.publishAsReel,
            isRunning = true
        )

        coordinatorScope.launch {
            var copiedSourceFile: File? = null
            var compressedResult: CompressedVideoResult? = request.precompressedResult
            try {
                processVideoPublish(
                    appContext = appContext,
                    request = request,
                    onCopiedSource = { copiedSourceFile = it },
                    onCompressed = { compressedResult = it }
                )
            } finally {
                runCatching { copiedSourceFile?.delete() }
                runCatching { compressedResult?.outputFile?.delete() }
            }
        }
    }

    fun updateState(next: BackgroundUploadState) {
        _state.value = next
    }

    fun clearIfMatches(jobId: String) {
        val cur = _state.value
        if (cur != null && cur.jobId == jobId && !cur.isRunning) {
            _state.value = null
        }
    }

    fun dismissStatus() {
        val cur = _state.value
        if (cur == null || !cur.isRunning) {
            _state.value = null
        }
    }

    private suspend fun processVideoPublish(
        appContext: Context,
        request: VideoPublishRequest,
        onCopiedSource: (File) -> Unit,
        onCompressed: (CompressedVideoResult) -> Unit
    ) {
        val db = FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
        val repository = FirestoreRepository(db)
        val displayTitle = request.title.ifBlank { request.subjectTag.ifBlank { "فيديو تعليمي" } }

        fun publishProgress(phase: String, fraction: Float) {
            updateState(
                BackgroundUploadState(
                    jobId = request.jobId,
                    title = displayTitle,
                    phaseLabelAr = phase,
                    progress = fraction.coerceIn(0f, 1f),
                    isReel = request.publishAsReel,
                    isRunning = true
                )
            )
        }

        try {
            publishProgress("جاري فحص أمان المحتوى...", 0.04f)
            val textGate = repository.moderation().evaluateAndEnforce(
                sender = request.author,
                sourceLocation = ModerationSourceLocation.POST,
                targetParentId = request.targetCohortKey,
                textContent = "${request.title}\n${request.content}"
            )
            when (textGate) {
                is ModerationGateOutcome.Rejected -> throw IllegalStateException(textGate.reasonAr)
                is ModerationGateOutcome.QueuedForReview -> throw QueuedForModerationNotice(textGate.noticeAr)
                ModerationGateOutcome.Approved -> Unit
            }

            val compressed = request.precompressedResult ?: run {
                val workingUri = copyUriToCacheIfNeeded(appContext, request.sourceUri, request.jobId)?.also {
                    onCopiedSource(it)
                }?.let { Uri.fromFile(it) } ?: request.sourceUri

                publishProgress("جاري ضغط الفيديو (${request.preset.labelAr})...", 0.06f)
                val compRes = compressVideoWithMedia3(
                    context = appContext,
                    sourceUri = workingUri,
                    preset = request.preset,
                    onProgress = { compFrac ->
                        publishProgress(
                            "جاري ضغط الفيديو (${(compFrac * 100).toInt()}%)...",
                            0.06f + (compFrac * 0.42f)
                        )
                    }
                )
                compRes.getOrElse { throw it }.also { onCompressed(it) }
            }

            if (compressed.thumbnailBase64.isNotBlank()) {
                publishProgress("جاري فحص أمان لقطة الغلاف...", 0.485f)
                val thumbSafety = withContext(Dispatchers.Default) {
                    ImageModerationEngine.analyzeBase64(compressed.thumbnailBase64)
                }
                if (thumbSafety.decision == ImageSafetyDecision.UNSAFE) {
                    throw IllegalStateException(
                        thumbSafety.reasonAr.ifBlank { "تم رفض الفيديو بسبب مخالفة صورة الغلاف لمعايير السلامة" }
                    )
                }
            }

            publishProgress("جاري فحص الريلز (الصور + الصوت) بالذكاء الاصطناعي...", 0.495f)
            val reelEvidence = extractReelModerationEvidence(
                sourceFile = compressed.outputFile,
                cacheDir = appContext.cacheDir
            )
            val aiReelVerdict = try {
                repository.moderation().evaluateReelWithGemini(
                    sender = request.author,
                    title = request.title,
                    caption = request.content,
                    subjectTag = request.subjectTag,
                    frames = reelEvidence.frames,
                    audioBytes = reelEvidence.audioBytes,
                    audioMimeType = reelEvidence.audioMimeType
                )
            } finally {
                reelEvidence.recycleFrames()
            }
            if (!aiReelVerdict.safe) {
                if (aiReelVerdict.isServiceFailure) {
                    throw IllegalStateException(
                        "تعذر إتمام الفحص الذكي للفيديو حالياً، تأكد من الاتصال بالإنترنت وأعد المحاولة"
                    )
                } else {
                    val label = if (request.publishAsReel) "الريلز" else "الفيديو"
                    throw IllegalStateException("تم رفض نشر $label: ${aiReelVerdict.reason}")
                }
            }

            publishProgress("جاري رفع الفيديو إلى السحابة...", 0.50f)
            val uploadRes = repository.uploadCompressedVideo(
                compressedFile = compressed.outputFile,
                isReel = request.publishAsReel
            ) { uploadFrac ->
                publishProgress(
                    "جاري رفع الفيديو إلى السحابة (${(uploadFrac * 100).toInt()}%)...",
                    0.50f + (uploadFrac * 0.42f)
                )
            }
            val uploadedUrl = uploadRes.getOrElse { throw it }

            publishProgress("جاري إنهاء النشر...", 0.95f)
            val createRes = repository.createPost(
                author = request.author,
                subjectTag = request.subjectTag,
                title = request.title,
                postType = request.postType,
                content = request.content,
                targetCohortKey = request.targetCohortKey,
                videoUrl = uploadedUrl,
                videoThumbnailBase64 = compressed.thumbnailBase64,
                videoDurationSec = compressed.durationSec,
                videoSizeBytes = compressed.compressedBytes,
                reelPost = request.publishAsReel,
                pollQuestion = request.pollQuestion,
                pollOptions = request.pollOptions,
                pollCorrectIndex = request.pollCorrectIndex
            )

            createRes.onSuccess {
                val successMsg = if (request.publishAsReel) {
                    "تم نشر الريلز بنجاح 🎬"
                } else {
                    "تم نشر الفيديو بنجاح ✓"
                }
                updateState(
                    BackgroundUploadState(
                        jobId = request.jobId,
                        title = displayTitle,
                        phaseLabelAr = successMsg,
                        progress = 1f,
                        isReel = request.publishAsReel,
                        isRunning = false,
                        completedSuccess = true
                    )
                )
                AppNotificationHelper.showUploadFinishedNotification(
                    context = appContext,
                    title = "MIMO DZ",
                    body = "$successMsg: $displayTitle",
                    isError = false
                )
                delay(4000L)
                clearIfMatches(request.jobId)
            }.onFailure { err ->
                throw err
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val message = e.localizedMessage ?: "تعذر رفع الفيديو"
            updateState(
                BackgroundUploadState(
                    jobId = request.jobId,
                    title = displayTitle,
                    phaseLabelAr = if (e is QueuedForModerationNotice) "بانتظار مراجعة المشرف" else "فشل الرفع",
                    progress = 0f,
                    isReel = request.publishAsReel,
                    isRunning = false,
                    completedSuccess = false,
                    errorMessage = message
                )
            )
            AppNotificationHelper.showUploadFinishedNotification(
                context = appContext,
                title = if (e is QueuedForModerationNotice) "ملاحظة المراجعة" else "تعذر نشر الفيديو",
                body = message,
                isError = e !is QueuedForModerationNotice
            )
        }
    }

    private fun copyUriToCacheIfNeeded(appContext: Context, uri: Uri, jobId: String): File? {
        if (uri.scheme == "file") return null
        return runCatching {
            val dir = File(appContext.cacheDir, "pending_uploads").apply {
                if (!exists()) mkdirs()
            }
            val dest = File(dir, "src_${jobId}.mp4")
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            }
            if (dest.exists() && dest.length() > 0L) dest else null
        }.getOrNull()
    }
}

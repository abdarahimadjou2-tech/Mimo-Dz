package com.example.service

import android.app.Notification
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.FirestoreRepository
import com.example.data.ModerationGateOutcome
import com.example.data.QueuedForModerationNotice
import com.example.model.ModerationSourceLocation
import com.example.moderation.ImageModerationEngine
import com.example.moderation.ImageSafetyDecision
import com.example.util.AppNotificationHelper
import com.example.util.CompressedVideoResult
import com.example.util.compressVideoWithMedia3
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.atomic.AtomicInteger

class BackgroundMediaUploadService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activeJobCount = AtomicInteger(0)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val jobId = intent?.getStringExtra(EXTRA_JOB_ID).orEmpty()
        val request = if (jobId.isNotBlank()) MediaUploadCoordinator.consumeRequest(jobId) else null
        if (request == null) {
            if (activeJobCount.get() == 0) {
                stopSelf(startId)
            }
            return START_NOT_STICKY
        }

        val initialNotif = AppNotificationHelper.buildUploadProgressNotification(
            context = this,
            title = if (request.publishAsReel) "نشر ريلز في الخلفية" else "نشر فيديو في الخلفية",
            body = "جاري التحضير والفحص الأمني...",
            progressPct = 3,
            indeterminate = true
        )
        startForegroundCompat(initialNotif)
        activeJobCount.incrementAndGet()

        serviceScope.launch {
            var copiedSourceFile: File? = null
            var compressedResult: CompressedVideoResult? = request.precompressedResult
            try {
                processVideoPublish(
                    request = request,
                    onCopiedSource = { copiedSourceFile = it },
                    onCompressed = { compressedResult = it }
                )
            } finally {
                runCatching { copiedSourceFile?.delete() }
                runCatching { compressedResult?.outputFile?.delete() }
                if (activeJobCount.decrementAndGet() <= 0) {
                    runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
                    stopSelf(startId)
                }
            }
        }
        return START_NOT_STICKY
    }

    private suspend fun processVideoPublish(
        request: VideoPublishRequest,
        onCopiedSource: (File) -> Unit,
        onCompressed: (CompressedVideoResult) -> Unit
    ) {
        val db = FirebaseFirestore.getInstance(applicationContext.getString(R.string.firestore_database_id))
        val repository = FirestoreRepository(db)
        val displayTitle = request.title.ifBlank { request.subjectTag.ifBlank { "فيديو تعليمي" } }

        fun publishProgress(phase: String, fraction: Float, indeterminate: Boolean = false) {
            val pct = (fraction * 100f).toInt().coerceIn(0, 100)
            MediaUploadCoordinator.updateState(
                BackgroundUploadState(
                    jobId = request.jobId,
                    title = displayTitle,
                    phaseLabelAr = phase,
                    progress = fraction.coerceIn(0f, 1f),
                    isReel = request.publishAsReel,
                    isRunning = true
                )
            )
            val notif = AppNotificationHelper.buildUploadProgressNotification(
                context = applicationContext,
                title = if (request.publishAsReel) "جاري نشر الريلز • $pct%" else "جاري نشر الفيديو • $pct%",
                body = phase,
                progressPct = pct,
                indeterminate = indeterminate
            )
            runCatching {
                val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                nm?.notify(AppNotificationHelper.UPLOAD_PROGRESS_NOTIF_ID, notif)
            }
        }

        try {
            // 1. Pre-check text moderation before compressing/uploading
            publishProgress("جاري فحص أمان المحتوى...", 0.04f, indeterminate = true)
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

            // 2. Compress (or reuse already compressed result from sheet)
            val compressed = request.precompressedResult ?: run {
                val workingUri = copyUriToCacheIfNeeded(request.sourceUri, request.jobId)?.also {
                    onCopiedSource(it)
                }?.let { Uri.fromFile(it) } ?: request.sourceUri

                publishProgress("جاري ضغط الفيديو (${request.preset.labelAr})...", 0.06f)
                val compRes = compressVideoWithMedia3(
                    context = applicationContext,
                    sourceUri = workingUri,
                    preset = request.preset,
                    onProgress = { compFrac ->
                        publishProgress(
                            "جاري ضغط الفيديو في الخلفية (${(compFrac * 100).toInt()}%)...",
                            0.06f + (compFrac * 0.42f)
                        )
                    }
                )
                compRes.getOrElse { throw it }.also { onCompressed(it) }
            }

            // 3. Strong thumbnail safety scan (fail-closed)
            if (compressed.thumbnailBase64.isNotBlank()) {
                publishProgress("جاري فحص أمان لقطة الغلاف...", 0.49f)
                val thumbSafety = withContext(Dispatchers.Default) {
                    ImageModerationEngine.analyzeBase64(compressed.thumbnailBase64)
                }
                if (thumbSafety.decision == ImageSafetyDecision.UNSAFE) {
                    throw IllegalStateException(
                        thumbSafety.reasonAr.ifBlank { "تم رفض الفيديو بسبب مخالفة صورة الغلاف لمعايير السلامة" }
                    )
                }
            }

            // 4. Upload video asset in background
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

            // 5. Publish Firestore Post record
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
                MediaUploadCoordinator.updateState(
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
                    context = applicationContext,
                    title = "MIMO DZ",
                    body = "$successMsg: $displayTitle",
                    isError = false
                )
                delay(4000L)
                MediaUploadCoordinator.clearIfMatches(request.jobId)
            }.onFailure { err ->
                throw err
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val message = e.localizedMessage ?: "تعذر رفع الفيديو في الخلفية"
            MediaUploadCoordinator.updateState(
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
                context = applicationContext,
                title = if (e is QueuedForModerationNotice) "ملاحظة المراجعة" else "تعذر نشر الفيديو",
                body = message,
                isError = e !is QueuedForModerationNotice
            )
        }
    }

    private fun copyUriToCacheIfNeeded(uri: Uri, jobId: String): File? {
        if (uri.scheme == "file") return null
        return runCatching {
            val dir = File(cacheDir, "pending_uploads").apply {
                if (!exists()) mkdirs()
            }
            val dest = File(dir, "src_${jobId}.mp4")
            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            }
            if (dest.exists() && dest.length() > 0L) dest else null
        }.getOrNull()
    }

    private fun startForegroundCompat(notification: Notification) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    AppNotificationHelper.UPLOAD_PROGRESS_NOTIF_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                )
            } else {
                startForeground(AppNotificationHelper.UPLOAD_PROGRESS_NOTIF_ID, notification)
            }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_JOB_ID = "extra_upload_job_id"

        fun enqueueVideoPost(context: Context, request: VideoPublishRequest) {
            MediaUploadCoordinator.enqueue(request)
            val intent = Intent(context, BackgroundMediaUploadService::class.java).apply {
                putExtra(EXTRA_JOB_ID, request.jobId)
            }
            ContextCompat.startForegroundService(context.applicationContext, intent)
        }
    }
}

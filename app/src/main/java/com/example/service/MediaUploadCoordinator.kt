package com.example.service

import android.net.Uri
import com.example.model.UserProfile
import com.example.util.CompressedVideoResult
import com.example.util.VideoCompressionPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentHashMap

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
    private val _state = MutableStateFlow<BackgroundUploadState?>(null)
    val state: StateFlow<BackgroundUploadState?> = _state.asStateFlow()

    private val pendingRequests = ConcurrentHashMap<String, VideoPublishRequest>()

    fun enqueue(request: VideoPublishRequest) {
        pendingRequests[request.jobId] = request
        _state.value = BackgroundUploadState(
            jobId = request.jobId,
            title = request.title.ifBlank { request.subjectTag.ifBlank { "فيديو تعليمي" } },
            phaseLabelAr = if (request.publishAsReel) {
                "جاري تحضير ونشر الريلز في الخلفية..."
            } else {
                "جاري تحضير ونشر الفيديو في الخلفية..."
            },
            progress = 0.02f,
            isReel = request.publishAsReel,
            isRunning = true
        )
    }

    fun consumeRequest(jobId: String): VideoPublishRequest? {
        return pendingRequests.remove(jobId)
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
}

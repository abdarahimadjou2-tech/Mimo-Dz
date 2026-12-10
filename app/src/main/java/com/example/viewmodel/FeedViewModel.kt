package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FirestoreRepository
import com.example.data.QueuedForModerationNotice
import com.example.data.formatFirestoreUserMessage
import com.example.model.AlgerianData
import com.example.model.Comment
import com.example.model.ModerationSourceLocation
import com.example.model.Post
import com.example.model.ReportTargetType
import com.example.model.ShortIdEntry
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.util.extractReelModerationEvidence
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

enum class FeedTab(val labelAr: String) {
    PUBLIC("العامة"),
    COHORT("شعبتي"),
    WILAYA("ولايتي"),
    FOLLOWING("أتابعهم")
}

@OptIn(ExperimentalCoroutinesApi::class)
class FeedViewModel(
    private val repository: FirestoreRepository,
    private val currentUserId: String
) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.moderation().getModerationConfigOnce()
        }
    }

    private val _selectedTab = MutableStateFlow(FeedTab.PUBLIC)
    val selectedTab: StateFlow<FeedTab> = _selectedTab.asStateFlow()

    private val _feedLimit = MutableStateFlow(18L)
    val feedLimit: StateFlow<Long> = _feedLimit.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedSubjectFilter = MutableStateFlow<String?>(null)
    val selectedSubjectFilter: StateFlow<String?> = _selectedSubjectFilter.asStateFlow()

    private val _cohortFilter = MutableStateFlow("3AS_SCI")
    val activeCohortFilter: StateFlow<String> = _cohortFilter.asStateFlow()
    private val _wilayaFilter = MutableStateFlow(16L)

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _isPublishing = MutableStateFlow(false)
    val isPublishing: StateFlow<Boolean> = _isPublishing.asStateFlow()

    private val _uploadProgress = MutableStateFlow<Float?>(null)
    val uploadProgress: StateFlow<Float?> = _uploadProgress.asStateFlow()

    private val viewedPostIdsInSession = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    fun firestoreDb(): FirebaseFirestore = repository.firestoreDb()

    private val _pendingComments = MutableStateFlow<Map<String, List<Comment>>>(emptyMap())
    private val _isSendingComment = MutableStateFlow(false)
    val isSendingComment: StateFlow<Boolean> = _isSendingComment.asStateFlow()

    private val _commentFeedbackMessage = MutableStateFlow<String?>(null)
    val commentFeedbackMessage: StateFlow<String?> = _commentFeedbackMessage.asStateFlow()

    val likedPostIds: StateFlow<Set<String>> = repository.observeLikedPostIds()
        .catch { error ->
            val firestoreError = generateSequence<Throwable>(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(emptySet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val bookmarkedPostIds: StateFlow<Set<String>> = repository.observeBookmarkedPostIds()
        .catch { error ->
            val firestoreError = generateSequence<Throwable>(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(emptySet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val followingIds: StateFlow<Set<String>> = repository.observeFollowingIds()
        .catch { error ->
            val firestoreError = generateSequence<Throwable>(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(emptySet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val followerIds: StateFlow<Set<String>> = repository.moderation().observeFollowerIds()
        .catch { error ->
            val firestoreError = generateSequence<Throwable>(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(emptySet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val blockedByMeIds: StateFlow<Set<String>> = repository.moderation().observeBlockedByMeIds()
        .catch { error ->
            val firestoreError = generateSequence<Throwable>(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(emptySet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val blockedMeIds: StateFlow<Set<String>> = repository.moderation().observeBlockedMeIds()
        .catch { error ->
            val firestoreError = generateSequence<Throwable>(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(emptySet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val ownPostsState: StateFlow<List<Post>> = repository.observeUserPosts(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence<Throwable>(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val feedPostsState: StateFlow<UiState<List<Post>>> = combine(
        _selectedTab,
        _cohortFilter,
        _wilayaFilter,
        followingIds,
        _feedLimit
    ) { tab, cohort, wilaya, following, limit ->
        Quintuple(tab, cohort, wilaya, following, limit)
    }.flatMapLatest { (tab, cohort, wilaya, following, limit) ->
        when (tab) {
            FeedTab.PUBLIC -> repository.observeCohortPosts(AlgerianData.GENERAL_COHORT_KEY, limit)
                .map<List<Post>, UiState<List<Post>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(UiState.Error(formatFirestoreUserMessage(firestoreError ?: error, "تعذر تحميل المنشورات العامة")))
                }

            FeedTab.COHORT -> repository.observeCohortPosts(cohort, limit)
                .map<List<Post>, UiState<List<Post>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(UiState.Error(formatFirestoreUserMessage(firestoreError ?: error, "تعذر تحميل المنشورات")))
                }

            FeedTab.WILAYA -> repository.observeWilayaPosts(wilaya, limit)
                .map<List<Post>, UiState<List<Post>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(UiState.Error(formatFirestoreUserMessage(firestoreError ?: error, "تعذر تحميل منشورات الولاية")))
                }

            FeedTab.FOLLOWING -> repository.observeFollowingPosts(following, limit)
                .map<List<Post>, UiState<List<Post>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(UiState.Error(formatFirestoreUserMessage(firestoreError ?: error, "تعذر تحميل منشورات المتابَعين")))
                }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val reelsPostsState: StateFlow<UiState<List<Post>>> = repository.observeReelsPosts(20L)
        .map<List<Post>, UiState<List<Post>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error(formatFirestoreUserMessage(firestoreError ?: error, "تعذر تحميل مقاطع الريلز")))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _selectedPostForComments = MutableStateFlow<Post?>(null)
    val selectedPostForComments: StateFlow<Post?> = _selectedPostForComments.asStateFlow()

    val commentsState: StateFlow<UiState<List<Comment>>> = _selectedPostForComments
        .flatMapLatest { post ->
            if (post == null) {
                flow { emit(UiState.Success(emptyList())) }
            } else {
                combine(
                    repository.observeComments(post.id),
                    _pendingComments
                ) { live, pendingMap ->
                    val pending = pendingMap[post.id].orEmpty().filter { p ->
                        live.none { s ->
                            s.authorId == currentUserId &&
                                s.content == p.content
                        }
                    }
                    (live + pending)
                        .distinctBy { it.id }
                        .sortedWith(
                            compareBy<Comment> { it.createdAt?.seconds ?: Long.MAX_VALUE }
                                .thenBy { it.createdAt?.nanoseconds ?: Int.MAX_VALUE }
                        )
                }
                    .map<List<Comment>, UiState<List<Comment>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        emit(UiState.Error(formatFirestoreUserMessage(firestoreError ?: error, "تعذر تحميل التعليقات")))
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    fun syncProfileFilters(profile: UserProfile) {
        if (_cohortFilter.value != profile.cohortKey) {
            _cohortFilter.value = profile.cohortKey
        }
        if (_wilayaFilter.value != profile.wilayaCode) {
            _wilayaFilter.value = profile.wilayaCode
        }
    }

    fun selectTab(tab: FeedTab) {
        if (_selectedTab.value != tab) {
            _feedLimit.value = 18L
        }
        _selectedTab.value = tab
    }

    fun loadMorePosts() {
        _feedLimit.value = (_feedLimit.value + 20L).coerceAtMost(200L)
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectSubjectFilter(subject: String?) {
        _selectedSubjectFilter.value = if (_selectedSubjectFilter.value == subject) null else subject
    }

    fun selectTeacherCohortFilter(cohortKey: String) {
        _feedLimit.value = 18L
        _cohortFilter.value = cohortKey
    }

    fun clearMessage() {
        _actionMessage.value = null
    }

    fun clearCommentFeedback() {
        _commentFeedbackMessage.value = null
    }

    fun openComments(post: Post) {
        _commentFeedbackMessage.value = null
        _selectedPostForComments.value = post
    }

    fun closeComments() {
        _commentFeedbackMessage.value = null
        _selectedPostForComments.value = null
    }

    fun createPost(
        author: UserProfile,
        subjectTag: String,
        title: String,
        postType: String,
        content: String,
        imageBase64: String = "",
        imagesBase64: List<String> = emptyList(),
        targetCohortKey: String = author.cohortKey,
        videoFile: File? = null,
        videoThumbnailBase64: String = "",
        videoDurationSec: Long = 0L,
        videoSizeBytes: Long = 0L,
        reelPost: Boolean = false,
        pollQuestion: String = "",
        pollOptions: List<String> = emptyList(),
        pollCorrectIndex: Int = -1,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isPublishing.value = true
            _uploadProgress.value = if (videoFile != null) 0.02f else null
            try {
                var uploadedVideoUrl = ""
                if (videoFile != null) {
                    val tempCacheDir = videoFile.parentFile ?: File(System.getProperty("java.io.tmpdir") ?: "/tmp")
                    val evidence = extractReelModerationEvidence(videoFile, tempCacheDir)
                    val reelVerdict = try {
                        repository.moderation().evaluateReelWithGemini(
                            sender = author,
                            title = title,
                            caption = content,
                            subjectTag = subjectTag,
                            frames = evidence.frames,
                            audioBytes = evidence.audioBytes,
                            audioMimeType = evidence.audioMimeType
                        )
                    } finally {
                        evidence.recycleFrames()
                    }
                    if (!reelVerdict.safe) {
                        _actionMessage.value = if (reelVerdict.isServiceFailure) {
                            "تعذر إتمام الفحص الذكي للفيديو حالياً، حاول لاحقاً"
                        } else {
                            "تم رفض نشر الفيديو: ${reelVerdict.reason}"
                        }
                        return@launch
                    }

                    val uploadRes = repository.uploadCompressedVideo(
                        compressedFile = videoFile,
                        isReel = reelPost
                    ) { progress ->
                        _uploadProgress.value = progress
                    }
                    if (uploadRes.isFailure) {
                        val err = uploadRes.exceptionOrNull()
                        _actionMessage.value = formatFirestoreUserMessage(err, "تعذر رفع الفيديو المضغوط")
                        return@launch
                    }
                    uploadedVideoUrl = uploadRes.getOrNull().orEmpty()
                }

                val res = repository.createPost(
                    author = author,
                    subjectTag = subjectTag,
                    title = title,
                    postType = postType,
                    content = content,
                    imageBase64 = imageBase64,
                    imagesBase64 = imagesBase64,
                    targetCohortKey = targetCohortKey,
                    videoUrl = uploadedVideoUrl,
                    videoThumbnailBase64 = videoThumbnailBase64,
                    videoDurationSec = videoDurationSec,
                    videoSizeBytes = videoSizeBytes,
                    reelPost = reelPost,
                    pollQuestion = pollQuestion,
                    pollOptions = pollOptions,
                    pollCorrectIndex = pollCorrectIndex
                )
                res.onSuccess { createdPostId ->
                    _actionMessage.value = if (reelPost && uploadedVideoUrl.isNotBlank()) {
                        "تم نشر فيديو الريلز بنجاح 🎬"
                    } else if (uploadedVideoUrl.isNotBlank()) {
                        "تم نشر الفيديو المضغوط بنجاح"
                    } else {
                        "تم نشر مشاركتك بنجاح"
                    }
                    onDone()

                    if (videoFile == null && imageBase64.isBlank() && imagesBase64.isEmpty()) {
                        val combinedText = listOf(title, content, pollQuestion, pollOptions.joinToString("\n"))
                            .filter { it.isNotBlank() }
                            .joinToString("\n")
                        if (combinedText.isNotBlank()) {
                            viewModelScope.launch {
                                val verdict = repository.moderation().moderateTextAsyncWithGemini(
                                    sender = author,
                                    sourceLocation = ModerationSourceLocation.POST,
                                    textContent = combinedText
                                )
                                if (!verdict.safe && !verdict.isServiceFailure) {
                                    repository.deletePost(createdPostId)
                                    _actionMessage.value = "تم حذف المنشور تلقائياً لمخالفة المعايير: ${verdict.reason}"
                                }
                            }
                        }
                    }
                }.onFailure { err ->
                    if (err is QueuedForModerationNotice) onDone()
                    _actionMessage.value = formatFirestoreUserMessage(err, "تعذر النشر")
                }
            } finally {
                _isPublishing.value = false
                _uploadProgress.value = null
                if (videoFile != null) {
                    runCatching { videoFile.delete() }
                }
            }
        }
    }

    fun toggleLike(post: Post, actor: UserProfile) {
        val currentlyLiked = post.id in likedPostIds.value
        viewModelScope.launch {
            repository.toggleLike(post, actor, currentlyLiked)
                .onFailure { _actionMessage.value = formatFirestoreUserMessage(it, "تعذر تحديث الإعجاب") }
        }
    }

    fun voteOnPoll(post: Post, optionIndex: Int) {
        val firstVote = currentUserId !in post.pollVotes.keys
        viewModelScope.launch {
            repository.voteOnPostPoll(post.id, optionIndex, awardPoints = firstVote)
                .onFailure { _actionMessage.value = formatFirestoreUserMessage(it, "تعذر تسجيل التصويت") }
        }
    }

    fun recordPostView(postId: String) {
        if (postId.isBlank()) return
        if (viewedPostIdsInSession.add(postId)) {
            viewModelScope.launch {
                repository.incrementPostView(postId)
            }
        }
    }

    fun toggleBookmark(postId: String) {
        val currentlyBookmarked = postId in bookmarkedPostIds.value
        viewModelScope.launch {
            val res = repository.toggleBookmark(postId, currentlyBookmarked)
            res.onSuccess {
                _actionMessage.value = if (currentlyBookmarked) "تمت الإزالة من المحفوظات" else "تم الحفظ في المحفوظات"
            }.onFailure {
                _actionMessage.value = formatFirestoreUserMessage(it, "تعذر الحفظ")
            }
        }
    }

    fun addComment(post: Post, author: UserProfile, content: String, onDone: () -> Unit) {
        val cleanText = content.trim().take(1500)
        if (cleanText.isEmpty() || _isSendingComment.value) return

        _commentFeedbackMessage.value = null
        _isSendingComment.value = true

        val pendingId = "pending_${UUID.randomUUID()}"
        val pendingComment = Comment(
            id = pendingId,
            postId = post.id,
            authorId = author.uid,
            authorName = author.fullName,
            authorVerifiedTeacher = author.verifiedTeacher,
            authorSubject = author.subject,
            content = cleanText,
            createdAt = Timestamp.now()
        )
        _pendingComments.value = _pendingComments.value.toMutableMap().apply {
            put(post.id, get(post.id).orEmpty() + pendingComment)
        }
        onDone()

        viewModelScope.launch {
            val res = repository.addComment(post, author, cleanText)
            _isSendingComment.value = false
            res.onSuccess { commentId ->
                delay(300L)
                launch {
                    val verdict = repository.moderation().moderateTextAsyncWithGemini(
                        sender = author,
                        sourceLocation = ModerationSourceLocation.COMMENT,
                        textContent = cleanText
                    )
                    if (!verdict.safe && !verdict.isServiceFailure) {
                        repository.deleteComment(post.id, commentId)
                        val msg = "تم حذف التعليق تلقائياً لمخالفة المعايير: ${verdict.reason}"
                        _commentFeedbackMessage.value = msg
                        _actionMessage.value = msg
                    }
                }
            }.onFailure { err ->
                val errText = formatFirestoreUserMessage(err, "تعذر إرسال التعليق")
                _commentFeedbackMessage.value = errText
                _actionMessage.value = errText
            }
            _pendingComments.value = _pendingComments.value.toMutableMap().apply {
                val updated = get(post.id).orEmpty().filterNot { it.id == pendingId }
                if (updated.isEmpty()) remove(post.id) else put(post.id, updated)
            }
        }
    }

    fun updatePost(
        postId: String,
        subjectTag: String,
        title: String,
        postType: String,
        content: String,
        cohortKey: String = "",
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            repository.updatePost(postId, subjectTag, title, postType, content, cohortKey)
                .onSuccess {
                    _actionMessage.value = "تم تعديل المنشور"
                    onDone()
                }
                .onFailure {
                    _actionMessage.value = formatFirestoreUserMessage(it, "تعذر تعديل المنشور")
                }
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            repository.deletePost(postId)
                .onSuccess { _actionMessage.value = "تم حذف المنشور" }
                .onFailure { _actionMessage.value = formatFirestoreUserMessage(it, "تعذر حذف المنشور") }
        }
    }

    fun toggleFollow(actor: UserProfile, targetUid: String, onCompleted: () -> Unit = {}) {
        if (targetUid in blockedByMeIds.value || targetUid in blockedMeIds.value) {
            _actionMessage.value = "لا يمكن متابعة مستخدم محظور"
            return
        }
        val isFollowing = targetUid in followingIds.value
        viewModelScope.launch {
            repository.toggleFollow(actor, targetUid, isFollowing)
                .onSuccess { onCompleted() }
                .onFailure { _actionMessage.value = formatFirestoreUserMessage(it, "تعذر تحديث المتابعة") }
        }
    }

    fun toggleBlockUser(targetUid: String, targetName: String) {
        val isBlocked = targetUid in blockedByMeIds.value
        viewModelScope.launch {
            val res = if (isBlocked) {
                repository.moderation().unblockUser(targetUid)
            } else {
                repository.moderation().blockUser(targetUid, targetName)
            }
            _actionMessage.value = if (res.isSuccess) {
                if (isBlocked) "تم إلغاء حظر $targetName" else "تم حظر $targetName بنجاح"
            } else {
                formatFirestoreUserMessage(res.exceptionOrNull(), "تعذر تحديث حالة الحظر")
            }
        }
    }

    fun submitReport(
        reporter: UserProfile,
        targetType: ReportTargetType,
        targetId: String,
        parentId: String,
        targetAuthorId: String,
        targetAuthorName: String,
        preview: String,
        reason: String,
        details: String,
        imageBase64: String = ""
    ) {
        viewModelScope.launch {
            val res = repository.submitReport(
                reporter = reporter,
                targetType = targetType,
                targetId = targetId,
                parentId = parentId,
                targetAuthorId = targetAuthorId,
                targetAuthorName = targetAuthorName,
                targetContentPreview = preview,
                reason = reason,
                details = details,
                imageBase64 = imageBase64
            )
            _actionMessage.value = if (res.isSuccess) {
                "تم إرسال البلاغ للإدارة بنجاح"
            } else {
                formatFirestoreUserMessage(res.exceptionOrNull(), "تعذر إرسال البلاغ")
            }
        }
    }

    fun observeUserPosts(uid: String) = repository.observeUserPosts(uid)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(emptyList())
        }

    suspend fun loadBookmarkedPosts(ids: Set<String>): List<Post> {
        return repository.fetchPostsByIds(ids.toList()).getOrDefault(emptyList())
    }

    suspend fun loadUserProfile(uid: String): UserProfile? {
        return repository.getUserProfile(uid).getOrNull()
    }

    suspend fun loadUserProfileResult(uid: String): Result<UserProfile?> {
        return repository.getUserProfile(uid)
    }

    suspend fun lookupUserByShortId(rawShortId: String): ShortIdEntry? {
        return repository.findUserByShortId(rawShortId).getOrNull()
    }

    suspend fun loadFollowedUsersProfiles(ids: Set<String>): List<UserProfile> = coroutineScope {
        ids.take(40).map { uid ->
            async { repository.getUserProfile(uid).getOrNull() }
        }.awaitAll().filterNotNull()
    }

    suspend fun loadPostLikers(postId: String): List<UserProfile> {
        return repository.fetchPostLikerProfiles(postId).getOrDefault(emptyList())
    }

    suspend fun loadFollowersProfiles(targetUid: String): List<UserProfile> {
        return repository.fetchFollowersProfiles(targetUid).getOrDefault(emptyList())
    }

    suspend fun loadFollowingProfiles(targetUid: String): List<UserProfile> {
        return repository.fetchFollowingProfiles(targetUid).getOrDefault(emptyList())
    }
}

private data class Quintuple<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)

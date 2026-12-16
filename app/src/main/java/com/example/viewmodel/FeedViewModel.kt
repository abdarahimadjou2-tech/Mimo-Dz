package com.example.viewmodel

import android.content.SharedPreferences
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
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

private sealed interface FeedQueryKey {
    data class Cohort(val cohortKey: String, val limit: Long, val errorLabel: String) : FeedQueryKey
    data class Wilaya(val wilayaCode: Long, val limit: Long) : FeedQueryKey
    data class Following(val followingIds: Set<String>, val limit: Long) : FeedQueryKey
}

@OptIn(ExperimentalCoroutinesApi::class)
class FeedViewModel(
    private val repository: FirestoreRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(FeedTab.PUBLIC)
    val selectedTab: StateFlow<FeedTab> = _selectedTab.asStateFlow()

    private val _feedLimit = MutableStateFlow(12L)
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

    private val _likedPostIds = MutableStateFlow<Set<String>>(emptySet())
    val likedPostIds: StateFlow<Set<String>> = _likedPostIds.asStateFlow()

    private val _bookmarkedPostIds = MutableStateFlow<Set<String>>(emptySet())
    val bookmarkedPostIds: StateFlow<Set<String>> = _bookmarkedPostIds.asStateFlow()

    private val _followingIds = MutableStateFlow<Set<String>>(emptySet())
    val followingIds: StateFlow<Set<String>> = _followingIds.asStateFlow()

    private val _followerIds = MutableStateFlow<Set<String>>(emptySet())
    val followerIds: StateFlow<Set<String>> = _followerIds.asStateFlow()

    private val _blockedByMeIds = MutableStateFlow<Set<String>>(emptySet())
    val blockedByMeIds: StateFlow<Set<String>> = _blockedByMeIds.asStateFlow()

    private val _blockedMeIds = MutableStateFlow<Set<String>>(emptySet())
    val blockedMeIds: StateFlow<Set<String>> = _blockedMeIds.asStateFlow()

    private val _ownPostsState = MutableStateFlow<List<Post>>(emptyList())
    val ownPostsState: StateFlow<List<Post>> = _ownPostsState.asStateFlow()

    private val _feedPostsState = MutableStateFlow<UiState<List<Post>>>(UiState.Loading)
    val feedPostsState: StateFlow<UiState<List<Post>>> = _feedPostsState.asStateFlow()

    private val _isRefreshingFeed = MutableStateFlow(false)
    val isRefreshingFeed: StateFlow<Boolean> = _isRefreshingFeed.asStateFlow()

    private val _isLoadingMoreFeed = MutableStateFlow(false)
    val isLoadingMoreFeed: StateFlow<Boolean> = _isLoadingMoreFeed.asStateFlow()

    private val _hasMoreFeedPosts = MutableStateFlow(false)
    val hasMoreFeedPosts: StateFlow<Boolean> = _hasMoreFeedPosts.asStateFlow()

    private var feedCursorCreatedAt: Timestamp? = null
    private var loadedFeedPosts: List<Post> = emptyList()
    private var loadedFeedKey: FeedQueryKey? = null
    private var feedLoadJob: kotlinx.coroutines.Job? = null

    private val _reelsPostsState = MutableStateFlow<UiState<List<Post>>>(UiState.Loading)
    val reelsPostsState: StateFlow<UiState<List<Post>>> = _reelsPostsState.asStateFlow()
    private var reelsLoadedOnce = false
    private var ownPostsLoadedOnce = false
    private var followersLoadedOnce = false

    init {
        viewModelScope.launch {
            launch { _likedPostIds.value = runCatching { repository.fetchLikedPostIdsOnce() }.getOrDefault(emptySet()) }
            launch { _bookmarkedPostIds.value = runCatching { repository.fetchBookmarkedPostIdsOnce() }.getOrDefault(emptySet()) }
            launch { _followingIds.value = runCatching { repository.fetchFollowingIdsOnce() }.getOrDefault(emptySet()) }
            launch { _blockedByMeIds.value = runCatching { repository.moderation().fetchBlockedByMeIdsOnce() }.getOrDefault(emptySet()) }
            launch { _blockedMeIds.value = runCatching { repository.moderation().fetchBlockedMeIdsOnce() }.getOrDefault(emptySet()) }
        }
        viewModelScope.launch {
            combine(
                _selectedTab,
                _cohortFilter,
                _wilayaFilter,
                _followingIds,
                _feedLimit
            ) { tab, cohort, wilaya, following, limit ->
                when (tab) {
                    FeedTab.PUBLIC -> FeedQueryKey.Cohort(
                        cohortKey = AlgerianData.GENERAL_COHORT_KEY,
                        limit = limit,
                        errorLabel = "تعذر تحميل المنشورات العامة"
                    )
                    FeedTab.COHORT -> FeedQueryKey.Cohort(
                        cohortKey = cohort,
                        limit = limit,
                        errorLabel = "تعذر تحميل المنشورات"
                    )
                    FeedTab.WILAYA -> FeedQueryKey.Wilaya(wilayaCode = wilaya, limit = limit)
                    FeedTab.FOLLOWING -> FeedQueryKey.Following(followingIds = following, limit = limit)
                }
            }
                .distinctUntilChanged()
                .collect { key ->
                    if (loadedFeedKey != key || loadedFeedPosts.isEmpty()) {
                        loadInitialFeedForKey(key, forceRefresh = false)
                    }
                }
        }
    }

    private fun currentFeedKey(): FeedQueryKey {
        return when (_selectedTab.value) {
            FeedTab.PUBLIC -> FeedQueryKey.Cohort(
                cohortKey = AlgerianData.GENERAL_COHORT_KEY,
                limit = _feedLimit.value,
                errorLabel = "تعذر تحميل المنشورات العامة"
            )
            FeedTab.COHORT -> FeedQueryKey.Cohort(
                cohortKey = _cohortFilter.value,
                limit = _feedLimit.value,
                errorLabel = "تعذر تحميل المنشورات"
            )
            FeedTab.WILAYA -> FeedQueryKey.Wilaya(wilayaCode = _wilayaFilter.value, limit = _feedLimit.value)
            FeedTab.FOLLOWING -> FeedQueryKey.Following(followingIds = _followingIds.value, limit = _feedLimit.value)
        }
    }

    private fun loadInitialFeedForKey(key: FeedQueryKey, forceRefresh: Boolean) {
        feedLoadJob?.cancel()
        loadedFeedKey = key
        feedLoadJob = viewModelScope.launch {
            if (!forceRefresh && loadedFeedPosts.isEmpty()) {
                _feedPostsState.value = UiState.Loading
            }
            val (tabName, cohort, wilaya, following) = when (key) {
                is FeedQueryKey.Cohort -> Quad(
                    if (key.cohortKey == AlgerianData.GENERAL_COHORT_KEY) "PUBLIC" else "COHORT",
                    key.cohortKey,
                    _wilayaFilter.value,
                    emptySet()
                )
                is FeedQueryKey.Wilaya -> Quad("WILAYA", _cohortFilter.value, key.wilayaCode, emptySet())
                is FeedQueryKey.Following -> Quad("FOLLOWING", _cohortFilter.value, _wilayaFilter.value, key.followingIds)
            }
            val errLabel = when (key) {
                is FeedQueryKey.Cohort -> key.errorLabel
                is FeedQueryKey.Wilaya -> "تعذر تحميل منشورات الولاية"
                is FeedQueryKey.Following -> "تعذر تحميل منشورات المتابَعين"
            }
            val res = repository.fetchFeedPage(
                tabKey = tabName,
                cohortKey = cohort,
                wilayaCode = wilaya,
                followingIds = following,
                pageSize = 10L,
                cursorCreatedAt = null,
                forceRefresh = forceRefresh
            )
            res.onSuccess { page ->
                loadedFeedPosts = page.posts
                feedCursorCreatedAt = page.lastGlobalCreatedAt
                _hasMoreFeedPosts.value = page.hasMore
                _feedPostsState.value = UiState.Success(page.posts)
            }.onFailure { err ->
                if (loadedFeedPosts.isEmpty()) {
                    _feedPostsState.value = UiState.Error(formatFirestoreUserMessage(err, errLabel))
                } else {
                    _actionMessage.value = formatFirestoreUserMessage(err, errLabel)
                }
            }
            _isRefreshingFeed.value = false
        }
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

    fun refreshFeed() {
        if (_isRefreshingFeed.value) return
        _isRefreshingFeed.value = true
        loadInitialFeedForKey(currentFeedKey(), forceRefresh = true)
    }

    fun ensureReelsLoaded(forceRefresh: Boolean = false) {
        if (!forceRefresh && reelsLoadedOnce && _reelsPostsState.value is UiState.Success) return
        viewModelScope.launch {
            if (!reelsLoadedOnce) {
                _reelsPostsState.value = UiState.Loading
            }
            repository.fetchReelsPage(pageSize = 10L, forceRefresh = forceRefresh)
                .onSuccess { reels ->
                    reelsLoadedOnce = true
                    _reelsPostsState.value = UiState.Success(reels)
                }
                .onFailure { err ->
                    if (!reelsLoadedOnce) {
                        _reelsPostsState.value = UiState.Error(
                            formatFirestoreUserMessage(err, "تعذر تحميل مقاطع الريلز")
                        )
                    }
                }
        }
    }

    fun ensureOwnPostsLoaded(forceRefresh: Boolean = false) {
        if (!forceRefresh && ownPostsLoadedOnce) return
        viewModelScope.launch {
            repository.fetchUserPostsOnce(currentUserId, limitCount = 20L, forceRefresh = forceRefresh)
                .onSuccess { posts ->
                    ownPostsLoadedOnce = true
                    _ownPostsState.value = posts
                }
        }
    }

    fun ensureFollowersLoaded(forceRefresh: Boolean = false) {
        if (!forceRefresh && followersLoadedOnce) return
        viewModelScope.launch {
            runCatching { repository.moderation().fetchFollowerIdsOnce(forceRefresh = forceRefresh) }
                .onSuccess {
                    followersLoadedOnce = true
                    _followerIds.value = it
                }
        }
    }

    private fun patchPostLocally(postId: String, transform: (Post) -> Post) {
        if (loadedFeedPosts.any { it.id == postId }) {
            loadedFeedPosts = loadedFeedPosts.map { if (it.id == postId) transform(it) else it }
            if (_feedPostsState.value is UiState.Success) {
                _feedPostsState.value = UiState.Success(loadedFeedPosts)
            }
        }
        val reelsSuccess = _reelsPostsState.value as? UiState.Success
        if (reelsSuccess != null && reelsSuccess.data.any { it.id == postId }) {
            _reelsPostsState.value = UiState.Success(
                reelsSuccess.data.map { if (it.id == postId) transform(it) else it }
            )
        }
        if (_ownPostsState.value.any { it.id == postId }) {
            _ownPostsState.value = _ownPostsState.value.map { if (it.id == postId) transform(it) else it }
        }
    }

    private fun removePostLocally(postId: String) {
        loadedFeedPosts = loadedFeedPosts.filterNot { it.id == postId }
        if (_feedPostsState.value is UiState.Success) {
            _feedPostsState.value = UiState.Success(loadedFeedPosts)
        }
        val reelsSuccess = _reelsPostsState.value as? UiState.Success
        if (reelsSuccess != null) {
            _reelsPostsState.value = UiState.Success(reelsSuccess.data.filterNot { it.id == postId })
        }
        _ownPostsState.value = _ownPostsState.value.filterNot { it.id == postId }
    }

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
            _feedLimit.value = 12L
        }
        _selectedTab.value = tab
    }

    fun loadMorePosts() {
        val cursor = feedCursorCreatedAt ?: return
        if (_isLoadingMoreFeed.value || !_hasMoreFeedPosts.value) return
        val key = currentFeedKey()
        if (key is FeedQueryKey.Following) return
        viewModelScope.launch {
            _isLoadingMoreFeed.value = true
            val (tabName, cohort, wilaya) = when (key) {
                is FeedQueryKey.Cohort -> Triple(
                    if (key.cohortKey == AlgerianData.GENERAL_COHORT_KEY) "PUBLIC" else "COHORT",
                    key.cohortKey,
                    _wilayaFilter.value
                )
                is FeedQueryKey.Wilaya -> Triple("WILAYA", _cohortFilter.value, key.wilayaCode)
                is FeedQueryKey.Following -> Triple("FOLLOWING", _cohortFilter.value, _wilayaFilter.value)
            }
            val res = repository.fetchFeedPage(
                tabKey = tabName,
                cohortKey = cohort,
                wilayaCode = wilaya,
                pageSize = 10L,
                cursorCreatedAt = cursor,
                forceRefresh = true
            )
            res.onSuccess { page ->
                if (loadedFeedKey == key) {
                    val merged = (loadedFeedPosts + page.posts).distinctBy { it.id }
                    loadedFeedPosts = merged
                    feedCursorCreatedAt = page.lastGlobalCreatedAt
                    _hasMoreFeedPosts.value = page.hasMore
                    _feedPostsState.value = UiState.Success(merged)
                }
            }.onFailure { err ->
                _actionMessage.value = formatFirestoreUserMessage(err, "تعذر تحميل المزيد من المنشورات")
            }
            _isLoadingMoreFeed.value = false
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectSubjectFilter(subject: String?) {
        _selectedSubjectFilter.value = if (_selectedSubjectFilter.value == subject) null else subject
    }

    fun selectTeacherCohortFilter(cohortKey: String) {
        _feedLimit.value = 12L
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
                    loadInitialFeedForKey(currentFeedKey(), forceRefresh = true)
                    if (reelPost || uploadedVideoUrl.isNotBlank()) {
                        ensureReelsLoaded(forceRefresh = true)
                    }
                    if (ownPostsLoadedOnce) {
                        ensureOwnPostsLoaded(forceRefresh = true)
                    }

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
        val currentlyLiked = post.id in _likedPostIds.value
        val prevLikes = _likedPostIds.value
        _likedPostIds.value = if (currentlyLiked) prevLikes - post.id else prevLikes + post.id
        val delta = if (currentlyLiked) -1L else 1L
        patchPostLocally(post.id) { it.copy(likesCount = (it.likesCount + delta).coerceAtLeast(0L)) }
        viewModelScope.launch {
            repository.toggleLike(post, actor, currentlyLiked)
                .onFailure {
                    _likedPostIds.value = prevLikes
                    patchPostLocally(post.id) { it.copy(likesCount = (it.likesCount - delta).coerceAtLeast(0L)) }
                    _actionMessage.value = formatFirestoreUserMessage(it, "تعذر تحديث الإعجاب")
                }
        }
    }

    fun voteOnPoll(post: Post, optionIndex: Int) {
        val firstVote = currentUserId !in post.pollVotes.keys
        val updatedVotes = post.pollVotes.toMutableMap().apply { put(currentUserId, optionIndex.toLong()) }
        patchPostLocally(post.id) { it.copy(pollVotes = updatedVotes) }
        viewModelScope.launch {
            repository.voteOnPostPoll(post.id, optionIndex, awardPoints = firstVote)
                .onFailure {
                    patchPostLocally(post.id) { it.copy(pollVotes = post.pollVotes) }
                    _actionMessage.value = formatFirestoreUserMessage(it, "تعذر تسجيل التصويت")
                }
        }
    }

    fun recordPostView(postId: String, prefs: SharedPreferences? = null) {
        if (postId.isBlank()) return
        val prefKey = "viewed_posts_${FirestoreRepository.todayAlgeriaDateKey()}"
        val persistedSet = prefs?.getStringSet(prefKey, null).orEmpty()
        if (postId in persistedSet) {
            viewedPostIdsInSession.add(postId)
            return
        }
        if (viewedPostIdsInSession.add(postId)) {
            if (prefs != null) {
                val updated = (persistedSet + postId).toList().takeLast(200).toSet()
                prefs.edit().putStringSet(prefKey, updated).apply()
            }
            patchPostLocally(postId) { it.copy(viewsCount = it.viewsCount + 1L) }
            viewModelScope.launch {
                repository.incrementPostView(postId)
            }
        }
    }

    fun toggleBookmark(postId: String) {
        val currentlyBookmarked = postId in _bookmarkedPostIds.value
        val prevBookmarks = _bookmarkedPostIds.value
        _bookmarkedPostIds.value = if (currentlyBookmarked) prevBookmarks - postId else prevBookmarks + postId
        viewModelScope.launch {
            val res = repository.toggleBookmark(postId, currentlyBookmarked)
            res.onSuccess {
                _actionMessage.value = if (currentlyBookmarked) "تمت الإزالة من المحفوظات" else "تم الحفظ في المحفوظات"
            }.onFailure {
                _bookmarkedPostIds.value = prevBookmarks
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
                patchPostLocally(post.id) { it.copy(commentsCount = it.commentsCount + 1L) }
                delay(300L)
                launch {
                    val verdict = repository.moderation().moderateTextAsyncWithGemini(
                        sender = author,
                        sourceLocation = ModerationSourceLocation.COMMENT,
                        textContent = cleanText
                    )
                    if (!verdict.safe && !verdict.isServiceFailure) {
                        repository.deleteComment(post.id, commentId)
                        patchPostLocally(post.id) { it.copy(commentsCount = (it.commentsCount - 1L).coerceAtLeast(0L)) }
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
                    patchPostLocally(postId) { p ->
                        p.copy(
                            subjectTag = subjectTag,
                            title = title,
                            postType = postType,
                            content = content,
                            cohortKey = cohortKey.ifBlank { p.cohortKey }
                        )
                    }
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
                .onSuccess {
                    removePostLocally(postId)
                    _actionMessage.value = "تم حذف المنشور"
                }
                .onFailure { _actionMessage.value = formatFirestoreUserMessage(it, "تعذر حذف المنشور") }
        }
    }

    fun toggleFollow(actor: UserProfile, targetUid: String, onCompleted: () -> Unit = {}) {
        if (targetUid in _blockedByMeIds.value || targetUid in _blockedMeIds.value) {
            _actionMessage.value = "لا يمكن متابعة مستخدم محظور"
            return
        }
        val isFollowing = targetUid in _followingIds.value
        val prevFollowing = _followingIds.value
        _followingIds.value = if (isFollowing) prevFollowing - targetUid else prevFollowing + targetUid
        viewModelScope.launch {
            repository.toggleFollow(actor, targetUid, isFollowing)
                .onSuccess { onCompleted() }
                .onFailure {
                    _followingIds.value = prevFollowing
                    _actionMessage.value = formatFirestoreUserMessage(it, "تعذر تحديث المتابعة")
                }
        }
    }

    fun toggleBlockUser(targetUid: String, targetName: String) {
        val isBlocked = targetUid in _blockedByMeIds.value
        val prevBlocked = _blockedByMeIds.value
        _blockedByMeIds.value = if (isBlocked) prevBlocked - targetUid else prevBlocked + targetUid
        viewModelScope.launch {
            val res = if (isBlocked) {
                repository.moderation().unblockUser(targetUid)
            } else {
                repository.moderation().blockUser(targetUid, targetName)
            }
            if (res.isSuccess) {
                _actionMessage.value = if (isBlocked) "تم إلغاء حظر $targetName" else "تم حظر $targetName بنجاح"
            } else {
                _blockedByMeIds.value = prevBlocked
                _actionMessage.value = formatFirestoreUserMessage(res.exceptionOrNull(), "تعذر تحديث حالة الحظر")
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

    fun observeUserPosts(uid: String) = flow {
        val posts = repository.fetchUserPostsOnce(uid, limitCount = 20L).getOrDefault(emptyList())
        emit(posts)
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

    suspend fun loadFollowedUsersProfiles(ids: Set<String>): List<UserProfile> {
        return repository.fetchUserProfilesBatched(ids.take(40))
    }

    suspend fun loadUserProfilesBatched(ids: List<String>): Map<String, UserProfile> {
        return repository.fetchUserProfilesBatched(ids).associateBy { it.uid }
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

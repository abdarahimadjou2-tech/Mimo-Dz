package com.example.viewmodel

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FirestoreRepository
import com.example.data.formatFirestoreUserMessage
import com.example.model.AlgerianData
import com.example.model.CohortOption
import com.example.model.Post
import com.example.model.PrivateRoom
import com.example.model.UserProfile
import com.example.model.UserRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class SearchCategory(val labelAr: String) {
    ALL("الكل"),
    TEACHERS("الأساتذة"),
    STUDENTS("التلاميذ"),
    POSTS("المنشورات"),
    ROOMS("الغرف والأقسام"),
    LEADERBOARD("المتفوقون")
}

data class GlobalSearchUiState(
    val query: String = "",
    val category: SearchCategory = SearchCategory.ALL,
    val isInitialLoading: Boolean = false,
    val isRemoteSearching: Boolean = false,
    val recentSearches: List<String> = emptyList(),
    val suggestedUsers: List<UserProfile> = emptyList(),
    val suggestedPublicRooms: List<PrivateRoom> = emptyList(),
    val topScholars: List<UserProfile> = emptyList(),
    val matchedTeachers: List<UserProfile> = emptyList(),
    val matchedStudents: List<UserProfile> = emptyList(),
    val matchedPosts: List<Post> = emptyList(),
    val matchedRooms: List<PrivateRoom> = emptyList(),
    val matchedCohorts: List<CohortOption> = emptyList(),
    val errorMessage: String? = null
) {
    val totalPeopleCount: Int
        get() = matchedTeachers.size + matchedStudents.size

    val totalSpacesCount: Int
        get() = matchedRooms.size + matchedCohorts.size

    val hasAnyResult: Boolean
        get() = matchedTeachers.isNotEmpty() ||
            matchedStudents.isNotEmpty() ||
            matchedPosts.isNotEmpty() ||
            matchedRooms.isNotEmpty() ||
            matchedCohorts.isNotEmpty()
}

class SearchViewModel(
    private val repository: FirestoreRepository,
    private val currentUserId: String,
    private val prefs: SharedPreferences? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(GlobalSearchUiState())
    val uiState: StateFlow<GlobalSearchUiState> = _uiState.asStateFlow()

    init {
        if (prefs != null) {
            viewModelScope.launch {
                val recent = withContext(Dispatchers.IO) { loadRecentSearches() }
                if (recent.isNotEmpty()) {
                    _uiState.update { it.copy(recentSearches = recent) }
                }
            }
        }
    }

    private var directoryUsers: List<UserProfile> = emptyList()
    private var directoryPosts: List<Post> = emptyList()
    private var directoryPublicRooms: List<PrivateRoom> = emptyList()
    private var directoryScholars: List<UserProfile> = emptyList()
    private var liveExtraUsers: List<UserProfile> = emptyList()
    private var liveExtraPosts: List<Post> = emptyList()
    private var externalFeedPosts: List<Post> = emptyList()
    private var externalRooms: List<PrivateRoom> = emptyList()
    private var livePublicRooms: List<PrivateRoom> = emptyList()
    private var blockedUidSet: Set<String> = emptySet()
    private var currentProfile: UserProfile? = null
    private var lastDirectoryLoadedAtMs: Long = 0L
    private var lastRemoteQueryKey: String = ""

    private var remoteSearchJob: Job? = null

    fun syncContextData(
        profile: UserProfile,
        feedPosts: List<Post>,
        rooms: List<PrivateRoom>,
        publicRooms: List<PrivateRoom> = emptyList(),
        blockedIds: Set<String>
    ) {
        val blockedChanged = blockedUidSet != blockedIds
        val roomsChanged = externalRooms != rooms || livePublicRooms != publicRooms
        val postsChanged = externalFeedPosts != feedPosts
        val profileChanged = currentProfile != profile
        currentProfile = profile
        blockedUidSet = blockedIds
        externalRooms = rooms
        livePublicRooms = publicRooms
        externalFeedPosts = feedPosts

        if (blockedChanged || roomsChanged || postsChanged || profileChanged) {
            recomputeResults()
        }
    }

    fun ensureDirectoryLoaded(profile: UserProfile, forceRefresh: Boolean = false) {
        currentProfile = profile
        val nowMs = System.currentTimeMillis()
        if (!forceRefresh && lastDirectoryLoadedAtMs > 0L && (nowMs - lastDirectoryLoadedAtMs) < DIRECTORY_TTL_MS) {
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isInitialLoading = true, errorMessage = null) }
            val result = repository.fetchDirectorySnapshot(profile.wilayaCode, forceRefresh = forceRefresh)
            result.onSuccess { snapshot ->
                lastDirectoryLoadedAtMs = System.currentTimeMillis()
                directoryUsers = snapshot.users
                directoryPosts = snapshot.posts
                directoryPublicRooms = snapshot.publicRooms
                directoryScholars = snapshot.users
                _uiState.update { it.copy(isInitialLoading = false) }
                recomputeResults()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isInitialLoading = false,
                        errorMessage = formatFirestoreUserMessage(err, "تعذر تحميل دليل البحث")
                    )
                }
                recomputeResults()
            }
        }
    }

    fun updateQuery(newQuery: String) {
        val capped = newQuery.take(80)
        _uiState.update { it.copy(query = capped, errorMessage = null) }
        recomputeResults()

        remoteSearchJob?.cancel()
        val trimmed = capped.trim()
        val normalizedKey = trimmed.lowercase()
        if (trimmed.length >= 2 && normalizedKey != lastRemoteQueryKey) {
            remoteSearchJob = viewModelScope.launch {
                _uiState.update { it.copy(isRemoteSearching = true) }
                delay(550L)
                lastRemoteQueryKey = normalizedKey
                coroutineScope {
                    val usersDef = async { repository.searchUsersLive(trimmed).getOrDefault(emptyList()) }
                    val matchedSubjects = findSubjectsMatchingQuery(trimmed).take(2)
                    val subjectPostsDefs = matchedSubjects.map { subj ->
                        async { repository.searchPostsBySubject(subj, 20L).getOrDefault(emptyList()) }
                    }

                    val fetchedUsers = usersDef.await()
                    val fetchedSubjectPosts = subjectPostsDefs.awaitAll().flatten()

                    if (fetchedUsers.isNotEmpty()) {
                        liveExtraUsers = (liveExtraUsers + fetchedUsers).distinctBy { it.uid }
                    }
                    if (fetchedSubjectPosts.isNotEmpty()) {
                        liveExtraPosts = (liveExtraPosts + fetchedSubjectPosts).distinctBy { it.id }
                    }
                }
                _uiState.update { it.copy(isRemoteSearching = false) }
                recomputeResults()
            }
        } else {
            _uiState.update { it.copy(isRemoteSearching = false) }
        }
    }

    fun selectCategory(category: SearchCategory) {
        _uiState.update { it.copy(category = category) }
    }

    fun submitCurrentQueryToHistory(rawOverride: String? = null) {
        val candidate = (rawOverride ?: _uiState.value.query).trim()
        if (candidate.length < 2) return
        val updated = (listOf(candidate) + _uiState.value.recentSearches.filterNot {
            it.equals(candidate, ignoreCase = true)
        }).take(8)
        saveRecentSearches(updated)
        _uiState.update { it.copy(recentSearches = updated) }
    }

    fun removeRecentSearch(item: String) {
        val updated = _uiState.value.recentSearches.filterNot { it == item }
        saveRecentSearches(updated)
        _uiState.update { it.copy(recentSearches = updated) }
    }

    fun clearRecentSearches() {
        saveRecentSearches(emptyList())
        _uiState.update { it.copy(recentSearches = emptyList()) }
    }

    private fun recomputeResults() {
        val profile = currentProfile
        val blocked = blockedUidSet
        val allUsers = (liveExtraUsers + directoryUsers)
            .filter { it.uid.isNotBlank() && it.uid != currentUserId && it.uid !in blocked && !it.suspended }
            .distinctBy { it.uid }

        val allPosts = (directoryPosts + externalFeedPosts + liveExtraPosts)
            .filter { it.id.isNotBlank() && it.authorId !in blocked }
            .distinctBy { it.id }

        val allSearchableRooms = (externalRooms + livePublicRooms + directoryPublicRooms)
            .filter { it.id.isNotBlank() && it.teacherId !in blocked && (it.publicRoom || currentUserId in it.memberIds) }
            .distinctBy { it.id }

        val suggestedPublicRooms = allSearchableRooms
            .filter { it.publicRoom }
            .sortedByDescending { it.memberIds.size }
            .take(10)

        val topScholars = (directoryScholars + allUsers + listOfNotNull(profile))
            .filter { it.uid.isNotBlank() && it.uid !in blocked && !it.suspended }
            .distinctBy { it.uid }
            .sortedWith(
                compareByDescending<UserProfile> { it.studyPoints }
                    .thenByDescending { it.postsCount }
                    .thenByDescending { it.followersCount }
            )
            .take(30)

        val suggested = buildSuggestedUsers(allUsers, profile)
        val rawQuery = _uiState.value.query.trim()

        if (rawQuery.isBlank()) {
            _uiState.update {
                it.copy(
                    suggestedUsers = suggested,
                    suggestedPublicRooms = suggestedPublicRooms,
                    topScholars = topScholars,
                    matchedTeachers = emptyList(),
                    matchedStudents = emptyList(),
                    matchedPosts = emptyList(),
                    matchedRooms = emptyList(),
                    matchedCohorts = emptyList()
                )
            }
            return
        }

        val normQuery = normalizeForSearch(rawQuery)
        val tokens = normQuery.split(' ').filter { it.isNotBlank() }

        val scoredUsers = allUsers.mapNotNull { user ->
            val score = scoreUserMatch(user, normQuery, tokens)
            if (score > 0) user to score else null
        }.sortedWith(
            compareByDescending<Pair<UserProfile, Int>> { it.second }
                .thenByDescending { it.first.verifiedTeacher }
                .thenByDescending { it.first.followersCount }
        ).map { it.first }

        val teachers = scoredUsers.filter { it.isTeacherRole }
        val students = scoredUsers.filter { !it.isTeacherRole }

        val matchedPosts = allPosts.mapNotNull { post ->
            val score = scorePostMatch(post, normQuery, tokens)
            if (score > 0) post to score else null
        }.sortedWith(
            compareByDescending<Pair<Post, Int>> { it.second }
                .thenByDescending { it.first.createdAt?.seconds ?: 0L }
                .thenByDescending { it.first.createdAt?.nanoseconds ?: 0 }
        ).map { it.first }

        val matchedRooms = allSearchableRooms.mapNotNull { room ->
            val score = scoreRoomMatch(room, normQuery, tokens)
            if (score > 0) room to score else null
        }.sortedWith(
            compareByDescending<Pair<PrivateRoom, Int>> { it.second }
                .thenByDescending { it.first.memberIds.size }
        ).map { it.first }

        // Strict student cohort isolation: students may ONLY see/enter their own cohortKey
        val searchableCohorts = if (profile != null && !profile.isTeacherRole) {
            AlgerianData.allChatCohorts.filter { it.id == profile.cohortKey }
        } else {
            AlgerianData.allChatCohorts
        }
        val matchedCohorts = searchableCohorts.mapNotNull { cohort ->
            val haystack = normalizeForSearch("${cohort.id} ${cohort.labelAr} دردشه عامه شعبه")
            val score = scoreGenericMatch(
                primaryText = normalizeForSearch(cohort.labelAr),
                secondaryText = haystack,
                normQuery = normQuery,
                tokens = tokens
            )
            if (score > 0) cohort to score else null
        }.sortedByDescending { it.second }.map { it.first }.take(8)

        _uiState.update {
            it.copy(
                suggestedUsers = suggested,
                suggestedPublicRooms = suggestedPublicRooms,
                topScholars = topScholars,
                matchedTeachers = teachers,
                matchedStudents = students,
                matchedPosts = matchedPosts,
                matchedRooms = matchedRooms,
                matchedCohorts = matchedCohorts
            )
        }
    }

    private fun buildSuggestedUsers(
        allUsers: List<UserProfile>,
        profile: UserProfile?
    ): List<UserProfile> {
        if (allUsers.isEmpty()) return emptyList()
        return allUsers.sortedWith(
            compareByDescending<UserProfile> { it.verifiedTeacher }
                .thenByDescending { profile != null && it.cohortKey == profile.cohortKey }
                .thenByDescending { profile != null && it.wilayaCode == profile.wilayaCode }
                .thenByDescending { it.followersCount }
        ).take(12)
    }

    private fun findSubjectsMatchingQuery(rawQuery: String): List<String> {
        val norm = normalizeForSearch(rawQuery)
        if (norm.isBlank()) return emptyList()
        return AlgerianData.subjects.filter { subj ->
            val normSubj = normalizeForSearch(subj)
            normSubj.contains(norm) || norm.contains(normSubj)
        }
    }

    private fun scoreUserMatch(
        user: UserProfile,
        normQuery: String,
        tokens: List<String>
    ): Int {
        val cleanIdQuery = normQuery.removePrefix("#").trim()
        val normShortId = normalizeForSearch(user.shortId)
        if (cleanIdQuery.isNotBlank() && normShortId == cleanIdQuery) return 1500
        if (cleanIdQuery.length >= 3 && normShortId.contains(cleanIdQuery)) return 900

        val normName = normalizeForSearch(user.fullName)
        val roleAr = if (user.isTeacherRole) "استاذ استاذه معلم معلمه دكتور موثق" else "تلميذ تلميذه طالب طالبه"
        val secondary = normalizeForSearch(
            "${user.shortId} $roleAr ${user.subject} ${user.cycle} ${user.level} ${user.stream} ${user.cohortKey} ${user.wilayaName} ${user.bio}"
        )
        return scoreGenericMatch(normName, secondary, normQuery, tokens) +
            if (user.verifiedTeacher) 15 else 0
    }

    private fun scorePostMatch(
        post: Post,
        normQuery: String,
        tokens: List<String>
    ): Int {
        val cleanIdQuery = normQuery.removePrefix("#").trim()
        val normAuthorId = normalizeForSearch(post.authorShortId)
        if (cleanIdQuery.length >= 4 && normAuthorId == cleanIdQuery) return 800

        val primary = normalizeForSearch("${post.title} ${post.subjectTag} ${post.postType}")
        val secondary = normalizeForSearch(
            "${post.content} ${post.authorName} ${post.authorShortId} ${post.authorWilaya} ${post.authorLevel} ${post.authorStream} ${AlgerianData.cohortLabel(post.cohortKey)}"
        )
        return scoreGenericMatch(primary, secondary, normQuery, tokens)
    }

    private fun scoreRoomMatch(
        room: PrivateRoom,
        normQuery: String,
        tokens: List<String>
    ): Int {
        val primary = normalizeForSearch("${room.title} ${room.subject}")
        val secondary = normalizeForSearch("${room.teacherName} ${room.description} غرفه مجموعه")
        return scoreGenericMatch(primary, secondary, normQuery, tokens)
    }

    private fun scoreGenericMatch(
        primaryText: String,
        secondaryText: String,
        normQuery: String,
        tokens: List<String>
    ): Int {
        if (normQuery.isBlank() || tokens.isEmpty()) return 0
        val combined = "$primaryText $secondaryText"
        var score = 0

        if (primaryText == normQuery) score += 700
        else if (primaryText.startsWith(normQuery)) score += 450
        else if (primaryText.contains(normQuery)) score += 280
        else if (secondaryText.contains(normQuery)) score += 160

        val matchedTokensCount = tokens.count { token -> combined.contains(token) }
        if (matchedTokensCount == 0 && score == 0) return 0

        if (matchedTokensCount == tokens.size) {
            score += 140 + (tokens.count { primaryText.contains(it) } * 45)
        } else if (tokens.size > 1 && matchedTokensCount == 0) {
            return 0
        } else if (matchedTokensCount > 0) {
            // Single-token query matched or partial multi-token match
            if (tokens.size == 1 || score > 0) {
                score += matchedTokensCount * 35
            } else {
                // Require at least half the tokens on multi-word queries unless full substring matched
                if (matchedTokensCount * 2 >= tokens.size) {
                    score += matchedTokensCount * 25
                } else {
                    return 0
                }
            }
        }

        return score
    }

    private fun loadRecentSearches(): List<String> {
        val raw = prefs?.getString(RECENT_KEY, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split('\u001F').map { it.trim() }.filter { it.isNotBlank() }.take(8)
    }

    private fun saveRecentSearches(items: List<String>) {
        prefs?.edit()?.putString(RECENT_KEY, items.joinToString("\u001F"))?.apply()
    }

    companion object {
        private const val RECENT_KEY = "recent_queries_v1"
        private const val DIRECTORY_TTL_MS = 300_000L

        fun normalizeForSearch(input: String): String {
            if (input.isBlank()) return ""
            val sb = StringBuilder(input.length)
            var lastWasSpace = true
            for (ch in input) {
                when (ch) {
                    '\u0640' -> Unit // Tatweel
                    in '\u064B'..'\u065F', '\u0670' -> Unit // Tashkeel / Harakat
                    'أ', 'إ', 'آ', 'ٱ' -> {
                        sb.append('ا')
                        lastWasSpace = false
                    }
                    'ى' -> {
                        sb.append('ي')
                        lastWasSpace = false
                    }
                    'ة' -> {
                        sb.append('ه')
                        lastWasSpace = false
                    }
                    'ؤ' -> {
                        sb.append('و')
                        lastWasSpace = false
                    }
                    'ئ' -> {
                        sb.append('ي')
                        lastWasSpace = false
                    }
                    else -> {
                        if (ch.isWhitespace()) {
                            if (!lastWasSpace) {
                                sb.append(' ')
                                lastWasSpace = true
                            }
                        } else {
                            sb.append(ch.lowercaseChar())
                            lastWasSpace = false
                        }
                    }
                }
            }
            return sb.toString().trim()
        }
    }
}

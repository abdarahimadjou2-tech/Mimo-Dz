package com.example.data

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.util.Base64
import com.example.R
import com.example.model.AdPlacement
import com.example.model.AdSettings
import com.example.model.AdminRoleRecord
import com.example.model.AlgerianData
import com.example.model.Announcement
import com.example.model.AnnouncementPriority
import com.example.model.AppNotification
import com.example.model.CohortMessage
import com.example.model.Comment
import com.example.model.DailyVisitRecord
import com.example.model.DirectConversation
import com.example.model.DirectMessage
import com.example.model.ModerationSourceLocation
import com.example.model.NotificationType
import com.example.model.Post
import com.example.model.PrivateRoom
import com.example.model.Report
import com.example.model.ReportStatus
import com.example.model.ReportTargetType
import com.example.model.RoomMessage
import com.example.model.ShortIdEntry
import com.example.model.SponsoredAd
import com.example.model.SupervisorActivityLog
import com.example.model.TargetAudience
import com.example.model.UploadedImageRecord
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.moderation.GeminiModerationService
import com.example.moderation.ImageModerationEngine
import com.example.moderation.ImageSafetyDecision
import com.example.util.formatFileSizeAr
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random

class QueuedForModerationNotice(message: String) : Exception(message)

data class DirectorySearchSnapshot(
    val users: List<UserProfile> = emptyList(),
    val posts: List<Post> = emptyList(),
    val publicRooms: List<PrivateRoom> = emptyList()
)

data class FeedPageResult(
    val posts: List<Post> = emptyList(),
    val lastGlobalCreatedAt: Timestamp? = null,
    val hasMore: Boolean = false
)

class FirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private val moderationRepo = ModerationRepository(db, auth)

    fun moderation(): ModerationRepository = moderationRepo

    fun firestoreDb(): FirebaseFirestore = db

    constructor(context: Context) : this(
        MimoFirestoreProvider.get(context)
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول بحساب Google أولاً")
    }

    private fun <T> Flow<T>.handleStreamErrors(
        operationType: OperationType,
        path: String,
        uid: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    // --- USER PROFILE & ONBOARDING ---

    fun observeUserProfile(targetUid: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        require(targetUid.isNotBlank())
        val path = "users/$targetUid"
        emitAll(
            db.collection("users").document(targetUid)
                .snapshots()
                .map { snapshot ->
                    val parsed = if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                    userProfileCache[targetUid] = TimedCacheEntry(parsed, System.currentTimeMillis())
                    parsed
                }
                .handleStreamErrors(OperationType.GET, path, uid)
        )
    }

    suspend fun getUserProfileFromCache(targetUid: String): UserProfile? {
        if (targetUid.isBlank()) return null
        userProfileCache[targetUid]?.value?.let { return it }
        return runCatching {
            val snap = db.collection("users").document(targetUid).get(Source.CACHE).await()
            if (snap.exists()) {
                snap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )?.also { profile ->
                    userProfileCache[targetUid] = TimedCacheEntry(profile, System.currentTimeMillis())
                }
            } else null
        }.getOrNull()
    }

    suspend fun getUserProfile(targetUid: String, forceRefresh: Boolean = false): Result<UserProfile?> {
        val path = "users/$targetUid"
        val nowMs = System.currentTimeMillis()
        if (!forceRefresh) {
            userProfileCache[targetUid]?.let { cached ->
                if ((nowMs - cached.cachedAtMs) < USER_CACHE_TTL_MS) {
                    return Result.success(cached.value)
                }
            }
        }
        return try {
            requireUserId()
            val snap = db.collection("users").document(targetUid).get().await()
            val profile = if (snap.exists()) {
                snap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else null
            userProfileCache[targetUid] = TimedCacheEntry(profile, nowMs)
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            userProfileCache[targetUid]?.let { stale ->
                return Result.success(stale.value)
            }
            val diskCached = runCatching {
                val snap = db.collection("users").document(targetUid).get(Source.CACHE).await()
                if (snap.exists()) {
                    snap.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                } else null
            }.getOrNull()
            if (diskCached != null) {
                userProfileCache[targetUid] = TimedCacheEntry(diskCached, nowMs)
                return Result.success(diskCached)
            }
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    private suspend fun generateUniqueShortId(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        repeat(8) {
            val suffix = (1..4).map { chars[Random.nextInt(chars.length)] }.joinToString("")
            val candidate = "DZ-$suffix"
            val existing = db.collection("short_ids").document(candidate).get().await()
            if (!existing.exists()) return candidate
        }
        return "DZ-${(1000..9999).random()}"
    }

    suspend fun checkDeviceLockOwner(deviceHash: String): Result<String?> {
        if (deviceHash.isBlank()) return Result.success(null)
        val path = "device_locks/$deviceHash"
        return try {
            val currentUid = requireUserId()
            val snap = db.collection("device_locks").document(deviceHash).get().await()
            if (!snap.exists()) return Result.success(null)
            val ownerUid = snap.getString("ownerUid").orEmpty()
            if (ownerUid.isBlank() || ownerUid == currentUid) {
                return Result.success(null)
            }
            val ownerExists = runCatching {
                db.collection("users").document(ownerUid).get().await().exists()
            }.getOrDefault(true)
            Result.success(if (ownerExists) ownerUid else null)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun createUserProfile(
        firstName: String,
        lastName: String,
        role: UserRole,
        wilayaCode: Int,
        wilayaName: String,
        level: String,
        stream: String,
        cycle: String,
        subject: String,
        cohortKey: String,
        deviceHash: String = ""
    ): Result<UserProfile> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}"
        return try {
            val currentUid = requireUserId()
            val cleanFirst = firstName.trim().take(40)
            val cleanLast = lastName.trim().take(40)
            require(cleanFirst.isNotEmpty() && cleanLast.isNotEmpty()) {
                "يرجى إدخال الاسم واللقب"
            }

            if (deviceHash.isNotBlank() && !AuthRepository.isCurrentUserSuperAdmin()) {
                val activeOwner = checkDeviceLockOwner(deviceHash).getOrNull()
                if (!activeOwner.isNullOrBlank()) {
                    return Result.failure(
                        IllegalStateException("يُسمح بإنشاء حساب واحد فقط لكل هاتف — هذا الجهاز مسجل بالفعل بحساب آخر.")
                    )
                }
            }

            val shortId = generateUniqueShortId()
            val isTeacher = role == UserRole.TEACHER

            val userPayload = mapOf(
                "uid" to currentUid,
                "shortId" to shortId,
                "firstName" to cleanFirst,
                "lastName" to cleanLast,
                "role" to role.name,
                "verifiedTeacher" to isTeacher,
                "wilayaCode" to wilayaCode.toLong(),
                "wilayaName" to wilayaName,
                "level" to level,
                "stream" to stream,
                "cycle" to cycle,
                "subject" to subject,
                "cohortKey" to cohortKey,
                "bio" to "",
                "followersCount" to 0L,
                "followingCount" to 0L,
                "postsCount" to 0L,
                "suspended" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val shortIdPayload = mapOf(
                "uid" to currentUid,
                "shortId" to shortId,
                "fullName" to "$cleanFirst $cleanLast",
                "role" to role.name,
                "level" to if (isTeacher) subject else level,
                "wilayaName" to wilayaName,
                "createdAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            batch.set(db.collection("users").document(currentUid), userPayload)
            batch.set(db.collection("short_ids").document(shortId), shortIdPayload)
            if (deviceHash.isNotBlank() && !AuthRepository.isCurrentUserSuperAdmin()) {
                batch.set(
                    db.collection("device_locks").document(deviceHash),
                    mapOf(
                        "deviceHash" to deviceHash,
                        "ownerUid" to currentUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()

            val createdSnap = db.collection("users").document(currentUid).get().await()
            val created = createdSnap.toObject(
                UserProfile::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: UserProfile(
                uid = currentUid,
                shortId = shortId,
                firstName = cleanFirst,
                lastName = cleanLast,
                role = role.name,
                verifiedTeacher = isTeacher,
                wilayaCode = wilayaCode.toLong(),
                wilayaName = wilayaName,
                level = level,
                stream = stream,
                cycle = cycle,
                subject = subject,
                cohortKey = cohortKey
            )
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            val errMsg = e.localizedMessage.orEmpty()
            val wrapped = if (errMsg.contains("PERMISSION_DENIED", ignoreCase = true) && deviceHash.isNotBlank()) {
                IllegalStateException("يُسمح بإنشاء حساب واحد فقط لكل هاتف — تعذر التسجيل لأن هذا الجهاز مرتبط بحساب آخر.")
            } else e
            Result.failure(wrapped)
        }
    }

    suspend fun updateUserProfileDetails(
        firstName: String,
        lastName: String,
        wilayaCode: Int,
        wilayaName: String,
        level: String,
        stream: String,
        cycle: String,
        subject: String,
        cohortKey: String,
        bio: String
    ): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanFirst = firstName.trim().take(40)
            val cleanLast = lastName.trim().take(40)
            require(cleanFirst.isNotEmpty() && cleanLast.isNotEmpty()) {
                "يرجى إدخال الاسم واللقب"
            }
            db.collection("users").document(uid).update(
                mapOf(
                    "firstName" to cleanFirst,
                    "lastName" to cleanLast,
                    "wilayaCode" to wilayaCode.toLong(),
                    "wilayaName" to wilayaName,
                    "level" to level,
                    "stream" to stream,
                    "cycle" to cycle,
                    "subject" to subject,
                    "cohortKey" to cohortKey,
                    "bio" to bio.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserPresence(online: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        // Skip offline writes when backgrounding to avoid mutating users/$uid and triggering snapshot reads
        if (!online) return Result.success(Unit)
        val nowMs = System.currentTimeMillis()
        val previous = lastPresenceStateByUid[uid]
        if (previous != null && previous.first && (nowMs - previous.second) < PRESENCE_WRITE_COOLDOWN_MS) {
            return Result.success(Unit)
        }
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "online" to true,
                    "lastActiveAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            lastPresenceStateByUid[uid] = true to nowMs
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProfileAvatar(avatarBase64: String): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}"
        return try {
            val currentUid = requireUserId()
            val cleanAvatar = avatarBase64.trim()
            if (cleanAvatar.isNotBlank()) {
                require(cleanAvatar.length <= 160_000) {
                    "حجم صورة الملف الشخصي كبير جداً، يرجى اختيار صورة أصغر."
                }
                val moderation = withContext(Dispatchers.Default) {
                    ImageModerationEngine.analyzeAvatarBase64(cleanAvatar)
                }
                if (moderation.decision != ImageSafetyDecision.SAFE) {
                    return Result.failure(
                        IllegalStateException(
                            moderation.reasonAr.ifBlank {
                                "عذراً، تم رفض صورة الملف الشخصي لأنها لا تطابق معايير الأمان."
                            }
                        )
                    )
                }
                val aiVerdict = GeminiModerationService.moderateImageBase64(
                    imageBase64 = cleanAvatar,
                    contextLabel = "صورة الملف الشخصي"
                )
                if (!aiVerdict.isServiceFailure && !aiVerdict.safe) {
                    return Result.failure(
                        IllegalStateException("تم رفض صورة الملف الشخصي بواسطة الرقابة الذكية: ${aiVerdict.reason}")
                    )
                }
            }
            db.collection("users").document(currentUid).update(
                mapOf(
                    "avatarBase64" to cleanAvatar,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchUserProfilesBatched(userIds: List<String>): List<UserProfile> {
        return fetchUserProfilesByIds(userIds)
    }

    private suspend fun fetchUserProfilesByIds(userIds: List<String>): List<UserProfile> {
        val distinctIds = userIds.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(80)
        if (distinctIds.isEmpty()) return emptyList()
        val nowMs = System.currentTimeMillis()
        val resolved = LinkedHashMap<String, UserProfile>(distinctIds.size)
        val missingIds = mutableListOf<String>()

        distinctIds.forEach { id ->
            val cached = userProfileCache[id]
            if (cached != null && (nowMs - cached.cachedAtMs) < USER_CACHE_TTL_MS) {
                cached.value?.let { resolved[id] = it }
            } else {
                missingIds += id
            }
        }
        if (missingIds.isEmpty()) {
            return distinctIds.mapNotNull { resolved[it] }
        }

        coroutineScope {
            missingIds.chunked(10).map { chunk ->
                async {
                    val snap = runCatching {
                        db.collection("users")
                            .whereIn(FieldPath.documentId(), chunk)
                            .get()
                            .await()
                    }.getOrElse {
                        runCatching {
                            db.collection("users")
                                .whereIn(FieldPath.documentId(), chunk)
                                .get(Source.CACHE)
                                .await()
                        }.getOrNull()
                    }
                    if (snap != null) {
                        val foundIds = HashSet<String>(snap.documents.size)
                        snap.toObjects(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ).forEach { profile ->
                            if (profile.uid.isNotBlank()) {
                                foundIds += profile.uid
                                userProfileCache[profile.uid] = TimedCacheEntry(profile, nowMs)
                                synchronized(resolved) { resolved[profile.uid] = profile }
                            }
                        }
                        chunk.forEach { requestedId ->
                            if (requestedId !in foundIds) {
                                userProfileCache.putIfAbsent(requestedId, TimedCacheEntry(null, nowMs))
                            }
                        }
                    } else {
                        chunk.forEach { requestedId ->
                            userProfileCache[requestedId]?.value?.let { stale ->
                                synchronized(resolved) { resolved[requestedId] = stale }
                            }
                        }
                    }
                }
            }.awaitAll()
        }
        return distinctIds.mapNotNull { resolved[it] }
    }

    suspend fun fetchPostLikerProfiles(postId: String, limitCount: Long = 50L): Result<List<UserProfile>> {
        return try {
            requireUserId()
            if (postId.isBlank()) return Result.success(emptyList())
            val snap = db.collection("post_likes")
                .whereEqualTo("postId", postId)
                .limit(limitCount.coerceIn(1L, 80L))
                .get()
                .await()
            val uids = snap.documents.mapNotNull { it.getString("userId") }
            Result.success(fetchUserProfilesByIds(uids))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "post_likes")
            Result.failure(e)
        }
    }

    suspend fun fetchFollowersProfiles(targetUid: String, limitCount: Long = 50L): Result<List<UserProfile>> {
        return try {
            requireUserId()
            if (targetUid.isBlank()) return Result.success(emptyList())
            val snap = db.collection("follows")
                .whereEqualTo("targetId", targetUid)
                .limit(limitCount.coerceIn(1L, 80L))
                .get()
                .await()
            val uids = snap.documents.mapNotNull { it.getString("followerId") }
            Result.success(fetchUserProfilesByIds(uids))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "follows")
            Result.failure(e)
        }
    }

    suspend fun fetchFollowingProfiles(followerUid: String, limitCount: Long = 50L): Result<List<UserProfile>> {
        return try {
            requireUserId()
            if (followerUid.isBlank()) return Result.success(emptyList())
            val snap = db.collection("follows")
                .whereEqualTo("followerId", followerUid)
                .limit(limitCount.coerceIn(1L, 80L))
                .get()
                .await()
            val uids = snap.documents.mapNotNull { it.getString("targetId") }
            Result.success(fetchUserProfilesByIds(uids))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "follows")
            Result.failure(e)
        }
    }

    suspend fun findUserByShortId(rawShortId: String): Result<ShortIdEntry?> {
        val normalized = rawShortId.trim().removePrefix("#").uppercase()
        val path = "short_ids/$normalized"
        val nowMs = System.currentTimeMillis()
        if (normalized.isBlank()) return Result.success(null)
        shortIdCache[normalized]?.let { cached ->
            if ((nowMs - cached.cachedAtMs) < SHORT_ID_CACHE_TTL_MS) {
                return Result.success(cached.value)
            }
        }
        return try {
            requireUserId()
            val snap = db.collection("short_ids").document(normalized).get().await()
            val entry = if (snap.exists()) {
                snap.toObject(
                    ShortIdEntry::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else null
            shortIdCache[normalized] = TimedCacheEntry(entry, nowMs)
            Result.success(entry)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val cached = runCatching {
                val snap = db.collection("short_ids").document(normalized).get(Source.CACHE).await()
                if (snap.exists()) {
                    snap.toObject(
                        ShortIdEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                } else null
            }.getOrNull()
            if (cached != null) return Result.success(cached)
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    // --- FEED POSTS ---

    private fun sortPostsChronologically(posts: List<Post>): List<Post> {
        val nowMs = System.currentTimeMillis()
        posts.forEach { post ->
            if (post.id.isNotBlank()) {
                postCache[post.id] = TimedCacheEntry(post, nowMs)
            }
        }
        return posts
            .distinctBy { it.id }
            .sortedWith(
                compareByDescending<Post> { it.createdAt?.seconds ?: 0L }
                    .thenByDescending { it.createdAt?.nanoseconds ?: 0 }
                    .thenByDescending { it.updatedAt?.seconds ?: 0L }
            )
    }

    private fun observeRecentGlobalPosts(limitCount: Long): Flow<List<Post>> {
        return db.collection("posts")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(limitCount)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    Post::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
    }

    suspend fun fetchFeedPage(
        tabKey: String,
        cohortKey: String = AlgerianData.GENERAL_COHORT_KEY,
        wilayaCode: Long = 16L,
        followingIds: Set<String> = emptySet(),
        pageSize: Long = 10L,
        cursorCreatedAt: Timestamp? = null,
        forceRefresh: Boolean = false
    ): Result<FeedPageResult> {
        val safeLimit = pageSize.coerceIn(5L, 20L)
        val cacheKey = when (tabKey) {
            "PUBLIC" -> "PUBLIC"
            "COHORT" -> "COHORT_$cohortKey"
            "WILAYA" -> "WILAYA_$wilayaCode"
            "FOLLOWING" -> "FOLLOWING_${followingIds.sorted().joinToString(",").hashCode()}"
            else -> tabKey
        }
        val nowMs = System.currentTimeMillis()
        if (cursorCreatedAt == null && !forceRefresh) {
            feedPageCache[cacheKey]?.let { cached ->
                if ((nowMs - cached.cachedAtMs) < FEED_PAGE_CACHE_TTL_MS) {
                    return Result.success(cached.value)
                }
            }
        }
        return try {
            requireUserId()
            if (tabKey == "FOLLOWING") {
                if (followingIds.isEmpty()) {
                    return Result.success(FeedPageResult(emptyList(), null, false))
                }
                val historical = fetchPostsByAuthors(followingIds.toList()).getOrDefault(emptyList())
                val page = FeedPageResult(
                    posts = historical,
                    lastGlobalCreatedAt = historical.lastOrNull()?.createdAt,
                    hasMore = false
                )
                feedPageCache[cacheKey] = TimedCacheEntry(page, nowMs)
                return Result.success(page)
            }

            var globalQuery = db.collection("posts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
            if (cursorCreatedAt != null) {
                globalQuery = globalQuery.startAfter(cursorCreatedAt)
            }
            val globalSnap = runCatching {
                globalQuery.limit(safeLimit).get().await()
            }.getOrElse { serverErr ->
                runCatching {
                    globalQuery.limit(safeLimit).get(Source.CACHE).await()
                }.getOrNull() ?: throw serverErr
            }
            val globalPosts = globalSnap.toObjects(
                Post::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            val filteredGlobal = when (tabKey) {
                "PUBLIC" -> globalPosts.filter { it.cohortKey == AlgerianData.GENERAL_COHORT_KEY }
                "COHORT" -> globalPosts.filter { it.cohortKey == cohortKey }
                "WILAYA" -> globalPosts.filter { it.wilayaCode == wilayaCode }
                else -> globalPosts
            }
            val combined = if (cursorCreatedAt == null && filteredGlobal.size < safeLimit) {
                val scopedQuery = when (tabKey) {
                    "PUBLIC" -> db.collection("posts").whereEqualTo("cohortKey", AlgerianData.GENERAL_COHORT_KEY).limit(safeLimit)
                    "COHORT" -> db.collection("posts").whereEqualTo("cohortKey", cohortKey).limit(safeLimit)
                    "WILAYA" -> db.collection("posts").whereEqualTo("wilayaCode", wilayaCode).limit(safeLimit)
                    else -> null
                }
                val history = if (scopedQuery != null) {
                    fetchScopedPostsHistoryCached("${cacheKey}_$safeLimit", scopedQuery, forceRefresh)
                } else emptyList()
                sortPostsChronologically(filteredGlobal + history)
            } else {
                sortPostsChronologically(filteredGlobal)
            }
            val lastCursor = globalPosts.lastOrNull()?.createdAt
            val result = FeedPageResult(
                posts = combined,
                lastGlobalCreatedAt = lastCursor,
                hasMore = globalPosts.size >= safeLimit && lastCursor != null
            )
            if (cursorCreatedAt == null) {
                feedPageCache[cacheKey] = TimedCacheEntry(result, nowMs)
            }
            Result.success(result)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (cursorCreatedAt == null) {
                feedPageCache[cacheKey]?.let { stale ->
                    return Result.success(stale.value)
                }
            }
            handleFirestoreError(e, OperationType.LIST, "posts")
            Result.failure(e)
        }
    }

    suspend fun fetchReelsPage(
        pageSize: Long = 10L,
        forceRefresh: Boolean = false
    ): Result<List<Post>> {
        val safeLimit = pageSize.coerceIn(5L, 25L)
        val cacheKey = "REELS_$safeLimit"
        val nowMs = System.currentTimeMillis()
        if (!forceRefresh) {
            feedPageCache[cacheKey]?.let { cached ->
                if ((nowMs - cached.cachedAtMs) < FEED_PAGE_CACHE_TTL_MS) {
                    return Result.success(cached.value.posts)
                }
            }
        }
        return try {
            requireUserId()
            val history = fetchScopedPostsHistoryCached(
                cacheKey = "reels_$safeLimit",
                query = db.collection("posts").whereEqualTo("reelPost", true).limit(safeLimit),
                forceRefresh = forceRefresh
            ).filter { it.hasVideo() }
            val result = sortPostsChronologically(history)
            feedPageCache[cacheKey] = TimedCacheEntry(
                FeedPageResult(result, result.lastOrNull()?.createdAt, false),
                nowMs
            )
            Result.success(result)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            feedPageCache[cacheKey]?.let { stale ->
                return Result.success(stale.value.posts)
            }
            handleFirestoreError(e, OperationType.LIST, "posts")
            Result.failure(e)
        }
    }

    suspend fun fetchUserPostsOnce(
        authorUid: String,
        limitCount: Long = 20L,
        forceRefresh: Boolean = false
    ): Result<List<Post>> {
        if (authorUid.isBlank()) return Result.success(emptyList())
        val cacheKey = "USER_POSTS_${authorUid}_$limitCount"
        val nowMs = System.currentTimeMillis()
        if (!forceRefresh) {
            scopedPostsHistoryCache[cacheKey]?.let { cached ->
                if ((nowMs - cached.cachedAtMs) < FEED_PAGE_CACHE_TTL_MS) {
                    return Result.success(cached.value)
                }
            }
        }
        val query = db.collection("posts")
            .whereEqualTo("authorId", authorUid)
            .limit(limitCount.coerceIn(1L, 50L))
        return try {
            requireUserId()
            val snap = runCatching { query.get().await() }.getOrElse { err ->
                runCatching { query.get(Source.CACHE).await() }.getOrNull() ?: throw err
            }
            val posts = sortPostsChronologically(
                snap.toObjects(Post::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
            scopedPostsHistoryCache[cacheKey] = TimedCacheEntry(posts, nowMs)
            Result.success(posts)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            scopedPostsHistoryCache[cacheKey]?.let { stale ->
                return Result.success(stale.value)
            }
            handleFirestoreError(e, OperationType.LIST, "posts")
            Result.failure(e)
        }
    }

    private suspend fun fetchScopedPostsHistoryCached(
        cacheKey: String,
        query: Query,
        forceRefresh: Boolean = false
    ): List<Post> {
        val nowMs = System.currentTimeMillis()
        if (!forceRefresh) {
            scopedPostsHistoryCache[cacheKey]?.let { cached ->
                if ((nowMs - cached.cachedAtMs) < SCOPED_HISTORY_TTL_MS) {
                    return cached.value
                }
            }
        }
        val fetched = runCatching {
            query.get().await().toObjects(
                Post::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
        }.getOrElse {
            runCatching {
                query.get(Source.CACHE).await().toObjects(
                    Post::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }.getOrDefault(scopedPostsHistoryCache[cacheKey]?.value.orEmpty())
        }
        scopedPostsHistoryCache[cacheKey] = TimedCacheEntry(fetched, nowMs)
        return fetched
    }

    fun observeCohortPosts(cohortKey: String, limitCount: Long = 12L): Flow<List<Post>> = flow {
        val uid = requireUserId()
        val safeLimit = limitCount.coerceIn(10L, 100L)
        val recentGlobalWindow = safeLimit.coerceIn(12L, 36L)
        val history = fetchScopedPostsHistoryCached(
            cacheKey = "cohort_${cohortKey}_$safeLimit",
            query = db.collection("posts")
                .whereEqualTo("cohortKey", cohortKey)
                .limit(safeLimit)
        )
        emitAll(
            observeRecentGlobalPosts(recentGlobalWindow)
                .map { recent ->
                    val recentMatching = recent.filter { it.cohortKey == cohortKey }
                    sortPostsChronologically(recentMatching + history)
                }
                .handleStreamErrors(OperationType.LIST, "posts", uid)
        )
    }

    fun observeWilayaPosts(wilayaCode: Long, limitCount: Long = 12L): Flow<List<Post>> = flow {
        val uid = requireUserId()
        val safeLimit = limitCount.coerceIn(10L, 100L)
        val recentGlobalWindow = safeLimit.coerceIn(12L, 36L)
        val history = fetchScopedPostsHistoryCached(
            cacheKey = "wilaya_${wilayaCode}_$safeLimit",
            query = db.collection("posts")
                .whereEqualTo("wilayaCode", wilayaCode)
                .limit(safeLimit)
        )
        emitAll(
            observeRecentGlobalPosts(recentGlobalWindow)
                .map { recent ->
                    val recentMatching = recent.filter { it.wilayaCode == wilayaCode }
                    sortPostsChronologically(recentMatching + history)
                }
                .handleStreamErrors(OperationType.LIST, "posts", uid)
        )
    }

    fun observeFollowingPosts(followingIds: Set<String>, limitCount: Long = 12L): Flow<List<Post>> = flow {
        val uid = requireUserId()
        if (followingIds.isEmpty()) {
            emit(emptyList())
            return@flow
        }
        val historical = fetchPostsByAuthors(followingIds.toList()).getOrDefault(emptyList())
        val recentGlobalWindow = limitCount.coerceIn(12L, 36L)
        emitAll(
            observeRecentGlobalPosts(recentGlobalWindow)
                .map { recent ->
                    val recentFromFollowed = recent.filter { it.authorId in followingIds }
                    sortPostsChronologically(recentFromFollowed + historical)
                }
                .handleStreamErrors(OperationType.LIST, "posts", uid)
        )
    }

    fun observeReelsPosts(limitCount: Long = 12L): Flow<List<Post>> = flow {
        val uid = requireUserId()
        val safeLimit = limitCount.coerceIn(10L, 50L)
        val recentGlobalWindow = safeLimit.coerceIn(12L, 32L)
        val history = fetchScopedPostsHistoryCached(
            cacheKey = "reels_$safeLimit",
            query = db.collection("posts")
                .whereEqualTo("reelPost", true)
                .limit(safeLimit)
        ).filter { it.hasVideo() }
        emitAll(
            observeRecentGlobalPosts(recentGlobalWindow)
                .map { recent ->
                    val recentVideos = recent.filter { it.hasVideo() }
                    sortPostsChronologically(recentVideos + history)
                }
                .handleStreamErrors(OperationType.LIST, "posts", uid)
        )
    }

    fun observeUserPosts(authorUid: String, limitCount: Long = 20L): Flow<List<Post>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("posts")
                .whereEqualTo("authorId", authorUid)
                .limit(limitCount.coerceIn(1L, 50L))
                .snapshots()
                .map { snap ->
                    sortPostsChronologically(
                        snap.toObjects(
                            Post::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    )
                }
                .handleStreamErrors(OperationType.LIST, "posts", uid)
        )
    }

    suspend fun fetchPostsByAuthors(authorIds: List<String>): Result<List<Post>> {
        return try {
            requireUserId()
            if (authorIds.isEmpty()) return Result.success(emptyList())
            val chunks = authorIds.distinct().take(30).chunked(10)
            val allPosts = coroutineScope {
                chunks.map { chunk ->
                    async {
                        val snap = db.collection("posts")
                            .whereIn("authorId", chunk)
                            .limit(15L)
                            .get()
                            .await()
                        snap.toObjects(
                            Post::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }
                }.awaitAll().flatten()
            }
            Result.success(sortPostsChronologically(allPosts))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "posts")
            Result.failure(e)
        }
    }

    suspend fun fetchPostsByIds(postIds: List<String>): Result<List<Post>> {
        return try {
            requireUserId()
            val distinctIds = postIds.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(30)
            if (distinctIds.isEmpty()) return Result.success(emptyList())
            val nowMs = System.currentTimeMillis()
            val resolved = LinkedHashMap<String, Post>(distinctIds.size)
            val missingIds = mutableListOf<String>()

            distinctIds.forEach { postId ->
                val cached = postCache[postId]
                if (cached != null && (nowMs - cached.cachedAtMs) < POST_CACHE_TTL_MS) {
                    resolved[postId] = cached.value
                } else {
                    missingIds += postId
                }
            }

            if (missingIds.isNotEmpty()) {
                coroutineScope {
                    missingIds.chunked(10).map { chunk ->
                        async {
                            val snap = runCatching {
                                db.collection("posts")
                                    .whereIn(FieldPath.documentId(), chunk)
                                    .get()
                                    .await()
                            }.getOrElse {
                                runCatching {
                                    db.collection("posts")
                                        .whereIn(FieldPath.documentId(), chunk)
                                        .get(Source.CACHE)
                                        .await()
                                }.getOrNull()
                            }
                            snap?.toObjects(
                                Post::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )?.forEach { post ->
                                if (post.id.isNotBlank()) {
                                    postCache[post.id] = TimedCacheEntry(post, nowMs)
                                    synchronized(resolved) { resolved[post.id] = post }
                                }
                            }
                        }
                    }.awaitAll()
                }
            }
            Result.success(resolved.values.sortedByDescending { it.createdAt ?: Timestamp(0, 0) })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "posts")
            Result.failure(e)
        }
    }

    suspend fun uploadCompressedVideo(
        compressedFile: File,
        isReel: Boolean,
        onProgress: (Float) -> Unit
    ): Result<String> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        if (!compressedFile.exists() || compressedFile.length() <= 0L) {
            return Result.failure(IllegalArgumentException("ملف الفيديو المضغوط غير موجود"))
        }
        val targetId = "vid_${System.currentTimeMillis()}_${UUID.randomUUID().toString().replace("-", "").take(8)}"
        val scopeFolder = if (isReel) "reels" else "posts"

        val storageAttempt = try {
            val storageRef = FirebaseStorage.getInstance()
                .reference
                .child("videos/$scopeFolder/$uid/$targetId.mp4")
            val metadata = StorageMetadata.Builder()
                .setContentType("video/mp4")
                .build()
            val uploadTask = storageRef.putFile(Uri.fromFile(compressedFile), metadata)
            uploadTask.addOnProgressListener { snap ->
                val total = snap.totalByteCount
                if (total > 0L) {
                    val fraction = (snap.bytesTransferred.toFloat() / total.toFloat()).coerceIn(0.05f, 0.94f)
                    onProgress(fraction)
                }
            }
            uploadTask.await()
            val downloadUrl = storageRef.downloadUrl.await().toString()
            onProgress(1f)
            Result.success(downloadUrl)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }

        if (storageAttempt.isSuccess) return storageAttempt

        // Fallback to chunked Firestore video_blobs when Firebase Storage bucket is not yet enabled & compressed clip is <= 10.5 MB
        val totalBytes = compressedFile.length()
        if (totalBytes > 10_500_000L) {
            val sizeLabel = formatFileSizeAr(totalBytes)
            return Result.failure(
                IllegalStateException(
                    "حجم الفيديو ($sizeLabel) كبير جداً، استخدم خيار التوفير الذكي 480p أو مقطعاً أقصر."
                )
            )
        }

        return try {
            val blobRef = db.collection("video_blobs").document(targetId)
            val chunkBinarySize = 480_000 // ~640 KB base64 (< 750 KB rules limit)
            val chunks = withContext(Dispatchers.IO) {
                val list = mutableListOf<String>()
                FileInputStream(compressedFile).use { fis ->
                    val buffer = ByteArray(chunkBinarySize)
                    while (true) {
                        val read = fis.read(buffer)
                        if (read <= 0) break
                        val slice = if (read == buffer.size) buffer else buffer.copyOf(read)
                        list += Base64.encodeToString(slice, Base64.NO_WRAP)
                    }
                }
                list
            }
            require(chunks.isNotEmpty() && chunks.size <= 24) {
                "حجم الفيديو يتجاوز حد التخزين السريع (${chunks.size} أجزاء)"
            }

            onProgress(0.15f)
            val indexedChunks = chunks.withIndex().toList()
            val chunkGroups = indexedChunks.chunked(4)
            chunkGroups.forEachIndexed { groupIdx, group ->
                val batch = db.batch()
                if (groupIdx == 0) {
                    batch.set(
                        blobRef,
                        mapOf(
                            "ownerUid" to uid,
                            "totalChunks" to chunks.size.toLong(),
                            "totalBytes" to totalBytes,
                            "mimeType" to "video/mp4",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                group.forEach { (idx, chunkB64) ->
                    batch.set(
                        blobRef.collection("chunks").document(idx.toString()),
                        mapOf(
                            "ownerUid" to uid,
                            "index" to idx.toLong(),
                            "dataBase64" to chunkB64,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
                val progressFrac = 0.15f + (0.80f * (groupIdx + 1).toFloat() / chunkGroups.size.coerceAtLeast(1))
                onProgress(progressFrac.coerceIn(0.15f, 0.96f))
            }
            onProgress(1f)
            Result.success("firestore://video_blobs/$targetId")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "video_blobs/$targetId")
            Result.failure(e)
        }
    }

    suspend fun createPost(
        author: UserProfile,
        subjectTag: String,
        title: String,
        postType: String,
        content: String,
        imageBase64: String = "",
        imagesBase64: List<String> = emptyList(),
        targetCohortKey: String = author.cohortKey,
        videoUrl: String = "",
        videoThumbnailBase64: String = "",
        videoDurationSec: Long = 0L,
        videoSizeBytes: Long = 0L,
        reelPost: Boolean = false,
        pollQuestion: String = "",
        pollOptions: List<String> = emptyList(),
        pollCorrectIndex: Int = -1
    ): Result<String> {
        var docPath = "posts"
        return try {
            val uid = requireUserId()
            check(uid == author.uid)
            val cleanTitle = title.trim().take(140)
            val cleanType = postType.trim().ifBlank { "ملخص" }.take(30)
            val cleanContent = content.trim().take(4000)
            val cleanVideoUrl = videoUrl.trim().take(2048)
            val cleanVideoThumb = videoThumbnailBase64.trim().take(180_000)
            val resolvedCohort = targetCohortKey.trim().ifBlank { author.cohortKey }
            val cleanPollQuestion = pollQuestion.trim().take(240)
            val cleanPollOptions = pollOptions.map { it.trim().take(100) }.filter { it.isNotBlank() }.take(4)
            val hasValidPoll = cleanPollQuestion.isNotBlank() && cleanPollOptions.size >= 2
            require(cleanContent.isNotEmpty() || cleanVideoUrl.isNotEmpty()) { "لا يمكن نشر منشور فارغ" }

            val normalizedImages = imagesBase64
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .ifEmpty { if (imageBase64.isNotBlank()) listOf(imageBase64.trim()) else emptyList() }
            require(normalizedImages.size <= 4) { "يمكنك إرفاق 4 صور كحد أقصى في المنشور" }
            normalizedImages.forEach { img ->
                val maxLen = if (normalizedImages.size > 1) 180_000 else 220_000
                require(img.length <= maxLen) { "حجم إحدى الصور كبير جداً، يرجى تفعيل الضغط الخفيف" }
            }
            val primaryImage = normalizedImages.firstOrNull().orEmpty()

            val fullModeratedText = buildString {
                append(cleanTitle)
                append('\n')
                append(cleanContent)
                if (cleanPollQuestion.isNotBlank()) {
                    append('\n').append(cleanPollQuestion)
                }
                if (cleanPollOptions.isNotEmpty()) {
                    append('\n').append(cleanPollOptions.joinToString("\n"))
                }
            }.trim()

            when (val gate = moderationRepo.evaluateAndEnforce(
                sender = author,
                sourceLocation = ModerationSourceLocation.POST,
                targetParentId = resolvedCohort,
                textContent = fullModeratedText,
                imageBase64 = primaryImage,
                extraImagesBase64 = normalizedImages.drop(1)
            )) {
                is ModerationGateOutcome.Rejected ->
                    return Result.failure(IllegalStateException(gate.reasonAr))
                is ModerationGateOutcome.QueuedForReview ->
                    return Result.failure(QueuedForModerationNotice(gate.noticeAr))
                ModerationGateOutcome.Approved -> Unit
            }

            val postRef = db.collection("posts").document()
            docPath = postRef.path
            val payload = mutableMapOf<String, Any>(
                "authorId" to uid,
                "authorName" to author.fullName,
                "authorShortId" to author.shortId,
                "authorVerifiedTeacher" to author.verifiedTeacher,
                "authorSubject" to author.subject,
                "authorWilaya" to author.wilayaName,
                "authorLevel" to author.level,
                "authorStream" to author.stream,
                "cohortKey" to resolvedCohort,
                "wilayaCode" to author.wilayaCode,
                "subjectTag" to subjectTag.ifBlank { "عام" },
                "title" to cleanTitle,
                "postType" to cleanType,
                "content" to cleanContent,
                "likesCount" to 0L,
                "commentsCount" to 0L,
                "viewsCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (author.avatarBase64.isNotBlank() && author.avatarBase64.length <= 24_000) {
                payload["authorAvatarBase64"] = author.avatarBase64
            }
            if (primaryImage.isNotBlank()) {
                payload["imageBase64"] = primaryImage
            }
            if (normalizedImages.isNotEmpty()) {
                payload["imageListBase64"] = normalizedImages
            }
            if (cleanVideoUrl.isNotBlank()) {
                payload["videoUrl"] = cleanVideoUrl
                if (cleanVideoThumb.isNotBlank()) {
                    payload["videoThumbnailBase64"] = cleanVideoThumb
                }
                payload["videoDurationSec"] = videoDurationSec.coerceIn(0L, 300L)
                payload["videoSizeBytes"] = videoSizeBytes.coerceIn(0L, 60_000_000L)
                payload["reelPost"] = reelPost
            }
            if (hasValidPoll) {
                payload["pollQuestion"] = cleanPollQuestion
                payload["pollOptions"] = cleanPollOptions
                val resolvedCorrect = if (pollCorrectIndex in cleanPollOptions.indices) pollCorrectIndex.toLong() else -1L
                payload["pollCorrectIndex"] = resolvedCorrect
                payload["pollVotes"] = emptyMap<String, Long>()
            }

            val batch = db.batch()
            batch.set(postRef, payload)
            normalizedImages.forEachIndexed { idx, img ->
                val uploadDocId = if (idx == 0) "post_${postRef.id}" else "post_${postRef.id}_$idx"
                batch.set(
                    db.collection("uploaded_images").document(uploadDocId),
                    mapOf(
                        "uploaderId" to uid,
                        "uploaderName" to author.fullName.ifBlank { "مستخدم" }.take(90),
                        "sourceType" to "POST",
                        "sourceId" to postRef.id,
                        "parentId" to resolvedCohort.take(128),
                        "caption" to cleanTitle.ifBlank { cleanContent }.take(200),
                        "imageBase64" to img,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "postsCount" to FieldValue.increment(1L),
                    "studyPoints" to FieldValue.increment(10L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            feedPageCache.clear()
            scopedPostsHistoryCache.clear()

            runCatching {
                val followersSnap = db.collection("follows")
                    .whereEqualTo("targetId", uid)
                    .limit(15)
                    .get()
                    .await()
                val followerIds = followersSnap.documents
                    .mapNotNull { it.getString("followerId") }
                    .filter { it.isNotBlank() && it != uid }
                    .distinct()
                if (followerIds.isNotEmpty()) {
                    val subjectLabel = subjectTag.ifBlank { "عام" }.take(40)
                    val summary = when {
                        reelPost -> "نشر ${author.fullName} ريلز تعليمي جديد في $subjectLabel"
                        cleanTitle.isNotBlank() -> "نشر ${author.fullName} منشوراً جديداً في $subjectLabel: ${cleanTitle.take(90)}"
                        else -> "نشر ${author.fullName} منشوراً جديداً في $subjectLabel: ${cleanContent.take(90)}"
                    }.take(300)
                    val notifBatch = db.batch()
                    followerIds.forEach { followerId ->
                        val notifRef = db.collection("users").document(followerId)
                            .collection("notifications").document()
                        val notifPayload = mutableMapOf<String, Any>(
                            "targetUserId" to followerId,
                            "actorId" to uid,
                            "actorName" to author.fullName.ifBlank { "مستخدم" }.take(90),
                            "type" to NotificationType.NEW_POST.name,
                            "message" to summary,
                            "referenceId" to postRef.id,
                            "read" to false,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                        if (author.avatarBase64.isNotBlank() && author.avatarBase64.length <= 24_000) {
                            notifPayload["actorAvatarBase64"] = author.avatarBase64
                        }
                        notifBatch.set(notifRef, notifPayload)
                    }
                    notifBatch.commit().await()
                }
            }

            Result.success(postRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun voteOnPostPoll(postId: String, optionIndex: Int, awardPoints: Boolean = false): Result<Unit> {
        val path = "posts/$postId"
        return try {
            val uid = requireUserId()
            require(optionIndex in 0..3)
            val batch = db.batch()
            batch.update(
                db.collection("posts").document(postId),
                mapOf("pollVotes.$uid" to optionIndex.toLong())
            )
            if (awardPoints) {
                batch.update(
                    db.collection("users").document(uid),
                    mapOf(
                        "studyPoints" to FieldValue.increment(3L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun incrementPostView(postId: String): Result<Unit> {
        val path = "posts/$postId"
        return try {
            requireUserId()
            db.collection("posts").document(postId)
                .update("viewsCount", FieldValue.increment(1L))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePost(
        postId: String,
        subjectTag: String,
        title: String,
        postType: String,
        content: String,
        cohortKey: String = ""
    ): Result<Unit> {
        val path = "posts/$postId"
        return try {
            requireUserId()
            val cleanTitle = title.trim().take(140)
            val cleanType = postType.trim().ifBlank { "ملخص" }.take(30)
            val cleanContent = content.trim().take(4000)
            require(cleanContent.isNotEmpty()) { "لا يمكن حفظ منشور فارغ" }
            val updates = mutableMapOf<String, Any>(
                "subjectTag" to subjectTag.ifBlank { "عام" },
                "title" to cleanTitle,
                "postType" to cleanType,
                "content" to cleanContent,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cohortKey.isNotBlank()) {
                updates["cohortKey"] = cohortKey.trim()
            }
            db.collection("posts").document(postId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePost(postId: String): Result<Unit> {
        val path = "posts/$postId"
        return try {
            val uid = requireUserId()
            val postRef = db.collection("posts").document(postId)
            val postSnap = runCatching { postRef.get().await() }.getOrNull()
            val videoUrl = postSnap?.getString("videoUrl").orEmpty()

            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            val currentPostsCount = userSnap.getLong("postsCount") ?: 0L

            val batch = db.batch()
            batch.delete(postRef)
            if (currentPostsCount > 0L) {
                batch.update(
                    userRef,
                    mapOf(
                        "postsCount" to FieldValue.increment(-1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()

            // Best-effort cleanup of video asset
            if (videoUrl.startsWith("firestore://video_blobs/")) {
                val blobId = videoUrl.removePrefix("firestore://video_blobs/").trim()
                if (blobId.isNotBlank()) {
                    runCatching {
                        val blobRef = db.collection("video_blobs").document(blobId)
                        val chunks = blobRef.collection("chunks").limit(30L).get().await()
                        chunks.documents.chunked(400).forEach { group ->
                            val delBatch = db.batch()
                            group.forEach { delBatch.delete(it.reference) }
                            delBatch.commit().await()
                        }
                        blobRef.delete().await()
                    }
                }
            } else if (videoUrl.startsWith("https://", ignoreCase = true)) {
                runCatching {
                    FirebaseStorage.getInstance().getReferenceFromUrl(videoUrl).delete().await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- LIKES, BOOKMARKS, FOLLOWS ---

    suspend fun fetchLikedPostIdsOnce(
        limitCount: Long = 250L,
        forceRefresh: Boolean = false
    ): Set<String> {
        val uid = requireUserId()
        val nowMs = System.currentTimeMillis()
        if (!forceRefresh) {
            likedIdsCacheByUid[uid]?.let { cached ->
                if ((nowMs - cached.cachedAtMs) < USER_SET_CACHE_TTL_MS) {
                    return cached.value
                }
            }
        }
        val query = db.collection("post_likes")
            .whereEqualTo("userId", uid)
            .limit(limitCount.coerceIn(1L, 300L))
        return runCatching {
            query.get().await().documents.mapNotNull { it.getString("postId") }.toSet().also { parsed ->
                likedIdsCacheByUid[uid] = TimedCacheEntry(parsed, nowMs)
            }
        }.getOrElse {
            runCatching {
                query.get(Source.CACHE).await().documents.mapNotNull { it.getString("postId") }.toSet()
            }.getOrDefault(likedIdsCacheByUid[uid]?.value.orEmpty())
        }
    }

    fun observeLikedPostIds(): Flow<Set<String>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("post_likes")
                .whereEqualTo("userId", uid)
                .limit(250L)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { it.getString("postId") }.toSet()
                }
                .handleStreamErrors(OperationType.LIST, "post_likes", uid)
        )
    }

    suspend fun toggleLike(post: Post, actor: UserProfile, isCurrentlyLiked: Boolean): Result<Unit> {
        val likeId = "${post.id}_${actor.uid}"
        val path = "post_likes/$likeId"
        return try {
            val uid = requireUserId()
            check(uid == actor.uid)
            val likeRef = db.collection("post_likes").document(likeId)
            val postRef = db.collection("posts").document(post.id)

            val batch = db.batch()
            if (isCurrentlyLiked) {
                batch.delete(likeRef)
                batch.update(postRef, mapOf("likesCount" to FieldValue.increment(-1L)))
            } else {
                batch.set(
                    likeRef,
                    mapOf(
                        "postId" to post.id,
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(postRef, mapOf("likesCount" to FieldValue.increment(1L)))

                if (post.authorId != uid) {
                    val notifRef = db.collection("users").document(post.authorId)
                        .collection("notifications").document()
                    val notifPayload = mutableMapOf<String, Any>(
                        "targetUserId" to post.authorId,
                        "actorId" to uid,
                        "actorName" to actor.fullName,
                        "type" to NotificationType.LIKE.name,
                        "message" to "أعجب ${actor.fullName} بمنشورك في ${post.subjectTag}",
                        "referenceId" to post.id,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                    if (actor.avatarBase64.isNotBlank() && actor.avatarBase64.length <= 24_000) {
                        notifPayload["actorAvatarBase64"] = actor.avatarBase64
                    }
                    batch.set(notifRef, notifPayload)
                }
            }
            batch.commit().await()
            likedIdsCacheByUid[uid]?.let { prev ->
                val updated = if (isCurrentlyLiked) prev.value - post.id else prev.value + post.id
                likedIdsCacheByUid[uid] = TimedCacheEntry(updated, System.currentTimeMillis())
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchBookmarkedPostIdsOnce(
        limitCount: Long = 150L,
        forceRefresh: Boolean = false
    ): Set<String> {
        val uid = requireUserId()
        val nowMs = System.currentTimeMillis()
        if (!forceRefresh) {
            bookmarkedIdsCacheByUid[uid]?.let { cached ->
                if ((nowMs - cached.cachedAtMs) < USER_SET_CACHE_TTL_MS) {
                    return cached.value
                }
            }
        }
        val query = db.collection("users").document(uid).collection("bookmarks")
            .limit(limitCount.coerceIn(1L, 200L))
        return runCatching {
            query.get().await().documents.map { it.id }.toSet().also { parsed ->
                bookmarkedIdsCacheByUid[uid] = TimedCacheEntry(parsed, nowMs)
            }
        }.getOrElse {
            runCatching {
                query.get(Source.CACHE).await().documents.map { it.id }.toSet()
            }.getOrDefault(bookmarkedIdsCacheByUid[uid]?.value.orEmpty())
        }
    }

    fun observeBookmarkedPostIds(): Flow<Set<String>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/bookmarks"
        emitAll(
            db.collection("users").document(uid).collection("bookmarks")
                .limit(150L)
                .snapshots()
                .map { snap -> snap.documents.map { it.id }.toSet() }
                .handleStreamErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun toggleBookmark(postId: String, isBookmarked: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/bookmarks/$postId"
        return try {
            val currentUid = requireUserId()
            val ref = db.collection("users").document(currentUid)
                .collection("bookmarks").document(postId)
            if (isBookmarked) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "postId" to postId,
                        "userId" to currentUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            bookmarkedIdsCacheByUid[currentUid]?.let { prev ->
                val updated = if (isBookmarked) prev.value - postId else prev.value + postId
                bookmarkedIdsCacheByUid[currentUid] = TimedCacheEntry(updated, System.currentTimeMillis())
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchFollowingIdsOnce(
        limitCount: Long = 250L,
        forceRefresh: Boolean = false
    ): Set<String> {
        val uid = requireUserId()
        val nowMs = System.currentTimeMillis()
        if (!forceRefresh) {
            followingIdsCacheByUid[uid]?.let { cached ->
                if ((nowMs - cached.cachedAtMs) < USER_SET_CACHE_TTL_MS) {
                    return cached.value
                }
            }
        }
        val query = db.collection("follows")
            .whereEqualTo("followerId", uid)
            .limit(limitCount.coerceIn(1L, 300L))
        return runCatching {
            query.get().await().documents.mapNotNull { it.getString("targetId") }.toSet().also { parsed ->
                followingIdsCacheByUid[uid] = TimedCacheEntry(parsed, nowMs)
            }
        }.getOrElse {
            runCatching {
                query.get(Source.CACHE).await().documents.mapNotNull { it.getString("targetId") }.toSet()
            }.getOrDefault(followingIdsCacheByUid[uid]?.value.orEmpty())
        }
    }

    fun observeFollowingIds(): Flow<Set<String>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("follows")
                .whereEqualTo("followerId", uid)
                .limit(250L)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { it.getString("targetId") }.toSet()
                }
                .handleStreamErrors(OperationType.LIST, "follows", uid)
        )
    }

    suspend fun toggleFollow(
        actor: UserProfile,
        targetUid: String,
        isFollowing: Boolean
    ): Result<Unit> {
        val followId = "${actor.uid}_$targetUid"
        val path = "follows/$followId"
        return try {
            val uid = requireUserId()
            check(uid == actor.uid && uid != targetUid)
            val followRef = db.collection("follows").document(followId)
            val actorRef = db.collection("users").document(uid)
            val targetRef = db.collection("users").document(targetUid)

            val batch = db.batch()
            if (isFollowing) {
                batch.delete(followRef)
                batch.update(targetRef, mapOf("followersCount" to FieldValue.increment(-1L)))
                batch.update(
                    actorRef,
                    mapOf(
                        "followingCount" to FieldValue.increment(-1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.set(
                    followRef,
                    mapOf(
                        "followerId" to uid,
                        "targetId" to targetUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(targetRef, mapOf("followersCount" to FieldValue.increment(1L)))
                batch.update(
                    actorRef,
                    mapOf(
                        "followingCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                val notifRef = targetRef.collection("notifications").document()
                val notifPayload = mutableMapOf<String, Any>(
                    "targetUserId" to targetUid,
                    "actorId" to uid,
                    "actorName" to actor.fullName,
                    "type" to NotificationType.FOLLOW.name,
                    "message" to "بدأ ${actor.fullName} بمتابعتك",
                    "referenceId" to uid,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                if (actor.avatarBase64.isNotBlank() && actor.avatarBase64.length <= 24_000) {
                    notifPayload["actorAvatarBase64"] = actor.avatarBase64
                }
                batch.set(notifRef, notifPayload)
            }
            batch.commit().await()
            followingIdsCacheByUid[uid]?.let { prev ->
                val updated = if (isFollowing) prev.value - targetUid else prev.value + targetUid
                followingIdsCacheByUid[uid] = TimedCacheEntry(updated, System.currentTimeMillis())
            }
            userProfileCache.remove(targetUid)
            moderationRepo.clearDmPairCache(uid, targetUid)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- COMMENTS ---

    fun observeComments(postId: String, limitCount: Long = 40L): Flow<List<Comment>> = flow {
        val uid = requireUserId()
        val path = "posts/$postId/comments"
        emitAll(
            db.collection("posts").document(postId).collection("comments")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limitToLast(limitCount.coerceIn(1L, 80L))
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        Comment::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun addComment(
        post: Post,
        author: UserProfile,
        content: String
    ): Result<String> {
        val path = "posts/${post.id}/comments"
        return try {
            val uid = requireUserId()
            val clean = content.trim().take(1500)
            require(clean.isNotEmpty()) { "يرجى كتابة تعليق" }

            when (val gate = moderationRepo.evaluateAndEnforce(
                sender = author,
                sourceLocation = ModerationSourceLocation.COMMENT,
                targetParentId = post.id,
                textContent = clean
            )) {
                is ModerationGateOutcome.Rejected ->
                    return Result.failure(IllegalStateException(gate.reasonAr))
                is ModerationGateOutcome.QueuedForReview ->
                    return Result.failure(QueuedForModerationNotice(gate.noticeAr))
                ModerationGateOutcome.Approved -> Unit
            }

            val commentRef = db.collection("posts").document(post.id)
                .collection("comments").document()
            val commentPayload = mutableMapOf<String, Any>(
                "postId" to post.id,
                "authorId" to uid,
                "authorName" to author.fullName,
                "authorVerifiedTeacher" to author.verifiedTeacher,
                "authorSubject" to author.subject,
                "content" to clean,
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (author.avatarBase64.isNotBlank() && author.avatarBase64.length <= 24_000) {
                commentPayload["authorAvatarBase64"] = author.avatarBase64
            }
            val batch = db.batch()
            batch.set(commentRef, commentPayload)
            batch.update(
                db.collection("posts").document(post.id),
                mapOf("commentsCount" to FieldValue.increment(1L))
            )
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "studyPoints" to FieldValue.increment(2L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (post.authorId != uid) {
                val notifRef = db.collection("users").document(post.authorId)
                    .collection("notifications").document()
                val notifPayload = mutableMapOf<String, Any>(
                    "targetUserId" to post.authorId,
                    "actorId" to uid,
                    "actorName" to author.fullName,
                    "type" to NotificationType.COMMENT.name,
                    "message" to "علّق ${author.fullName} على منشورك: ${clean.take(40)}",
                    "referenceId" to post.id,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                if (author.avatarBase64.isNotBlank() && author.avatarBase64.length <= 24_000) {
                    notifPayload["actorAvatarBase64"] = author.avatarBase64
                }
                batch.set(notifRef, notifPayload)
            }
            batch.commit().await()
            Result.success(commentRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteComment(postId: String, commentId: String): Result<Unit> {
        val path = "posts/$postId/comments/$commentId"
        return try {
            requireUserId()
            val batch = db.batch()
            batch.delete(
                db.collection("posts").document(postId)
                    .collection("comments").document(commentId)
            )
            batch.update(
                db.collection("posts").document(postId),
                mapOf("commentsCount" to FieldValue.increment(-1L))
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- PRIVATE TEACHER ROOMS ---

    fun observeMyRooms(): Flow<List<PrivateRoom>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms")
                .whereArrayContains("memberIds", uid)
                .limit(25L)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        PrivateRoom::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(OperationType.LIST, "rooms", uid)
        )
    }

    fun observePublicRooms(limitCount: Long = 30L): Flow<List<PrivateRoom>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms")
                .whereEqualTo("publicRoom", true)
                .limit(limitCount.coerceIn(1L, 60L))
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        PrivateRoom::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(OperationType.LIST, "rooms", uid)
        )
    }

    fun observeRoom(roomId: String): Flow<PrivateRoom?> = flow {
        val uid = requireUserId()
        val path = "rooms/$roomId"
        emitAll(
            db.collection("rooms").document(roomId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(
                            PrivateRoom::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .handleStreamErrors(OperationType.GET, path, uid)
        )
    }

    suspend fun createRoom(
        teacher: UserProfile,
        title: String,
        subject: String,
        description: String,
        publicRoom: Boolean = false,
        broadcastOnly: Boolean = false
    ): Result<String> {
        var path = "rooms"
        return try {
            val uid = requireUserId()
            require(teacher.isTeacherRole) { "إنشاء الغرف متاح للأساتذة فقط" }
            val cleanTitle = title.trim().take(100)
            require(cleanTitle.length >= 2) { "عنوان الغرفة قصير جداً" }

            val lockedSubject = teacher.subject.trim().ifBlank { subject.trim().ifBlank { "عام" } }
            val ref = db.collection("rooms").document()
            path = ref.path
            ref.set(
                mapOf(
                    "title" to cleanTitle,
                    "subject" to lockedSubject,
                    "description" to description.trim().take(500),
                    "publicRoom" to publicRoom,
                    "broadcastOnly" to broadcastOnly,
                    "teacherId" to uid,
                    "teacherName" to teacher.fullName,
                    "memberIds" to listOf(uid),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinPublicRoom(roomId: String): Result<Unit> {
        val path = "rooms/$roomId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("rooms").document(roomId)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalArgumentException("لم يتم العثور على المجموعة"))
            }
            val isPublic = snap.getBoolean("publicRoom") == true
            val currentMembers = (snap.get("memberIds") as? List<*>)?.filterIsInstance<String>().orEmpty()
            if (uid in currentMembers) {
                return Result.success(Unit)
            }
            if (!isPublic) {
                return Result.failure(IllegalStateException("هذه المجموعة خاصة ولا يمكن الانضمام إليها إلا بإضافة من الأستاذ"))
            }
            docRef.update(
                mapOf(
                    "memberIds" to FieldValue.arrayUnion(uid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRoomVisibility(roomId: String, publicRoom: Boolean): Result<Unit> {
        val path = "rooms/$roomId"
        return try {
            requireUserId()
            db.collection("rooms").document(roomId).update(
                mapOf(
                    "publicRoom" to publicRoom,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRoomBroadcastMode(roomId: String, broadcastOnly: Boolean): Result<Unit> {
        val path = "rooms/$roomId"
        return try {
            requireUserId()
            db.collection("rooms").document(roomId).update(
                mapOf(
                    "broadcastOnly" to broadcastOnly,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addStudentToRoomByShortId(
        room: PrivateRoom,
        teacher: UserProfile,
        rawShortId: String
    ): Result<ShortIdEntry> {
        val normalized = rawShortId.trim().removePrefix("#").uppercase()
        val path = "rooms/${room.id}"
        return try {
            val uid = requireUserId()
            require(room.teacherId == uid) { "فقط أستاذ الغرفة يمكنه إضافة التلاميذ" }
            val lookupSnap = db.collection("short_ids").document(normalized).get().await()
            if (!lookupSnap.exists()) {
                return Result.failure(IllegalArgumentException("لم يتم العثور على مستخدم بالمعرف $normalized"))
            }
            val entry = lookupSnap.toObject(
                ShortIdEntry::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: return Result.failure(IllegalArgumentException("تعذر قراءة بيانات التلميذ"))

            val batch = db.batch()
            batch.update(
                db.collection("rooms").document(room.id),
                mapOf(
                    "memberIds" to FieldValue.arrayUnion(entry.uid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            // Keep denormalized memberIds on existing room messages in sync
            val existingMsgs = db.collection("rooms").document(room.id)
                .collection("messages")
                .whereArrayContains("memberIds", uid)
                .get()
                .await()
            for (msgDoc in existingMsgs.documents) {
                batch.update(
                    msgDoc.reference,
                    mapOf("memberIds" to FieldValue.arrayUnion(entry.uid))
                )
            }
            if (entry.uid != uid) {
                val notifRef = db.collection("users").document(entry.uid)
                    .collection("notifications").document()
                batch.set(
                    notifRef,
                    mapOf(
                        "targetUserId" to entry.uid,
                        "actorId" to uid,
                        "actorName" to teacher.fullName,
                        "type" to NotificationType.ROOM_INVITE.name,
                        "message" to "أضافك الأستاذ ${teacher.fullName} إلى غرفة: ${room.title}",
                        "referenceId" to room.id,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(entry)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun leaveRoom(roomId: String): Result<Unit> {
        val path = "rooms/$roomId"
        return try {
            val uid = requireUserId()
            db.collection("rooms").document(roomId).update(
                mapOf(
                    "memberIds" to FieldValue.arrayRemove(uid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeRoomMessages(roomId: String, limitCount: Long = 20L): Flow<List<RoomMessage>> = flow {
        val uid = requireUserId()
        val path = "rooms/$roomId/messages"
        emitAll(
            db.collection("rooms").document(roomId).collection("messages")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(limitCount)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        RoomMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun loadOlderRoomMessages(
        roomId: String,
        beforeCreatedAt: Timestamp,
        limitCount: Long = 20L
    ): Result<Pair<List<RoomMessage>, Boolean>> {
        val path = "rooms/$roomId/messages"
        return try {
            requireUserId()
            val snap = db.collection("rooms").document(roomId).collection("messages")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .startAfter(beforeCreatedAt)
                .limit(limitCount)
                .get()
                .await()
            val msgs = snap.toObjects(
                RoomMessage::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).sortedBy { it.createdAt ?: Timestamp(0, 0) }
            Result.success(msgs to (snap.size().toLong() >= limitCount))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun sendRoomMessage(
        room: PrivateRoom,
        author: UserProfile,
        content: String,
        imageBase64: String = "",
        audioBase64: String = "",
        audioDurationSec: Long = 0L,
        replyToId: String = "",
        replyToAuthorName: String = "",
        replyToPreview: String = ""
    ): Result<String> {
        val path = "rooms/${room.id}/messages"
        return try {
            val uid = requireUserId()
            if (room.broadcastOnly && room.teacherId != uid) {
                return Result.failure(IllegalStateException("هذه قناة بث للمالك فقط — النشر مقتصر على الأستاذ المنشئ."))
            }
            val clean = content.trim().take(3000)
            val cleanAudio = audioBase64.trim()
            require(clean.isNotEmpty() || imageBase64.isNotBlank() || cleanAudio.isNotBlank()) { "لا يمكن إرسال رسالة فارغة" }
            require(imageBase64.length <= 220000) { "حجم الصورة كبير جداً" }
            require(cleanAudio.length <= 180_000) { "حجم المقطع الصوتي كبير جداً" }

            when (val gate = moderationRepo.evaluateAndEnforce(
                sender = author,
                sourceLocation = ModerationSourceLocation.ROOM,
                targetParentId = room.id,
                textContent = clean,
                imageBase64 = imageBase64,
                replyToId = replyToId,
                replyToAuthorName = replyToAuthorName,
                replyToPreview = replyToPreview
            )) {
                is ModerationGateOutcome.Rejected ->
                    return Result.failure(IllegalStateException(gate.reasonAr))
                is ModerationGateOutcome.QueuedForReview ->
                    return Result.failure(QueuedForModerationNotice(gate.noticeAr))
                ModerationGateOutcome.Approved -> Unit
            }

            val ref = db.collection("rooms").document(room.id).collection("messages").document()
            val members = if (uid in room.memberIds) room.memberIds else room.memberIds + uid
            val payload = mutableMapOf<String, Any>(
                "roomId" to room.id,
                "authorId" to uid,
                "authorName" to author.fullName,
                "authorVerifiedTeacher" to author.verifiedTeacher,
                "content" to clean,
                "memberIds" to members,
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (imageBase64.isNotBlank()) payload["imageBase64"] = imageBase64
            if (cleanAudio.isNotBlank()) {
                payload["audioBase64"] = cleanAudio
                payload["audioDurationSec"] = audioDurationSec.coerceIn(1L, 60L)
            }
            if (replyToId.isNotBlank()) {
                payload["replyToId"] = replyToId.take(128)
                payload["replyToAuthorName"] = replyToAuthorName.take(90)
                payload["replyToPreview"] = replyToPreview.take(180)
            }
            val batch = db.batch()
            batch.set(ref, payload)
            if (imageBase64.isNotBlank()) {
                batch.set(
                    db.collection("uploaded_images").document("room_${ref.id}"),
                    mapOf(
                        "uploaderId" to uid,
                        "uploaderName" to author.fullName.ifBlank { "مستخدم" }.take(90),
                        "sourceType" to "ROOM",
                        "sourceId" to ref.id,
                        "parentId" to room.id.take(128),
                        "caption" to clean.ifBlank { "صورة في الغرفة: ${room.title}" }.take(200),
                        "imageBase64" to imageBase64,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleRoomMessageReaction(
        roomId: String,
        msgId: String,
        currentReactions: Map<String, String>,
        emoji: String
    ): Result<Unit> {
        val path = "rooms/$roomId/messages/$msgId"
        return try {
            val uid = requireUserId()
            val updated = currentReactions.toMutableMap()
            if (updated[uid] == emoji) {
                updated.remove(uid)
            } else {
                updated[uid] = emoji
            }
            db.collection("rooms").document(roomId)
                .collection("messages").document(msgId)
                .update("reactions", updated)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteRoomMessage(roomId: String, msgId: String): Result<Unit> {
        val path = "rooms/$roomId/messages/$msgId"
        return try {
            requireUserId()
            db.collection("rooms").document(roomId)
                .collection("messages").document(msgId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- GENERAL COHORT CHAT ---

    fun observeCohortMessages(cohortId: String, limitCount: Long = 20L): Flow<List<CohortMessage>> = flow {
        val uid = requireUserId()
        val path = "cohort_chats/$cohortId/messages"
        emitAll(
            db.collection("cohort_chats").document(cohortId).collection("messages")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(limitCount)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CohortMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun loadOlderCohortMessages(
        cohortId: String,
        beforeCreatedAt: Timestamp,
        limitCount: Long = 20L
    ): Result<Pair<List<CohortMessage>, Boolean>> {
        val path = "cohort_chats/$cohortId/messages"
        return try {
            requireUserId()
            val snap = db.collection("cohort_chats").document(cohortId).collection("messages")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .startAfter(beforeCreatedAt)
                .limit(limitCount)
                .get()
                .await()
            val msgs = snap.toObjects(
                CohortMessage::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).sortedBy { it.createdAt ?: Timestamp(0, 0) }
            Result.success(msgs to (snap.size().toLong() >= limitCount))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun sendCohortMessage(
        cohortId: String,
        author: UserProfile,
        content: String,
        imageBase64: String = "",
        audioBase64: String = "",
        audioDurationSec: Long = 0L,
        replyToId: String = "",
        replyToAuthorName: String = "",
        replyToPreview: String = "",
        bypassLock: Boolean = false
    ): Result<String> {
        val path = "cohort_chats/$cohortId/messages"
        return try {
            val uid = requireUserId()
            if (!bypassLock && !author.isTeacherRole && !cohortId.startsWith("TG_") && cohortId != author.cohortKey) {
                return Result.failure(IllegalStateException("لا يمكنك إرسال رسائل خارج مجموعة مستواك وشعبتك"))
            }
            val clean = content.trim().take(1500)
            val cleanAudio = audioBase64.trim()
            require(clean.isNotEmpty() || imageBase64.isNotBlank() || cleanAudio.isNotBlank()) { "لا يمكن إرسال رسالة فارغة" }
            require(imageBase64.length <= 220000) { "حجم الصورة كبير جداً" }
            require(cleanAudio.length <= 180_000) { "حجم المقطع الصوتي كبير جداً" }

            when (val gate = moderationRepo.evaluateAndEnforce(
                sender = author,
                sourceLocation = ModerationSourceLocation.COHORT,
                targetParentId = cohortId,
                textContent = clean,
                imageBase64 = imageBase64,
                replyToId = replyToId,
                replyToAuthorName = replyToAuthorName,
                replyToPreview = replyToPreview
            )) {
                is ModerationGateOutcome.Rejected ->
                    return Result.failure(IllegalStateException(gate.reasonAr))
                is ModerationGateOutcome.QueuedForReview ->
                    return Result.failure(QueuedForModerationNotice(gate.noticeAr))
                ModerationGateOutcome.Approved -> Unit
            }

            val ref = db.collection("cohort_chats").document(cohortId)
                .collection("messages").document()
            val payload = mutableMapOf<String, Any>(
                "cohortId" to cohortId,
                "authorId" to uid,
                "authorName" to author.fullName,
                "authorVerifiedTeacher" to author.verifiedTeacher,
                "authorWilaya" to author.wilayaName,
                "content" to clean,
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (imageBase64.isNotBlank()) payload["imageBase64"] = imageBase64
            if (cleanAudio.isNotBlank()) {
                payload["audioBase64"] = cleanAudio
                payload["audioDurationSec"] = audioDurationSec.coerceIn(1L, 60L)
            }
            if (replyToId.isNotBlank()) {
                payload["replyToId"] = replyToId.take(128)
                payload["replyToAuthorName"] = replyToAuthorName.take(90)
                payload["replyToPreview"] = replyToPreview.take(180)
            }
            val batch = db.batch()
            batch.set(ref, payload)
            if (imageBase64.isNotBlank()) {
                batch.set(
                    db.collection("uploaded_images").document("cohort_${ref.id}"),
                    mapOf(
                        "uploaderId" to uid,
                        "uploaderName" to author.fullName.ifBlank { "مستخدم" }.take(90),
                        "sourceType" to "COHORT",
                        "sourceId" to ref.id,
                        "parentId" to cohortId.take(128),
                        "caption" to clean.ifBlank { "صورة في $cohortId" }.take(200),
                        "imageBase64" to imageBase64,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleCohortMessageReaction(
        cohortId: String,
        msgId: String,
        currentReactions: Map<String, String>,
        emoji: String
    ): Result<Unit> {
        val path = "cohort_chats/$cohortId/messages/$msgId"
        return try {
            val uid = requireUserId()
            val updated = currentReactions.toMutableMap()
            if (updated[uid] == emoji) {
                updated.remove(uid)
            } else {
                updated[uid] = emoji
            }
            db.collection("cohort_chats").document(cohortId)
                .collection("messages").document(msgId)
                .update("reactions", updated)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCohortMessage(cohortId: String, msgId: String): Result<Unit> {
        val path = "cohort_chats/$cohortId/messages/$msgId"
        return try {
            requireUserId()
            db.collection("cohort_chats").document(cohortId)
                .collection("messages").document(msgId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- INSTAGRAM-STYLE 1-ON-1 DIRECT MESSAGES ---

    fun directConversationId(uidA: String, uidB: String): String {
        return if (uidA <= uidB) "${uidA}_$uidB" else "${uidB}_$uidA"
    }

    fun extractPeerUidFromConvId(convId: String, currentUid: String): String {
        if (convId.isBlank() || currentUid.isBlank()) return ""
        return when {
            convId.startsWith("${currentUid}_") -> convId.removePrefix("${currentUid}_")
            convId.endsWith("_${currentUid}") -> convId.removeSuffix("_${currentUid}")
            else -> convId.split("_").firstOrNull { it.isNotBlank() && it != currentUid }.orEmpty()
        }
    }

    fun observeMyConversations(limitCount: Long = 25L): Flow<List<DirectConversation>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("conversations")
                .whereArrayContains("participantIds", uid)
                .limit(limitCount)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        DirectConversation::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.lastMessageAt ?: it.updatedAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(OperationType.LIST, "conversations", uid)
        )
    }

    fun observeConversation(convId: String): Flow<DirectConversation?> = flow {
        val uid = requireUserId()
        val path = "conversations/$convId"
        emitAll(
            db.collection("conversations").document(convId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(
                            DirectConversation::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .handleStreamErrors(OperationType.GET, path, uid)
        )
    }

    suspend fun ensureConversation(
        currentUser: UserProfile,
        peerUser: UserProfile
    ): Result<String> {
        val convId = directConversationId(currentUser.uid, peerUser.uid)
        val path = "conversations/$convId"
        return try {
            val uid = requireUserId()
            check(uid == currentUser.uid && uid != peerUser.uid) { "لا يمكنك مراسلة نفسك" }
            val docRef = db.collection("conversations").document(convId)
            val existing = docRef.get().await()
            val participants = listOf(currentUser.uid, peerUser.uid).sorted()
            val names = mapOf(
                currentUser.uid to currentUser.fullName,
                peerUser.uid to peerUser.fullName
            )
            val verifiedMap = mapOf(
                currentUser.uid to currentUser.verifiedTeacher,
                peerUser.uid to peerUser.verifiedTeacher
            )
            val rolesMap = mapOf(
                currentUser.uid to currentUser.role,
                peerUser.uid to peerUser.role
            )
            if (!existing.exists()) {
                val mutualCheck = moderationRepo.checkMutualFollowAndUnblocked(peerUser.uid)
                if (mutualCheck.isFailure) {
                    return Result.failure(
                        mutualCheck.exceptionOrNull()
                            ?: IllegalStateException("لا يمكنك إرسال رسالة لهذا المستخدم حتى يقوم بمتابعتك أيضاً.")
                    )
                }
                docRef.set(
                    mapOf(
                        "participantIds" to participants,
                        "participantNames" to names,
                        "participantVerified" to verifiedMap,
                        "participantRoles" to rolesMap,
                        "lastMessageText" to "",
                        "lastSenderId" to "",
                        "unreadBy" to emptyList<String>(),
                        "lastMessageAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "participantNames" to names,
                        "participantVerified" to verifiedMap,
                        "participantRoles" to rolesMap,
                        "unreadBy" to FieldValue.arrayRemove(uid),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(convId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun markConversationRead(convId: String): Result<Unit> {
        val path = "conversations/$convId"
        return try {
            val uid = requireUserId()
            db.collection("conversations").document(convId)
                .update(
                    mapOf(
                        "unreadBy" to FieldValue.arrayRemove(uid),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeDirectMessages(convId: String, limitCount: Long = 20L): Flow<List<DirectMessage>> = flow {
        val uid = requireUserId()
        val path = "conversations/$convId/messages"
        emitAll(
            db.collection("conversations").document(convId).collection("messages")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(limitCount)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        DirectMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun loadOlderDirectMessages(
        convId: String,
        beforeCreatedAt: Timestamp,
        limitCount: Long = 20L
    ): Result<Pair<List<DirectMessage>, Boolean>> {
        val path = "conversations/$convId/messages"
        return try {
            requireUserId()
            val snap = db.collection("conversations").document(convId).collection("messages")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .startAfter(beforeCreatedAt)
                .limit(limitCount)
                .get()
                .await()
            val msgs = snap.toObjects(
                DirectMessage::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).sortedBy { it.createdAt ?: Timestamp(0, 0) }
            Result.success(msgs to (snap.size().toLong() >= limitCount))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun sendDirectMessage(
        convId: String,
        sender: UserProfile,
        peerUid: String,
        content: String,
        imageBase64: String = "",
        audioBase64: String = "",
        audioDurationSec: Long = 0L,
        replyToId: String = "",
        replyToAuthorName: String = "",
        replyToPreview: String = ""
    ): Result<String> {
        val path = "conversations/$convId/messages"
        return try {
            val uid = requireUserId()
            val resolvedPeerUid = peerUid.ifBlank { extractPeerUidFromConvId(convId, uid) }
            val clean = content.trim().take(2000)
            val cleanAudio = audioBase64.trim()
            require(clean.isNotEmpty() || imageBase64.isNotBlank() || cleanAudio.isNotBlank()) { "لا يمكن إرسال رسالة فارغة" }
            require(imageBase64.length <= 220000) { "حجم الصورة كبير جداً" }
            require(cleanAudio.length <= 180_000) { "حجم المقطع الصوتي كبير جداً" }

            // 1. التحقق من المتابعة المتبادلة وعدم الحظر
            val mutualCheck = moderationRepo.checkMutualFollowAndUnblocked(resolvedPeerUid)
            if (mutualCheck.isFailure) {
                return Result.failure(
                    mutualCheck.exceptionOrNull()
                        ?: IllegalStateException("لا يمكنك إرسال رسالة لهذا المستخدم حتى يقوم بمتابعتك أيضاً.")
                )
            }

            // 2. فحص النص والصورة والوضع البطيء قبل السماح بالنشر أو العرض للمستلم
            when (val gate = moderationRepo.evaluateAndEnforce(
                sender = sender,
                sourceLocation = ModerationSourceLocation.DM,
                targetParentId = convId,
                peerUid = resolvedPeerUid,
                textContent = clean,
                imageBase64 = imageBase64,
                replyToId = replyToId,
                replyToAuthorName = replyToAuthorName,
                replyToPreview = replyToPreview
            )) {
                is ModerationGateOutcome.Rejected ->
                    return Result.failure(IllegalStateException(gate.reasonAr))
                is ModerationGateOutcome.QueuedForReview ->
                    return Result.failure(QueuedForModerationNotice(gate.noticeAr))
                ModerationGateOutcome.Approved -> Unit
            }

            val convRef = db.collection("conversations").document(convId)
            val msgRef = convRef.collection("messages").document()
            val payload = mutableMapOf<String, Any>(
                "conversationId" to convId,
                "senderId" to uid,
                "senderName" to sender.fullName,
                "senderVerifiedTeacher" to sender.verifiedTeacher,
                "content" to clean,
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (imageBase64.isNotBlank()) payload["imageBase64"] = imageBase64
            if (cleanAudio.isNotBlank()) {
                payload["audioBase64"] = cleanAudio
                payload["audioDurationSec"] = audioDurationSec.coerceIn(1L, 60L)
            }
            if (replyToId.isNotBlank()) {
                payload["replyToId"] = replyToId.take(128)
                payload["replyToAuthorName"] = replyToAuthorName.take(90)
                payload["replyToPreview"] = replyToPreview.take(180)
            }

            val previewSummary = when {
                cleanAudio.isNotBlank() && clean.isBlank() -> "🎤 رسالة صوتية (${audioDurationSec.coerceIn(1L, 60L)}ث)"
                cleanAudio.isNotBlank() -> "🎤 $clean"
                clean.isNotBlank() && imageBase64.isNotBlank() -> "📷 $clean"
                imageBase64.isNotBlank() -> "📷 أرسل صورة"
                else -> clean
            }.take(300)

            val batch = db.batch()
            batch.set(msgRef, payload)
            if (imageBase64.isNotBlank()) {
                batch.set(
                    db.collection("uploaded_images").document("dm_${msgRef.id}"),
                    mapOf(
                        "uploaderId" to uid,
                        "uploaderName" to sender.fullName.ifBlank { "مستخدم" }.take(90),
                        "sourceType" to "DM",
                        "sourceId" to msgRef.id,
                        "parentId" to convId.take(128),
                        "caption" to clean.ifBlank { "صورة في محادثة خاصة" }.take(200),
                        "imageBase64" to imageBase64,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.update(
                convRef,
                mapOf(
                    "lastMessageText" to previewSummary,
                    "lastSenderId" to uid,
                    "unreadBy" to if (resolvedPeerUid.isNotBlank() && resolvedPeerUid != uid) listOf(resolvedPeerUid) else emptyList(),
                    "lastMessageAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (resolvedPeerUid.isNotBlank() && resolvedPeerUid != uid) {
                val notifRef = db.collection("users").document(resolvedPeerUid)
                    .collection("notifications").document()
                val notifPayload = mutableMapOf<String, Any>(
                    "targetUserId" to resolvedPeerUid,
                    "actorId" to uid,
                    "actorName" to sender.fullName.ifBlank { "مستخدم" }.take(90),
                    "type" to NotificationType.MESSAGE.name,
                    "message" to "رسالة جديدة من ${sender.fullName}: ${previewSummary.take(140)}".take(300),
                    "referenceId" to convId,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                if (sender.avatarBase64.isNotBlank() && sender.avatarBase64.length <= 24_000) {
                    notifPayload["actorAvatarBase64"] = sender.avatarBase64
                }
                batch.set(notifRef, notifPayload)
            }
            batch.commit().await()
            Result.success(msgRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleDirectMessageReaction(
        convId: String,
        msgId: String,
        currentReactions: Map<String, String>,
        emoji: String
    ): Result<Unit> {
        val path = "conversations/$convId/messages/$msgId"
        return try {
            val uid = requireUserId()
            val updated = currentReactions.toMutableMap()
            if (updated[uid] == emoji) {
                updated.remove(uid)
            } else {
                updated[uid] = emoji
            }
            db.collection("conversations").document(convId)
                .collection("messages").document(msgId)
                .update("reactions", updated)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDirectMessage(convId: String, msgId: String): Result<Unit> {
        val path = "conversations/$convId/messages/$msgId"
        return try {
            requireUserId()
            db.collection("conversations").document(convId)
                .collection("messages").document(msgId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- NOTIFICATIONS ---

    fun observeNotifications(limitCount: Long = 20L): Flow<List<AppNotification>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/notifications"
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .limit(limitCount)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        AppNotification::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun markAllNotificationsRead(unreadIds: List<String>): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/notifications"
        return try {
            val currentUid = requireUserId()
            if (unreadIds.isEmpty()) return Result.success(Unit)
            val batch = db.batch()
            for (notifId in unreadIds.take(50)) {
                val ref = db.collection("users").document(currentUid)
                    .collection("notifications").document(notifId)
                batch.update(ref, mapOf("read" to true))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- REPORTS & ADMIN MODERATION ---

    suspend fun submitReport(
        reporter: UserProfile,
        targetType: ReportTargetType,
        targetId: String,
        parentId: String,
        targetAuthorId: String,
        targetAuthorName: String,
        targetContentPreview: String,
        reason: String,
        details: String,
        imageBase64: String = ""
    ): Result<Unit> {
        var path = "reports"
        return try {
            val uid = requireUserId()
            require(imageBase64.length <= 220000) { "حجم الصورة كبير جداً" }
            val ref = db.collection("reports").document()
            path = ref.path
            val payload = mutableMapOf<String, Any>(
                "reporterId" to uid,
                "reporterName" to reporter.fullName.ifBlank { "مستخدم" }.take(90),
                "targetType" to targetType.name,
                "targetId" to targetId,
                "parentId" to parentId,
                "targetAuthorId" to targetAuthorId,
                "targetAuthorName" to targetAuthorName.take(90),
                "targetContentPreview" to targetContentPreview.ifBlank { "محتوى مُبلغ عنه" }.take(300),
                "reason" to reason.take(120),
                "details" to details.trim().take(500),
                "status" to ReportStatus.PENDING.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (imageBase64.isNotBlank()) {
                payload["imageBase64"] = imageBase64
            }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeAllReports(limitCount: Long = 30L): Flow<List<Report>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("reports")
                .limit(limitCount.coerceIn(1L, 60L))
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        Report::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(OperationType.LIST, "reports", uid)
        )
    }

    suspend fun resolveReportAndDeleteContent(report: Report): Result<Unit> {
        val path = "reports/${report.id}"
        return try {
            requireUserId()
            val batch = db.batch()
            when (report.targetType) {
                ReportTargetType.POST.name -> {
                    if (report.targetId.isNotBlank()) {
                        batch.delete(db.collection("posts").document(report.targetId))
                        batch.delete(db.collection("uploaded_images").document("post_${report.targetId}"))
                    }
                }
                ReportTargetType.COMMENT.name -> {
                    if (report.parentId.isNotBlank() && report.targetId.isNotBlank()) {
                        batch.delete(
                            db.collection("posts").document(report.parentId)
                                .collection("comments").document(report.targetId)
                        )
                    }
                }
                ReportTargetType.CHAT_MESSAGE.name -> {
                    if (report.parentId.isNotBlank() && report.targetId.isNotBlank()) {
                        batch.delete(
                            db.collection("cohort_chats").document(report.parentId)
                                .collection("messages").document(report.targetId)
                        )
                        batch.delete(db.collection("uploaded_images").document("cohort_${report.targetId}"))
                    }
                }
                ReportTargetType.ROOM_MESSAGE.name -> {
                    if (report.parentId.isNotBlank() && report.targetId.isNotBlank()) {
                        batch.delete(
                            db.collection("rooms").document(report.parentId)
                                .collection("messages").document(report.targetId)
                        )
                        batch.delete(db.collection("uploaded_images").document("room_${report.targetId}"))
                    }
                }
                ReportTargetType.DIRECT_MESSAGE.name -> {
                    if (report.parentId.isNotBlank() && report.targetId.isNotBlank()) {
                        batch.delete(
                            db.collection("conversations").document(report.parentId)
                                .collection("messages").document(report.targetId)
                        )
                        batch.delete(db.collection("uploaded_images").document("dm_${report.targetId}"))
                    }
                }
                ReportTargetType.IMAGE.name -> {
                    when {
                        report.parentId.startsWith("dm:") && report.targetId.isNotBlank() -> {
                            val cid = report.parentId.removePrefix("dm:")
                            batch.delete(
                                db.collection("conversations").document(cid)
                                    .collection("messages").document(report.targetId)
                            )
                            batch.delete(db.collection("uploaded_images").document("dm_${report.targetId}"))
                        }
                        report.parentId.startsWith("room:") && report.targetId.isNotBlank() -> {
                            val rid = report.parentId.removePrefix("room:")
                            batch.delete(
                                db.collection("rooms").document(rid)
                                    .collection("messages").document(report.targetId)
                            )
                            batch.delete(db.collection("uploaded_images").document("room_${report.targetId}"))
                        }
                        report.parentId.startsWith("cohort:") && report.targetId.isNotBlank() -> {
                            val chId = report.parentId.removePrefix("cohort:")
                            batch.delete(
                                db.collection("cohort_chats").document(chId)
                                    .collection("messages").document(report.targetId)
                            )
                            batch.delete(db.collection("uploaded_images").document("cohort_${report.targetId}"))
                        }
                        report.targetId.isNotBlank() -> {
                            batch.delete(db.collection("posts").document(report.targetId))
                            batch.delete(db.collection("uploaded_images").document("post_${report.targetId}"))
                        }
                    }
                }
                ReportTargetType.CHALLENGE_ROOM.name -> {
                    if (report.targetId.isNotBlank()) {
                        batch.delete(db.collection("challenge_rooms").document(report.targetId))
                        if (report.parentId.isNotBlank()) {
                            batch.delete(db.collection("challenge_codes").document(report.parentId))
                        }
                    }
                }
                ReportTargetType.CHALLENGE_MESSAGE.name -> {
                    if (report.parentId.isNotBlank() && report.targetId.isNotBlank()) {
                        batch.delete(
                            db.collection("challenge_rooms").document(report.parentId)
                                .collection("messages").document(report.targetId)
                        )
                    }
                }
                ReportTargetType.USER.name -> {
                    if (report.targetAuthorId.isNotBlank()) {
                        batch.update(
                            db.collection("users").document(report.targetAuthorId),
                            mapOf(
                                "suspended" to true,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
            }
            batch.update(
                db.collection("reports").document(report.id),
                mapOf(
                    "status" to ReportStatus.RESOLVED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun dismissReport(reportId: String): Result<Unit> {
        val path = "reports/$reportId"
        return try {
            requireUserId()
            db.collection("reports").document(reportId).update(
                mapOf(
                    "status" to ReportStatus.DISMISSED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun suspendUser(targetUid: String, suspend: Boolean): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            requireUserId()
            db.collection("users").document(targetUid).update(
                mapOf(
                    "suspended" to suspend,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMyAccountAndData(shortId: String, deviceHash: String = ""): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}"
        return try {
            val currentUid = requireUserId()
            val userRef = db.collection("users").document(currentUid)

            val bookmarkDocs = userRef.collection("bookmarks").limit(200L).get().await().documents
            val notificationDocs = userRef.collection("notifications").limit(200L).get().await().documents

            val allRefsToDelete = mutableListOf(
                *bookmarkDocs.map { it.reference }.toTypedArray(),
                *notificationDocs.map { it.reference }.toTypedArray()
            )
            val normalizedShortId = shortId.trim().removePrefix("#").uppercase()
            if (normalizedShortId.isNotBlank()) {
                allRefsToDelete += db.collection("short_ids").document(normalizedShortId)
            }
            if (deviceHash.isNotBlank()) {
                val lockSnap = runCatching {
                    db.collection("device_locks").document(deviceHash).get().await()
                }.getOrNull()
                if (lockSnap != null && lockSnap.exists() && lockSnap.getString("ownerUid") == currentUid) {
                    allRefsToDelete += lockSnap.reference
                }
            }
            allRefsToDelete += userRef

            for (chunk in allRefsToDelete.chunked(400)) {
                val batch = db.batch()
                for (ref in chunk) {
                    batch.delete(ref)
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN FULL CONTROL (USERS, POSTS, ROOMS) ---

    fun observeAllUsers(limitCount: Long = 30L): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users")
                .limit(limitCount)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(OperationType.LIST, "users", uid)
        )
    }

    fun observeAllPostsAdmin(limitCount: Long = 25L): Flow<List<Post>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("posts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(limitCount)
                .snapshots()
                .map { snap ->
                    sortPostsChronologically(
                        snap.toObjects(
                            Post::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    )
                }
                .handleStreamErrors(OperationType.LIST, "posts", uid)
        )
    }

    fun observeAllRoomsAdmin(limitCount: Long = 20L): Flow<List<PrivateRoom>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms")
                .limit(limitCount)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        PrivateRoom::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(OperationType.LIST, "rooms", uid)
        )
    }

    suspend fun adminVerifyTeacher(targetUid: String, verified: Boolean): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            requireUserId()
            db.collection("users").document(targetUid).update(
                mapOf(
                    "verifiedTeacher" to verified,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeletePost(postId: String): Result<Unit> {
        val path = "posts/$postId"
        return try {
            requireUserId()
            val batch = db.batch()
            batch.delete(db.collection("posts").document(postId))
            batch.delete(db.collection("uploaded_images").document("post_$postId"))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeAllUploadedImages(limitCount: Long = 12L): Flow<List<UploadedImageRecord>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("uploaded_images")
                .limit(limitCount)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        UploadedImageRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(OperationType.LIST, "uploaded_images", uid)
        )
    }

    suspend fun adminDeleteUploadedImage(record: UploadedImageRecord): Result<Unit> {
        val path = "uploaded_images/${record.id}"
        return try {
            requireUserId()
            val batch = db.batch()
            batch.delete(db.collection("uploaded_images").document(record.id))
            if (record.sourceId.isNotBlank()) {
                when (record.sourceType) {
                    "POST" -> batch.delete(db.collection("posts").document(record.sourceId))
                    "COHORT" -> if (record.parentId.isNotBlank()) {
                        batch.delete(
                            db.collection("cohort_chats").document(record.parentId)
                                .collection("messages").document(record.sourceId)
                        )
                    }
                    "ROOM" -> if (record.parentId.isNotBlank()) {
                        batch.delete(
                            db.collection("rooms").document(record.parentId)
                                .collection("messages").document(record.sourceId)
                        )
                    }
                    "DM" -> if (record.parentId.isNotBlank()) {
                        batch.delete(
                            db.collection("conversations").document(record.parentId)
                                .collection("messages").document(record.sourceId)
                        )
                    }
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteRoom(roomId: String): Result<Unit> {
        val path = "rooms/$roomId"
        return try {
            requireUserId()
            db.collection("rooms").document(roomId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteUser(targetUser: UserProfile): Result<Unit> {
        val path = "users/${targetUser.uid}"
        return try {
            requireUserId()
            val batch = db.batch()
            val normalizedShortId = targetUser.shortId.trim().removePrefix("#").uppercase()
            if (normalizedShortId.isNotBlank()) {
                batch.delete(db.collection("short_ids").document(normalizedShortId))
            }
            batch.delete(db.collection("users").document(targetUser.uid))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN BROADCAST ANNOUNCEMENTS ---

    suspend fun fetchAnnouncementsOnce(
        limitCount: Long = 10L,
        forceRefresh: Boolean = false
    ): List<Announcement> {
        val nowMs = System.currentTimeMillis()
        val cached = announcementsCache
        if (!forceRefresh && cached != null && (nowMs - cached.cachedAtMs) < SEMI_STATIC_CACHE_TTL_MS) {
            return cached.value
        }
        val query = db.collection("announcements").limit(limitCount.coerceIn(1L, 30L))
        return runCatching {
            requireUserId()
            val list = query.get().await().toObjects(
                Announcement::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            announcementsCache = TimedCacheEntry(list, nowMs)
            list
        }.getOrElse {
            runCatching {
                query.get(Source.CACHE).await().toObjects(
                    Announcement::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }.getOrDefault(cached?.value.orEmpty())
        }
    }

    fun observeAnnouncements(limitCount: Long = 10L): Flow<List<Announcement>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("announcements")
                .limit(limitCount.coerceIn(1L, 30L))
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        Announcement::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(OperationType.LIST, "announcements", uid)
        )
    }

    suspend fun createAnnouncement(
        senderName: String,
        title: String,
        message: String,
        priority: AnnouncementPriority,
        targetAudience: TargetAudience,
        targetWilayaCode: Int,
        targetCohortKey: String
    ): Result<Unit> {
        var path = "announcements"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(120)
            val cleanMsg = message.trim().take(1000)
            require(cleanTitle.length >= 2) { "يرجى كتابة عنوان واضح للإشعار" }
            require(cleanMsg.length >= 2) { "يرجى كتابة نص الإشعار" }

            val ref = db.collection("announcements").document()
            path = ref.path
            ref.set(
                mapOf(
                    "title" to cleanTitle,
                    "message" to cleanMsg,
                    "priority" to priority.name,
                    "targetAudience" to targetAudience.name,
                    "targetWilayaCode" to targetWilayaCode.toLong().coerceIn(0L, 58L),
                    "targetCohortKey" to targetCohortKey.ifBlank { "ALL" },
                    "senderId" to uid,
                    "senderName" to senderName.ifBlank { "إدارة MIMO DZ" }.take(90),
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            announcementsCache = null
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncement(announcementId: String): Result<Unit> {
        val path = "announcements/$announcementId"
        return try {
            requireUserId()
            db.collection("announcements").document(announcementId).delete().await()
            announcementsCache = null
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN-MANAGED SPONSORED ADS ---

    suspend fun fetchSponsoredAdsOnce(
        limitCount: Long = 20L,
        forceRefresh: Boolean = false
    ): List<SponsoredAd> {
        val nowMs = System.currentTimeMillis()
        val cached = sponsoredAdsCache
        if (!forceRefresh && cached != null && (nowMs - cached.cachedAtMs) < SEMI_STATIC_CACHE_TTL_MS) {
            return cached.value
        }
        val query = db.collection("ads").limit(limitCount.coerceIn(1L, 35L))
        return runCatching {
            requireUserId()
            val list = query.get().await().toObjects(
                SponsoredAd::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            sponsoredAdsCache = TimedCacheEntry(list, nowMs)
            list
        }.getOrElse {
            runCatching {
                query.get(Source.CACHE).await().toObjects(
                    SponsoredAd::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }.getOrDefault(cached?.value.orEmpty())
        }
    }

    fun observeSponsoredAds(limitCount: Long = 25L): Flow<List<SponsoredAd>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("ads")
                .limit(limitCount.coerceIn(1L, 50L))
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        SponsoredAd::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(OperationType.LIST, "ads", uid)
        )
    }

    suspend fun createSponsoredAd(
        title: String,
        description: String,
        advertiserName: String,
        ctaText: String,
        targetUrl: String,
        imageBase64: String,
        placement: AdPlacement,
        targetAudience: TargetAudience,
        targetWilayaCode: Int,
        targetCohortKey: String
    ): Result<Unit> {
        var path = "ads"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(100)
            val cleanDesc = description.trim().take(350)
            val cleanAdvertiser = advertiserName.trim().take(80)
            val cleanUrl = targetUrl.trim().take(500)
            val cleanCta = if (cleanUrl.isNotEmpty()) {
                ctaText.trim().ifBlank { "زيارة الرابط" }.take(40)
            } else {
                ctaText.trim().take(40)
            }

            require(cleanTitle.length >= 2) { "عنوان الإعلان قصير جداً" }
            require(cleanDesc.length >= 2) { "وصف الإعلان مطلوب" }
            require(cleanAdvertiser.length >= 2) { "اسم المعلن مطلوب" }
            if (cleanUrl.isNotEmpty()) {
                require(
                    cleanUrl.length >= 8 &&
                        (cleanUrl.startsWith("https://", ignoreCase = true) ||
                            cleanUrl.startsWith("http://", ignoreCase = true))
                ) {
                    "يجب أن يبدأ الرابط الخارجي بـ https:// أو http:// أو اتركه فارغاً للعرض فقط"
                }
            }
            require(imageBase64.length <= 220000) { "حجم صورة الإعلان كبير جداً" }

            val ref = db.collection("ads").document()
            path = ref.path
            val payload = mutableMapOf<String, Any>(
                "title" to cleanTitle,
                "description" to cleanDesc,
                "advertiserName" to cleanAdvertiser,
                "ctaText" to cleanCta,
                "targetUrl" to cleanUrl,
                "placement" to placement.name,
                "targetAudience" to targetAudience.name,
                "targetWilayaCode" to targetWilayaCode.toLong().coerceIn(0L, 58L),
                "targetCohortKey" to targetCohortKey.ifBlank { "ALL" },
                "active" to true,
                "clicksCount" to 0L,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (imageBase64.isNotBlank()) {
                payload["imageBase64"] = imageBase64
            }
            ref.set(payload).await()
            sponsoredAdsCache = null
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleSponsoredAdActive(adId: String, active: Boolean): Result<Unit> {
        val path = "ads/$adId"
        return try {
            requireUserId()
            db.collection("ads").document(adId).update(
                mapOf(
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            sponsoredAdsCache = null
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSponsoredAd(adId: String): Result<Unit> {
        val path = "ads/$adId"
        return try {
            requireUserId()
            db.collection("ads").document(adId).delete().await()
            sponsoredAdsCache = null
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun recordAdClick(adId: String): Result<Unit> {
        val path = "ads/$adId"
        return try {
            requireUserId()
            db.collection("ads").document(adId).update(
                mapOf("clicksCount" to FieldValue.increment(1L))
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- GLOBAL AD FREQUENCY & INTERSTITIAL SETTINGS ---

    suspend fun fetchAdSettingsOnce(forceRefresh: Boolean = false): AdSettings {
        val nowMs = System.currentTimeMillis()
        val cached = adSettingsCache
        if (!forceRefresh && cached != null && (nowMs - cached.cachedAtMs) < SEMI_STATIC_CACHE_TTL_MS) {
            return cached.value
        }
        val docRef = db.collection("app_config").document("ad_settings")
        fun parse(snap: DocumentSnapshot): AdSettings {
            return if (snap.exists()) {
                val hasNative = snap.contains("admobNativeUnitId") &&
                    snap.contains("admobNativeEnabled")
                val parsed = snap.toObject(
                    AdSettings::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: AdSettings()
                AdSettings.upgradeLegacySettings(parsed, hasNativeField = hasNative)
            } else {
                AdSettings()
            }
        }
        return runCatching {
            requireUserId()
            val parsed = parse(docRef.get().await())
            adSettingsCache = TimedCacheEntry(parsed, nowMs)
            parsed
        }.getOrElse {
            runCatching { parse(docRef.get(Source.CACHE).await()) }
                .getOrDefault(cached?.value ?: AdSettings())
        }
    }

    fun observeAdSettings(): Flow<AdSettings> = flow {
        val uid = requireUserId()
        val path = "app_config/ad_settings"
        emitAll(
            db.collection("app_config").document("ad_settings")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        val hasNative = snap.contains("admobNativeUnitId") &&
                            snap.contains("admobNativeEnabled")
                        val parsed = snap.toObject(
                            AdSettings::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: AdSettings()
                        AdSettings.upgradeLegacySettings(parsed, hasNativeField = hasNative)
                    } else {
                        AdSettings()
                    }
                }
                .handleStreamErrors(OperationType.GET, path, uid)
        )
    }

    suspend fun ensureProductionAdSettingsMigrated(prefs: SharedPreferences? = null): Result<Unit> {
        val path = "app_config/ad_settings"
        if (prefs?.getBoolean(PREF_AD_SETTINGS_MIGRATED, false) == true) {
            return Result.success(Unit)
        }
        return try {
            requireUserId()
            val docRef = db.collection("app_config").document("ad_settings")
            val snap = docRef.get().await()
            val res = if (!snap.exists()) {
                saveAdSettings(AdSettings())
            } else {
                val hasNative = snap.contains("admobNativeUnitId") &&
                    snap.contains("admobNativeEnabled")
                val parsed = snap.toObject(
                    AdSettings::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: AdSettings()
                val needsUpgrade = !hasNative ||
                    snap.getString("admobBannerUnitId").isNullOrBlank() ||
                    snap.getString("admobInterstitialUnitId").isNullOrBlank() ||
                    snap.getString("admobNativeUnitId").isNullOrBlank() ||
                    !AdSettings.isValidAdMobUnitId(parsed.admobBannerUnitId) ||
                    !AdSettings.isValidAdMobUnitId(parsed.admobInterstitialUnitId) ||
                    !AdSettings.isValidAdMobUnitId(parsed.admobNativeUnitId)
                if (needsUpgrade) {
                    saveAdSettings(AdSettings.upgradeLegacySettings(parsed, hasNativeField = hasNative))
                } else {
                    Result.success(Unit)
                }
            }
            if (res.isSuccess) {
                prefs?.edit()?.putBoolean(PREF_AD_SETTINGS_MIGRATED, true)?.apply()
            }
            res
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAdSettings(settings: AdSettings): Result<Unit> {
        val path = "app_config/ad_settings"
        return try {
            requireUserId()
            db.collection("app_config").document("ad_settings").set(
                mapOf(
                    "interstitialEnabled" to settings.interstitialEnabled,
                    "showOnAppOpen" to settings.showOnAppOpen,
                    "interstitialCooldownSeconds" to settings.interstitialCooldownSeconds.coerceIn(5L, 3600L),
                    "interstitialEveryActions" to settings.interstitialEveryActions.coerceIn(1L, 20L),
                    "bannerRotateSeconds" to settings.bannerRotateSeconds.coerceIn(3L, 120L),
                    "feedAdInterval" to settings.feedAdInterval.coerceIn(1L, 15L),
                    "admobEnabled" to settings.admobEnabled,
                    "admobBannerEnabled" to settings.admobBannerEnabled,
                    "admobInterstitialEnabled" to settings.admobInterstitialEnabled,
                    "admobNativeEnabled" to settings.admobNativeEnabled,
                    "admobBannerUnitId" to settings.admobBannerUnitId.trim().take(80),
                    "admobInterstitialUnitId" to settings.admobInterstitialUnitId.trim().take(80),
                    "admobNativeUnitId" to settings.admobNativeUnitId.trim().take(80),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            adSettingsCache = TimedCacheEntry(settings, System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- SUPERVISORS & ACTIVITY LOGS ---

    suspend fun fetchMyAdminRoleOnce(
        uid: String,
        forceRefresh: Boolean = false
    ): AdminRoleRecord? {
        val nowMs = System.currentTimeMillis()
        if (!forceRefresh) {
            adminRoleCacheByUid[uid]?.let { cached ->
                if ((nowMs - cached.cachedAtMs) < SEMI_STATIC_CACHE_TTL_MS) {
                    return cached.value
                }
            }
        }
        val docRef = db.collection("admins").document(uid)
        return runCatching {
            requireUserId()
            val snap = docRef.get().await()
            val parsed = if (snap.exists()) {
                snap.toObject(
                    AdminRoleRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else null
            adminRoleCacheByUid[uid] = TimedCacheEntry(parsed, nowMs)
            parsed
        }.getOrElse {
            runCatching {
                val snap = docRef.get(Source.CACHE).await()
                if (snap.exists()) {
                    snap.toObject(
                        AdminRoleRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                } else null
            }.getOrDefault(adminRoleCacheByUid[uid]?.value)
        }
    }

    fun observeMyAdminRole(uid: String): Flow<AdminRoleRecord?> = flow {
        val currentUid = requireUserId()
        val path = "admins/$uid"
        emitAll(
            db.collection("admins").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(
                            AdminRoleRecord::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .handleStreamErrors(OperationType.GET, path, currentUid)
        )
    }

    fun observeSupervisors(limitCount: Long = 20L): Flow<List<AdminRoleRecord>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("admins")
                .limit(limitCount.coerceIn(1L, 40L))
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        AdminRoleRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(OperationType.LIST, "admins", uid)
        )
    }

    fun observeSupervisorActivityLogs(limitCount: Long = 30L): Flow<List<SupervisorActivityLog>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("supervisor_logs")
                .limit(limitCount.coerceIn(1L, 50L))
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        SupervisorActivityLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(OperationType.LIST, "supervisor_logs", uid)
        )
    }

    suspend fun setUserSupervisorStatus(
        targetUser: UserProfile,
        enable: Boolean,
        addedByName: String
    ): Result<Unit> {
        val path = "admins/${targetUser.uid}"
        return try {
            val uid = requireUserId()
            require(targetUser.uid.isNotBlank() && targetUser.uid != uid) {
                "لا يمكن تعديل صلاحيات هذا الحساب"
            }
            val adminRef = db.collection("admins").document(targetUser.uid)
            val logRef = db.collection("supervisor_logs").document()
            val batch = db.batch()
            if (enable) {
                batch.set(
                    adminRef,
                    mapOf(
                        "uid" to targetUser.uid,
                        "fullName" to targetUser.fullName.ifBlank { "مستخدم" }.take(90),
                        "shortId" to targetUser.shortId.take(16),
                        "role" to targetUser.role.ifBlank { UserRole.STUDENT.name },
                        "addedBy" to uid,
                        "addedByName" to addedByName.ifBlank { "الإدارة" }.take(90),
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.delete(adminRef)
            }
            batch.set(
                logRef,
                mapOf(
                    "actorUid" to uid,
                    "actorName" to addedByName.ifBlank { "الإدارة" }.take(90),
                    "actorRole" to "SUPER_ADMIN",
                    "actionType" to if (enable) "تعيين مشرف" else "سحب صلاحية الإشراف",
                    "targetType" to "USER",
                    "targetId" to targetUser.uid,
                    "targetName" to "${targetUser.fullName} (#${targetUser.shortId})".take(120),
                    "details" to if (enable) "تم منح صلاحيات الإشراف والمراقبة" else "تمت إزالة صلاحيات الإشراف",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun logSupervisorActivity(
        actorName: String,
        isSuperAdmin: Boolean,
        actionType: String,
        targetType: String,
        targetId: String = "",
        targetName: String = "",
        details: String = ""
    ): Result<Unit> {
        var path = "supervisor_logs"
        return try {
            val uid = requireUserId()
            val ref = db.collection("supervisor_logs").document()
            path = ref.path
            ref.set(
                mapOf(
                    "actorUid" to uid,
                    "actorName" to actorName.ifBlank { if (isSuperAdmin) "الإدارة" else "مشرف" }.take(90),
                    "actorRole" to if (isSuperAdmin) "SUPER_ADMIN" else "SUPERVISOR",
                    "actionType" to actionType.ifBlank { "إجراء إشرافي" }.take(60),
                    "targetType" to targetType.ifBlank { "CONTENT" }.take(40),
                    "targetId" to targetId.take(128),
                    "targetName" to targetName.take(120),
                    "details" to details.take(400),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- GLOBAL SEARCH (FACEBOOK-STYLE DIRECTORY & CONTENT SEARCH) ---

    suspend fun fetchDirectorySnapshot(
        currentWilayaCode: Long,
        forceRefresh: Boolean = false
    ): Result<DirectorySearchSnapshot> {
        val nowMs = System.currentTimeMillis()
        if (!forceRefresh) {
            directorySnapshotCache[currentWilayaCode]?.let { cached ->
                if ((nowMs - cached.cachedAtMs) < DIRECTORY_CACHE_TTL_MS) {
                    return Result.success(cached.value)
                }
            }
        }
        return try {
            requireUserId()
            coroutineScope {
                val recentUsersDef = async {
                    runCatching {
                        val q = db.collection("users")
                            .orderBy("createdAt", Query.Direction.DESCENDING)
                            .limit(15L)
                        runCatching { q.get().await() }.getOrElse { q.get(Source.CACHE).await() }
                            .toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrDefault(emptyList())
                }
                val teachersDef = async {
                    runCatching {
                        val q = db.collection("users")
                            .whereEqualTo("role", UserRole.TEACHER.name)
                            .limit(10L)
                        runCatching { q.get().await() }.getOrElse { q.get(Source.CACHE).await() }
                            .toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrDefault(emptyList())
                }
                val wilayaUsersDef = async {
                    runCatching {
                        val q = db.collection("users")
                            .whereEqualTo("wilayaCode", currentWilayaCode)
                            .limit(10L)
                        runCatching { q.get().await() }.getOrElse { q.get(Source.CACHE).await() }
                            .toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrDefault(emptyList())
                }
                val recentPostsDef = async {
                    runCatching {
                        val q = db.collection("posts")
                            .orderBy("createdAt", Query.Direction.DESCENDING)
                            .limit(10L)
                        runCatching { q.get().await() }.getOrElse { q.get(Source.CACHE).await() }
                            .toObjects(Post::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrDefault(emptyList())
                }

                val publicRoomsDef = async {
                    runCatching {
                        val q = db.collection("rooms")
                            .whereEqualTo("publicRoom", true)
                            .limit(10L)
                        runCatching { q.get().await() }.getOrElse { q.get(Source.CACHE).await() }
                            .toObjects(PrivateRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                    }.getOrDefault(emptyList())
                }

                val mergedUsers = (teachersDef.await() + wilayaUsersDef.await() + recentUsersDef.await())
                    .filter { it.uid.isNotBlank() && !it.suspended }
                    .distinctBy { it.uid }
                mergedUsers.forEach { user ->
                    userProfileCache[user.uid] = TimedCacheEntry(user, nowMs)
                }

                val mergedPosts = sortPostsChronologically(recentPostsDef.await())
                val snapshot = DirectorySearchSnapshot(
                    users = mergedUsers,
                    posts = mergedPosts,
                    publicRooms = publicRoomsDef.await()
                )
                directorySnapshotCache[currentWilayaCode] = TimedCacheEntry(snapshot, nowMs)
                Result.success(snapshot)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            directorySnapshotCache[currentWilayaCode]?.let { stale ->
                return Result.success(stale.value)
            }
            handleFirestoreError(e, OperationType.LIST, "users")
            Result.failure(e)
        }
    }

    suspend fun searchUsersLive(rawQuery: String): Result<List<UserProfile>> {
        val trimmed = rawQuery.trim()
        if (trimmed.isBlank()) return Result.success(emptyList())
        val cacheKey = trimmed.lowercase(Locale.ROOT)
        val nowMs = System.currentTimeMillis()
        liveUserSearchCache[cacheKey]?.let { cached ->
            if ((nowMs - cached.cachedAtMs) < SEARCH_CACHE_TTL_MS) {
                return Result.success(cached.value)
            }
        }
        return try {
            requireUserId()
            val normalizedCode = trimmed.removePrefix("#").uppercase()
            val firstToken = trimmed.split(Regex("\\s+")).firstOrNull()?.take(30).orEmpty()
            val prefixVariants = buildSet {
                if (firstToken.isNotBlank()) {
                    add(firstToken)
                    when {
                        firstToken.startsWith("ا") -> add("أ" + firstToken.drop(1))
                        firstToken.startsWith("أ") -> add("ا" + firstToken.drop(1))
                        firstToken.startsWith("إ") -> add("ا" + firstToken.drop(1))
                    }
                }
            }.take(2)

            coroutineScope {
                val jobs = mutableListOf<kotlinx.coroutines.Deferred<List<UserProfile>>>()

                if (normalizedCode.startsWith("DZ-") && normalizedCode.length >= 4) {
                    jobs += async {
                        val entry = findUserByShortId(normalizedCode).getOrNull()
                        val uid = entry?.uid.orEmpty()
                        if (uid.isNotBlank()) {
                            listOfNotNull(getUserProfile(uid).getOrNull())
                        } else emptyList()
                    }
                }

                prefixVariants.forEach { prefix ->
                    jobs += async {
                        runCatching {
                            db.collection("users")
                                .whereGreaterThanOrEqualTo("firstName", prefix)
                                .whereLessThanOrEqualTo("firstName", prefix + "\uf8ff")
                                .limit(15L)
                                .get()
                                .await()
                                .toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        }.getOrDefault(emptyList())
                    }
                    jobs += async {
                        runCatching {
                            db.collection("users")
                                .whereGreaterThanOrEqualTo("lastName", prefix)
                                .whereLessThanOrEqualTo("lastName", prefix + "\uf8ff")
                                .limit(15L)
                                .get()
                                .await()
                                .toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        }.getOrDefault(emptyList())
                    }
                }

                val matchedWilaya = com.example.model.AlgerianData.wilayas.firstOrNull { w ->
                    trimmed.contains(w.nameAr, ignoreCase = true) || w.nameAr.contains(trimmed, ignoreCase = true)
                }
                if (matchedWilaya != null) {
                    jobs += async {
                        runCatching {
                            db.collection("users")
                                .whereEqualTo("wilayaCode", matchedWilaya.code.toLong())
                                .limit(20L)
                                .get()
                                .await()
                                .toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        }.getOrDefault(emptyList())
                    }
                }

                val matchedSubject = com.example.model.AlgerianData.subjects.firstOrNull { subj ->
                    trimmed.contains(subj, ignoreCase = true) || subj.contains(trimmed, ignoreCase = true)
                }
                if (matchedSubject != null) {
                    jobs += async {
                        runCatching {
                            db.collection("users")
                                .whereEqualTo("subject", matchedSubject)
                                .limit(20L)
                                .get()
                                .await()
                                .toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        }.getOrDefault(emptyList())
                    }
                }

                val results = jobs.awaitAll()
                    .flatten()
                    .filter { it.uid.isNotBlank() && !it.suspended }
                    .distinctBy { it.uid }
                results.forEach { user ->
                    userProfileCache[user.uid] = TimedCacheEntry(user, nowMs)
                }
                liveUserSearchCache[cacheKey] = TimedCacheEntry(results, nowMs)
                Result.success(results)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "users")
            Result.failure(e)
        }
    }

    suspend fun searchPostsBySubject(subjectTag: String, limitCount: Long = 20L): Result<List<Post>> {
        if (subjectTag.isBlank()) return Result.success(emptyList())
        val nowMs = System.currentTimeMillis()
        subjectPostsSearchCache[subjectTag]?.let { cached ->
            if ((nowMs - cached.cachedAtMs) < SEARCH_CACHE_TTL_MS) {
                return Result.success(cached.value)
            }
        }
        return try {
            requireUserId()
            val snap = db.collection("posts")
                .whereEqualTo("subjectTag", subjectTag)
                .limit(limitCount.coerceIn(1L, 40L))
                .get()
                .await()
            val posts = sortPostsChronologically(
                snap.toObjects(Post::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
            subjectPostsSearchCache[subjectTag] = TimedCacheEntry(posts, nowMs)
            Result.success(posts)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "posts")
            Result.failure(e)
        }
    }

    suspend fun fetchTopScholarsLeaderboard(limitCount: Long = 20L): Result<List<UserProfile>> {
        return try {
            requireUserId()
            val snap = db.collection("users")
                .limit(limitCount.coerceIn(1L, 40L))
                .get()
                .await()
            val scholars = snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .filter { it.uid.isNotBlank() && !it.suspended }
                .sortedWith(
                    compareByDescending<UserProfile> { it.studyPoints }
                        .thenByDescending { it.postsCount }
                        .thenByDescending { it.followersCount }
                )
            Result.success(scholars)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "users")
            Result.failure(e)
        }
    }

    suspend fun seedCommunityIfNeeded(
        force: Boolean = false,
        prefs: SharedPreferences? = null
    ): Result<CommunitySeedResult> {
        return CommunitySeeder(db, auth).seedIfNeeded(force, prefs)
    }

    // --- DAILY ACTIVE STUDENTS / USERS VISITS ---

    suspend fun recordDailyAppEntry(
        profile: UserProfile,
        prefs: SharedPreferences? = null
    ): Result<Unit> {
        val dateKey = todayAlgeriaDateKey()
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("غير مسجل الدخول"))
        val prefKey = "recorded_visit_date_$uid"
        if (recordedVisitDateByUid[uid] == dateKey || prefs?.getString(prefKey, null) == dateKey) {
            recordedVisitDateByUid[uid] = dateKey
            return Result.success(Unit)
        }
        val visitId = "${dateKey}_$uid"
        val path = "daily_visits/$visitId"
        return try {
            val nowMs = System.currentTimeMillis()
            val ref = db.collection("daily_visits").document(visitId)
            val snap = ref.get().await()
            val cleanName = profile.fullName.ifBlank { "مستخدم MIMO" }.take(90)
            val cleanShortId = profile.shortId.ifBlank { "DZ" }.take(20)
            val cleanRole = profile.role.ifBlank { UserRole.STUDENT.name }.take(20)
            val cleanWilaya = profile.wilayaName.take(60)
            val cleanCohort = profile.cohortKey.take(80)

            if (!snap.exists()) {
                ref.set(
                    hashMapOf(
                        "uid" to uid,
                        "dateKey" to dateKey,
                        "shortId" to cleanShortId,
                        "fullName" to cleanName,
                        "role" to cleanRole,
                        "wilayaName" to cleanWilaya,
                        "cohortKey" to cleanCohort,
                        "visitCount" to 1L,
                        "lastSeenAtMs" to nowMs,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "shortId" to cleanShortId,
                        "fullName" to cleanName,
                        "role" to cleanRole,
                        "wilayaName" to cleanWilaya,
                        "cohortKey" to cleanCohort,
                        "visitCount" to FieldValue.increment(1L),
                        "lastSeenAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            recordedVisitDateByUid[uid] = dateKey
            prefs?.edit()?.putString(prefKey, dateKey)?.apply()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeDailyVisits(dateKey: String, limitCount: Long = 50L): Flow<List<DailyVisitRecord>> = flow {
        val uid = requireUserId()
        val safeDate = dateKey.ifBlank { todayAlgeriaDateKey() }
        emitAll(
            db.collection("daily_visits")
                .whereEqualTo("dateKey", safeDate)
                .limit(limitCount.coerceIn(1L, 150L))
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        DailyVisitRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.lastSeenAtMs }
                }
                .handleStreamErrors(OperationType.LIST, "daily_visits", uid)
        )
    }

    private data class TimedCacheEntry<T>(
        val value: T,
        val cachedAtMs: Long
    )

    companion object {
        private const val USER_CACHE_TTL_MS = 300_000L
        private const val POST_CACHE_TTL_MS = 300_000L
        private const val SHORT_ID_CACHE_TTL_MS = 600_000L
        private const val SCOPED_HISTORY_TTL_MS = 300_000L
        private const val FEED_PAGE_CACHE_TTL_MS = 300_000L
        private const val DIRECTORY_CACHE_TTL_MS = 900_000L
        private const val SEARCH_CACHE_TTL_MS = 300_000L
        private const val SEMI_STATIC_CACHE_TTL_MS = 1_800_000L
        private const val USER_SET_CACHE_TTL_MS = 600_000L
        private const val PRESENCE_WRITE_COOLDOWN_MS = 900_000L
        private const val PREF_AD_SETTINGS_MIGRATED = "ad_settings_migrated_v1"

        private val recordedVisitDateByUid = ConcurrentHashMap<String, String>()
        private val lastPresenceStateByUid = ConcurrentHashMap<String, Pair<Boolean, Long>>()
        private val userProfileCache = ConcurrentHashMap<String, TimedCacheEntry<UserProfile?>>()
        private val postCache = ConcurrentHashMap<String, TimedCacheEntry<Post>>()
        private val shortIdCache = ConcurrentHashMap<String, TimedCacheEntry<ShortIdEntry?>>()
        private val scopedPostsHistoryCache = ConcurrentHashMap<String, TimedCacheEntry<List<Post>>>()
        private val feedPageCache = ConcurrentHashMap<String, TimedCacheEntry<FeedPageResult>>()
        private val directorySnapshotCache = ConcurrentHashMap<Long, TimedCacheEntry<DirectorySearchSnapshot>>()
        private val liveUserSearchCache = ConcurrentHashMap<String, TimedCacheEntry<List<UserProfile>>>()
        private val subjectPostsSearchCache = ConcurrentHashMap<String, TimedCacheEntry<List<Post>>>()
        private val likedIdsCacheByUid = ConcurrentHashMap<String, TimedCacheEntry<Set<String>>>()
        private val bookmarkedIdsCacheByUid = ConcurrentHashMap<String, TimedCacheEntry<Set<String>>>()
        private val followingIdsCacheByUid = ConcurrentHashMap<String, TimedCacheEntry<Set<String>>>()
        private val adminRoleCacheByUid = ConcurrentHashMap<String, TimedCacheEntry<AdminRoleRecord?>>()

        @Volatile
        private var announcementsCache: TimedCacheEntry<List<Announcement>>? = null

        @Volatile
        private var sponsoredAdsCache: TimedCacheEntry<List<SponsoredAd>>? = null

        @Volatile
        private var adSettingsCache: TimedCacheEntry<AdSettings>? = null

        fun clearInMemoryCaches() {
            userProfileCache.clear()
            postCache.clear()
            shortIdCache.clear()
            scopedPostsHistoryCache.clear()
            feedPageCache.clear()
            directorySnapshotCache.clear()
            liveUserSearchCache.clear()
            subjectPostsSearchCache.clear()
            likedIdsCacheByUid.clear()
            bookmarkedIdsCacheByUid.clear()
            followingIdsCacheByUid.clear()
            adminRoleCacheByUid.clear()
            announcementsCache = null
            sponsoredAdsCache = null
            adSettingsCache = null
        }

        fun todayAlgeriaDateKey(daysOffset: Int = 0): String {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("Africa/Algiers")
            }
            val targetMs = System.currentTimeMillis() + daysOffset * 86_400_000L
            return fmt.format(Date(targetMs))
        }
    }
}

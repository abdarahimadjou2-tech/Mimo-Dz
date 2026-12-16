package com.example.data

import android.content.SharedPreferences
import com.example.model.AlgerianData
import com.example.model.UserRole
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await
import java.util.Date

data class CommunitySeedResult(
    val alreadySeeded: Boolean = false,
    val createdUsers: Int = 0,
    val createdPosts: Int = 0,
    val createdComments: Int = 0,
    val createdMessages: Int = 0,
    val createdAnnouncements: Int = 0
)

class CommunitySeeder(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    companion object {
        val allSeedPosts: List<SeedPostSpec> by lazy {
            CommunityPostsSeedData.posts +
                CommunityGeneralPostsSeedData.posts +
                CommunityExtraPostsSeedData.posts
        }

        val allCohortMessages: List<SeedChatMessageSpec> by lazy {
            CommunityChatsSeedData.cohortMessages + CommunityExtraChatsSeedData.cohortMessages
        }

        val allTeacherGroupMessages: List<SeedChatMessageSpec> by lazy {
            CommunityChatsSeedData.teacherGroupMessages + CommunityExtraChatsSeedData.teacherGroupMessages
        }

        @Volatile
        private var autoSeedCheckedThisSession: Boolean = false
    }

    private data class PendingWrite(
        val ref: DocumentReference,
        val data: Map<String, Any>
    )

    suspend fun seedIfNeeded(
        force: Boolean = false,
        prefs: SharedPreferences? = null
    ): Result<CommunitySeedResult> {
        return try {
            val uid = auth.currentUser?.uid
                ?: return Result.failure(IllegalStateException("يجب تسجيل الدخول أولاً"))
            if (!AuthRepository.isCurrentUserSuperAdmin()) {
                return Result.success(CommunitySeedResult(alreadySeeded = true))
            }

            if (!force && (autoSeedCheckedThisSession || prefs?.getBoolean("community_seeded_v1", false) == true)) {
                autoSeedCheckedThisSession = true
                return Result.success(CommunitySeedResult(alreadySeeded = true))
            }

            if (!force && isAlreadyFullySeeded()) {
                autoSeedCheckedThisSession = true
                prefs?.edit()?.putBoolean("community_seeded_v1", true)?.apply()
                return Result.success(CommunitySeedResult(alreadySeeded = true))
            }

            val nowMs = System.currentTimeMillis()
            val pendingWrites = mutableListOf<PendingWrite>()

            // 1. Seed 42 Algerian student & teacher personas (+ short_ids)
            val userRefs = CommunitySeedPersonas.personas.associateWith { p ->
                db.collection("users").document(p.uid)
            }
            val missingUsers = filterMissing(userRefs.entries.map { it.key to it.value })
            missingUsers.forEachIndexed { idx, persona ->
                val ts = Timestamp(Date(nowMs - (5L + idx) * 86_400_000L))
                val userPayload = mutableMapOf<String, Any>(
                    "uid" to persona.uid,
                    "shortId" to persona.shortId,
                    "firstName" to persona.firstName,
                    "lastName" to persona.lastName,
                    "role" to persona.role.name,
                    "verifiedTeacher" to persona.verifiedTeacher,
                    "wilayaCode" to persona.wilayaCode.toLong(),
                    "wilayaName" to persona.wilayaName,
                    "cohortKey" to persona.cohortKey,
                    "bio" to persona.bio,
                    "followersCount" to persona.followersCount,
                    "followingCount" to persona.followingCount,
                    "postsCount" to persona.postsCount,
                    "suspended" to false,
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
                if (persona.level.isNotBlank()) userPayload["level"] = persona.level
                if (persona.stream.isNotBlank()) userPayload["stream"] = persona.stream
                if (persona.cycle.isNotBlank()) userPayload["cycle"] = persona.cycle
                if (persona.subject.isNotBlank()) userPayload["subject"] = persona.subject

                pendingWrites += PendingWrite(
                    ref = db.collection("users").document(persona.uid),
                    data = userPayload
                )

                val shortPayload = mutableMapOf<String, Any>(
                    "uid" to persona.uid,
                    "shortId" to persona.shortId,
                    "fullName" to persona.fullName,
                    "role" to persona.role.name,
                    "wilayaName" to persona.wilayaName,
                    "createdAt" to ts
                )
                val levelValue = if (persona.role == UserRole.TEACHER) persona.cycle else persona.level
                if (levelValue.isNotBlank()) shortPayload["level"] = levelValue
                pendingWrites += PendingWrite(
                    ref = db.collection("short_ids").document(persona.shortId),
                    data = shortPayload
                )
            }

            // 2. Seed 151 posts (GENERAL + all 18 cohorts + all 58 wilayas) & 3 comments per post
            val allPosts = allSeedPosts
            val indexByPostId = allPosts.mapIndexed { idx, p -> p.id to idx }.toMap()
            val missingPosts = filterMissing(
                allPosts.map { post -> post to db.collection("posts").document(post.id) }
            )
            var commentsCount = 0
            val postBaseMs = nowMs - 900_000L // newest post 15 min ago
            missingPosts.forEach { spec ->
                val author = CommunitySeedPersonas.byUid[spec.authorUid]
                    ?: CommunitySeedPersonas.personas.first()
                val orderIdx = indexByPostId[spec.id] ?: 0
                val stepsBack = (allPosts.size - 1 - orderIdx).coerceAtLeast(0)
                val postMs = postBaseMs - stepsBack * 1_650_000L
                val postTs = Timestamp(Date(postMs))
                val postWilayaName = AlgerianData.wilayas
                    .firstOrNull { it.code == spec.wilayaCode }?.displayName
                    ?: author.wilayaName

                val resolvedC3 = if (spec.comment3Text.isNotBlank() && spec.comment3AuthorUid.isNotBlank()) {
                    spec.comment3AuthorUid to spec.comment3Text
                } else {
                    CommunityGeneralPostsSeedData.legacyThirdComment(spec.id)
                }
                val postCommentsTotal = if (resolvedC3 != null) 3L else 2L
                val effectiveLikes = if (spec.likesCount < 100L) spec.likesCount * 6L + 48L else spec.likesCount

                val postPayload = mutableMapOf<String, Any>(
                    "authorId" to author.uid,
                    "authorName" to author.fullName,
                    "authorShortId" to author.shortId,
                    "authorVerifiedTeacher" to author.verifiedTeacher,
                    "authorSubject" to author.subject,
                    "authorWilaya" to postWilayaName,
                    "authorLevel" to author.level,
                    "authorStream" to author.stream,
                    "cohortKey" to spec.cohortKey,
                    "wilayaCode" to spec.wilayaCode.toLong(),
                    "subjectTag" to spec.subjectTag,
                    "title" to spec.title,
                    "postType" to spec.postType,
                    "content" to spec.content,
                    "likesCount" to effectiveLikes,
                    "commentsCount" to postCommentsTotal,
                    "createdAt" to postTs,
                    "updatedAt" to postTs
                )
                val postRef = db.collection("posts").document(spec.id)
                pendingWrites += PendingWrite(ref = postRef, data = postPayload)

                fun addCommentWrite(docSuffix: String, cAuthorUid: String, cText: String, offsetMs: Long) {
                    val cAuthor = CommunitySeedPersonas.byUid[cAuthorUid]
                        ?: CommunitySeedPersonas.personas.first()
                    pendingWrites += PendingWrite(
                        ref = postRef.collection("comments").document("${spec.id}_$docSuffix"),
                        data = mapOf(
                            "postId" to spec.id,
                            "authorId" to cAuthor.uid,
                            "authorName" to cAuthor.fullName,
                            "authorVerifiedTeacher" to cAuthor.verifiedTeacher,
                            "authorSubject" to cAuthor.subject,
                            "content" to cText,
                            "createdAt" to Timestamp(Date(postMs + offsetMs))
                        )
                    )
                    commentsCount += 1
                }

                addCommentWrite("c1", spec.comment1AuthorUid, spec.comment1Text, 180_000L)
                addCommentWrite("c2", spec.comment2AuthorUid, spec.comment2Text, 360_000L)
                if (resolvedC3 != null) {
                    addCommentWrite("c3", resolvedC3.first, resolvedC3.second, 540_000L)
                }
            }

            // 3. Seed Algerian Darja conversations in all 18 cohort chats (22 msgs each) + 22 teacher groups (21 msgs each)
            val allChatSpecs = allCohortMessages + allTeacherGroupMessages
            val missingChatMessages = filterMissing(
                allChatSpecs.map { spec ->
                    spec to db.collection("cohort_chats").document(spec.cohortId)
                        .collection("messages").document(spec.id)
                }
            )
            val chatBaseMs = nowMs - 600_000L // newest chat msg 10 min ago
            val groupedByCohort = allChatSpecs.groupBy { it.cohortId }
            val indexInCohort = buildMap<String, Int> {
                groupedByCohort.values.forEach { list ->
                    list.forEachIndexed { idx, spec ->
                        put(spec.id, list.size - 1 - idx)
                    }
                }
            }
            missingChatMessages.forEach { spec ->
                val author = CommunitySeedPersonas.byUid[spec.authorUid]
                    ?: CommunitySeedPersonas.personas.first()
                val stepsBack = indexInCohort[spec.id] ?: 0
                val msgTs = Timestamp(Date(chatBaseMs - stepsBack * 120_000L))
                val msgPayload = mutableMapOf<String, Any>(
                    "cohortId" to spec.cohortId,
                    "authorId" to author.uid,
                    "authorName" to author.fullName,
                    "authorVerifiedTeacher" to author.verifiedTeacher,
                    "authorWilaya" to author.wilayaName,
                    "content" to spec.content,
                    "createdAt" to msgTs
                )
                if (spec.replyToId.isNotBlank()) {
                    val replyAuthorName = CommunitySeedPersonas.byUid[spec.replyToAuthorUid]?.fullName
                        ?: "مستخدم"
                    msgPayload["replyToId"] = spec.replyToId
                    msgPayload["replyToAuthorName"] = replyAuthorName
                    msgPayload["replyToPreview"] = spec.replyToPreview
                }
                if (spec.reactions.isNotEmpty()) {
                    msgPayload["reactions"] = spec.reactions
                }
                pendingWrites += PendingWrite(
                    ref = db.collection("cohort_chats").document(spec.cohortId)
                        .collection("messages").document(spec.id),
                    data = msgPayload
                )
            }

            // 4. Seed official announcements
            val missingAnnouncements = filterMissing(
                CommunitySeedPersonas.announcements.map { ann ->
                    ann to db.collection("announcements").document(ann.id)
                }
            )
            missingAnnouncements.forEachIndexed { idx, ann ->
                val annTs = Timestamp(Date(nowMs - (idx + 1) * 3_600_000L))
                pendingWrites += PendingWrite(
                    ref = db.collection("announcements").document(ann.id),
                    data = mapOf(
                        "title" to ann.title,
                        "message" to ann.message,
                        "priority" to ann.priority,
                        "targetAudience" to "ALL",
                        "targetWilayaCode" to 0L,
                        "targetCohortKey" to "ALL",
                        "senderId" to uid,
                        "senderName" to "إدارة MIMO DZ",
                        "active" to true,
                        "createdAt" to annTs
                    )
                )
            }

            // Commit in safe Firestore batches of 300 writes
            for (chunk in pendingWrites.chunked(300)) {
                val batch = db.batch()
                chunk.forEach { batch.set(it.ref, it.data) }
                batch.commit().await()
            }

            autoSeedCheckedThisSession = true
            Result.success(
                CommunitySeedResult(
                    alreadySeeded = pendingWrites.isEmpty(),
                    createdUsers = missingUsers.size,
                    createdPosts = missingPosts.size,
                    createdComments = commentsCount,
                    createdMessages = missingChatMessages.size,
                    createdAnnouncements = missingAnnouncements.size
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "community_seed")
            Result.failure(e)
        }
    }

    private suspend fun isAlreadyFullySeeded(): Boolean = coroutineScope {
        val firstUser = CommunitySeedPersonas.personas.firstOrNull()?.uid ?: "dz_comm_01"
        val lastUser = CommunitySeedPersonas.personas.lastOrNull()?.uid ?: "dz_comm_42"
        val firstPost = allSeedPosts.firstOrNull()?.id ?: "dz_post_01"

        val checks = listOf(
            db.collection("users").document(firstUser),
            db.collection("users").document(lastUser),
            db.collection("posts").document(firstPost)
        )
        // Propagate errors instead of defaulting to false so network/quota glitches never trigger 1,000+ filterMissing reads.
        // Return true if any marker exists so deleting a sample post/announcement doesn't re-seed everything on startup.
        checks.map { ref ->
            async { ref.get().await().exists() }
        }.awaitAll().any { it }
    }

    private suspend fun <T> filterMissing(items: List<Pair<T, DocumentReference>>): List<T> =
        coroutineScope {
            val missing = mutableListOf<T>()
            for (chunk in items.chunked(50)) {
                val results = chunk.map { (item, ref) ->
                    async {
                        val exists = runCatching { ref.get().await().exists() }.getOrDefault(false)
                        if (!exists) item else null
                    }
                }.awaitAll()
                results.forEach { if (it != null) missing += it }
            }
            missing
        }
}

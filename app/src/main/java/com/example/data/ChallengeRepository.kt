package com.example.data

import com.example.model.ChallengeCodeEntry
import com.example.model.ChallengeDifficulty
import com.example.model.ChallengeMessage
import com.example.model.ChallengeRoom
import com.example.model.ChallengeRoomMode
import com.example.model.ChallengeRoomStatus
import com.example.model.ModerationSourceLocation
import com.example.model.NotificationType
import com.example.model.UserProfile
import com.example.moderation.ImageModerationEngine
import com.example.moderation.ImageSafetyDecision
import com.example.moderation.GeminiModerationService
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random

class ChallengeRepository(
    private val db: FirebaseFirestore,
    private val moderationRepo: ModerationRepository,
    private val auth: FirebaseAuth = Firebase.auth
) {
    companion object {
        private val lastSpeakerStateByRoom = ConcurrentHashMap<String, Pair<String, Long>>()
    }

    fun moderation(): ModerationRepository = moderationRepo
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
        val ex = firestoreError ?: (error as? Exception)
        if (ex != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(ex, operationType, path)
        }
        throw error
    }

    fun observeMyChallengeRooms(): Flow<List<ChallengeRoom>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("challenge_rooms")
                .whereArrayContains("speakerIds", uid)
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(15)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull {
                        it.toObject(ChallengeRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.filter { uid !in it.kickedIds }
                }
                .handleStreamErrors(OperationType.LIST, "challenge_rooms", uid)
        )
    }

    fun observePublicChallengeRooms(): Flow<List<ChallengeRoom>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("challenge_rooms")
                .whereEqualTo("publicInvite", true)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(15)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull {
                        it.toObject(ChallengeRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.filter { it.status == ChallengeRoomStatus.ACTIVE.name && uid !in it.kickedIds }
                }
                .handleStreamErrors(OperationType.LIST, "challenge_rooms", uid)
        )
    }

    fun observeAllChallengeRoomsAdmin(limitCount: Long = 20L): Flow<List<ChallengeRoom>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("challenge_rooms")
                .limit(limitCount.coerceIn(1L, 50L))
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull {
                        it.toObject(ChallengeRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.sortedByDescending { it.updatedAt ?: it.createdAt ?: com.google.firebase.Timestamp(0, 0) }
                }
                .handleStreamErrors(OperationType.LIST, "challenge_rooms", uid)
        )
    }

    fun observeChallengeRoom(roomId: String): Flow<ChallengeRoom?> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("challenge_rooms")
                .document(roomId)
                .snapshots()
                .map { doc ->
                    if (!doc.exists()) null
                    else doc.toObject(ChallengeRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleStreamErrors(OperationType.GET, "challenge_rooms/$roomId", uid)
        )
    }

    fun observeChallengeMessages(roomId: String, limitCount: Long = 35L): Flow<List<ChallengeMessage>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("challenge_rooms")
                .document(roomId)
                .collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limitToLast(limitCount.coerceIn(1L, 80L))
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull {
                        it.toObject(ChallengeMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                }
                .handleStreamErrors(OperationType.LIST, "challenge_rooms/$roomId/messages", uid)
        )
    }

    private suspend fun generateUniqueInviteCode(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        repeat(6) {
            val code = buildString {
                repeat(6) {
                    append(alphabet[Random.nextInt(alphabet.length)])
                }
            }
            val existing = runCatching {
                db.collection("challenge_codes").document(code).get().await()
            }.getOrNull()
            if (existing == null || !existing.exists()) {
                return code
            }
        }
        return "DZ" + UUID.randomUUID().toString().replace("-", "").take(6).uppercase()
    }

    suspend fun createChallengeRoom(
        host: UserProfile,
        title: String,
        subject: String,
        description: String,
        topicImageBase64: String,
        mode: ChallengeRoomMode,
        allowSpectators: Boolean = true,
        difficulty: String = ChallengeDifficulty.MEDIUM.name,
        rewardPoints: Long = 20L
    ): Result<ChallengeRoom> {
        val roomId = UUID.randomUUID().toString()
        val path = "challenge_rooms/$roomId"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(120)
            val cleanSubject = subject.trim().ifBlank { "مراجعة عامة" }.take(60)
            val cleanDesc = description.trim().take(500)
            val cleanImage = topicImageBase64.trim()

            if (cleanTitle.length < 2) {
                return Result.failure(IllegalArgumentException("أدخل عنوان التحدي أو التمرين (حرفان على الأقل)"))
            }
            if (cleanImage.length > 220_000) {
                return Result.failure(IllegalArgumentException("حجم صورة الموضوع كبير جداً، اختر صورة أصغر"))
            }

            if (cleanImage.isNotBlank()) {
                val safety = withContext(Dispatchers.Default) {
                    ImageModerationEngine.analyzeBase64(cleanImage)
                }
                if (safety.decision == ImageSafetyDecision.UNSAFE) {
                    return Result.failure(IllegalStateException(safety.reasonAr))
                }
            }

            val textGate = moderationRepo.evaluateAndEnforce(
                sender = host,
                sourceLocation = ModerationSourceLocation.CHALLENGE,
                targetParentId = roomId,
                textContent = "$cleanTitle\n$cleanDesc"
            )
            when (textGate) {
                is ModerationGateOutcome.Rejected -> return Result.failure(IllegalStateException(textGate.reasonAr))
                is ModerationGateOutcome.QueuedForReview -> return Result.failure(IllegalStateException("يحتوي النص على عبارات غير مسموحة في عناوين الغرف"))
                ModerationGateOutcome.Approved -> Unit
            }

            val inviteCode = generateUniqueInviteCode()
            val isPublic = mode == ChallengeRoomMode.PUBLIC_CALL
            val cleanDifficulty = ChallengeDifficulty.entries.firstOrNull { it.name == difficulty }?.name
                ?: ChallengeDifficulty.MEDIUM.name
            val cleanReward = rewardPoints.coerceIn(5L, 100L)
            val nowMs = System.currentTimeMillis()
            val batch = db.batch()

            val roomRef = db.collection("challenge_rooms").document(roomId)
            val roomPayload = hashMapOf<String, Any>(
                "hostId" to uid,
                "hostName" to host.fullName.ifBlank { "تلميذ MIMO" },
                "hostAvatarBase64" to host.avatarBase64.take(24_000),
                "hostVerifiedTeacher" to host.verifiedTeacher,
                "title" to cleanTitle,
                "subject" to cleanSubject,
                "cohortKey" to host.cohortKey.take(80),
                "description" to cleanDesc,
                "topicImageBase64" to cleanImage,
                "inviteCode" to inviteCode,
                "mode" to mode.name,
                "publicInvite" to isPublic,
                "allowSpectators" to allowSpectators,
                "status" to ChallengeRoomStatus.ACTIVE.name,
                "difficulty" to cleanDifficulty,
                "rewardPoints" to cleanReward,
                "micLockedAll" to false,
                "activeSpeakerUid" to "",
                "activeSpeakerName" to "",
                "speakerIds" to listOf(uid),
                "viewerIds" to emptyList<String>(),
                "requestSpeakerIds" to emptyList<String>(),
                "mutedSpeakerIds" to emptyList<String>(),
                "kickedIds" to emptyList<String>(),
                "participantNames" to mapOf(uid to host.fullName.ifBlank { "تلميذ" }),
                "participantVerified" to mapOf(uid to host.verifiedTeacher),
                "scoreboard" to emptyMap<String, Long>(),
                "activeQuestion" to "",
                "quizOptions" to emptyList<String>(),
                "correctOptionIndex" to -1L,
                "quizAnswers" to emptyMap<String, Long>(),
                "roundEndsAtMs" to 0L,
                "roundNumber" to 0L,
                "broadcastSentAtMs" to if (isPublic) nowMs else 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.set(roomRef, roomPayload)

            val codeRef = db.collection("challenge_codes").document(inviteCode)
            batch.set(
                codeRef,
                mapOf(
                    "inviteCode" to inviteCode,
                    "roomId" to roomId,
                    "hostId" to uid,
                    "hostName" to host.fullName.ifBlank { "تلميذ MIMO" },
                    "title" to cleanTitle,
                    "subject" to cleanSubject,
                    "status" to ChallengeRoomStatus.ACTIVE.name,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            if (cleanImage.isNotBlank()) {
                val mirrorId = "img_${UUID.randomUUID()}"
                batch.set(
                    db.collection("uploaded_images").document(mirrorId),
                    mapOf(
                        "uploaderId" to uid,
                        "uploaderName" to host.fullName,
                        "sourceType" to "CHALLENGE",
                        "sourceId" to roomId,
                        "parentId" to inviteCode,
                        "caption" to cleanTitle.take(200),
                        "imageBase64" to cleanImage,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()

            if (isPublic) {
                sendPublicChallengeNotifications(
                    host = host,
                    roomId = roomId,
                    title = cleanTitle,
                    subject = cleanSubject
                )
            }

            Result.success(
                ChallengeRoom(
                    id = roomId,
                    hostId = uid,
                    hostName = host.fullName.ifBlank { "تلميذ MIMO" },
                    hostAvatarBase64 = host.avatarBase64.take(24_000),
                    hostVerifiedTeacher = host.verifiedTeacher,
                    title = cleanTitle,
                    subject = cleanSubject,
                    cohortKey = host.cohortKey,
                    description = cleanDesc,
                    topicImageBase64 = cleanImage,
                    inviteCode = inviteCode,
                    mode = mode.name,
                    publicInvite = isPublic,
                    allowSpectators = allowSpectators,
                    status = ChallengeRoomStatus.ACTIVE.name,
                    difficulty = cleanDifficulty,
                    rewardPoints = cleanReward,
                    speakerIds = listOf(uid),
                    participantNames = mapOf(uid to host.fullName),
                    participantVerified = mapOf(uid to host.verifiedTeacher),
                    broadcastSentAtMs = if (isPublic) nowMs else 0L
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun sendPublicChallengeNotifications(
        host: UserProfile,
        roomId: String,
        title: String,
        subject: String
    ) {
        runCatching {
            val snap = db.collection("users")
                .orderBy("lastActiveAtMs", Query.Direction.DESCENDING)
                .limit(10)
                .get()
                .await()

            val targets = snap.documents
                .mapNotNull { it.getString("uid") }
                .filter { it.isNotBlank() && it != host.uid && !it.startsWith("dz_comm_") }
                .distinct()
                .take(8)

            if (targets.isEmpty()) return

            val batch = db.batch()
            val message = "${host.fullName} يدعوك لحل تمرين ($subject): $title"
            targets.forEach { targetUid ->
                val notifRef = db.collection("users").document(targetUid)
                    .collection("notifications").document(UUID.randomUUID().toString())
                val payload = hashMapOf<String, Any>(
                    "targetUserId" to targetUid,
                    "actorId" to host.uid,
                    "actorName" to host.fullName.ifBlank { "تلميذ" },
                    "type" to NotificationType.CHALLENGE_INVITE.name,
                    "message" to message.take(300),
                    "referenceId" to roomId,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                if (host.avatarBase64.isNotBlank() && host.avatarBase64.length <= 24_000) {
                    payload["actorAvatarBase64"] = host.avatarBase64
                }
                batch.set(notifRef, payload)
            }
            batch.commit().await()
        }
    }

    suspend fun joinChallengeByCode(rawCode: String, user: UserProfile): Result<ChallengeRoom> {
        val code = rawCode.trim().uppercase().removePrefix("#").replace(Regex("[^A-Z0-9]"), "")
        if (code.length < 4 || code.length > 16) {
            return Result.failure(IllegalArgumentException("أدخل رمز دعوة صحيحاً (مثال: K8M4P2)"))
        }
        return try {
            val uid = requireUserId()
            val codeSnap = db.collection("challenge_codes").document(code).get().await()
            if (!codeSnap.exists()) {
                return Result.failure(IllegalStateException("لم يتم العثور على تحدي بهذا الرمز: $code"))
            }
            val codeEntry = codeSnap.toObject(ChallengeCodeEntry::class.java)
                ?: return Result.failure(IllegalStateException("بيانات رمز الدعوة غير صالحة"))

            if (codeEntry.status != ChallengeRoomStatus.ACTIVE.name) {
                return Result.failure(IllegalStateException("تم إيقاف هذه الغرفة من طرف صاحبها"))
            }

            val roomSnap = db.collection("challenge_rooms").document(codeEntry.roomId).get().await()
            if (!roomSnap.exists()) {
                return Result.failure(IllegalStateException("هذه الغرفة لم تعد متاحة"))
            }
            val room = roomSnap.toObject(ChallengeRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("تعذر قراءة بيانات الغرفة"))

            if (uid in room.kickedIds) {
                return Result.failure(IllegalStateException("لا يمكنك دخول هذه الغرفة لأن صاحبها قام بطردك"))
            }
            if (room.status != ChallengeRoomStatus.ACTIVE.name) {
                return Result.failure(IllegalStateException("تم إيقاف هذه الغرفة من طرف صاحبها"))
            }
            if (uid in room.speakerIds) {
                return Result.success(room)
            }
            if (room.speakerIds.size >= 12) {
                return Result.failure(IllegalStateException("وصلت الغرفة إلى الحد الأقصى من المشاركين"))
            }

            val updatedNames = room.participantNames.toMutableMap().apply {
                put(uid, user.fullName.ifBlank { "تلميذ" })
            }
            val updatedVerified = room.participantVerified.toMutableMap().apply {
                put(uid, user.verifiedTeacher)
            }

            db.collection("challenge_rooms").document(room.id)
                .update(
                    mapOf(
                        "speakerIds" to (room.speakerIds + uid).distinct(),
                        "participantNames" to updatedNames,
                        "participantVerified" to updatedVerified,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()

            Result.success(room.copy(speakerIds = (room.speakerIds + uid).distinct()))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "challenge_codes/$code")
            Result.failure(e)
        }
    }

    suspend fun joinPublicChallenge(
        roomId: String,
        user: UserProfile,
        asSpeaker: Boolean
    ): Result<ChallengeRoom> {
        return try {
            val uid = requireUserId()
            val roomSnap = db.collection("challenge_rooms").document(roomId).get().await()
            val room = roomSnap.toObject(ChallengeRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("الغرفة غير موجودة"))

            if (uid in room.kickedIds) {
                return Result.failure(IllegalStateException("تم طردك من هذه الغرفة من طرف صاحبها"))
            }
            if (room.status != ChallengeRoomStatus.ACTIVE.name) {
                return Result.failure(IllegalStateException("هذه الغرفة متوقفة حالياً"))
            }
            if (uid in room.speakerIds) {
                return Result.success(room)
            }

            val updatedNames = room.participantNames.toMutableMap().apply {
                put(uid, user.fullName.ifBlank { "تلميذ" })
            }
            val updatedVerified = room.participantVerified.toMutableMap().apply {
                put(uid, user.verifiedTeacher)
            }

            val joinSpeakerDirectly = asSpeaker && room.publicInvite && room.speakerIds.size < 8
            if (joinSpeakerDirectly) {
                val nextSpeakers = (room.speakerIds + uid).distinct()
                val nextViewers = room.viewerIds.filterNot { it == uid }
                val nextReqs = room.requestSpeakerIds.filterNot { it == uid }
                db.collection("challenge_rooms").document(roomId)
                    .update(
                        mapOf(
                            "speakerIds" to nextSpeakers,
                            "viewerIds" to nextViewers,
                            "requestSpeakerIds" to nextReqs,
                            "participantNames" to updatedNames,
                            "participantVerified" to updatedVerified,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    .await()
                Result.success(room.copy(speakerIds = nextSpeakers, viewerIds = nextViewers))
            } else {
                if (uid in room.viewerIds) {
                    return Result.success(room)
                }
                if (!room.allowSpectators) {
                    return Result.failure(IllegalStateException("المشاهدة غير مفعلة لهذه الغرفة"))
                }
                val nextViewers = (room.viewerIds + uid).distinct()
                db.collection("challenge_rooms").document(roomId)
                    .update(
                        mapOf(
                            "viewerIds" to nextViewers,
                            "participantNames" to updatedNames,
                            "participantVerified" to updatedVerified,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    .await()
                Result.success(room.copy(viewerIds = nextViewers))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "challenge_rooms/$roomId")
            Result.failure(e)
        }
    }

    suspend fun requestToSpeak(room: ChallengeRoom, user: UserProfile): Result<Unit> {
        return try {
            val uid = requireUserId()
            if (uid in room.speakerIds) return Result.success(Unit)
            if (uid in room.requestSpeakerIds) return Result.success(Unit)
            val nextReqs = (room.requestSpeakerIds + uid).distinct()
            val updatedNames = room.participantNames.toMutableMap().apply {
                put(uid, user.fullName.ifBlank { "تلميذ" })
            }
            val updatedVerified = room.participantVerified.toMutableMap().apply {
                put(uid, user.verifiedTeacher)
            }
            db.collection("challenge_rooms").document(room.id)
                .update(
                    mapOf(
                        "requestSpeakerIds" to nextReqs,
                        "participantNames" to updatedNames,
                        "participantVerified" to updatedVerified,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "challenge_rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun cancelSpeakRequest(room: ChallengeRoom): Result<Unit> {
        return try {
            val uid = requireUserId()
            if (uid !in room.requestSpeakerIds) return Result.success(Unit)
            val nextReqs = room.requestSpeakerIds.filterNot { it == uid }
            db.collection("challenge_rooms").document(room.id)
                .update(
                    mapOf(
                        "requestSpeakerIds" to nextReqs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "challenge_rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun approveSpeakerRequest(room: ChallengeRoom, targetUid: String): Result<Unit> {
        return try {
            requireUserId()
            if (room.speakerIds.size >= 12) {
                return Result.failure(IllegalStateException("اكتمل عدد المتحدثين على المنصة (12)"))
            }
            val nextSpeakers = (room.speakerIds + targetUid).distinct()
            val nextViewers = room.viewerIds.filterNot { it == targetUid }
            val nextReqs = room.requestSpeakerIds.filterNot { it == targetUid }
            db.collection("challenge_rooms").document(room.id)
                .update(
                    mapOf(
                        "speakerIds" to nextSpeakers,
                        "viewerIds" to nextViewers,
                        "requestSpeakerIds" to nextReqs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "challenge_rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun rejectSpeakRequest(room: ChallengeRoom, targetUid: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("challenge_rooms").document(room.id)
                .update(
                    mapOf(
                        "requestSpeakerIds" to room.requestSpeakerIds.filterNot { it == targetUid },
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "challenge_rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun demoteSpeakerToViewer(room: ChallengeRoom, targetUid: String): Result<Unit> {
        return try {
            requireUserId()
            if (targetUid == room.hostId) return Result.failure(IllegalArgumentException("لا يمكن إنزال صاحب الغرفة"))
            val nextSpeakers = room.speakerIds.filterNot { it == targetUid }
            val nextViewers = (room.viewerIds + targetUid).distinct()
            val nextMuted = room.mutedSpeakerIds.filterNot { it == targetUid }
            db.collection("challenge_rooms").document(room.id)
                .update(
                    mapOf(
                        "speakerIds" to nextSpeakers,
                        "viewerIds" to nextViewers,
                        "mutedSpeakerIds" to nextMuted,
                        "activeSpeakerUid" to if (room.activeSpeakerUid == targetUid) "" else room.activeSpeakerUid,
                        "activeSpeakerName" to if (room.activeSpeakerUid == targetUid) "" else room.activeSpeakerName,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "challenge_rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun kickParticipant(room: ChallengeRoom, targetUid: String): Result<Unit> {
        return try {
            requireUserId()
            if (targetUid == room.hostId) return Result.failure(IllegalArgumentException("لا يمكن طرد صاحب الغرفة"))
            db.collection("challenge_rooms").document(room.id)
                .update(
                    mapOf(
                        "speakerIds" to room.speakerIds.filterNot { it == targetUid },
                        "viewerIds" to room.viewerIds.filterNot { it == targetUid },
                        "requestSpeakerIds" to room.requestSpeakerIds.filterNot { it == targetUid },
                        "mutedSpeakerIds" to room.mutedSpeakerIds.filterNot { it == targetUid },
                        "kickedIds" to (room.kickedIds + targetUid).distinct(),
                        "activeSpeakerUid" to if (room.activeSpeakerUid == targetUid) "" else room.activeSpeakerUid,
                        "activeSpeakerName" to if (room.activeSpeakerUid == targetUid) "" else room.activeSpeakerName,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "challenge_rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun toggleGlobalMicLock(room: ChallengeRoom, lockAll: Boolean): Result<Unit> {
        return try {
            requireUserId()
            val updates = hashMapOf<String, Any>(
                "micLockedAll" to lockAll,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (lockAll) {
                updates["activeSpeakerUid"] = ""
                updates["activeSpeakerName"] = ""
            }
            db.collection("challenge_rooms").document(room.id).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "challenge_rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun toggleSpeakerMicMute(room: ChallengeRoom, targetUid: String, mute: Boolean): Result<Unit> {
        return try {
            requireUserId()
            if (targetUid == room.hostId) return Result.failure(IllegalArgumentException("لا يمكن قفل مايك صاحب الغرفة"))
            val nextMuted = if (mute) {
                (room.mutedSpeakerIds + targetUid).distinct()
            } else {
                room.mutedSpeakerIds.filterNot { it == targetUid }
            }
            val updates = hashMapOf<String, Any>(
                "mutedSpeakerIds" to nextMuted,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (mute && room.activeSpeakerUid == targetUid) {
                updates["activeSpeakerUid"] = ""
                updates["activeSpeakerName"] = ""
            }
            db.collection("challenge_rooms").document(room.id).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "challenge_rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun setRoomStatus(room: ChallengeRoom, active: Boolean): Result<Unit> {
        return try {
            requireUserId()
            val nextStatus = if (active) ChallengeRoomStatus.ACTIVE.name else ChallengeRoomStatus.STOPPED.name
            val batch = db.batch()
            val roomUpdates = hashMapOf<String, Any>(
                "status" to nextStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!active) {
                roomUpdates["activeSpeakerUid"] = ""
                roomUpdates["activeSpeakerName"] = ""
            }
            batch.update(db.collection("challenge_rooms").document(room.id), roomUpdates)
            batch.update(
                db.collection("challenge_codes").document(room.inviteCode),
                mapOf("status" to nextStatus)
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "challenge_rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun broadcastPublicCall(room: ChallengeRoom, host: UserProfile): Result<Unit> {
        return try {
            requireUserId()
            db.collection("challenge_rooms").document(room.id)
                .update(
                    mapOf(
                        "mode" to ChallengeRoomMode.PUBLIC_CALL.name,
                        "publicInvite" to true,
                        "status" to ChallengeRoomStatus.ACTIVE.name,
                        "broadcastSentAtMs" to System.currentTimeMillis(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            db.collection("challenge_codes").document(room.inviteCode)
                .update(mapOf("status" to ChallengeRoomStatus.ACTIVE.name))
                .await()
            sendPublicChallengeNotifications(
                host = host,
                roomId = room.id,
                title = room.title,
                subject = room.subject
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "challenge_rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun updateTopicImage(room: ChallengeRoom, host: UserProfile, imageBase64: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            val cleanImage = imageBase64.trim()
            if (cleanImage.length > 220_000) {
                return Result.failure(IllegalArgumentException("حجم الصورة كبير جداً"))
            }
            if (cleanImage.isNotBlank()) {
                val safety = withContext(Dispatchers.Default) {
                    ImageModerationEngine.analyzeBase64(cleanImage)
                }
                if (safety.decision == ImageSafetyDecision.UNSAFE) {
                    return Result.failure(IllegalStateException(safety.reasonAr))
                }
                val aiVerdict = GeminiModerationService.moderateImageBase64(
                    imageBase64 = cleanImage,
                    caption = room.title,
                    contextLabel = "صورة موضوع تحدي صوتي"
                )
                if (!aiVerdict.isServiceFailure && !aiVerdict.safe) {
                    return Result.failure(
                        IllegalStateException("تم رفض الصورة بواسطة الرقابة الذكية: ${aiVerdict.reason}")
                    )
                }
            }
            db.collection("challenge_rooms").document(room.id)
                .update(
                    mapOf(
                        "topicImageBase64" to cleanImage,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            if (cleanImage.isNotBlank()) {
                runCatching {
                    db.collection("uploaded_images").document("img_${UUID.randomUUID()}")
                        .set(
                            mapOf(
                                "uploaderId" to uid,
                                "uploaderName" to host.fullName,
                                "sourceType" to "CHALLENGE",
                                "sourceId" to room.id,
                                "parentId" to room.inviteCode,
                                "caption" to room.title.take(200),
                                "imageBase64" to cleanImage,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        )
                        .await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "challenge_rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun deleteChallengeRoom(room: ChallengeRoom): Result<Unit> {
        return try {
            requireUserId()
            val batch = db.batch()
            batch.delete(db.collection("challenge_rooms").document(room.id))
            batch.delete(db.collection("challenge_codes").document(room.inviteCode))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "challenge_rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun leaveChallengeRoom(room: ChallengeRoom): Result<Unit> {
        return try {
            val uid = requireUserId()
            if (uid == room.hostId) return Result.success(Unit)
            val updates = hashMapOf<String, Any>(
                "speakerIds" to room.speakerIds.filterNot { it == uid },
                "viewerIds" to room.viewerIds.filterNot { it == uid },
                "requestSpeakerIds" to room.requestSpeakerIds.filterNot { it == uid },
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (room.activeSpeakerUid == uid) {
                updates["activeSpeakerUid"] = ""
                updates["activeSpeakerName"] = ""
            }
            db.collection("challenge_rooms").document(room.id).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "challenge_rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun updateActiveSpeaker(roomId: String, speaking: Boolean, speakerName: String) {
        if (roomId.isBlank()) return
        runCatching {
            val uid = auth.currentUser?.uid ?: return
            val targetUid = if (speaking) uid else ""
            val prev = lastSpeakerStateByRoom[roomId]
            val nowMs = System.currentTimeMillis()
            if (prev != null && prev.first == targetUid && (nowMs - prev.second) < 60_000L) {
                return
            }
            if (!speaking && prev == null) {
                return
            }
            db.collection("challenge_rooms").document(roomId)
                .update(
                    mapOf(
                        "activeSpeakerUid" to targetUid,
                        "activeSpeakerName" to if (speaking) speakerName.take(90) else "",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            lastSpeakerStateByRoom[roomId] = targetUid to nowMs
        }
    }

    suspend fun sendChallengeMessage(
        room: ChallengeRoom,
        author: UserProfile,
        content: String,
        imageBase64: String = "",
        audioBase64: String = "",
        audioDurationSec: Long = 0L,
        replyToId: String = "",
        replyToAuthorName: String = "",
        replyToPreview: String = ""
    ): Result<String> {
        val msgId = UUID.randomUUID().toString()
        val path = "challenge_rooms/${room.id}/messages/$msgId"
        return try {
            val uid = requireUserId()
            val cleanText = content.trim().take(2500)
            val cleanImg = imageBase64.trim()
            val cleanAudio = audioBase64.trim()

            if (cleanText.isEmpty() && cleanImg.isEmpty() && cleanAudio.isEmpty()) {
                return Result.failure(IllegalArgumentException("أدخل تعليقاً أو مقطعاً صوتياً"))
            }
            if (room.status != ChallengeRoomStatus.ACTIVE.name) {
                return Result.failure(IllegalStateException("الغرفة متوقفة حالياً"))
            }
            if (uid !in room.speakerIds) {
                return Result.failure(IllegalStateException("أنت في وضع المشاهدة؛ اطلب الصعود للمشاركة"))
            }
            if (cleanAudio.isNotEmpty() && (room.micLockedAll || uid in room.mutedSpeakerIds)) {
                return Result.failure(IllegalStateException("المايك مقفول من طرف صاحب الغرفة"))
            }
            if (cleanImg.length > 220_000) {
                return Result.failure(IllegalArgumentException("حجم الصورة كبير جداً"))
            }
            if (cleanAudio.length > 180_000) {
                return Result.failure(IllegalArgumentException("حجم المقطع الصوتي كبير جداً"))
            }

            val gate = moderationRepo.evaluateAndEnforce(
                sender = author,
                sourceLocation = ModerationSourceLocation.CHALLENGE,
                targetParentId = room.id,
                textContent = cleanText,
                imageBase64 = cleanImg,
                replyToId = replyToId,
                replyToAuthorName = replyToAuthorName,
                replyToPreview = replyToPreview
            )
            when (gate) {
                is ModerationGateOutcome.Rejected -> return Result.failure(IllegalStateException(gate.reasonAr))
                is ModerationGateOutcome.QueuedForReview -> return Result.failure(QueuedForModerationNotice(gate.noticeAr))
                ModerationGateOutcome.Approved -> Unit
            }

            val payload = hashMapOf<String, Any>(
                "roomId" to room.id,
                "authorId" to uid,
                "authorName" to author.fullName.ifBlank { "تلميذ" },
                "authorVerifiedTeacher" to author.verifiedTeacher,
                "content" to cleanText,
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (cleanImg.isNotBlank()) payload["imageBase64"] = cleanImg
            if (cleanAudio.isNotBlank()) {
                payload["audioBase64"] = cleanAudio
                payload["audioDurationSec"] = audioDurationSec.coerceIn(1L, 60L)
            }
            if (replyToId.isNotBlank()) payload["replyToId"] = replyToId.take(128)
            if (replyToAuthorName.isNotBlank()) payload["replyToAuthorName"] = replyToAuthorName.take(90)
            if (replyToPreview.isNotBlank()) payload["replyToPreview"] = replyToPreview.take(180)

            db.collection("challenge_rooms").document(room.id)
                .collection("messages").document(msgId)
                .set(payload)
                .await()

            if (cleanImg.isNotBlank()) {
                runCatching {
                    db.collection("uploaded_images").document("img_${UUID.randomUUID()}")
                        .set(
                            mapOf(
                                "uploaderId" to uid,
                                "uploaderName" to author.fullName,
                                "sourceType" to "CHALLENGE",
                                "sourceId" to msgId,
                                "parentId" to room.id,
                                "caption" to cleanText.take(200),
                                "imageBase64" to cleanImg,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        )
                        .await()
                }
            }

            Result.success(msgId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleChallengeMessageReaction(
        roomId: String,
        message: ChallengeMessage,
        emoji: String
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val next = message.reactions.toMutableMap()
            if (next[uid] == emoji) next.remove(uid) else next[uid] = emoji
            db.collection("challenge_rooms").document(roomId)
                .collection("messages").document(message.id)
                .update("reactions", next)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "challenge_rooms/$roomId/messages/${message.id}")
            Result.failure(e)
        }
    }

    suspend fun launchQuizRound(
        room: ChallengeRoom,
        host: UserProfile,
        question: String,
        options: List<String>,
        correctOptionIndex: Int,
        durationSec: Long = 60L
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            if (uid != room.hostId) {
                return Result.failure(IllegalStateException("فقط صاحب الغرفة يمكنه طرح جولة مسابقة"))
            }
            val cleanQ = question.trim().take(240)
            val cleanOpts = options.map { it.trim().take(90) }.filter { it.isNotBlank() }.take(4)
            if (cleanQ.length < 3 || cleanOpts.size < 2) {
                return Result.failure(IllegalArgumentException("أدخل نص السؤال وخيارين على الأقل"))
            }

            val textGate = moderationRepo.evaluateAndEnforce(
                sender = host,
                sourceLocation = ModerationSourceLocation.CHALLENGE,
                targetParentId = room.id,
                textContent = cleanQ + "\n" + cleanOpts.joinToString("\n")
            )
            when (textGate) {
                is ModerationGateOutcome.Rejected -> return Result.failure(IllegalStateException(textGate.reasonAr))
                is ModerationGateOutcome.QueuedForReview -> return Result.failure(IllegalStateException("يحتوي السؤال على عبارات غير مسموحة"))
                ModerationGateOutcome.Approved -> Unit
            }

            val validCorrect = if (correctOptionIndex in cleanOpts.indices) correctOptionIndex.toLong() else -1L
            val endsAt = System.currentTimeMillis() + durationSec.coerceIn(15L, 180L) * 1000L

            db.collection("challenge_rooms").document(room.id)
                .update(
                    mapOf(
                        "activeQuestion" to cleanQ,
                        "quizOptions" to cleanOpts,
                        "correctOptionIndex" to validCorrect,
                        "quizAnswers" to emptyMap<String, Long>(),
                        "roundEndsAtMs" to endsAt,
                        "roundNumber" to (room.roundNumber + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "challenge_rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun submitQuizAnswer(
        room: ChallengeRoom,
        optionIndex: Int,
        user: UserProfile
    ): Result<Boolean> {
        return try {
            val uid = requireUserId()
            if (room.status != ChallengeRoomStatus.ACTIVE.name) {
                return Result.failure(IllegalStateException("الغرفة متوقفة حالياً"))
            }
            if (!room.hasActiveQuiz() || optionIndex !in room.quizOptions.indices) {
                return Result.failure(IllegalArgumentException("لا يوجد سؤال نشط أو الخيار غير صالح"))
            }
            if (uid in room.quizAnswers) {
                return Result.failure(IllegalStateException("لقد أجبت عن هذه الجولة بالفعل"))
            }
            if (room.roundEndsAtMs > 0L && System.currentTimeMillis() > room.roundEndsAtMs + 4_000L) {
                return Result.failure(IllegalStateException("انتهى الوقت المحدد لهذه الجولة!"))
            }

            val isCorrect = room.correctOptionIndex >= 0 && optionIndex.toLong() == room.correctOptionIndex
            val earned = when {
                isCorrect -> room.rewardPoints.coerceIn(5L, 50L)
                room.correctOptionIndex < 0 -> 5L
                else -> 2L
            }
            val currentScore = room.scoreboard[uid] ?: 0L

            db.collection("challenge_rooms").document(room.id)
                .update(
                    mapOf(
                        "quizAnswers.$uid" to optionIndex.toLong(),
                        "scoreboard.$uid" to (currentScore + earned),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()

            val userXpDelta = if (isCorrect) room.rewardPoints.coerceIn(5L, 25L) else 2L
            runCatching {
                db.collection("users").document(uid)
                    .update("studyPoints", FieldValue.increment(userXpDelta))
                    .await()
            }

            Result.success(isCorrect)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "challenge_rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun awardParticipantPoints(
        room: ChallengeRoom,
        targetUid: String,
        delta: Long
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            if (uid != room.hostId) {
                return Result.failure(IllegalStateException("فقط صاحب الغرفة يمكنه منح النقاط"))
            }
            val cleanDelta = delta.coerceIn(-25L, 50L)
            val nextScore = ((room.scoreboard[targetUid] ?: 0L) + cleanDelta).coerceAtLeast(0L)
            db.collection("challenge_rooms").document(room.id)
                .update(
                    mapOf(
                        "scoreboard.$targetUid" to nextScore,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "challenge_rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun deleteChallengeMessage(roomId: String, msgId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("challenge_rooms").document(roomId)
                .collection("messages").document(msgId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "challenge_rooms/$roomId/messages/$msgId")
            Result.failure(e)
        }
    }
}

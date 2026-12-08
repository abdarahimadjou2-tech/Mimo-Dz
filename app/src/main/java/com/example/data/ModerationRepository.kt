package com.example.data

import android.content.Context
import android.graphics.Bitmap
import com.example.R
import com.example.model.AppealStatus
import com.example.model.DirectConversation
import com.example.model.ModerationConfig
import com.example.model.ModerationContentType
import com.example.model.ModerationDecision
import com.example.model.ModerationLogEntry
import com.example.model.ModerationQueueItem
import com.example.model.ModerationQueueStatus
import com.example.model.ModerationSourceLocation
import com.example.model.UserProfile
import com.example.model.UserWarningStatus
import com.example.moderation.AiModerationVerdict
import com.example.moderation.GeminiModerationService
import com.example.moderation.ImageModerationEngine
import com.example.moderation.ImageSafetyDecision
import com.example.moderation.TextModerationEngine
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

sealed interface ModerationGateOutcome {
    data object Approved : ModerationGateOutcome
    data class QueuedForReview(val noticeAr: String) : ModerationGateOutcome
    data class Rejected(val reasonAr: String) : ModerationGateOutcome
}

class ModerationRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private data class CachedWarningEntry(
        val status: UserWarningStatus?,
        val fetchedAtMs: Long
    )

    private val recentMessagesByUser = ConcurrentHashMap<String, ArrayDeque<String>>()
    private val cachedWarningByUid = ConcurrentHashMap<String, CachedWarningEntry>()
    private val verifiedDmPairs = ConcurrentHashMap<String, Long>()
    private val lastSentAtByUid = ConcurrentHashMap<String, Long>()

    @Volatile
    private var cachedModerationConfig: ModerationConfig? = null

    @Volatile
    private var cachedModerationConfigAtMs: Long = 0L

    companion object {
        const val SLOW_MODE_COOLDOWN_MS = 3_000L
    }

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

    // --- FOLLOWS (FOLLOWERS) & USER BLOCKING ---

    fun observeFollowerIds(): Flow<Set<String>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("follows")
                .whereEqualTo("targetId", uid)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { it.getString("followerId") }.toSet()
                }
                .handleStreamErrors(OperationType.LIST, "follows", uid)
        )
    }

    fun observeBlockedByMeIds(): Flow<Set<String>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("blocked_users")
                .whereEqualTo("blockerId", uid)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { it.getString("blockedId") }.toSet()
                }
                .handleStreamErrors(OperationType.LIST, "blocked_users", uid)
        )
    }

    fun observeBlockedMeIds(): Flow<Set<String>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("blocked_users")
                .whereEqualTo("blockedId", uid)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { it.getString("blockerId") }.toSet()
                }
                .handleStreamErrors(OperationType.LIST, "blocked_users", uid)
        )
    }

    suspend fun blockUser(targetUid: String, targetName: String): Result<Unit> {
        var path = "blocked_users"
        return try {
            val uid = requireUserId()
            require(uid != targetUid) { "لا يمكنك حظر نفسك" }
            val blockId = "${uid}_$targetUid"
            path = "blocked_users/$blockId"

            val myFollowRef = db.collection("follows").document("${uid}_$targetUid")
            val followExists = myFollowRef.get().await().exists()

            val batch = db.batch()
            batch.set(
                db.collection("blocked_users").document(blockId),
                mapOf(
                    "blockerId" to uid,
                    "blockedId" to targetUid,
                    "blockedName" to targetName.trim().take(90),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            if (followExists) {
                batch.delete(myFollowRef)
                batch.update(
                    db.collection("users").document(targetUid),
                    mapOf("followersCount" to FieldValue.increment(-1L))
                )
                batch.update(
                    db.collection("users").document(uid),
                    mapOf(
                        "followingCount" to FieldValue.increment(-1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            verifiedDmPairs.remove("${uid}_$targetUid")
            verifiedDmPairs.remove("${targetUid}_$uid")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun unblockUser(targetUid: String): Result<Unit> {
        val path = "blocked_users"
        return try {
            val uid = requireUserId()
            val blockId = "${uid}_$targetUid"
            db.collection("blocked_users").document(blockId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun clearDmPairCache(uidA: String, uidB: String) {
        if (uidA.isNotBlank() && uidB.isNotBlank()) {
            verifiedDmPairs.remove("${uidA}_$uidB")
            verifiedDmPairs.remove("${uidB}_$uidA")
        }
    }

    suspend fun checkMutualFollowAndUnblocked(peerUid: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            if (uid == peerUid) {
                return Result.failure(IllegalArgumentException("لا يمكنك مراسلة نفسك"))
            }
            val nowMs = System.currentTimeMillis()
            val pairKey = "${uid}_$peerUid"
            val cachedAt = verifiedDmPairs[pairKey]
            if (cachedAt != null && (nowMs - cachedAt) < 30_000L) {
                return Result.success(Unit)
            }
            val (bA, bB, f1, f2) = coroutineScope {
                val blockADef = async { db.collection("blocked_users").document("${uid}_$peerUid").get().await() }
                val blockBDef = async { db.collection("blocked_users").document("${peerUid}_$uid").get().await() }
                val follow1Def = async { db.collection("follows").document("${uid}_$peerUid").get().await() }
                val follow2Def = async { db.collection("follows").document("${peerUid}_$uid").get().await() }
                listOf(blockADef.await(), blockBDef.await(), follow1Def.await(), follow2Def.await())
            }
            if (bA.exists() || bB.exists()) {
                verifiedDmPairs.remove(pairKey)
                return Result.failure(
                    IllegalStateException("لا يمكنك إرسال رسالة لوجود حظر بين الحسابين.")
                )
            }
            if (!f1.exists() || !f2.exists()) {
                verifiedDmPairs.remove(pairKey)
                return Result.failure(
                    IllegalStateException("لا يمكنك إرسال رسالة لهذا المستخدم حتى يقوم بمتابعتك أيضاً.")
                )
            }
            verifiedDmPairs[pairKey] = nowMs
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- WARNINGS, PENALTIES & APPEALS ---

    fun observeMyWarningStatus(): Flow<UserWarningStatus?> = flow {
        val uid = requireUserId()
        val path = "user_warnings/$uid"
        emitAll(
            db.collection("user_warnings").document(uid)
                .snapshots()
                .map { snap ->
                    val status = if (snap.exists()) {
                        snap.toObject(
                            UserWarningStatus::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                    cachedWarningByUid[uid] = CachedWarningEntry(status, System.currentTimeMillis())
                    status
                }
                .handleStreamErrors(OperationType.GET, path, uid)
        )
    }

    fun observeModerationConfig(): Flow<ModerationConfig> = flow {
        val uid = requireUserId()
        val path = "app_config/moderation_config"
        emitAll(
            db.collection("app_config").document("moderation_config")
                .snapshots()
                .map { snap ->
                    val cfg = if (snap.exists()) {
                        snap.toObject(
                            ModerationConfig::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: ModerationConfig()
                    } else {
                        ModerationConfig()
                    }
                    cachedModerationConfig = cfg
                    cachedModerationConfigAtMs = System.currentTimeMillis()
                    cfg
                }
                .handleStreamErrors(OperationType.GET, path, uid)
        )
    }

    suspend fun getModerationConfigOnce(): ModerationConfig {
        val nowMs = System.currentTimeMillis()
        val cached = cachedModerationConfig
        if (cached != null && (nowMs - cachedModerationConfigAtMs) < 60_000L) {
            return cached
        }
        return try {
            val snap = db.collection("app_config").document("moderation_config").get().await()
            val loaded = if (snap.exists()) {
                snap.toObject(
                    ModerationConfig::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: ModerationConfig()
            } else {
                ModerationConfig()
            }
            cachedModerationConfig = loaded
            cachedModerationConfigAtMs = System.currentTimeMillis()
            loaded
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            cached ?: ModerationConfig()
        }
    }

    suspend fun submitAppeal(appealText: String): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "user_warnings/${uid ?: "unauthenticated"}"
        return try {
            val currentUid = requireUserId()
            val cleanAppeal = appealText.trim().take(1000)
            require(cleanAppeal.length >= 3) { "يرجى كتابة سبب الاعتراض بوضوح" }

            val warningRef = db.collection("user_warnings").document(currentUid)
            val snap = warningRef.get().await()
            val nowMs = System.currentTimeMillis()
            if (!snap.exists()) {
                warningRef.set(
                    mapOf(
                        "uid" to currentUid,
                        "warningsCount" to 0L,
                        "restrictedUntilMs" to 0L,
                        "suspended" to true,
                        "appealText" to cleanAppeal,
                        "appealStatus" to AppealStatus.PENDING.name,
                        "appealSubmittedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                warningRef.update(
                    mapOf(
                        "appealText" to cleanAppeal,
                        "appealStatus" to AppealStatus.PENDING.name,
                        "appealSubmittedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- CORE CONTENT MODERATION PIPELINE (100% FREE, NO PAID API) ---

    suspend fun evaluateAndEnforce(
        sender: UserProfile,
        sourceLocation: ModerationSourceLocation,
        targetParentId: String,
        peerUid: String = "",
        textContent: String = "",
        imageBase64: String = "",
        extraImagesBase64: List<String> = emptyList(),
        replyToId: String = "",
        replyToAuthorName: String = "",
        replyToPreview: String = ""
    ): ModerationGateOutcome {
        val uid = requireUserId()
        val nowMs = System.currentTimeMillis()

        // 1 & 2. التحقق السريع المتوازي من العقوبات النشطة وقائمة الكلمات الممنوعة (من الذاكرة المؤقتة أو القاعدة بالتوازي)
        val cachedEntry = cachedWarningByUid[uid]
        val hasFreshWarning = cachedEntry != null && (nowMs - cachedEntry.fetchedAtMs) < 30_000L
        val cachedConfigSnapshot = cachedModerationConfig
        val hasFreshConfig = cachedConfigSnapshot != null && (nowMs - cachedModerationConfigAtMs) < 60_000L

        val (existingWarning, config) = if (hasFreshWarning && hasFreshConfig) {
            cachedEntry!!.status to cachedConfigSnapshot!!
        } else {
            coroutineScope {
                val warningDef = async {
                    if (hasFreshWarning) {
                        cachedEntry!!.status
                    } else {
                        try {
                            db.collection("user_warnings").document(uid).get().await().toObject(
                                UserWarningStatus::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            ).also { fetched ->
                                cachedWarningByUid[uid] = CachedWarningEntry(fetched, System.currentTimeMillis())
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            cachedEntry?.status
                        }
                    }
                }
                val configDef = async {
                    if (hasFreshConfig) {
                        cachedConfigSnapshot!!
                    } else {
                        getModerationConfigOnce()
                    }
                }
                warningDef.await() to configDef.await()
            }
        }

        if (sender.suspended || existingWarning?.suspended == true) {
            return ModerationGateOutcome.Rejected(
                "حسابك معلق حالياً قيد المراجعة الإدارية. يمكنك إرسال اعتراض من شاشة حالة الحساب."
            )
        }
        if (existingWarning != null && existingWarning.restrictedUntilMs > nowMs) {
            val mins = existingWarning.remainingRestrictionMinutes(nowMs)
            return ModerationGateOutcome.Rejected(
                "تم تقييد إرسال الرسائل مؤقتاً لمدة $mins دقيقة بسبب تكرار المخالفات. يمكنك تقديم اعتراض للمراجعة."
            )
        }

        // Slow Mode: منع إرسال أكثر من رسالة/تعليق كل 3 ثوانٍ
        val lastSentAt = lastSentAtByUid[uid] ?: 0L
        val elapsed = nowMs - lastSentAt
        if (lastSentAt > 0L && elapsed < SLOW_MODE_COOLDOWN_MS) {
            val remainSec = ((SLOW_MODE_COOLDOWN_MS - elapsed + 999L) / 1000L).coerceAtLeast(1L)
            return ModerationGateOutcome.Rejected(
                "الوضع البطيء: يرجى الانتظار $remainSec ثانية قبل إرسال رسالة أو تعليق جديد."
            )
        }

        // 3. فحص النص الفوري محلياً (Regex + كلمات محظورة)
        val recent = recentMessagesByUser[uid]?.toList().orEmpty()
        val textResult = TextModerationEngine.evaluate(
            rawText = textContent,
            customBannedWords = config.bannedWords,
            recentMessagesByUser = recent
        )

        if (textResult.decision == ModerationDecision.REJECTED ||
            textResult.decision == ModerationDecision.SEVERE_THREAT
        ) {
            val actionTaken = applyProgressiveStrike(
                uid = uid,
                userName = sender.fullName,
                existingWarning = existingWarning,
                config = config,
                reason = textResult.reasonAr,
                isSevereThreat = textResult.decision == ModerationDecision.SEVERE_THREAT
            )
            writeModerationLog(
                uid = uid,
                userName = sender.fullName,
                contentType = ModerationContentType.TEXT,
                sourceLocation = sourceLocation,
                decision = textResult.decision,
                category = textResult.category.name,
                reason = textResult.reasonAr,
                preview = textContent.take(160),
                severityScore = textResult.severityScore,
                actionTaken = actionTaken
            )
            val politeSuffix = when (actionTaken) {
                "SUSPENDED" -> "\nتم تعليق الحساب مؤقتاً للمراجعة بسبب خطورة أو تكرار المخالفات."
                "RESTRICTED" -> "\nملاحظة: تم تقييد الإرسال مؤقتاً لمدة ${config.restrictionMinutes} دقيقة لتكرار المخالفات."
                else -> "\nتنبيه أولي: يُرجى الالتزام بقواعد الاحترام داخل التطبيق."
            }
            return ModerationGateOutcome.Rejected("${textResult.reasonAr}$politeSuffix")
        }

        // 4. فحص جميع الصور المرفقة محلياً + عبر Gemini AI قبل النشر
        val allImagesToCheck = (listOf(imageBase64) + extraImagesBase64)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
        for (candidateImg in allImagesToCheck) {
            val imageResult = withContext(Dispatchers.IO) {
                ImageModerationEngine.analyzeBase64(candidateImg)
            }
            if (imageResult.decision == ImageSafetyDecision.UNSAFE) {
                val actionTaken = applyProgressiveStrike(
                    uid = uid,
                    userName = sender.fullName,
                    existingWarning = existingWarning,
                    config = config,
                    reason = imageResult.reasonAr,
                    isSevereThreat = false
                )
                writeModerationLog(
                    uid = uid,
                    userName = sender.fullName,
                    contentType = ModerationContentType.IMAGE,
                    sourceLocation = sourceLocation,
                    decision = ModerationDecision.REJECTED,
                    category = "UNSAFE_IMAGE",
                    reason = imageResult.reasonAr,
                    preview = "صورة مرفوضة (${(imageResult.skinRatio * 100).toInt()}%)",
                    severityScore = 8,
                    actionTaken = actionTaken
                )
                return ModerationGateOutcome.Rejected(
                    "${imageResult.reasonAr}\n${imageResult.disclaimerAr}"
                )
            }

            val aiImageVerdict = GeminiModerationService.moderateImageBase64(
                imageBase64 = candidateImg,
                caption = textContent,
                contextLabel = sourceLocation.labelAr
            )
            if (!aiImageVerdict.isServiceFailure) {
                if (!aiImageVerdict.safe) {
                    val actionTaken = applyProgressiveStrike(
                        uid = uid,
                        userName = sender.fullName,
                        existingWarning = existingWarning,
                        config = config,
                        reason = aiImageVerdict.reason,
                        isSevereThreat = false
                    )
                    writeModerationLog(
                        uid = uid,
                        userName = sender.fullName,
                        contentType = ModerationContentType.IMAGE,
                        sourceLocation = sourceLocation,
                        decision = ModerationDecision.REJECTED,
                        category = "GEMINI_AI_IMAGE",
                        reason = aiImageVerdict.reason,
                        preview = "صورة مرفوضة بالذكاء الاصطناعي",
                        severityScore = 8,
                        actionTaken = actionTaken
                    )
                    val strikeNote = if (actionTaken == "SUSPENDED") {
                        "\nتم حظر الحساب تلقائياً لبلوغ الحد الأقصى للمخالفات."
                    } else ""
                    return ModerationGateOutcome.Rejected(
                        "تم رفض الصورة بواسطة الرقابة الذكية: ${aiImageVerdict.reason}$strikeNote"
                    )
                }
            } else if (imageResult.decision == ImageSafetyDecision.UNCERTAIN) {
                enqueueForReview(
                    sender = sender,
                    sourceLocation = sourceLocation,
                    targetParentId = targetParentId,
                    peerUid = peerUid,
                    contentType = ModerationContentType.IMAGE,
                    content = textContent.trim(),
                    imageBase64 = candidateImg,
                    replyToId = replyToId,
                    replyToAuthorName = replyToAuthorName,
                    replyToPreview = replyToPreview,
                    reason = imageResult.reasonAr,
                    category = "UNCERTAIN_IMAGE",
                    severityScore = 3
                )
                writeModerationLog(
                    uid = uid,
                    userName = sender.fullName,
                    contentType = ModerationContentType.IMAGE,
                    sourceLocation = sourceLocation,
                    decision = ModerationDecision.SUSPICIOUS,
                    category = "UNCERTAIN_IMAGE",
                    reason = imageResult.reasonAr,
                    preview = "صورة محوّلة للمراجعة",
                    severityScore = 3,
                    actionTaken = "QUEUED"
                )
                return ModerationGateOutcome.QueuedForReview(
                    "تم إرسال إحدى الصور للمراجعة الإدارية لأنها غير مؤكدة، ولن تظهر للمستلم قبل الموافقة."
                )
            }
        }

        // 5. إذا كان النص مشكوكاً فيه (بدون معاقبة تلقائية) يُرسل لطابور المراجعة
        if (textResult.decision == ModerationDecision.SUSPICIOUS) {
            enqueueForReview(
                sender = sender,
                sourceLocation = sourceLocation,
                targetParentId = targetParentId,
                peerUid = peerUid,
                contentType = ModerationContentType.TEXT,
                content = textContent.trim(),
                imageBase64 = imageBase64,
                replyToId = replyToId,
                replyToAuthorName = replyToAuthorName,
                replyToPreview = replyToPreview,
                reason = textResult.reasonAr,
                category = textResult.category.name,
                severityScore = textResult.severityScore
            )
            writeModerationLog(
                uid = uid,
                userName = sender.fullName,
                contentType = ModerationContentType.TEXT,
                sourceLocation = sourceLocation,
                decision = ModerationDecision.SUSPICIOUS,
                category = textResult.category.name,
                reason = textResult.reasonAr,
                preview = textContent.take(160),
                severityScore = textResult.severityScore,
                actionTaken = "QUEUED"
            )
            return ModerationGateOutcome.QueuedForReview(textResult.reasonAr)
        }

        // 6. سليم: تسجيل في ذاكرة منع التكرار والوضع البطيء
        if (textContent.isNotBlank()) {
            val deque = recentMessagesByUser.getOrPut(uid) { ArrayDeque() }
            synchronized(deque) {
                deque.addLast(textContent.trim())
                while (deque.size > 6) deque.removeFirst()
            }
        }
        lastSentAtByUid[uid] = System.currentTimeMillis()
        return ModerationGateOutcome.Approved
    }

    suspend fun moderateTextAsyncWithGemini(
        sender: UserProfile,
        sourceLocation: ModerationSourceLocation,
        textContent: String
    ): AiModerationVerdict {
        val cleaned = textContent.trim()
        if (cleaned.isBlank()) {
            return AiModerationVerdict(safe = true, reason = "نص فارغ")
        }
        val uid = auth.currentUser?.uid ?: sender.uid
        val verdict = GeminiModerationService.moderateText(cleaned, sourceLocation.labelAr)
        if (!verdict.safe && !verdict.isServiceFailure && uid.isNotBlank()) {
            val existingWarning = fetchLatestWarningUncached(uid)
            val config = getModerationConfigOnce()
            val actionTaken = applyProgressiveStrike(
                uid = uid,
                userName = sender.fullName,
                existingWarning = existingWarning,
                config = config,
                reason = verdict.reason,
                isSevereThreat = false
            )
            writeModerationLog(
                uid = uid,
                userName = sender.fullName,
                contentType = ModerationContentType.TEXT,
                sourceLocation = sourceLocation,
                decision = ModerationDecision.REJECTED,
                category = "GEMINI_AI_TEXT",
                reason = verdict.reason,
                preview = cleaned.take(160),
                severityScore = 7,
                actionTaken = actionTaken
            )
        }
        return verdict
    }

    suspend fun moderateVoiceAsyncWithGemini(
        sender: UserProfile,
        sourceLocation: ModerationSourceLocation,
        audioBase64: String,
        durationSec: Long,
        caption: String = ""
    ): AiModerationVerdict {
        val cleanedAudio = audioBase64.trim()
        if (cleanedAudio.isBlank()) {
            return AiModerationVerdict(safe = true, reason = "لا يوجد صوت")
        }
        val uid = auth.currentUser?.uid ?: sender.uid
        val verdict = GeminiModerationService.moderateVoiceBase64(
            audioBase64 = cleanedAudio,
            caption = caption,
            contextLabel = sourceLocation.labelAr
        )
        if (!verdict.safe && !verdict.isServiceFailure && uid.isNotBlank()) {
            val existingWarning = fetchLatestWarningUncached(uid)
            val config = getModerationConfigOnce()
            val actionTaken = applyProgressiveStrike(
                uid = uid,
                userName = sender.fullName,
                existingWarning = existingWarning,
                config = config,
                reason = verdict.reason,
                isSevereThreat = false
            )
            writeModerationLog(
                uid = uid,
                userName = sender.fullName,
                contentType = ModerationContentType.VOICE,
                sourceLocation = sourceLocation,
                decision = ModerationDecision.REJECTED,
                category = "GEMINI_AI_VOICE",
                reason = verdict.reason,
                preview = "رسالة صوتية مرفوضة (${durationSec.coerceAtLeast(1L)}ث)",
                severityScore = 7,
                actionTaken = actionTaken
            )
        }
        return verdict
    }

    suspend fun evaluateReelWithGemini(
        sender: UserProfile,
        title: String,
        caption: String,
        subjectTag: String,
        frames: List<Bitmap>,
        audioBytes: ByteArray?,
        audioMimeType: String = "audio/mp4"
    ): AiModerationVerdict {
        val uid = auth.currentUser?.uid ?: sender.uid
        val verdict = GeminiModerationService.moderateReelVideo(
            frames = frames,
            audioBytes = audioBytes,
            audioMimeType = audioMimeType,
            title = title,
            caption = caption,
            subjectTag = subjectTag
        )
        if (!verdict.safe && !verdict.isServiceFailure && uid.isNotBlank()) {
            val existingWarning = fetchLatestWarningUncached(uid)
            val config = getModerationConfigOnce()
            val actionTaken = applyProgressiveStrike(
                uid = uid,
                userName = sender.fullName,
                existingWarning = existingWarning,
                config = config,
                reason = verdict.reason,
                isSevereThreat = false
            )
            writeModerationLog(
                uid = uid,
                userName = sender.fullName,
                contentType = ModerationContentType.VIDEO,
                sourceLocation = ModerationSourceLocation.POST,
                decision = ModerationDecision.REJECTED,
                category = "GEMINI_AI_REEL",
                reason = verdict.reason,
                preview = title.ifBlank { caption }.ifBlank { "فيديو ريلز" }.take(160),
                severityScore = 8,
                actionTaken = actionTaken
            )
        }
        return verdict
    }

    suspend fun testAiModerationForAdmin(sampleText: String): AiModerationVerdict {
        return GeminiModerationService.moderateText(sampleText, "اختبار المشرف المباشر")
    }

    private suspend fun fetchLatestWarningUncached(uid: String): UserWarningStatus? {
        return try {
            db.collection("user_warnings").document(uid).get().await().toObject(
                UserWarningStatus::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).also { fetched ->
                cachedWarningByUid[uid] = CachedWarningEntry(fetched, System.currentTimeMillis())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            cachedWarningByUid[uid]?.status
        }
    }

    private suspend fun applyProgressiveStrike(
        uid: String,
        userName: String,
        existingWarning: UserWarningStatus?,
        config: ModerationConfig,
        reason: String,
        isSevereThreat: Boolean
    ): String {
        val nowMs = System.currentTimeMillis()
        val prevCount = existingWarning?.warningsCount ?: 0L
        val newCount = prevCount + 1L
        val effectiveSuspendStrikes = config.autoSuspendStrikes.coerceIn(2L, 3L)
        val shouldSuspend = isSevereThreat || newCount >= effectiveSuspendStrikes
        val shouldRestrict = !shouldSuspend && newCount >= config.autoRestrictStrikes
        val newRestrictedUntil = when {
            shouldSuspend -> existingWarning?.restrictedUntilMs ?: 0L
            shouldRestrict -> maxOf(
                existingWarning?.restrictedUntilMs ?: 0L,
                nowMs + config.restrictionMinutes.coerceIn(1L, 10080L) * 60_000L
            )
            else -> existingWarning?.restrictedUntilMs ?: 0L
        }

        val actionTaken = when {
            shouldSuspend -> "SUSPENDED"
            shouldRestrict -> "RESTRICTED"
            else -> "WARNING"
        }

        val warningRef = db.collection("user_warnings").document(uid)
        val cleanReason = reason.trim().take(350)
        try {
            if (existingWarning == null) {
                warningRef.set(
                    mapOf(
                        "uid" to uid,
                        "userName" to userName.trim().take(90),
                        "warningsCount" to newCount,
                        "restrictedUntilMs" to newRestrictedUntil,
                        "suspended" to shouldSuspend,
                        "lastViolationReason" to cleanReason,
                        "lastViolationAtMs" to nowMs,
                        "appealText" to "",
                        "appealStatus" to AppealStatus.NONE.name,
                        "appealSubmittedAtMs" to 0L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                warningRef.update(
                    mapOf(
                        "userName" to userName.trim().take(90),
                        "warningsCount" to newCount,
                        "restrictedUntilMs" to newRestrictedUntil,
                        "suspended" to (existingWarning.suspended || shouldSuspend),
                        "lastViolationReason" to cleanReason,
                        "lastViolationAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            if (shouldSuspend) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "suspended" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "user_warnings/$uid")
        }
        cachedWarningByUid.remove(uid)
        return actionTaken
    }

    private suspend fun writeModerationLog(
        uid: String,
        userName: String,
        contentType: ModerationContentType,
        sourceLocation: ModerationSourceLocation,
        decision: ModerationDecision,
        category: String,
        reason: String,
        preview: String,
        severityScore: Int,
        actionTaken: String
    ) {
        try {
            db.collection("moderation_logs").document().set(
                mapOf(
                    "userId" to uid,
                    "userName" to userName.ifBlank { "مستخدم" }.take(90),
                    "contentType" to contentType.name,
                    "sourceLocation" to sourceLocation.name,
                    "decision" to decision.name,
                    "category" to category.take(60),
                    "reason" to reason.ifBlank { "مخالفة سياسات المحتوى" }.take(350),
                    "contentPreview" to preview.take(220),
                    "severityScore" to severityScore.coerceIn(0, 10).toLong(),
                    "actionTaken" to actionTaken.take(40),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "moderation_logs")
        }
    }

    private suspend fun enqueueForReview(
        sender: UserProfile,
        sourceLocation: ModerationSourceLocation,
        targetParentId: String,
        peerUid: String,
        contentType: ModerationContentType,
        content: String,
        imageBase64: String,
        replyToId: String,
        replyToAuthorName: String,
        replyToPreview: String,
        reason: String,
        category: String,
        severityScore: Int
    ) {
        val ref = db.collection("moderation_queue").document()
        val payload = mutableMapOf<String, Any>(
            "senderId" to sender.uid,
            "senderName" to sender.fullName.ifBlank { "مستخدم" }.take(90),
            "senderVerifiedTeacher" to sender.verifiedTeacher,
            "senderWilaya" to sender.wilayaName.take(60),
            "targetType" to sourceLocation.name,
            "targetParentId" to targetParentId.ifBlank { "general" }.take(128),
            "contentType" to contentType.name,
            "content" to content.take(4000),
            "reason" to reason.ifBlank { "محتوى بحاجة لمراجعة" }.take(350),
            "category" to category.take(60),
            "severityScore" to severityScore.coerceIn(0, 10).toLong(),
            "status" to ModerationQueueStatus.PENDING.name,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (peerUid.isNotBlank()) payload["peerUid"] = peerUid.take(128)
        if (imageBase64.isNotBlank()) payload["imageBase64"] = imageBase64
        if (replyToId.isNotBlank()) {
            payload["replyToId"] = replyToId.take(128)
            payload["replyToAuthorName"] = replyToAuthorName.take(90)
            payload["replyToPreview"] = replyToPreview.take(180)
        }
        ref.set(payload).await()
    }

    // --- ADMIN MODERATION CENTER ---

    fun observeAllModerationLogs(limitCount: Long = 100L): Flow<List<ModerationLogEntry>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("moderation_logs")
                .limit(limitCount)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ModerationLogEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(OperationType.LIST, "moderation_logs", uid)
        )
    }

    fun observeModerationQueue(limitCount: Long = 80L): Flow<List<ModerationQueueItem>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("moderation_queue")
                .limit(limitCount)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ModerationQueueItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(OperationType.LIST, "moderation_queue", uid)
        )
    }

    fun observeAllUserWarnings(limitCount: Long = 100L): Flow<List<UserWarningStatus>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("user_warnings")
                .limit(limitCount)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        UserWarningStatus::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.lastViolationAtMs }
                }
                .handleStreamErrors(OperationType.LIST, "user_warnings", uid)
        )
    }

    suspend fun saveModerationConfig(config: ModerationConfig): Result<Unit> {
        val path = "app_config/moderation_config"
        return try {
            requireUserId()
            val cleanedWords = config.bannedWords
                .map { it.trim() }
                .filter { it.length >= 2 }
                .distinct()
                .take(500)
            db.collection("app_config").document("moderation_config").set(
                mapOf(
                    "bannedWords" to cleanedWords,
                    "autoRestrictStrikes" to config.autoRestrictStrikes.coerceIn(1L, 10L),
                    "autoSuspendStrikes" to config.autoSuspendStrikes.coerceIn(2L, 20L),
                    "restrictionMinutes" to config.restrictionMinutes.coerceIn(1L, 10080L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            cachedModerationConfig = config.copy(bannedWords = cleanedWords)
            cachedModerationConfigAtMs = System.currentTimeMillis()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun approveQueueItem(item: ModerationQueueItem): Result<Unit> {
        val path = "moderation_queue/${item.id}"
        return try {
            requireUserId()
            val batch = db.batch()
            when (item.targetType) {
                ModerationSourceLocation.DM.name -> {
                    val convRef = db.collection("conversations").document(item.targetParentId)
                    val msgRef = convRef.collection("messages").document()
                    val msgPayload = mutableMapOf<String, Any>(
                        "conversationId" to item.targetParentId,
                        "senderId" to item.senderId,
                        "senderName" to item.senderName,
                        "senderVerifiedTeacher" to item.senderVerifiedTeacher,
                        "content" to item.content,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                    if (item.imageBase64.isNotBlank()) {
                        msgPayload["imageBase64"] = item.imageBase64
                        batch.set(
                            db.collection("uploaded_images").document("dm_${msgRef.id}"),
                            mapOf(
                                "uploaderId" to item.senderId,
                                "uploaderName" to item.senderName.ifBlank { "مستخدم" }.take(90),
                                "sourceType" to "DM",
                                "sourceId" to msgRef.id,
                                "parentId" to item.targetParentId.take(128),
                                "caption" to item.content.ifBlank { "صورة موافق عليها في محادثة" }.take(200),
                                "imageBase64" to item.imageBase64,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    if (item.replyToId.isNotBlank()) {
                        msgPayload["replyToId"] = item.replyToId
                        msgPayload["replyToAuthorName"] = item.replyToAuthorName
                        msgPayload["replyToPreview"] = item.replyToPreview
                    }
                    batch.set(msgRef, msgPayload)

                    val convSnap = convRef.get().await().toObject(DirectConversation::class.java)
                    if (convSnap != null) {
                        val preview = when {
                            item.content.isNotBlank() && item.imageBase64.isNotBlank() -> "📷 ${item.content}"
                            item.imageBase64.isNotBlank() -> "📷 أرسل صورة"
                            else -> item.content
                        }.take(300)
                        val unread = if (item.peerUid.isNotBlank()) listOf(item.peerUid) else emptyList()
                        batch.update(
                            convRef,
                            mapOf(
                                "lastMessageText" to preview,
                                "lastSenderId" to item.senderId,
                                "unreadBy" to unread,
                                "lastMessageAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }

                ModerationSourceLocation.COHORT.name -> {
                    val msgRef = db.collection("cohort_chats").document(item.targetParentId)
                        .collection("messages").document()
                    val payload = mutableMapOf<String, Any>(
                        "cohortId" to item.targetParentId,
                        "authorId" to item.senderId,
                        "authorName" to item.senderName,
                        "authorVerifiedTeacher" to item.senderVerifiedTeacher,
                        "authorWilaya" to item.senderWilaya,
                        "content" to item.content,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                    if (item.imageBase64.isNotBlank()) {
                        payload["imageBase64"] = item.imageBase64
                        batch.set(
                            db.collection("uploaded_images").document("cohort_${msgRef.id}"),
                            mapOf(
                                "uploaderId" to item.senderId,
                                "uploaderName" to item.senderName.ifBlank { "مستخدم" }.take(90),
                                "sourceType" to "COHORT",
                                "sourceId" to msgRef.id,
                                "parentId" to item.targetParentId.take(128),
                                "caption" to item.content.ifBlank { "صورة موافق عليها في الدردشة" }.take(200),
                                "imageBase64" to item.imageBase64,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    batch.set(msgRef, payload)
                }

                ModerationSourceLocation.ROOM.name -> {
                    val roomSnap = db.collection("rooms").document(item.targetParentId).get().await()
                    val members = (roomSnap.get("memberIds") as? List<*>)
                        ?.mapNotNull { it as? String }
                        ?.takeIf { it.isNotEmpty() }
                        ?: listOf(item.senderId)
                    val msgRef = db.collection("rooms").document(item.targetParentId)
                        .collection("messages").document()
                    val payload = mutableMapOf<String, Any>(
                        "roomId" to item.targetParentId,
                        "authorId" to item.senderId,
                        "authorName" to item.senderName,
                        "authorVerifiedTeacher" to item.senderVerifiedTeacher,
                        "content" to item.content,
                        "memberIds" to members,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                    if (item.imageBase64.isNotBlank()) {
                        payload["imageBase64"] = item.imageBase64
                        batch.set(
                            db.collection("uploaded_images").document("room_${msgRef.id}"),
                            mapOf(
                                "uploaderId" to item.senderId,
                                "uploaderName" to item.senderName.ifBlank { "مستخدم" }.take(90),
                                "sourceType" to "ROOM",
                                "sourceId" to msgRef.id,
                                "parentId" to item.targetParentId.take(128),
                                "caption" to item.content.ifBlank { "صورة موافق عليها في غرفة" }.take(200),
                                "imageBase64" to item.imageBase64,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    batch.set(msgRef, payload)
                }
            }
            batch.update(
                db.collection("moderation_queue").document(item.id),
                mapOf(
                    "status" to ModerationQueueStatus.APPROVED.name,
                    "imageBase64" to "",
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

    suspend fun rejectAndDeleteQueueItem(itemId: String): Result<Unit> {
        val path = "moderation_queue/$itemId"
        return try {
            requireUserId()
            // حذف بيانات الصورة المرفوضة نهائياً من قاعدة التخزين وفق سياسة الاحتفاظ
            db.collection("moderation_queue").document(itemId).update(
                mapOf(
                    "status" to ModerationQueueStatus.REJECTED.name,
                    "imageBase64" to "",
                    "content" to "[تم رفض المحتوى وحذفه من التخزين]",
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

    suspend fun adminLiftPenaltyAndApproveAppeal(
        targetUid: String,
        resetStrikes: Boolean = false
    ): Result<Unit> {
        val path = "user_warnings/$targetUid"
        return try {
            requireUserId()
            val batch = db.batch()
            val warningUpdates = mutableMapOf<String, Any>(
                "restrictedUntilMs" to 0L,
                "suspended" to false,
                "appealStatus" to AppealStatus.APPROVED.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (resetStrikes) {
                warningUpdates["warningsCount"] = 0L
            }
            batch.update(db.collection("user_warnings").document(targetUid), warningUpdates)
            batch.update(
                db.collection("users").document(targetUid),
                mapOf(
                    "suspended" to false,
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

    suspend fun adminRejectAppeal(targetUid: String): Result<Unit> {
        val path = "user_warnings/$targetUid"
        return try {
            requireUserId()
            db.collection("user_warnings").document(targetUid).update(
                mapOf(
                    "appealStatus" to AppealStatus.REJECTED.name,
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
}

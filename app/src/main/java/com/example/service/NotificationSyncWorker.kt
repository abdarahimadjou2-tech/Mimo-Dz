package com.example.service

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.AuthRepository
import com.example.data.MimoFirestoreProvider
import com.example.model.AlgerianData
import com.example.model.Announcement
import com.example.model.AppNotification
import com.example.model.CohortMessage
import com.example.model.DirectConversation
import com.example.model.Post
import com.example.model.PrivateRoom
import com.example.model.UserProfile
import com.example.util.AppNotificationHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

class NotificationSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        if (!AuthRepository.isFirebaseConfigured(applicationContext)) {
            return Result.success()
        }
        val uid = Firebase.auth.currentUser?.uid ?: return Result.success()
        if (!AppNotificationHelper.hasNotificationPermission(applicationContext)) {
            return Result.success()
        }

        val prefs = applicationContext.getSharedPreferences(WORKER_PREFS, Context.MODE_PRIVATE)
        val nowMs = System.currentTimeMillis()
        // Prevent duplicate burst executions within 60 seconds
        val lastRunMs = prefs.getLong(KEY_LAST_RUN_MS, 0L)
        if (nowMs - lastRunMs < 60_000L) {
            return Result.success()
        }
        prefs.edit().putLong(KEY_LAST_RUN_MS, nowMs).apply()

        val recentCutoffMs = nowMs - SIX_HOURS_MS

        return try {
            val db = MimoFirestoreProvider.get(applicationContext)
            val userDocRef = db.collection("users").document(uid)
            val userSnap = runCatching { userDocRef.get(Source.CACHE).await() }
                .getOrNull()?.takeIf { it.exists() }
                ?: userDocRef.get().await()
            val profile = if (userSnap.exists()) {
                userSnap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else null

            // 1. Unread activity notifications (messages, follows, comments, likes, invites, new posts to followers)
            val notifsSnap = runCatching {
                db.collection("users").document(uid).collection("notifications")
                    .whereEqualTo("read", false)
                    .limit(5L)
                    .get()
                    .await()
            }.getOrNull()

            notifsSnap?.toObjects(
                AppNotification::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )?.forEach { item ->
                val title = when (item.type) {
                    "MESSAGE" -> "رسالة جديدة • ${item.actorName.ifBlank { "MIMO DZ" }}"
                    "COMMENT" -> "تعليق جديد • ${item.actorName.ifBlank { "MIMO DZ" }}"
                    "LIKE" -> "تفاعل جديد • ${item.actorName.ifBlank { "MIMO DZ" }}"
                    "FOLLOW" -> "متابع جديد • ${item.actorName.ifBlank { "MIMO DZ" }}"
                    "NEW_POST" -> "منشور جديد • ${item.actorName.ifBlank { "MIMO DZ" }}"
                    "ROOM_INVITE" -> "دعوة لغرفة دراسة"
                    "CHALLENGE_INVITE" -> "دعوة لتحدي دراسي"
                    else -> item.actorName.ifBlank { "MIMO DZ" }
                }
                val channelOverride = if (item.type == "MESSAGE") AppNotificationHelper.CHANNEL_MESSAGES else null
                AppNotificationHelper.showNotificationOnce(
                    context = applicationContext,
                    uniqueKey = "notif_${item.id}",
                    title = title,
                    body = item.message.ifBlank { "لديك إشعار جديد في MIMO DZ" },
                    isAnnouncement = false,
                    channelOverride = channelOverride,
                    notifType = item.type,
                    referenceId = item.referenceId,
                    actorId = item.actorId
                )
            }

            // 2. Unread direct message conversations (private chat messages)
            val convSnap = runCatching {
                db.collection("conversations")
                    .whereArrayContains("unreadBy", uid)
                    .limit(5L)
                    .get()
                    .await()
            }.getOrNull()

            convSnap?.toObjects(
                DirectConversation::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )?.forEach { conv ->
                if (conv.lastSenderId.isNotBlank() && conv.lastSenderId != uid) {
                    val senderName = conv.participantNames[conv.lastSenderId].orEmpty()
                        .ifBlank { "رسالة جديدة" }
                    val msgPreview = conv.lastMessageText.ifBlank { "أرسل لك رسالة" }
                    val stamp = conv.lastMessageAt?.seconds ?: conv.updatedAt?.seconds ?: 0L
                    AppNotificationHelper.showNotificationOnce(
                        context = applicationContext,
                        uniqueKey = "dm_${conv.id}_$stamp",
                        title = "رسالة خاصة من $senderName",
                        body = msgPreview,
                        isAnnouncement = false,
                        channelOverride = AppNotificationHelper.CHANNEL_MESSAGES,
                        notifType = "MESSAGE",
                        referenceId = conv.id,
                        actorId = conv.lastSenderId
                    )
                }
            }

            if (profile != null) {
                // 3. Latest public/cohort group chat message (1 read max)
                val cohortKey = profile.cohortKey.ifBlank { AlgerianData.GENERAL_COHORT_KEY }
                val latestCohortMsg = runCatching {
                    db.collection("cohort_chats").document(cohortKey)
                        .collection("messages")
                        .orderBy("createdAt", Query.Direction.DESCENDING)
                        .limit(1L)
                        .get()
                        .await()
                        .toObjects(
                            CohortMessage::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                        .firstOrNull()
                }.getOrNull()

                if (latestCohortMsg != null &&
                    latestCohortMsg.authorId.isNotBlank() &&
                    latestCohortMsg.authorId != uid
                ) {
                    val msgMs = (latestCohortMsg.createdAt?.seconds ?: 0L) * 1000L
                    if (msgMs >= recentCutoffMs) {
                        val preview = latestCohortMsg.content.ifBlank {
                            if (latestCohortMsg.hasVoiceNote()) "أرسل رسالة صوتية" else "أرسل صورة في الدردشة"
                        }
                        AppNotificationHelper.showNotificationOnce(
                            context = applicationContext,
                            uniqueKey = "cohort_${cohortKey}_${latestCohortMsg.id}",
                            title = "دردشة ${AlgerianData.cohortLabel(cohortKey)} • ${latestCohortMsg.authorName}",
                            body = preview,
                            isAnnouncement = false,
                            channelOverride = AppNotificationHelper.CHANNEL_MESSAGES,
                            notifType = "COHORT_CHAT",
                            referenceId = cohortKey,
                            actorId = latestCohortMsg.authorId
                        )
                    }
                }

                // 4. Teacher group chat message for teachers (1 read max)
                if (profile.isTeacherRole && profile.subject.isNotBlank()) {
                    val tgId = AlgerianData.teacherGroupIdForCycle(
                        profile.subject,
                        profile.cycle.ifBlank { "ثانوي" }
                    )
                    val latestTeacherMsg = runCatching {
                        db.collection("cohort_chats").document(tgId)
                            .collection("messages")
                            .orderBy("createdAt", Query.Direction.DESCENDING)
                            .limit(1L)
                            .get()
                            .await()
                            .toObjects(
                                CohortMessage::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                            .firstOrNull()
                    }.getOrNull()

                    if (latestTeacherMsg != null &&
                        latestTeacherMsg.authorId.isNotBlank() &&
                        latestTeacherMsg.authorId != uid
                    ) {
                        val msgMs = (latestTeacherMsg.createdAt?.seconds ?: 0L) * 1000L
                        if (msgMs >= recentCutoffMs) {
                            val preview = latestTeacherMsg.content.ifBlank {
                                if (latestTeacherMsg.hasVoiceNote()) "أرسل رسالة صوتية" else "أرسل صورة"
                            }
                            AppNotificationHelper.showNotificationOnce(
                                context = applicationContext,
                                uniqueKey = "tg_${tgId}_${latestTeacherMsg.id}",
                                title = "مجموعة الأساتذة • ${latestTeacherMsg.authorName}",
                                body = preview,
                                isAnnouncement = false,
                                channelOverride = AppNotificationHelper.CHANNEL_MESSAGES,
                                notifType = "TEACHER_CHAT",
                                referenceId = tgId,
                                actorId = latestTeacherMsg.authorId
                            )
                        }
                    }
                }

                // 5. Latest public/cohort/wilaya posts (single-field index query, max 3 reads)
                val recentPosts = runCatching {
                    db.collection("posts")
                        .orderBy("createdAt", Query.Direction.DESCENDING)
                        .limit(3L)
                        .get()
                        .await()
                        .toObjects(
                            Post::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                }.getOrDefault(emptyList())

                recentPosts.firstOrNull { post ->
                    val createdMs = (post.createdAt?.seconds ?: 0L) * 1000L
                    post.authorId != uid &&
                        createdMs >= recentCutoffMs &&
                        (post.cohortKey == AlgerianData.GENERAL_COHORT_KEY ||
                            post.cohortKey == cohortKey ||
                            post.wilayaCode == profile.wilayaCode)
                }?.let { post ->
                    val bodyText = post.title.ifBlank { post.content.take(100) }
                        .ifBlank { "نشر محتوى جديداً في ${post.subjectTag}" }
                    AppNotificationHelper.showNotificationOnce(
                        context = applicationContext,
                        uniqueKey = "post_${post.id}",
                        title = "منشور جديد من ${post.authorName}",
                        body = bodyText,
                        isAnnouncement = false,
                        notifType = "NEW_POST",
                        referenceId = post.id,
                        actorId = post.authorId
                    )
                }

                // 6. Private rooms & official announcements (throttled every 45 min to protect quota)
                val lastSlowSyncMs = prefs.getLong(KEY_LAST_SLOW_SYNC_MS, 0L)
                if (nowMs - lastSlowSyncMs >= SLOW_SYNC_INTERVAL_MS) {
                    prefs.edit().putLong(KEY_LAST_SLOW_SYNC_MS, nowMs).apply()

                    val myRooms = runCatching {
                        db.collection("rooms")
                            .whereArrayContains("memberIds", uid)
                            .limit(3L)
                            .get()
                            .await()
                            .toObjects(
                                PrivateRoom::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                    }.getOrDefault(emptyList())

                    myRooms.firstOrNull { room ->
                        val updMs = (room.updatedAt?.seconds ?: 0L) * 1000L
                        updMs >= recentCutoffMs && lastSlowSyncMs > 0L && updMs > lastSlowSyncMs
                    }?.let { room ->
                        val stamp = room.updatedAt?.seconds ?: 0L
                        AppNotificationHelper.showNotificationOnce(
                            context = applicationContext,
                            uniqueKey = "room_${room.id}_$stamp",
                            title = "نشاط جديد في غرفة ${room.title}",
                            body = "توجد رسائل جديدة في غرفة ${room.subject}",
                            isAnnouncement = false,
                            channelOverride = AppNotificationHelper.CHANNEL_MESSAGES,
                            notifType = "ROOM_MESSAGE",
                            referenceId = room.id
                        )
                    }

                    val annSnap = runCatching {
                        db.collection("announcements")
                            .whereEqualTo("active", true)
                            .limit(3L)
                            .get()
                            .await()
                    }.getOrNull()

                    annSnap?.toObjects(
                        Announcement::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.filter { it.matchesUser(profile) }?.forEach { ann ->
                        AppNotificationHelper.showNotificationOnce(
                            context = applicationContext,
                            uniqueKey = "ann_${ann.id}",
                            title = ann.title.ifBlank { "إعلان من إدارة MIMO DZ" },
                            body = ann.message,
                            isAnnouncement = true,
                            notifType = "ANNOUNCEMENT",
                            referenceId = ann.id
                        )
                    }
                }
            }

            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 2) Result.retry() else Result.success()
        }
    }

    companion object {
        private const val WORKER_PREFS = "mimo_dz_notif_worker_prefs"
        private const val KEY_LAST_RUN_MS = "last_run_ms"
        private const val KEY_LAST_SLOW_SYNC_MS = "last_slow_sync_ms"
        private const val SIX_HOURS_MS = 21_600_000L
        private const val SLOW_SYNC_INTERVAL_MS = 2_700_000L // 45 minutes
    }
}

object BackgroundNotificationScheduler {
    private const val PERIODIC_WORK_NAME = "mimo_dz_periodic_notif_sync"
    private const val BACKGROUND_ONE_TIME_NAME = "mimo_dz_bg_notif_sync"

    fun schedulePeriodic(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        // KEEP avoids resetting the periodic countdown every time the user opens the app
        val request = PeriodicWorkRequestBuilder<NotificationSyncWorker>(30, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()
        runCatching {
            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }

    fun scheduleSoonAfterBackground(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = OneTimeWorkRequestBuilder<NotificationSyncWorker>()
            .setInitialDelay(90, TimeUnit.SECONDS)
            .setConstraints(constraints)
            .build()
        runCatching {
            WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
                BACKGROUND_ONE_TIME_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }

    fun cancelAll(context: Context) {
        runCatching {
            val wm = WorkManager.getInstance(context.applicationContext)
            wm.cancelUniqueWork(PERIODIC_WORK_NAME)
            wm.cancelUniqueWork(BACKGROUND_ONE_TIME_NAME)
        }
    }
}

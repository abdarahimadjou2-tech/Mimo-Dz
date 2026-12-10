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
import com.example.R
import com.example.data.AuthRepository
import com.example.model.Announcement
import com.example.model.AppNotification
import com.example.model.DirectConversation
import com.example.model.UserProfile
import com.example.util.AppNotificationHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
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

        return try {
            val db = com.example.data.MimoFirestoreProvider.get(applicationContext)
            val userSnap = db.collection("users").document(uid).get().await()
            val profile = if (userSnap.exists()) {
                userSnap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else null

            // 1. Unread activity notifications (messages, follows, comments, likes, new posts, invites)
            val notifsSnap = runCatching {
                db.collection("users").document(uid).collection("notifications")
                    .whereEqualTo("read", false)
                    .limit(10L)
                    .get()
                    .await()
            }.getOrNull()

            notifsSnap?.toObjects(
                AppNotification::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )?.forEach { item ->
                val title = if (item.actorName.isNotBlank()) item.actorName else "MIMO DZ"
                val channelOverride = if (item.type == "MESSAGE") AppNotificationHelper.CHANNEL_MESSAGES else null
                AppNotificationHelper.showNotificationOnce(
                    context = applicationContext,
                    uniqueKey = "notif_${item.id}",
                    title = title,
                    body = item.message.ifBlank { "لديك إشعار جديد في MIMO DZ" },
                    isAnnouncement = false,
                    channelOverride = channelOverride
                )
            }

            // 2. Unread direct message conversations (even if notifications doc was delayed or user is closed)
            val convSnap = runCatching {
                db.collection("conversations")
                    .whereArrayContains("unreadBy", uid)
                    .limit(10L)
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
                        title = "رسالة من $senderName",
                        body = msgPreview,
                        isAnnouncement = false,
                        channelOverride = AppNotificationHelper.CHANNEL_MESSAGES
                    )
                }
            }

            // 3. Targeted active official announcements
            if (profile != null) {
                val annSnap = runCatching {
                    db.collection("announcements")
                        .whereEqualTo("active", true)
                        .limit(5L)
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
                        isAnnouncement = true
                    )
                }
            }

            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 2) Result.retry() else Result.success()
        }
    }
}

object BackgroundNotificationScheduler {
    private const val PERIODIC_WORK_NAME = "mimo_dz_periodic_notif_sync"
    private const val BACKGROUND_ONE_TIME_NAME = "mimo_dz_bg_notif_sync"

    fun schedulePeriodic(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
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
            .setInitialDelay(2, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()
        runCatching {
            WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
                BACKGROUND_ONE_TIME_NAME,
                ExistingWorkPolicy.KEEP,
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

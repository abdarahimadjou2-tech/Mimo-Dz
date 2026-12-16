package com.example.service

import android.content.Context
import com.example.data.AuthRepository
import com.example.model.AlgerianData
import com.example.model.UserProfile
import com.example.util.AppNotificationHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.google.firebase.messaging.messaging

/**
 * Receives instant FCM push notifications even when the app is killed or the screen is locked.
 * Topic subscriptions allow targeting users, cohorts, wilayas, and teachers with zero Firestore reads.
 */
class MimoFirebaseMessagingService : FirebaseMessagingService() {

    @Suppress("OVERRIDE_DEPRECATION")
    override fun onNewToken(token: String) {
        @Suppress("DEPRECATION")
        super.onNewToken(token)
        applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_FCM_TOKEN, token)
            .apply()
        FcmTopicManager.resyncCachedTopics(applicationContext)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        if (!AuthRepository.isFirebaseConfigured(applicationContext)) return
        val currentUid = Firebase.auth.currentUser?.uid.orEmpty()
        val data = message.data

        val actorId = data["actorId"].orEmpty()
        if (actorId.isNotBlank() && actorId == currentUid) {
            return
        }

        val type = data["type"].orEmpty().ifBlank { "GENERAL" }
        val referenceId = data["referenceId"].orEmpty()
        val uniqueKey = data["uniqueKey"].orEmpty().ifBlank {
            message.messageId ?: "${type}_${referenceId}_${System.currentTimeMillis() / 1000L}"
        }

        val title = data["title"].orEmpty()
            .ifBlank { message.notification?.title.orEmpty() }
            .ifBlank { "MIMO DZ" }
        val body = data["body"].orEmpty()
            .ifBlank { message.notification?.body.orEmpty() }
            .ifBlank { "لديك تحديث جديد في MIMO DZ" }

        val isAnnouncement = type.equals("ANNOUNCEMENT", ignoreCase = true)
        val isMessageChannel = type in setOf("MESSAGE", "COHORT_CHAT", "TEACHER_CHAT", "ROOM_MESSAGE")
        val channelOverride = if (isMessageChannel) AppNotificationHelper.CHANNEL_MESSAGES else null

        AppNotificationHelper.showNotificationOnce(
            context = applicationContext,
            uniqueKey = "fcm_$uniqueKey",
            title = title,
            body = body,
            isAnnouncement = isAnnouncement,
            channelOverride = channelOverride,
            notifType = type,
            referenceId = referenceId,
            actorId = actorId
        )
    }

    companion object {
        private const val PREFS_NAME = "mimo_dz_fcm_prefs"
        private const val KEY_FCM_TOKEN = "fcm_token"
    }
}

object FcmTopicManager {
    private const val PREFS_NAME = "mimo_dz_fcm_prefs"
    private const val KEY_SUBSCRIBED_TOPICS = "subscribed_topics"

    private fun sanitizeTopic(raw: String): String {
        return raw.replace(Regex("[^a-zA-Z0-9\\-_.~%]"), "_").take(120)
    }

    fun desiredTopicsFor(profile: UserProfile): Set<String> {
        val topics = mutableSetOf("mimo_all")
        if (profile.uid.isNotBlank()) {
            topics += sanitizeTopic("mimo_uid_${profile.uid}")
        }
        if (profile.cohortKey.isNotBlank()) {
            topics += sanitizeTopic("mimo_cohort_${profile.cohortKey}")
        }
        if (profile.wilayaCode > 0L) {
            topics += sanitizeTopic("mimo_wilaya_${profile.wilayaCode}")
        }
        if (profile.isTeacherRole && profile.subject.isNotBlank()) {
            val tgId = AlgerianData.teacherGroupIdForCycle(
                profile.subject,
                profile.cycle.ifBlank { "ثانوي" }
            )
            topics += sanitizeTopic("mimo_tg_$tgId")
        }
        return topics
    }

    fun syncSubscriptions(context: Context, profile: UserProfile) {
        if (!AuthRepository.isFirebaseConfigured(context)) return
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val currentTopics = prefs.getStringSet(KEY_SUBSCRIBED_TOPICS, emptySet()).orEmpty()
        val desired = desiredTopicsFor(profile)
        if (currentTopics == desired) return

        val messaging = runCatching { Firebase.messaging }.getOrNull() ?: return
        (currentTopics - desired).forEach { oldTopic ->
            runCatching { messaging.unsubscribeFromTopic(oldTopic) }
        }
        desired.forEach { topic ->
            runCatching { messaging.subscribeToTopic(topic) }
        }
        prefs.edit().putStringSet(KEY_SUBSCRIBED_TOPICS, desired).apply()
    }

    fun resyncCachedTopics(context: Context) {
        if (!AuthRepository.isFirebaseConfigured(context)) return
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val topics = prefs.getStringSet(KEY_SUBSCRIBED_TOPICS, emptySet()).orEmpty()
        if (topics.isEmpty()) return
        val messaging = runCatching { Firebase.messaging }.getOrNull() ?: return
        topics.forEach { topic ->
            runCatching { messaging.subscribeToTopic(topic) }
        }
    }

    fun clearSubscriptions(context: Context) {
        if (!AuthRepository.isFirebaseConfigured(context)) return
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val currentTopics = prefs.getStringSet(KEY_SUBSCRIBED_TOPICS, emptySet()).orEmpty()
        val messaging = runCatching { Firebase.messaging }.getOrNull()
        if (messaging != null) {
            currentTopics.forEach { oldTopic ->
                runCatching { messaging.unsubscribeFromTopic(oldTopic) }
            }
        }
        prefs.edit().remove(KEY_SUBSCRIBED_TOPICS).apply()
    }
}

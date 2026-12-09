package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object AppNotificationHelper {
    private const val CHANNEL_ANNOUNCEMENTS = "mimo_dz_announcements"
    private const val CHANNEL_ACTIVITY = "mimo_dz_activity"
    const val CHANNEL_MESSAGES = "mimo_dz_messages"
    const val CHANNEL_UPLOADS = "mimo_dz_uploads"
    const val UPLOAD_PROGRESS_NOTIF_ID = 4401
    const val UPLOAD_DONE_NOTIF_ID = 4402
    private const val PREFS_NAME = "mimo_dz_notif_prefs"
    private const val KEY_DELIVERED_IDS = "delivered_notif_ids"

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return

            val announcementsChannel = NotificationChannel(
                CHANNEL_ANNOUNCEMENTS,
                "إشعارات وإعلانات الإدارة",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "التنبيهات الرسمية والبلاغات الموجهة من إدارة MIMO DZ"
            }

            val messagesChannel = NotificationChannel(
                CHANNEL_MESSAGES,
                "الرسائل المباشرة",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيهات الرسائل الواردة والدردشات الخاصة الفورية"
            }

            val activityChannel = NotificationChannel(
                CHANNEL_ACTIVITY,
                "النشاط والتفاعلات",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "المنشورات الجديدة والمتابعات والإعجابات والتعليقات ودعوات المنافسات"
            }

            val uploadsChannel = NotificationChannel(
                CHANNEL_UPLOADS,
                "رفع الفيديوهات والريلز",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "إشعارات تقدم ضغط ورفع الفيديوهات في الخلفية"
            }

            manager.createNotificationChannel(announcementsChannel)
            manager.createNotificationChannel(messagesChannel)
            manager.createNotificationChannel(activityChannel)
            manager.createNotificationChannel(uploadsChannel)
        }
    }

    fun showNotificationOnce(
        context: Context,
        uniqueKey: String,
        title: String,
        body: String,
        isAnnouncement: Boolean,
        channelOverride: String? = null
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val delivered = prefs.getStringSet(KEY_DELIVERED_IDS, emptySet())?.toMutableSet()
            ?: mutableSetOf()
        if (uniqueKey in delivered) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            uniqueKey.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = channelOverride ?: if (isAnnouncement) CHANNEL_ANNOUNCEMENTS else CHANNEL_ACTIVITY
        val priority = if (isAnnouncement || channelId == CHANNEL_MESSAGES) {
            NotificationCompat.PRIORITY_HIGH
        } else {
            NotificationCompat.PRIORITY_DEFAULT
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(priority)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            ) {
                NotificationManagerCompat.from(context).notify(uniqueKey.hashCode(), notification)
                delivered.add(uniqueKey)
                val trimmed = if (delivered.size > 150) {
                    delivered.toList().takeLast(150).toSet()
                } else {
                    delivered
                }
                prefs.edit().putStringSet(KEY_DELIVERED_IDS, trimmed).apply()
            }
        }
    }

    fun buildUploadProgressNotification(
        context: Context,
        title: String,
        body: String,
        progressPct: Int,
        indeterminate: Boolean
    ): android.app.Notification {
        ensureChannels(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            UPLOAD_PROGRESS_NOTIF_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(context, CHANNEL_UPLOADS)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setProgress(100, progressPct.coerceIn(0, 100), indeterminate)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .build()
    }

    fun showUploadFinishedNotification(
        context: Context,
        title: String,
        body: String,
        isError: Boolean
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            UPLOAD_DONE_NOTIF_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ACTIVITY)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setPriority(if (isError) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            ) {
                NotificationManagerCompat.from(context).notify(UPLOAD_DONE_NOTIF_ID, notification)
            }
        }
    }
}

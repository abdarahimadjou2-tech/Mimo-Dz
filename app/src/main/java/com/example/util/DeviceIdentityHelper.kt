package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import androidx.annotation.VisibleForTesting
import java.security.MessageDigest
import java.util.UUID

object DeviceIdentityHelper {
    private const val PREFS_NAME = "mimo_device_identity"
    private const val KEY_FALLBACK_ID = "fallback_device_id"
    private const val EMULATOR_BUG_ANDROID_ID = "9774d56d682e549c"

    @SuppressLint("HardwareIds")
    fun getDeviceHash(context: Context): String {
        val appCtx = context.applicationContext
        val androidId = runCatching {
            Settings.Secure.getString(appCtx.contentResolver, Settings.Secure.ANDROID_ID)
        }.getOrNull()?.trim().orEmpty()

        val stableRaw = if (androidId.isNotBlank() && !androidId.equals(EMULATOR_BUG_ANDROID_ID, ignoreCase = true)) {
            androidId
        } else {
            val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.getString(KEY_FALLBACK_ID, null)?.takeIf { it.isNotBlank() }
                ?: UUID.randomUUID().toString().also { generated ->
                    prefs.edit().putString(KEY_FALLBACK_ID, generated).apply()
                }
        }
        return hashDeviceId(stableRaw)
    }

    @VisibleForTesting
    fun hashDeviceId(rawId: String): String {
        val normalized = rawId.trim().lowercase()
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("mimo_dz_dev:$normalized".toByteArray(Charsets.UTF_8))
        return buildString(digest.size * 2) {
            for (b in digest) {
                val i = b.toInt() and 0xFF
                append("0123456789abcdef"[i ushr 4])
                append("0123456789abcdef"[i and 0x0F])
            }
        }
    }
}

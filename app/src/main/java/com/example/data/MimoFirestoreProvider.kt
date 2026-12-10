package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import java.util.concurrent.atomic.AtomicBoolean

object MimoFirestoreProvider {
    private val settingsApplied = AtomicBoolean(false)

    fun get(context: Context): FirebaseFirestore {
        val appCtx = context.applicationContext
        val db = FirebaseFirestore.getInstance(appCtx.getString(R.string.firestore_database_id))
        if (settingsApplied.compareAndSet(false, true)) {
            runCatching {
                val cacheSettings = PersistentCacheSettings.newBuilder()
                    .setSizeBytes(100L * 1024L * 1024L) // 100 MB offline & weak-network disk cache
                    .build()
                db.firestoreSettings = FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(cacheSettings)
                    .build()
            }
        }
        return db
    }
}

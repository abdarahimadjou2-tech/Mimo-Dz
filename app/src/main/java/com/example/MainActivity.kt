package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.example.data.AuthRepository
import com.example.data.FirestoreRepository
import com.example.moderation.configureAppCheck
import com.example.navigation.AppNavigation
import com.example.service.BackgroundNotificationScheduler
import com.example.ui.components.AdMobSdkCoordinator
import com.example.ui.theme.MimoDzTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                lifecycleScope.launch(Dispatchers.IO) {
                    if (AuthRepository.isFirebaseConfigured(applicationContext) && Firebase.auth.currentUser != null) {
                        BackgroundNotificationScheduler.schedulePeriodic(applicationContext)
                        runCatching { FirestoreRepository(applicationContext).updateUserPresence(true) }
                    }
                }
            }

            override fun onStop(owner: LifecycleOwner) {
                lifecycleScope.launch(Dispatchers.IO) {
                    if (AuthRepository.isFirebaseConfigured(applicationContext) && Firebase.auth.currentUser != null) {
                        BackgroundNotificationScheduler.schedulePeriodic(applicationContext)
                        BackgroundNotificationScheduler.scheduleSoonAfterBackground(applicationContext)
                        runCatching { FirestoreRepository(applicationContext).updateUserPresence(false) }
                    }
                }
            }
        })
        setContent {
            MimoDzTheme {
                AppNavigation()
            }
        }
        window?.decorView?.post {
            lifecycleScope.launch {
                delay(750L)
                withContext(Dispatchers.IO) {
                    AdMobSdkCoordinator.initialize(applicationContext)
                }
            }
        }
    }
}

package com.example

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.example.data.FirestoreRepository
import com.example.navigation.AppNavigation
import com.example.ui.theme.MimoDzTheme
import com.google.android.gms.ads.MobileAds
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                if (Firebase.auth.currentUser != null) {
                    lifecycleScope.launch(Dispatchers.IO) {
                        runCatching { FirestoreRepository(applicationContext).updateUserPresence(true) }
                    }
                }
            }

            override fun onStop(owner: LifecycleOwner) {
                if (Firebase.auth.currentUser != null) {
                    lifecycleScope.launch(Dispatchers.IO) {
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
        lifecycleScope.launch(Dispatchers.IO) {
            runCatching {
                MobileAds.initialize(applicationContext) {}
            }.onFailure { err ->
                Log.w("MimoDzAdMob", "MobileAds init deferred/skipped: ${err.message}")
            }
        }
    }
}

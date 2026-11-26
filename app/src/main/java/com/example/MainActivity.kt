package com.example

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.navigation.AppNavigation
import com.example.ui.theme.MimoDzTheme
import com.google.android.gms.ads.MobileAds

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching {
            MobileAds.initialize(this) {}
        }.onFailure { err ->
            Log.w("MimoDzAdMob", "MobileAds init deferred/skipped: ${err.message}")
        }
        enableEdgeToEdge()
        setContent {
            MimoDzTheme {
                AppNavigation()
            }
        }
    }
}

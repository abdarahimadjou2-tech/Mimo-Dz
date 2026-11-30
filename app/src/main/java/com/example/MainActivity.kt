package com.example

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.example.navigation.AppNavigation
import com.example.ui.theme.MimoDzTheme
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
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

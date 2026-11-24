package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.credentials.CredentialManager
import com.example.data.AuthRepository
import com.example.navigation.AppNavigation
import com.example.ui.theme.MimoDzTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MimoDzTheme {
                val credentialManager = remember { CredentialManager.create(this) }
                LaunchedEffect(Unit) {
                    AuthRepository.attemptAutoSignIn(this@MainActivity, credentialManager)
                }
                AppNavigation()
            }
        }
    }
}

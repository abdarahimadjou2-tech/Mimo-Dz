package com.example.data

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import com.example.R
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

object AuthRepository {

    private const val TAG = "AuthRepository"
    const val BOOTSTRAPPED_ADMIN_EMAIL = "abdarahimadjou10@gmail.com"
    private val BOOTSTRAPPED_ADMIN_EMAILS = setOf(
        BOOTSTRAPPED_ADMIN_EMAIL,
        "abdarahimadjou2@gmail.com"
    )

    private tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

    private fun resolveDefaultWebClientId(context: Context): String? {
        return try {
            context.getString(R.string.default_web_client_id).takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            Log.w(TAG, "default_web_client_id lookup failed", e)
            null
        }
    }

    fun isFirebaseConfigured(context: Context): Boolean {
        return FirebaseApp.getApps(context).isNotEmpty()
    }

    fun authStateFlow(auth: FirebaseAuth = Firebase.auth): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun attemptAutoSignIn(
        context: Context,
        credentialManager: CredentialManager
    ): Result<FirebaseUser?> {
        if (!isFirebaseConfigured(context)) return Result.success(null)
        val existing = Firebase.auth.currentUser
        if (existing != null) return Result.success(existing)

        val clientId = resolveDefaultWebClientId(context)
        if (clientId == null) {
            Log.w(TAG, "default_web_client_id missing for auto sign-in")
            return Result.success(null)
        }

        return try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(clientId)
                .setAutoSelectEnabled(true)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credContext = context.findActivity() ?: context
            val result = credentialManager.getCredential(credContext, request)
            val cred = result.credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val authResult = Firebase.auth
                    .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                    .await()
                Result.success(authResult.user)
            } else {
                Result.success(null)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.d(TAG, "Silent auto sign-in skipped: ${e.message}")
            Result.success(null)
        }
    }

    suspend fun signInWithGoogle(
        activityContext: Context,
        credentialManager: CredentialManager
    ): Result<FirebaseUser> {
        if (!isFirebaseConfigured(activityContext)) {
            return Result.failure(
                IllegalStateException("ملف إعدادات Firebase (google-services.json) غير مرفق بهذه النسخة")
            )
        }
        val clientId = resolveDefaultWebClientId(activityContext)
            ?: return Result.failure(
                IllegalStateException("إعدادات تسجيل الدخول عبر Google غير مكتملة")
            )

        val credContext = activityContext.findActivity() ?: activityContext
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        suspend fun signInWithCredential(credential: androidx.credentials.Credential): Result<FirebaseUser> {
            return if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authResult = Firebase.auth
                    .signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))
                    .await()
                val user = authResult.user
                    ?: return Result.failure(IllegalStateException("تعذر الحصول على بيانات الحساب"))
                Result.success(user)
            } else {
                Result.failure(IllegalStateException("نوع بيانات الاعتماد غير مدعوم"))
            }
        }

        return try {
            val credential = credentialManager.getCredential(credContext, request).credential
            signInWithCredential(credential)
        } catch (e: GetCredentialCancellationException) {
            val detail = e.errorMessage?.toString().orEmpty()
            val isExplicitUserCancel =
                detail.contains("cancelled by the user", ignoreCase = true) ||
                    detail.contains("canceled by the user", ignoreCase = true)
            if (isExplicitUserCancel) {
                Log.w(TAG, "Google Sign-In cancelled by user: $detail", e)
                return Result.failure(e)
            }
            // Fallback to GetGoogleIdOption when Play Services bottom sheet throws [16] Account reauth failed
            try {
                val fallbackOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(clientId)
                    .setAutoSelectEnabled(false)
                    .build()
                val fallbackRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(fallbackOption)
                    .build()
                val credential = credentialManager.getCredential(credContext, fallbackRequest).credential
                signInWithCredential(credential)
            } catch (fallbackErr: CancellationException) {
                throw fallbackErr
            } catch (fallbackErr: Exception) {
                Log.w(TAG, "Google Sign-In fallback also failed: ${fallbackErr.message}", fallbackErr)
                Result.failure(e)
            }
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google account available on device: ${e.message}", e)
            Result.failure(
                IllegalStateException("لا يوجد حساب Google مسجّل على هذا الجهاز. أضف حساب Google من إعدادات الهاتف ثم أعد المحاولة.")
            )
        } catch (e: GetCredentialException) {
            Log.e(TAG, "Credential Manager error during Google Sign-In", e)
            Result.failure(
                IllegalStateException(e.errorMessage?.toString() ?: "تعذر الاتصال بخدمة تسجيل الدخول عبر Google")
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed", e)
            Result.failure(e)
        }
    }

    suspend fun signOut(credentialManager: CredentialManager) {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
            }
        }
    }

    suspend fun ensureFreshAuthForDeletion(
        activityContext: Context,
        credentialManager: CredentialManager
    ): Result<Unit> {
        val user = Firebase.auth.currentUser
            ?: return Result.failure(IllegalStateException("لا يوجد حساب مسجل حالياً"))
        val lastSignInMs = user.metadata?.lastSignInTimestamp ?: 0L
        val fourMinutesMs = 4 * 60 * 1000L
        if (System.currentTimeMillis() - lastSignInMs <= fourMinutesMs) {
            return Result.success(Unit)
        }

        val clientId = resolveDefaultWebClientId(activityContext)
            ?: return Result.failure(
                IllegalStateException("إعدادات إعادة التحقق عبر Google غير مكتملة")
            )

        return try {
            val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()
            val credContext = activityContext.findActivity() ?: activityContext
            val credential = credentialManager.getCredential(credContext, request).credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                user.reauthenticate(GoogleAuthProvider.getCredential(idToken, null)).await()
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException("تعذر التحقق من الهوية قبل الحذف"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Re-authentication failed before account deletion: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun deleteCurrentAccount(credentialManager: CredentialManager): Result<Unit> {
        return withContext(NonCancellable) {
            try {
                val user = Firebase.auth.currentUser
                if (user != null) {
                    user.delete().await()
                }
                try {
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                } catch (_: Exception) {
                }
                Result.success(Unit)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to delete Firebase Auth user", e)
                Firebase.auth.signOut()
                Result.failure(e)
            }
        }
    }

    data class AdminAccessInfo(
        val isAdmin: Boolean = false,
        val isSuperAdmin: Boolean = false
    )

    fun isCurrentUserSuperAdmin(): Boolean {
        val user = Firebase.auth.currentUser ?: return false
        val email = user.email?.lowercase().orEmpty()
        return email in BOOTSTRAPPED_ADMIN_EMAILS && user.isEmailVerified
    }

    suspend fun getCurrentUserAdminAccess(db: FirebaseFirestore): AdminAccessInfo {
        val user = Firebase.auth.currentUser ?: return AdminAccessInfo()
        if (isCurrentUserSuperAdmin()) {
            return AdminAccessInfo(isAdmin = true, isSuperAdmin = true)
        }
        return try {
            val snap = db.collection("admins").document(user.uid).get().await()
            val active = snap.exists() && (snap.getBoolean("active") != false)
            AdminAccessInfo(isAdmin = active, isSuperAdmin = false)
        } catch (e: Exception) {
            Log.w(TAG, "Admin lookup failed: ${e.message}")
            AdminAccessInfo()
        }
    }

    suspend fun isCurrentUserAdmin(db: FirebaseFirestore): Boolean {
        return getCurrentUserAdminAccess(db).isAdmin
    }
}

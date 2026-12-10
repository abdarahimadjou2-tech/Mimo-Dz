package com.example.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?
): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

fun formatFirestoreUserMessage(error: Throwable?, fallback: String): String {
    if (error == null) return fallback
    val causes = generateSequence(error) { it.cause }.toList()
    val firestoreEx = causes.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
    val combinedMsg = causes.mapNotNull { it.message }.joinToString(" ").lowercase()

    if (firestoreEx?.code == FirebaseFirestoreException.Code.RESOURCE_EXHAUSTED ||
        combinedMsg.contains("quota exceeded") ||
        combinedMsg.contains("resource_exhausted") ||
        combinedMsg.contains("free daily read units")
    ) {
        return "تم بلوغ الحد اليومي المجاني لقاعدة البيانات مؤقتاً (حصة الخطة المجانية). سيتم إعادة تصفير الحصة تلقائياً غداً، أو يمكن للإدارة ترقية خطة Firebase."
    }
    if (firestoreEx?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
        combinedMsg.contains("permission_denied") ||
        combinedMsg.contains("missing or insufficient permissions")
    ) {
        return "تعذر إتمام العملية بسبب قيود الصلاحيات الحالية."
    }
    if (firestoreEx?.code == FirebaseFirestoreException.Code.UNAVAILABLE ||
        firestoreEx?.code == FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ||
        combinedMsg.contains("unavailable") ||
        combinedMsg.contains("offline")
    ) {
        return "الاتصال بقاعدة البيانات غير متاح حالياً، تحقق من الإنترنت وحاول مجدداً."
    }
    return (firestoreEx ?: error).localizedMessage?.takeIf { it.isNotBlank() } ?: fallback
}


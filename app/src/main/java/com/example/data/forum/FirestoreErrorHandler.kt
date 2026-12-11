package com.example.data.forum

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType {
    CREATE,
    UPDATE,
    DELETE,
    GET,
    LIST,
    WRITE
}

data class FirestoreErrorInfo(
    val error: String,
    val operationType: OperationType,
    val path: String?,
    val userId: String?,
    val providerIds: List<String>
) {
    fun toJsonString(): String = JSONObject().apply {
        put("error", error)
        put("operationType", operationType.name.lowercase())
        put("path", path ?: JSONObject.NULL)
        put("authInfo", JSONObject().apply {
            put("userId", userId ?: JSONObject.NULL)
            put("providerInfo", JSONArray(providerIds))
        })
    }.toString()
}

fun handleFirestoreError(
    error: Throwable,
    operationType: OperationType,
    path: String?
): Nothing {
    val auth = runCatching { Firebase.auth }.getOrNull()
    val user = auth?.currentUser
    val codePrefix = (error as? FirebaseFirestoreException)?.code?.name?.let { "[$it] " }.orEmpty()
    val errInfo = FirestoreErrorInfo(
        error = "$codePrefix${error.message ?: error.toString()}",
        operationType = operationType,
        path = path,
        userId = user?.uid,
        providerIds = user?.providerData?.map { it.providerId } ?: emptyList()
    )
    Log.e("FirestoreError", "Firestore Error: ${errInfo.toJsonString()}", error)
    throw IllegalStateException(errInfo.toJsonString(), error)
}

package com.example.data.forum

import android.content.Context
import com.example.R
import com.example.domain.model.ForumCategory
import com.example.domain.model.ForumSeverity
import com.example.domain.model.IntelReply
import com.example.domain.model.IntelThread
import com.example.domain.model.UserAliasProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ForumRepository(context: Context) {

    private val appContext = context.applicationContext

    private val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
    }

    private fun requireUserId(): String =
        Firebase.auth.currentUser?.uid
            ?: throw SecurityException("Sesi Google Sign-In dibutuhkan untuk mengakses forum intel.")

    fun observeUserAlias(uid: String): Flow<UserAliasProfile?> = callbackFlow {
        val path = "users/$uid"
        val registration = db.collection("users")
            .document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    try {
                        handleFirestoreError(error, OperationType.GET, path)
                    } catch (wrapped: Throwable) {
                        close(wrapped)
                    }
                    return@addSnapshotListener
                }
                val profile = snapshot?.toObject(
                    UserAliasProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                trySend(profile)
            }
        awaitClose { registration.remove() }
    }

    fun observePublicThreads(): Flow<List<IntelThread>> = callbackFlow {
        val path = "intel_threads"
        val registration = db.collection("intel_threads")
            .whereEqualTo("visibility", "public")
            .limit(100)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    try {
                        handleFirestoreError(error, OperationType.LIST, path)
                    } catch (wrapped: Throwable) {
                        close(wrapped)
                    }
                    return@addSnapshotListener
                }
                val items = snapshot?.documents.orEmpty()
                    .mapNotNull { doc ->
                        doc.toObject(
                            IntelThread::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                trySend(items)
            }
        awaitClose { registration.remove() }
    }

    fun observeReplies(threadId: String): Flow<List<IntelReply>> = callbackFlow {
        val path = "intel_threads/$threadId/replies"
        val registration = db.collection("intel_threads")
            .document(threadId)
            .collection("replies")
            .whereEqualTo("visibility", "public")
            .limit(100)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    try {
                        handleFirestoreError(error, OperationType.LIST, path)
                    } catch (wrapped: Throwable) {
                        close(wrapped)
                    }
                    return@addSnapshotListener
                }
                val items = snapshot?.documents.orEmpty()
                    .mapNotNull { doc ->
                        doc.toObject(
                            IntelReply::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }
                    .sortedBy { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
                trySend(items)
            }
        awaitClose { registration.remove() }
    }

    suspend fun upsertUserAlias(alias: String, specialty: String): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: SecurityException) {
            return Result.failure(e)
        }
        val cleanAlias = alias.trim().take(32)
        val cleanSpecialty = specialty.trim().take(48)
        if (cleanAlias.length < 2) {
            return Result.failure(IllegalArgumentException("Alias minimal 2 karakter."))
        }
        val path = "users/$uid"
        return try {
            val payload = mapOf(
                "uid" to uid,
                "alias" to cleanAlias,
                "specialty" to cleanSpecialty,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).set(payload).await()
            Result.success(Unit)
        } catch (e: Exception) {
            runCatching { handleFirestoreError(e, OperationType.WRITE, path) }
                .fold(onSuccess = { Result.success(Unit) }, onFailure = { Result.failure(it) })
        }
    }

    suspend fun createThread(
        authorAlias: String,
        category: ForumCategory,
        severity: ForumSeverity,
        title: String,
        body: String,
        targetIndicator: String
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: SecurityException) {
            return Result.failure(e)
        }
        val cleanAlias = authorAlias.trim().ifBlank { "node_${uid.take(6)}" }.take(32)
        val cleanTitle = title.trim().take(140)
        val cleanBody = body.trim().take(4000)
        val cleanTarget = targetIndicator.trim().take(180).takeIf { it.isNotEmpty() }

        if (cleanTitle.length < 4) {
            return Result.failure(IllegalArgumentException("Judul intel minimal 4 karakter."))
        }
        if (cleanBody.length < 8) {
            return Result.failure(IllegalArgumentException("Isi analisis minimal 8 karakter."))
        }

        val docRef = db.collection("intel_threads").document()
        val path = "intel_threads/${docRef.id}"
        return try {
            val payload = mapOf(
                "authorUid" to uid,
                "authorAlias" to cleanAlias,
                "category" to category.wireValue,
                "severity" to severity.wireValue,
                "title" to cleanTitle,
                "body" to cleanBody,
                "targetIndicator" to cleanTarget,
                "visibility" to "public",
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: Exception) {
            runCatching { handleFirestoreError(e, OperationType.CREATE, path) }
                .fold(onSuccess = { Result.success(Unit) }, onFailure = { Result.failure(it) })
        }
    }

    suspend fun deleteThread(threadId: String): Result<Unit> {
        try {
            requireUserId()
        } catch (e: SecurityException) {
            return Result.failure(e)
        }
        val path = "intel_threads/$threadId"
        return try {
            db.collection("intel_threads").document(threadId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            runCatching { handleFirestoreError(e, OperationType.DELETE, path) }
                .fold(onSuccess = { Result.success(Unit) }, onFailure = { Result.failure(it) })
        }
    }

    suspend fun createReply(
        threadId: String,
        authorAlias: String,
        body: String
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: SecurityException) {
            return Result.failure(e)
        }
        val cleanAlias = authorAlias.trim().ifBlank { "node_${uid.take(6)}" }.take(32)
        val cleanBody = body.trim().take(2000)
        if (cleanBody.length < 2) {
            return Result.failure(IllegalArgumentException("Balasan minimal 2 karakter."))
        }

        val docRef = db.collection("intel_threads")
            .document(threadId)
            .collection("replies")
            .document()
        val path = "intel_threads/$threadId/replies/${docRef.id}"
        return try {
            val payload = mapOf(
                "threadId" to threadId,
                "authorUid" to uid,
                "authorAlias" to cleanAlias,
                "body" to cleanBody,
                "visibility" to "public",
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: Exception) {
            runCatching { handleFirestoreError(e, OperationType.CREATE, path) }
                .fold(onSuccess = { Result.success(Unit) }, onFailure = { Result.failure(it) })
        }
    }

    suspend fun deleteReply(threadId: String, replyId: String): Result<Unit> {
        try {
            requireUserId()
        } catch (e: SecurityException) {
            return Result.failure(e)
        }
        val path = "intel_threads/$threadId/replies/$replyId"
        return try {
            db.collection("intel_threads")
                .document(threadId)
                .collection("replies")
                .document(replyId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            runCatching { handleFirestoreError(e, OperationType.DELETE, path) }
                .fold(onSuccess = { Result.success(Unit) }, onFailure = { Result.failure(it) })
        }
    }
}

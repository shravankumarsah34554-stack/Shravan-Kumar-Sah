package com.example.data

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class GrandGtRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireAdminAuth(): String {
        val user = auth.currentUser
            ?: throw IllegalStateException("Administrator authentication required.")
        return user.uid
    }

    suspend fun verifyIsAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (user.email.equals(OfficialLinks.ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified) {
            return true
        }
        return try {
            val doc = db.collection("admins").document(user.uid).get().await()
            doc.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/${user.uid}")
            false
        }
    }

    fun observeAppConfig(): Flow<AppConfig> =
        db.collection("app_config").document("main")
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(
                        AppConfig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: AppConfig()
                } else {
                    AppConfig()
                }
            }
            .catch { error ->
                logAndRethrowIfNeeded(error, OperationType.GET, "app_config/main")
            }

    fun observeCategories(): Flow<List<Category>> =
        db.collection("categories")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    Category::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedBy { it.sortOrder }
            }
            .catch { error ->
                logAndRethrowIfNeeded(error, OperationType.LIST, "categories")
            }

    fun observeGamingFiles(): Flow<List<GamingFile>> =
        db.collection("gaming_files")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    GamingFile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logAndRethrowIfNeeded(error, OperationType.LIST, "gaming_files")
            }

    fun observeStudyMaterials(): Flow<List<StudyMaterial>> =
        db.collection("study_materials")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    StudyMaterial::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logAndRethrowIfNeeded(error, OperationType.LIST, "study_materials")
            }

    fun observeUpdates(): Flow<List<UpdateItem>> =
        db.collection("updates")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    UpdateItem::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedWith(
                    compareByDescending<UpdateItem> { it.pinned }
                        .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                )
            }
            .catch { error ->
                logAndRethrowIfNeeded(error, OperationType.LIST, "updates")
            }

    fun observeNotifications(): Flow<List<AppNotification>> =
        db.collection("notifications")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    AppNotification::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logAndRethrowIfNeeded(error, OperationType.LIST, "notifications")
            }

    private fun logAndRethrowIfNeeded(
        error: Throwable,
        operationType: OperationType,
        path: String
    ): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: error
        handleFirestoreError(exceptionToLog, operationType, path)
        throw error
    }

    suspend fun saveAppConfig(config: AppConfig): Result<Unit> {
        val path = "app_config/main"
        return try {
            requireAdminAuth()
            require(isValidHttpUrl(config.youtubeUrl)) { "YouTube URL must start with http:// or https://" }
            require(isValidHttpUrl(config.telegramUrl)) { "Telegram URL must start with http:// or https://" }
            require(config.whatsappChannelUrl.isBlank() || isValidHttpUrl(config.whatsappChannelUrl)) {
                "WhatsApp Channel URL must start with http:// or https://"
            }
            require(config.whatsappGroupUrl.isBlank() || isValidHttpUrl(config.whatsappGroupUrl)) {
                "WhatsApp Group URL must start with http:// or https://"
            }
            require(config.youtubeLiveUrl.isBlank() || isValidHttpUrl(config.youtubeLiveUrl)) {
                "YouTube Live URL must start with http:// or https://"
            }
            val docRef = db.collection("app_config").document("main")
            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                docRef.update(config.toUpdateMap()).await()
            } else {
                docRef.set(config.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertCategory(category: Category): Result<Unit> {
        val isCreate = category.id.isBlank()
        val path = if (isCreate) "categories" else "categories/${category.id}"
        return try {
            requireAdminAuth()
            require(category.name.isNotBlank() && category.name.length <= 60) {
                "Category name must be 1–60 characters."
            }
            val col = db.collection("categories")
            if (isCreate) {
                col.document().set(category.toCreateMap()).await()
            } else {
                col.document(category.id).update(category.toUpdateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(categoryId: String): Result<Unit> {
        val path = "categories/$categoryId"
        return try {
            requireAdminAuth()
            require(categoryId.isNotBlank()) { "Category ID missing." }
            db.collection("categories").document(categoryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertGamingFile(file: GamingFile): Result<Unit> {
        val isCreate = file.id.isBlank()
        val path = if (isCreate) "gaming_files" else "gaming_files/${file.id}"
        return try {
            requireAdminAuth()
            require(file.title.isNotBlank() && file.title.length <= 120) {
                "File name must be 1–120 characters."
            }
            require(isValidHttpUrl(file.fileUrl)) {
                "File URL must be a valid http:// or https:// URL."
            }
            val col = db.collection("gaming_files")
            if (isCreate) {
                col.document().set(file.toCreateMap()).await()
            } else {
                col.document(file.id).update(file.toUpdateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteGamingFile(fileId: String): Result<Unit> {
        val path = "gaming_files/$fileId"
        return try {
            requireAdminAuth()
            require(fileId.isNotBlank()) { "File ID missing." }
            db.collection("gaming_files").document(fileId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertStudyMaterial(material: StudyMaterial): Result<Unit> {
        val isCreate = material.id.isBlank()
        val path = if (isCreate) "study_materials" else "study_materials/${material.id}"
        return try {
            requireAdminAuth()
            require(material.title.isNotBlank() && material.title.length <= 140) {
                "Title must be 1–140 characters."
            }
            require(material.className.isNotBlank() && material.subject.isNotBlank() && material.chapter.isNotBlank()) {
                "Class, Subject, and Chapter are required."
            }
            require(material.fileUrl.isBlank() || isValidHttpUrl(material.fileUrl)) {
                "Material URL must start with http:// or https://"
            }
            val col = db.collection("study_materials")
            if (isCreate) {
                col.document().set(material.toCreateMap()).await()
            } else {
                col.document(material.id).update(material.toUpdateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyMaterial(materialId: String): Result<Unit> {
        val path = "study_materials/$materialId"
        return try {
            requireAdminAuth()
            require(materialId.isNotBlank()) { "Material ID missing." }
            db.collection("study_materials").document(materialId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertUpdate(item: UpdateItem): Result<Unit> {
        val isCreate = item.id.isBlank()
        val path = if (isCreate) "updates" else "updates/${item.id}"
        return try {
            requireAdminAuth()
            require(item.title.isNotBlank() && item.title.length <= 140) {
                "Update title must be 1–140 characters."
            }
            require(item.body.isNotBlank() && item.body.length <= 3000) {
                "Update body must be 1–3000 characters."
            }
            require(item.actionUrl.isNullOrBlank() || isValidHttpUrl(item.actionUrl)) {
                "Action URL must start with http:// or https://"
            }
            val col = db.collection("updates")
            if (isCreate) {
                col.document().set(item.toCreateMap()).await()
            } else {
                col.document(item.id).update(item.toUpdateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteUpdate(updateId: String): Result<Unit> {
        val path = "updates/$updateId"
        return try {
            requireAdminAuth()
            require(updateId.isNotBlank()) { "Update ID missing." }
            db.collection("updates").document(updateId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun publishNotification(notification: AppNotification): Result<Unit> {
        val path = "notifications"
        return try {
            requireAdminAuth()
            require(notification.title.isNotBlank() && notification.title.length <= 120) {
                "Notification title must be 1–120 characters."
            }
            require(notification.message.isNotBlank() && notification.message.length <= 500) {
                "Notification message must be 1–500 characters."
            }
            db.collection("notifications").document().set(notification.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNotification(notificationId: String): Result<Unit> {
        val path = "notifications/$notificationId"
        return try {
            requireAdminAuth()
            require(notificationId.isNotBlank()) { "Notification ID missing." }
            db.collection("notifications").document(notificationId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun uploadFileToStorage(
        fileUri: Uri,
        folder: String,
        fileName: String,
        onProgress: (Float) -> Unit
    ): Result<String> {
        return try {
            requireAdminAuth()
            val sanitizedName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val storageRef = FirebaseStorage.getInstance().reference
                .child("$folder/${System.currentTimeMillis()}_$sanitizedName")
            val uploadTask = storageRef.putFile(fileUri)
            uploadTask.addOnProgressListener { snapshot ->
                val total = snapshot.totalByteCount
                if (total > 0) {
                    onProgress((snapshot.bytesTransferred.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                }
            }
            uploadTask.await()
            val downloadUrl = storageRef.downloadUrl.await().toString()
            Result.success(downloadUrl)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("GrandGtStorage", "Upload failed: ${e.message}", e)
            Result.failure(
                IllegalStateException(
                    "Storage upload unavailable (${e.localizedMessage ?: "check Firebase Storage rules"}). You can paste a direct HTTPS download URL instead."
                )
            )
        }
    }
}

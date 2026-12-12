package com.example.viewmodel

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.AppConfig
import com.example.data.AppLanguage
import com.example.data.AppNotification
import com.example.data.Category
import com.example.data.GamingFile
import com.example.data.GamingFileType
import com.example.data.GrandGtRepository
import com.example.data.NotificationHelper
import com.example.data.StudyMaterial
import com.example.data.StudyMaterialType
import com.example.data.UiState
import com.example.data.UpdateCategory
import com.example.data.UpdateItem
import com.example.data.UserPreferences
import com.example.data.UserPreferencesRepository
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed interface AdminAuthState {
    data object SignedOut : AdminAuthState
    data object Authenticating : AdminAuthState
    data class Authorized(val uid: String, val email: String) : AdminAuthState
    data class Unauthorized(val email: String) : AdminAuthState
    data class Error(val message: String) : AdminAuthState
}

sealed interface AdminActionState {
    data object Idle : AdminActionState
    data class Working(val label: String, val progress: Float? = null) : AdminActionState
    data class Success(val message: String) : AdminActionState
    data class Error(val message: String) : AdminActionState
}

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

class MainViewModel(
    private val repository: GrandGtRepository,
    private val prefsRepository: UserPreferencesRepository
) : ViewModel() {

    private val auth: FirebaseAuth = Firebase.auth

    val userPreferences: StateFlow<UserPreferences> = prefsRepository.preferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UserPreferences()
        )

    val appConfigState: StateFlow<UiState<AppConfig>> = repository.observeAppConfig()
        .toUiStateFlow("Failed to load configuration")

    val categoriesState: StateFlow<UiState<List<Category>>> = repository.observeCategories()
        .toUiStateFlow("Failed to load categories")

    val gamingFilesState: StateFlow<UiState<List<GamingFile>>> = repository.observeGamingFiles()
        .toUiStateFlow("Failed to load gaming files")

    val studyMaterialsState: StateFlow<UiState<List<StudyMaterial>>> = repository.observeStudyMaterials()
        .toUiStateFlow("Failed to load study materials")

    val updatesState: StateFlow<UiState<List<UpdateItem>>> = repository.observeUpdates()
        .toUiStateFlow("Failed to load updates")

    val notificationsState: StateFlow<UiState<List<AppNotification>>> = repository.observeNotifications()
        .toUiStateFlow("Failed to load notifications")

    // Gaming filters
    private val _gamingSearchQuery = MutableStateFlow("")
    val gamingSearchQuery: StateFlow<String> = _gamingSearchQuery.asStateFlow()

    private val _selectedGamingType = MutableStateFlow<GamingFileType?>(null)
    val selectedGamingType: StateFlow<GamingFileType?> = _selectedGamingType.asStateFlow()

    private val _selectedGamingCategory = MutableStateFlow<String?>(null)
    val selectedGamingCategory: StateFlow<String?> = _selectedGamingCategory.asStateFlow()

    // Study hierarchy & filters: Class -> Subject -> Chapter -> Material
    private val _studySearchQuery = MutableStateFlow("")
    val studySearchQuery: StateFlow<String> = _studySearchQuery.asStateFlow()

    private val _selectedStudyClass = MutableStateFlow<String?>(null)
    val selectedStudyClass: StateFlow<String?> = _selectedStudyClass.asStateFlow()

    private val _selectedStudySubject = MutableStateFlow<String?>(null)
    val selectedStudySubject: StateFlow<String?> = _selectedStudySubject.asStateFlow()

    private val _selectedStudyChapter = MutableStateFlow<String?>(null)
    val selectedStudyChapter: StateFlow<String?> = _selectedStudyChapter.asStateFlow()

    private val _selectedStudyMaterialType = MutableStateFlow<StudyMaterialType?>(null)
    val selectedStudyMaterialType: StateFlow<StudyMaterialType?> = _selectedStudyMaterialType.asStateFlow()

    // Updates filter
    private val _selectedUpdateCategory = MutableStateFlow<UpdateCategory?>(null)
    val selectedUpdateCategory: StateFlow<UpdateCategory?> = _selectedUpdateCategory.asStateFlow()

    // Admin auth & mutation state
    private val _adminAuthState = MutableStateFlow<AdminAuthState>(AdminAuthState.SignedOut)
    val adminAuthState: StateFlow<AdminAuthState> = _adminAuthState.asStateFlow()

    private val _adminActionState = MutableStateFlow<AdminActionState>(AdminActionState.Idle)
    val adminActionState: StateFlow<AdminActionState> = _adminActionState.asStateFlow()

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        if (user == null) {
            _adminAuthState.value = AdminAuthState.SignedOut
        } else {
            viewModelScope.launch {
                _adminAuthState.value = AdminAuthState.Authenticating
                val isAdmin = repository.verifyIsAdmin()
                _adminAuthState.value = if (isAdmin) {
                    AdminAuthState.Authorized(user.uid, user.email.orEmpty())
                } else {
                    AdminAuthState.Unauthorized(user.email.orEmpty())
                }
            }
        }
    }

    init {
        auth.addAuthStateListener(authStateListener)
    }

    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authStateListener)
    }

    private fun <T> Flow<T>.toUiStateFlow(fallbackError: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, fallbackError, rootError)
                emit(UiState.Error(rootError.localizedMessage ?: fallbackError))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    // Filter setters
    fun setGamingSearchQuery(query: String) {
        _gamingSearchQuery.value = query
    }

    fun setSelectedGamingType(type: GamingFileType?) {
        _selectedGamingType.value = type
    }

    fun setSelectedGamingCategory(category: String?) {
        _selectedGamingCategory.value = category
    }

    fun setStudySearchQuery(query: String) {
        _studySearchQuery.value = query
    }

    fun selectStudyClass(className: String?) {
        _selectedStudyClass.value = className
        _selectedStudySubject.value = null
        _selectedStudyChapter.value = null
    }

    fun selectStudySubject(subject: String?) {
        _selectedStudySubject.value = subject
        _selectedStudyChapter.value = null
    }

    fun selectStudyChapter(chapter: String?) {
        _selectedStudyChapter.value = chapter
    }

    fun setSelectedStudyMaterialType(type: StudyMaterialType?) {
        _selectedStudyMaterialType.value = type
    }

    fun setSelectedUpdateCategory(category: UpdateCategory?) {
        _selectedUpdateCategory.value = category
    }

    // Preferences actions
    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefsRepository.setLanguage(language)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setNotificationsEnabled(enabled)
        }
    }

    fun markNotificationsSeen(totalCount: Int) {
        viewModelScope.launch {
            prefsRepository.markNotificationsSeen(totalCount)
        }
    }

    // Admin authentication via Credential Manager (Admin Portal only)
    fun signInAdmin(context: Context) {
        val activity = context.findActivity()
        if (activity == null) {
            _adminAuthState.value = AdminAuthState.Error("Unable to open sign-in without an Activity context.")
            return
        }
        val clientId = try {
            context.getString(R.string.default_web_client_id)
        } catch (_: Exception) {
            _adminAuthState.value = AdminAuthState.Error("Firebase configuration missing (default_web_client_id).")
            return
        }
        val credentialManager = CredentialManager.create(context)
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()

        _adminAuthState.value = AdminAuthState.Authenticating
        viewModelScope.launch {
            try {
                val result = credentialManager.getCredential(activity, request)
                val cred = result.credential
                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                    auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                    val isAdmin = repository.verifyIsAdmin()
                    val user = auth.currentUser
                    _adminAuthState.value = if (user != null && isAdmin) {
                        AdminAuthState.Authorized(user.uid, user.email.orEmpty())
                    } else {
                        AdminAuthState.Unauthorized(user?.email.orEmpty())
                    }
                } else {
                    _adminAuthState.value = AdminAuthState.Error("Unexpected credential returned.")
                }
            } catch (e: GetCredentialCancellationException) {
                Log.w("Auth", "Admin sign-in cancelled or dismissed: ${e.message}", e)
                _adminAuthState.value = AdminAuthState.SignedOut
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Auth", "Admin sign-in failed", e)
                _adminAuthState.value = AdminAuthState.Error(e.localizedMessage ?: "Admin authentication failed.")
            }
        }
    }

    fun signOutAdmin(context: Context) {
        val credentialManager = CredentialManager.create(context)
        viewModelScope.launch {
            withContext(NonCancellable) {
                try {
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                } catch (e: Exception) {
                    Log.w("Auth", "Failed to clear credential state: ${e.message}")
                } finally {
                    auth.signOut()
                    _adminAuthState.value = AdminAuthState.SignedOut
                }
            }
        }
    }

    fun clearAdminActionState() {
        _adminActionState.value = AdminActionState.Idle
    }

    // Admin CRUD actions
    fun saveAppConfig(config: AppConfig) {
        viewModelScope.launch {
            _adminActionState.value = AdminActionState.Working("Saving configuration...")
            val res = repository.saveAppConfig(config)
            _adminActionState.value = res.fold(
                onSuccess = { AdminActionState.Success("Configuration saved to Firestore") },
                onFailure = { AdminActionState.Error(it.localizedMessage ?: "Failed to save configuration") }
            )
        }
    }

    fun upsertCategory(category: Category) {
        viewModelScope.launch {
            _adminActionState.value = AdminActionState.Working("Saving category...")
            val res = repository.upsertCategory(category)
            _adminActionState.value = res.fold(
                onSuccess = { AdminActionState.Success("Category saved") },
                onFailure = { AdminActionState.Error(it.localizedMessage ?: "Failed to save category") }
            )
        }
    }

    fun deleteCategory(categoryId: String) {
        viewModelScope.launch {
            _adminActionState.value = AdminActionState.Working("Deleting category...")
            val res = repository.deleteCategory(categoryId)
            _adminActionState.value = res.fold(
                onSuccess = { AdminActionState.Success("Category deleted") },
                onFailure = { AdminActionState.Error(it.localizedMessage ?: "Failed to delete category") }
            )
        }
    }

    fun uploadAndSaveGamingFile(
        file: GamingFile,
        pickedUri: Uri?,
        pickedFileName: String?
    ) {
        viewModelScope.launch {
            var targetFile = file
            if (pickedUri != null && !pickedFileName.isNullOrBlank()) {
                _adminActionState.value = AdminActionState.Working("Uploading file...", 0f)
                val uploadRes = repository.uploadFileToStorage(
                    fileUri = pickedUri,
                    folder = "gaming_files",
                    fileName = pickedFileName,
                    onProgress = { progress ->
                        _adminActionState.value = AdminActionState.Working("Uploading file...", progress)
                    }
                )
                val uploadedUrl = uploadRes.getOrElse { err ->
                    _adminActionState.value = AdminActionState.Error(err.localizedMessage ?: "Upload failed")
                    return@launch
                }
                targetFile = file.copy(fileUrl = uploadedUrl)
            }
            _adminActionState.value = AdminActionState.Working("Publishing gaming file...")
            val res = repository.upsertGamingFile(targetFile)
            _adminActionState.value = res.fold(
                onSuccess = { AdminActionState.Success("Gaming file published") },
                onFailure = { AdminActionState.Error(it.localizedMessage ?: "Failed to save gaming file") }
            )
        }
    }

    fun deleteGamingFile(fileId: String) {
        viewModelScope.launch {
            _adminActionState.value = AdminActionState.Working("Deleting gaming file...")
            val res = repository.deleteGamingFile(fileId)
            _adminActionState.value = res.fold(
                onSuccess = { AdminActionState.Success("Gaming file deleted") },
                onFailure = { AdminActionState.Error(it.localizedMessage ?: "Failed to delete gaming file") }
            )
        }
    }

    fun uploadAndSaveStudyMaterial(
        material: StudyMaterial,
        pickedUri: Uri?,
        pickedFileName: String?
    ) {
        viewModelScope.launch {
            var targetMaterial = material
            if (pickedUri != null && !pickedFileName.isNullOrBlank()) {
                _adminActionState.value = AdminActionState.Working("Uploading study file...", 0f)
                val uploadRes = repository.uploadFileToStorage(
                    fileUri = pickedUri,
                    folder = "study_materials",
                    fileName = pickedFileName,
                    onProgress = { progress ->
                        _adminActionState.value = AdminActionState.Working("Uploading study file...", progress)
                    }
                )
                val uploadedUrl = uploadRes.getOrElse { err ->
                    _adminActionState.value = AdminActionState.Error(err.localizedMessage ?: "Upload failed")
                    return@launch
                }
                targetMaterial = material.copy(fileUrl = uploadedUrl)
            }
            _adminActionState.value = AdminActionState.Working("Publishing study material...")
            val res = repository.upsertStudyMaterial(targetMaterial)
            _adminActionState.value = res.fold(
                onSuccess = { AdminActionState.Success("Study material published") },
                onFailure = { AdminActionState.Error(it.localizedMessage ?: "Failed to save study material") }
            )
        }
    }

    fun deleteStudyMaterial(materialId: String) {
        viewModelScope.launch {
            _adminActionState.value = AdminActionState.Working("Deleting study material...")
            val res = repository.deleteStudyMaterial(materialId)
            _adminActionState.value = res.fold(
                onSuccess = { AdminActionState.Success("Study material deleted") },
                onFailure = { AdminActionState.Error(it.localizedMessage ?: "Failed to delete study material") }
            )
        }
    }

    fun upsertUpdate(item: UpdateItem) {
        viewModelScope.launch {
            _adminActionState.value = AdminActionState.Working("Saving update...")
            val res = repository.upsertUpdate(item)
            _adminActionState.value = res.fold(
                onSuccess = { AdminActionState.Success("Update published") },
                onFailure = { AdminActionState.Error(it.localizedMessage ?: "Failed to save update") }
            )
        }
    }

    fun deleteUpdate(updateId: String) {
        viewModelScope.launch {
            _adminActionState.value = AdminActionState.Working("Deleting update...")
            val res = repository.deleteUpdate(updateId)
            _adminActionState.value = res.fold(
                onSuccess = { AdminActionState.Success("Update deleted") },
                onFailure = { AdminActionState.Error(it.localizedMessage ?: "Failed to delete update") }
            )
        }
    }

    fun publishNotification(context: Context, notification: AppNotification) {
        viewModelScope.launch {
            _adminActionState.value = AdminActionState.Working("Publishing notification...")
            val res = repository.publishNotification(notification)
            _adminActionState.value = res.fold(
                onSuccess = {
                    if (userPreferences.value.notificationsEnabled) {
                        NotificationHelper.showLocalNotification(
                            context = context.applicationContext,
                            title = notification.title,
                            body = notification.message,
                            type = notification.typeEnum()
                        )
                    }
                    AdminActionState.Success("Notification published")
                },
                onFailure = { AdminActionState.Error(it.localizedMessage ?: "Failed to publish notification") }
            )
        }
    }

    fun deleteNotification(notificationId: String) {
        viewModelScope.launch {
            _adminActionState.value = AdminActionState.Working("Deleting notification...")
            val res = repository.deleteNotification(notificationId)
            _adminActionState.value = res.fold(
                onSuccess = { AdminActionState.Success("Notification deleted") },
                onFailure = { AdminActionState.Error(it.localizedMessage ?: "Failed to delete notification") }
            )
        }
    }

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}

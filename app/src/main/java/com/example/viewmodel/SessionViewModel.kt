package com.example.viewmodel

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AuthRepository
import com.example.data.FirestoreRepository
import com.example.data.formatFirestoreUserMessage
import com.example.model.AdSettings
import com.example.model.Announcement
import com.example.model.AppNotification
import com.example.model.SponsoredAd
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.model.UserWarningStatus
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SessionViewModel(
    private val repository: FirestoreRepository,
    private val db: FirebaseFirestore,
    private val currentUserId: String,
    private val deviceHash: String = ""
) : ViewModel() {

    val userProfileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(UiState.Error(formatFirestoreUserMessage(rootError, "تعذر تحميل الملف الشخصي")))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val notificationsState: StateFlow<UiState<List<AppNotification>>> = repository.observeNotifications()
        .map<List<AppNotification>, UiState<List<AppNotification>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(UiState.Error(formatFirestoreUserMessage(rootError, "تعذر تحميل الإشعارات")))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val announcementsState: StateFlow<List<Announcement>> = repository.observeAnnouncements()
        .catch { emit(emptyList()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val sponsoredAdsState: StateFlow<List<SponsoredAd>> = repository.observeSponsoredAds()
        .catch { emit(emptyList()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val adSettingsState: StateFlow<AdSettings> = repository.observeAdSettings()
        .catch { emit(AdSettings()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = AdSettings()
        )

    val myWarningStatus: StateFlow<UserWarningStatus?> = repository.moderation().observeMyWarningStatus()
        .catch { emit(null) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = null
        )

    private val _isSuperAdmin = MutableStateFlow(AuthRepository.isCurrentUserSuperAdmin())
    val isSuperAdmin: StateFlow<Boolean> = _isSuperAdmin.asStateFlow()

    private val _deviceLockBlocked = MutableStateFlow(false)
    val deviceLockBlocked: StateFlow<Boolean> = _deviceLockBlocked.asStateFlow()

    init {
        if (_isSuperAdmin.value) {
            viewModelScope.launch(Dispatchers.IO) {
                delay(1500L)
                repository.ensureProductionAdSettingsMigrated()
                repository.seedCommunityIfNeeded(force = false)
            }
        } else if (deviceHash.isNotBlank()) {
            viewModelScope.launch(Dispatchers.IO) {
                val ownerUid = repository.checkDeviceLockOwner(deviceHash).getOrNull()
                if (!ownerUid.isNullOrBlank() && ownerUid != currentUserId) {
                    _deviceLockBlocked.value = true
                }
            }
        }
    }

    val isAdmin: StateFlow<Boolean> = if (AuthRepository.isCurrentUserSuperAdmin()) {
        MutableStateFlow(true).asStateFlow()
    } else {
        repository.observeMyAdminRole(currentUserId)
            .map { role -> role != null && role.active }
            .catch { emit(AuthRepository.isCurrentUserAdmin(db)) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = false
            )
    }

    private val _onboardingBusy = MutableStateFlow(false)
    val onboardingBusy: StateFlow<Boolean> = _onboardingBusy.asStateFlow()

    private val _isDeletingAccount = MutableStateFlow(false)
    val isDeletingAccount: StateFlow<Boolean> = _isDeletingAccount.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    fun clearMessage() {
        _actionMessage.value = null
    }

    fun completeOnboarding(
        firstName: String,
        lastName: String,
        role: UserRole,
        wilayaCode: Int,
        wilayaName: String,
        level: String,
        stream: String,
        cycle: String,
        subject: String,
        cohortKey: String
    ) {
        viewModelScope.launch {
            _onboardingBusy.value = true
            val result = repository.createUserProfile(
                firstName = firstName,
                lastName = lastName,
                role = role,
                wilayaCode = wilayaCode,
                wilayaName = wilayaName,
                level = level,
                stream = stream,
                cycle = cycle,
                subject = subject,
                cohortKey = cohortKey,
                deviceHash = deviceHash
            )
            _onboardingBusy.value = false
            result.onFailure {
                val msg = formatFirestoreUserMessage(it, "حدث خطأ أثناء إنشاء الحساب")
                if (msg.contains("حساب واحد فقط")) {
                    _deviceLockBlocked.value = true
                }
                _actionMessage.value = msg
            }
        }
    }

    fun updateProfile(
        firstName: String,
        lastName: String,
        wilayaCode: Int,
        wilayaName: String,
        level: String,
        stream: String,
        cycle: String,
        subject: String,
        cohortKey: String,
        bio: String
    ) {
        viewModelScope.launch {
            val result = repository.updateUserProfileDetails(
                firstName = firstName,
                lastName = lastName,
                wilayaCode = wilayaCode,
                wilayaName = wilayaName,
                level = level,
                stream = stream,
                cycle = cycle,
                subject = subject,
                cohortKey = cohortKey,
                bio = bio
            )
            _actionMessage.value = if (result.isSuccess) {
                "تم تحديث الملف الشخصي بنجاح"
            } else {
                formatFirestoreUserMessage(result.exceptionOrNull(), "تعذر تحديث الملف الشخصي")
            }
        }
    }

    fun updateProfileAvatar(avatarBase64: String) {
        viewModelScope.launch {
            val result = repository.updateProfileAvatar(avatarBase64)
            _actionMessage.value = if (result.isSuccess) {
                if (avatarBase64.isBlank()) "تم حذف صورة الملف الشخصي" else "تم تحديث صورة الملف الشخصي بنجاح"
            } else {
                formatFirestoreUserMessage(result.exceptionOrNull(), "تعذر تحديث صورة الملف الشخصي")
            }
        }
    }

    fun markAllNotificationsRead(notifications: List<AppNotification>) {
        val unreadIds = notifications.filter { !it.read }.map { it.id }
        if (unreadIds.isEmpty()) return
        viewModelScope.launch {
            repository.markAllNotificationsRead(unreadIds)
        }
    }

    fun recordAdClick(adId: String) {
        viewModelScope.launch {
            repository.recordAdClick(adId)
        }
    }

    fun submitModerationAppeal(appealText: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.moderation().submitAppeal(appealText)
            if (res.isSuccess) {
                _actionMessage.value = "تم إرسال اعتراضك إلى الإدارة للمراجعة بنجاح"
                onDone()
            } else {
                _actionMessage.value = formatFirestoreUserMessage(res.exceptionOrNull(), "تعذر إرسال الاعتراض")
            }
        }
    }

    fun deleteAccount(
        activityContext: Context,
        credentialManager: CredentialManager,
        shortId: String
    ) {
        if (_isDeletingAccount.value) return
        viewModelScope.launch {
            _isDeletingAccount.value = true
            val reauthRes = AuthRepository.ensureFreshAuthForDeletion(activityContext, credentialManager)
            if (reauthRes.isFailure) {
                _isDeletingAccount.value = false
                _actionMessage.value = reauthRes.exceptionOrNull()?.localizedMessage
                    ?: "يرجى تأكيد هويتك عبر Google لإتمام حذف الحساب"
                return@launch
            }
            val dataRes = repository.deleteMyAccountAndData(shortId, deviceHash)
            if (dataRes.isFailure) {
                _isDeletingAccount.value = false
                _actionMessage.value = dataRes.exceptionOrNull()?.localizedMessage
                    ?: "تعذر حذف بيانات الحساب"
                return@launch
            }
            val authRes = AuthRepository.deleteCurrentAccount(credentialManager)
            _isDeletingAccount.value = false
            authRes.onFailure {
                _actionMessage.value = it.localizedMessage
                    ?: "تم حذف بياناتك الشخصية بنجاح"
            }
        }
    }
}

package com.example.viewmodel

import android.content.Context
import android.content.SharedPreferences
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
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONObject

class SessionViewModel(
    private val repository: FirestoreRepository,
    private val db: FirebaseFirestore,
    private val currentUserId: String,
    private val deviceHash: String = "",
    private val prefs: SharedPreferences? = null
) : ViewModel() {

    private val _quotaWarningMessage = MutableStateFlow<String?>(null)
    val quotaWarningMessage: StateFlow<String?> = _quotaWarningMessage.asStateFlow()

    fun clearQuotaWarning() {
        _quotaWarningMessage.value = null
    }

    private val _userProfileState = MutableStateFlow<UiState<UserProfile?>>(
        loadProfileFromPrefs()?.let { UiState.Success(it) } ?: UiState.Loading
    )
    val userProfileState: StateFlow<UiState<UserProfile?>> = _userProfileState.asStateFlow()

    val notificationsState: StateFlow<UiState<List<AppNotification>>> = repository.observeNotifications(12L)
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

    private val _announcementsState = MutableStateFlow<List<Announcement>>(emptyList())
    val announcementsState: StateFlow<List<Announcement>> = _announcementsState.asStateFlow()

    private val _sponsoredAdsState = MutableStateFlow<List<SponsoredAd>>(emptyList())
    val sponsoredAdsState: StateFlow<List<SponsoredAd>> = _sponsoredAdsState.asStateFlow()

    private val _adSettingsState = MutableStateFlow(AdSettings())
    val adSettingsState: StateFlow<AdSettings> = _adSettingsState.asStateFlow()

    private val _myWarningStatus = MutableStateFlow<UserWarningStatus?>(null)
    val myWarningStatus: StateFlow<UserWarningStatus?> = _myWarningStatus.asStateFlow()

    private val _isSuperAdmin = MutableStateFlow(AuthRepository.isCurrentUserSuperAdmin())
    val isSuperAdmin: StateFlow<Boolean> = _isSuperAdmin.asStateFlow()

    private val _isAdmin = MutableStateFlow(AuthRepository.isCurrentUserSuperAdmin())
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _deviceLockBlocked = MutableStateFlow(false)
    val deviceLockBlocked: StateFlow<Boolean> = _deviceLockBlocked.asStateFlow()

    init {
        refreshSessionData(force = false)
        if (_isSuperAdmin.value) {
            viewModelScope.launch(Dispatchers.IO) {
                delay(1500L)
                repository.ensureProductionAdSettingsMigrated(prefs)
                repository.seedCommunityIfNeeded(force = false, prefs = prefs)
            }
        } else if (deviceHash.isNotBlank() && prefs?.getBoolean(profileExistsKey(), false) != true) {
            viewModelScope.launch(Dispatchers.IO) {
                if (repository.getUserProfileFromCache(currentUserId) == null) {
                    val ownerUid = repository.checkDeviceLockOwner(deviceHash).getOrNull()
                    if (!ownerUid.isNullOrBlank() && ownerUid != currentUserId) {
                        _deviceLockBlocked.value = true
                    }
                }
            }
        }
    }

    fun refreshSessionData(force: Boolean = false) {
        viewModelScope.launch {
            val res = repository.getUserProfile(currentUserId, forceRefresh = force)
            res.onSuccess { profile ->
                _quotaWarningMessage.value = null
                if (profile != null) {
                    saveProfileToPrefs(profile)
                }
                _userProfileState.value = UiState.Success(profile)
            }.onFailure { error ->
                val userMsg = formatFirestoreUserMessage(error, "تعذر تحميل الملف الشخصي")
                val fallback = repository.getUserProfileFromCache(currentUserId) ?: loadProfileFromPrefs()
                if (fallback != null) {
                    _quotaWarningMessage.value = userMsg
                    _userProfileState.value = UiState.Success(fallback)
                } else {
                    _userProfileState.value = UiState.Error(userMsg)
                }
            }

            launch(Dispatchers.IO) {
                runCatching { repository.fetchAnnouncementsOnce(10L, forceRefresh = force) }
                    .onSuccess { _announcementsState.value = it }
            }
            launch(Dispatchers.IO) {
                runCatching { repository.fetchSponsoredAdsOnce(20L, forceRefresh = force) }
                    .onSuccess { _sponsoredAdsState.value = it }
            }
            launch(Dispatchers.IO) {
                runCatching { repository.fetchAdSettingsOnce(forceRefresh = force) }
                    .onSuccess { _adSettingsState.value = it }
            }
            launch(Dispatchers.IO) {
                runCatching { repository.moderation().fetchMyWarningStatusOnce(forceRefresh = force) }
                    .onSuccess { _myWarningStatus.value = it }
            }
            if (!_isSuperAdmin.value) {
                launch(Dispatchers.IO) {
                    val role = runCatching {
                        repository.fetchMyAdminRoleOnce(currentUserId, forceRefresh = force)
                    }.getOrNull()
                    _isAdmin.value = (role != null && role.active) || AuthRepository.isCurrentUserAdmin(db)
                }
            }
        }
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
            result.onSuccess { createdProfile ->
                saveProfileToPrefs(createdProfile)
                _userProfileState.value = UiState.Success(createdProfile)
            }.onFailure {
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
                (_userProfileState.value as? UiState.Success)?.data?.let { current ->
                    val updated = current.copy(
                        firstName = firstName.trim().take(40),
                        lastName = lastName.trim().take(40),
                        wilayaCode = wilayaCode.toLong(),
                        wilayaName = wilayaName,
                        level = level,
                        stream = stream,
                        cycle = cycle,
                        subject = subject,
                        cohortKey = cohortKey,
                        bio = bio.trim().take(240)
                    )
                    saveProfileToPrefs(updated)
                    _userProfileState.value = UiState.Success(updated)
                }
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
                (_userProfileState.value as? UiState.Success)?.data?.let { current ->
                    val updated = current.copy(avatarBase64 = avatarBase64)
                    saveProfileToPrefs(updated)
                    _userProfileState.value = UiState.Success(updated)
                }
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

    private fun profileCacheKey(): String = "cached_profile_json_$currentUserId"
    private fun profileExistsKey(): String = "profile_exists_$currentUserId"

    private fun saveProfileToPrefs(profile: UserProfile) {
        val targetPrefs = prefs ?: return
        runCatching {
            val json = JSONObject().apply {
                put("uid", profile.uid)
                put("shortId", profile.shortId)
                put("firstName", profile.firstName)
                put("lastName", profile.lastName)
                put("role", profile.role)
                put("verifiedTeacher", profile.verifiedTeacher)
                put("wilayaCode", profile.wilayaCode)
                put("wilayaName", profile.wilayaName)
                put("level", profile.level)
                put("stream", profile.stream)
                put("cycle", profile.cycle)
                put("subject", profile.subject)
                put("cohortKey", profile.cohortKey)
                put("bio", profile.bio)
                put("studyPoints", profile.studyPoints)
                put("followersCount", profile.followersCount)
                put("followingCount", profile.followingCount)
                put("postsCount", profile.postsCount)
                put("suspended", profile.suspended)
            }.toString()
            targetPrefs.edit()
                .putString(profileCacheKey(), json)
                .putBoolean(profileExistsKey(), true)
                .apply()
        }
    }

    private fun loadProfileFromPrefs(): UserProfile? {
        val raw = prefs?.getString(profileCacheKey(), null) ?: return null
        return runCatching {
            val obj = JSONObject(raw)
            val uid = obj.optString("uid")
            if (uid.isBlank()) return@runCatching null
            UserProfile(
                id = uid,
                uid = uid,
                shortId = obj.optString("shortId"),
                firstName = obj.optString("firstName"),
                lastName = obj.optString("lastName"),
                role = obj.optString("role", UserRole.STUDENT.name),
                verifiedTeacher = obj.optBoolean("verifiedTeacher", false),
                wilayaCode = obj.optLong("wilayaCode", 16L),
                wilayaName = obj.optString("wilayaName", "16 الجزائر"),
                level = obj.optString("level"),
                stream = obj.optString("stream"),
                cycle = obj.optString("cycle"),
                subject = obj.optString("subject"),
                cohortKey = obj.optString("cohortKey", "3AS_SCI"),
                bio = obj.optString("bio"),
                studyPoints = obj.optLong("studyPoints", 0L),
                followersCount = obj.optLong("followersCount", 0L),
                followingCount = obj.optLong("followingCount", 0L),
                postsCount = obj.optLong("postsCount", 0L),
                suspended = obj.optBoolean("suspended", false)
            )
        }.getOrNull()
    }
}

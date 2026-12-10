package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChallengeRepository
import com.example.data.FirestoreRepository
import com.example.data.formatFirestoreUserMessage
import com.example.model.AdPlacement
import com.example.model.AdSettings
import com.example.model.AdminRoleRecord
import com.example.model.Announcement
import com.example.model.AnnouncementPriority
import com.example.model.ChallengeRoom
import com.example.model.DailyVisitRecord
import com.example.model.ModerationConfig
import com.example.model.ModerationLogEntry
import com.example.model.ModerationQueueItem
import com.example.model.Post
import com.example.model.PrivateRoom
import com.example.model.Report
import com.example.model.SponsoredAd
import com.example.model.SupervisorActivityLog
import com.example.model.TargetAudience
import com.example.model.UiState
import com.example.model.UploadedImageRecord
import com.example.model.UserProfile
import com.example.model.UserWarningStatus
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class AdminViewModel(
    private val repository: FirestoreRepository,
    val isSuperAdmin: Boolean = false
) : ViewModel() {

    private val challengeRepo = ChallengeRepository(repository.firestoreDb(), repository.moderation())

    private fun <T> Flow<List<T>>.asUiState(fallbackError: String): StateFlow<UiState<List<T>>> =
        map<List<T>, UiState<List<T>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(UiState.Error(formatFirestoreUserMessage(firestoreError ?: error, fallbackError)))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val reportsState: StateFlow<UiState<List<Report>>> =
        repository.observeAllReports().asUiState("تعذر تحميل البلاغات")

    val allUsersState: StateFlow<UiState<List<UserProfile>>> =
        repository.observeAllUsers().asUiState("تعذر تحميل المستخدمين")

    val allPostsState: StateFlow<UiState<List<Post>>> =
        repository.observeAllPostsAdmin().asUiState("تعذر تحميل المنشورات")

    val allRoomsState: StateFlow<UiState<List<PrivateRoom>>> =
        repository.observeAllRoomsAdmin().asUiState("تعذر تحميل الغرف")

    val allChallengeRoomsState: StateFlow<UiState<List<ChallengeRoom>>> =
        challengeRepo.observeAllChallengeRoomsAdmin().asUiState("تعذر تحميل غرف التحدي")

    private val _selectedVisitDateKey = MutableStateFlow(FirestoreRepository.todayAlgeriaDateKey())
    val selectedVisitDateKey: StateFlow<String> = _selectedVisitDateKey.asStateFlow()

    val dailyVisitsState: StateFlow<UiState<List<DailyVisitRecord>>> = _selectedVisitDateKey
        .flatMapLatest { dateKey ->
            repository.observeDailyVisits(dateKey)
                .map<List<DailyVisitRecord>, UiState<List<DailyVisitRecord>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(UiState.Error(formatFirestoreUserMessage(firestoreError ?: error, "تعذر تحميل سجل الدخول اليومي")))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    fun selectVisitDateKey(dateKey: String) {
        if (dateKey.isNotBlank()) _selectedVisitDateKey.value = dateKey
    }

    val announcementsState: StateFlow<UiState<List<Announcement>>> =
        repository.observeAnnouncements().asUiState("تعذر تحميل الإشعارات المرسلة")

    val adsState: StateFlow<UiState<List<SponsoredAd>>> =
        repository.observeSponsoredAds().asUiState("تعذر تحميل الإعلانات")

    val adSettingsState: StateFlow<AdSettings> = repository.observeAdSettings()
        .catch { emit(AdSettings()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AdSettings())

    val moderationLogsState: StateFlow<UiState<List<ModerationLogEntry>>> =
        repository.moderation().observeAllModerationLogs().asUiState("تعذر تحميل سجل الرقابة")

    val moderationQueueState: StateFlow<UiState<List<ModerationQueueItem>>> =
        repository.moderation().observeModerationQueue().asUiState("تعذر تحميل طابور المراجعة")

    val userWarningsState: StateFlow<UiState<List<UserWarningStatus>>> =
        repository.moderation().observeAllUserWarnings().asUiState("تعذر تحميل قائمة المخالفين")

    val moderationConfigState: StateFlow<ModerationConfig> = repository.moderation().observeModerationConfig()
        .catch { emit(ModerationConfig()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ModerationConfig())

    val uploadedImagesState: StateFlow<UiState<List<UploadedImageRecord>>> =
        repository.observeAllUploadedImages().asUiState("تعذر تحميل الصور المرفوعة")

    val supervisorsState: StateFlow<UiState<List<AdminRoleRecord>>> = if (isSuperAdmin) {
        repository.observeSupervisors().asUiState("تعذر تحميل قائمة المشرفين")
    } else {
        MutableStateFlow<UiState<List<AdminRoleRecord>>>(UiState.Success(emptyList())).asStateFlow()
    }

    val supervisorLogsState: StateFlow<UiState<List<SupervisorActivityLog>>> = if (isSuperAdmin) {
        repository.observeSupervisorActivityLogs().asUiState("تعذر تحميل سجل نشاط المشرفين")
    } else {
        MutableStateFlow<UiState<List<SupervisorActivityLog>>>(UiState.Success(emptyList())).asStateFlow()
    }

    private var actorDisplayName: String = if (isSuperAdmin) "الإدارة" else "مشرف"

    fun updateActorDisplayName(name: String) {
        if (name.isNotBlank()) actorDisplayName = name.trim()
    }

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _adminMessage = MutableStateFlow<String?>(null)
    val adminMessage: StateFlow<String?> = _adminMessage.asStateFlow()

    private val _aiTestState = MutableStateFlow<UiState<String>?>(null)
    val aiTestState: StateFlow<UiState<String>?> = _aiTestState.asStateFlow()

    fun clearMessage() {
        _adminMessage.value = null
    }

    fun clearAiTestResult() {
        _aiTestState.value = null
    }

    fun runAiModerationTest(sampleText: String) {
        val cleaned = sampleText.trim()
        if (cleaned.isBlank()) {
            _aiTestState.value = UiState.Error("أدخل نصاً أو مثالاً بالدارجة أو العربية أو الفرنسية للاختبار")
            return
        }
        viewModelScope.launch {
            _aiTestState.value = UiState.Loading
            val verdict = repository.moderation().testAiModerationForAdmin(cleaned)
            _aiTestState.value = if (verdict.isServiceFailure) {
                UiState.Error("تعذر الاتصال بـ Gemini AI: ${verdict.reason}")
            } else {
                val escapedReason = verdict.reason.replace("\"", "'")
                UiState.Success("{\"safe\": ${verdict.safe}, \"reason\": \"$escapedReason\"}")
            }
        }
    }

    private fun logAction(
        actionType: String,
        targetType: String,
        targetId: String = "",
        targetName: String = "",
        details: String = ""
    ) {
        viewModelScope.launch {
            repository.logSupervisorActivity(
                actorName = actorDisplayName,
                isSuperAdmin = isSuperAdmin,
                actionType = actionType,
                targetType = targetType,
                targetId = targetId,
                targetName = targetName,
                details = details
            )
        }
    }

    fun setSupervisorStatus(targetUser: UserProfile, enable: Boolean) {
        if (!isSuperAdmin || _isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.setUserSupervisorStatus(targetUser, enable, actorDisplayName)
            _isSubmitting.value = false
            _adminMessage.value = if (res.isSuccess) {
                if (enable) "تم تفعيل ${targetUser.fullName} كمشرف بنجاح"
                else "تم سحب صلاحية الإشراف من ${targetUser.fullName}"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر تحديث صلاحيات المشرف"
            }
        }
    }

    fun resolveAndDelete(report: Report) {
        viewModelScope.launch {
            val res = repository.resolveReportAndDeleteContent(report)
            if (res.isSuccess) {
                logAction("حذف محتوى مُبلغ عنه", report.targetType, report.targetId, report.targetAuthorName, report.reason)
            }
            _adminMessage.value = if (res.isSuccess) {
                "تم حذف المحتوى وإغلاق البلاغ"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر تنفيذ الإجراء"
            }
        }
    }

    fun dismissReport(reportId: String) {
        viewModelScope.launch {
            val res = repository.dismissReport(reportId)
            if (res.isSuccess) {
                logAction("تجاهل بلاغ", "REPORT", reportId, "", "تم إغلاق البلاغ بدون حذف")
            }
            _adminMessage.value = if (res.isSuccess) {
                "تم تجاهل البلاغ"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر تجاهل البلاغ"
            }
        }
    }

    fun suspendUser(targetUid: String, suspend: Boolean = true) {
        viewModelScope.launch {
            val res = repository.suspendUser(targetUid, suspend)
            if (res.isSuccess) {
                logAction(if (suspend) "تعليق حساب" else "تفعيل حساب", "USER", targetUid)
            }
            _adminMessage.value = if (res.isSuccess) {
                if (suspend) "تم تعليق حساب المستخدم" else "تم تفعيل حساب المستخدم"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر تحديث حالة الحساب"
            }
        }
    }

    fun verifyTeacher(targetUid: String, verified: Boolean) {
        viewModelScope.launch {
            val res = repository.adminVerifyTeacher(targetUid, verified)
            if (res.isSuccess) {
                logAction(if (verified) "توثيق أستاذ" else "إلغاء توثيق أستاذ", "USER", targetUid)
            }
            _adminMessage.value = if (res.isSuccess) {
                if (verified) "تم توثيق حساب الأستاذ" else "تم إلغاء توثيق الأستاذ"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر تحديث التوثيق"
            }
        }
    }

    fun deleteUser(user: UserProfile) {
        viewModelScope.launch {
            val res = repository.adminDeleteUser(user)
            if (res.isSuccess) {
                logAction("حذف حساب مستخدم", "USER", user.uid, "${user.fullName} (#${user.shortId})")
            }
            _adminMessage.value = if (res.isSuccess) {
                "تم حذف الحساب نهائياً"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر حذف الحساب"
            }
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            val res = repository.adminDeletePost(postId)
            if (res.isSuccess) {
                logAction("حذف منشور", "POST", postId)
            }
            _adminMessage.value = if (res.isSuccess) {
                "تم حذف المنشور بنجاح"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر حذف المنشور"
            }
        }
    }

    fun deleteUploadedImage(record: UploadedImageRecord) {
        viewModelScope.launch {
            val res = repository.adminDeleteUploadedImage(record)
            if (res.isSuccess) {
                logAction("حذف صورة مرفوعة", "IMAGE", record.id, record.uploaderName, record.sourceType)
            }
            _adminMessage.value = if (res.isSuccess) {
                "تم حذف الصورة والمحتوى المرتبط بها نهائياً"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر حذف الصورة"
            }
        }
    }

    fun deleteRoom(roomId: String) {
        viewModelScope.launch {
            val res = repository.adminDeleteRoom(roomId)
            if (res.isSuccess) {
                logAction("حذف غرفة خاصة", "ROOM", roomId)
            }
            _adminMessage.value = if (res.isSuccess) {
                "تم حذف الغرفة الخاصة بنجاح"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر حذف الغرفة"
            }
        }
    }

    fun deleteChallengeRoom(room: ChallengeRoom) {
        viewModelScope.launch {
            val res = challengeRepo.deleteChallengeRoom(room)
            if (res.isSuccess) {
                logAction("حذف غرفة تحدي", "CHALLENGE_ROOM", room.id, room.title)
            }
            _adminMessage.value = if (res.isSuccess) {
                "تم حذف غرفة التحدي نهائياً"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر حذف غرفة التحدي"
            }
        }
    }

    fun sendAnnouncement(
        senderName: String,
        title: String,
        message: String,
        priority: AnnouncementPriority,
        targetAudience: TargetAudience,
        targetWilayaCode: Int,
        targetCohortKey: String,
        onSuccess: () -> Unit = {}
    ) {
        if (_isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.createAnnouncement(
                senderName = senderName,
                title = title,
                message = message,
                priority = priority,
                targetAudience = targetAudience,
                targetWilayaCode = targetWilayaCode,
                targetCohortKey = targetCohortKey
            )
            _isSubmitting.value = false
            if (res.isSuccess) {
                _adminMessage.value = "تم إرسال الإشعار للمستهدفين بنجاح"
                onSuccess()
            } else {
                _adminMessage.value = res.exceptionOrNull()?.localizedMessage ?: "تعذر إرسال الإشعار"
            }
        }
    }

    fun deleteAnnouncement(announcementId: String) {
        viewModelScope.launch {
            val res = repository.deleteAnnouncement(announcementId)
            _adminMessage.value = if (res.isSuccess) {
                "تم حذف الإشعار"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر حذف الإشعار"
            }
        }
    }

    fun createSponsoredAd(
        title: String,
        description: String,
        advertiserName: String,
        ctaText: String,
        targetUrl: String,
        imageBase64: String,
        placement: AdPlacement,
        targetAudience: TargetAudience,
        targetWilayaCode: Int,
        targetCohortKey: String,
        onSuccess: () -> Unit = {}
    ) {
        if (_isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.createSponsoredAd(
                title = title,
                description = description,
                advertiserName = advertiserName,
                ctaText = ctaText,
                targetUrl = targetUrl,
                imageBase64 = imageBase64,
                placement = placement,
                targetAudience = targetAudience,
                targetWilayaCode = targetWilayaCode,
                targetCohortKey = targetCohortKey
            )
            _isSubmitting.value = false
            if (res.isSuccess) {
                _adminMessage.value = "تم نشر الإعلان المموّل بنجاح"
                onSuccess()
            } else {
                _adminMessage.value = res.exceptionOrNull()?.localizedMessage ?: "تعذر نشر الإعلان"
            }
        }
    }

    fun toggleAdActive(adId: String, active: Boolean) {
        viewModelScope.launch {
            val res = repository.toggleSponsoredAdActive(adId, active)
            _adminMessage.value = if (res.isSuccess) {
                if (active) "تم تشغيل الإعلان" else "تم إيقاف الإعلان مؤقتاً"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر تحديث حالة الإعلان"
            }
        }
    }

    fun deleteAd(adId: String) {
        viewModelScope.launch {
            val res = repository.deleteSponsoredAd(adId)
            _adminMessage.value = if (res.isSuccess) {
                "تم حذف الإعلان"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر حذف الإعلان"
            }
        }
    }

    fun saveAdSettings(settings: AdSettings) {
        if (_isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.saveAdSettings(settings)
            _isSubmitting.value = false
            _adminMessage.value = if (res.isSuccess) {
                "تم حفظ إعدادات عرض الإعلانات والإعلان البيني بنجاح"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر حفظ الإعدادات"
            }
        }
    }

    fun approveModerationQueueItem(item: ModerationQueueItem) {
        viewModelScope.launch {
            val res = repository.moderation().approveQueueItem(item)
            if (res.isSuccess) {
                logAction("الموافقة على محتوى معلق", item.contentType, item.id, item.senderName, item.targetType)
            }
            _adminMessage.value = if (res.isSuccess) {
                "تمت الموافقة على المحتوى ونشره بنجاح"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر الموافقة على المحتوى"
            }
        }
    }

    fun rejectAndDeleteQueueItem(itemId: String) {
        viewModelScope.launch {
            val res = repository.moderation().rejectAndDeleteQueueItem(itemId)
            if (res.isSuccess) {
                logAction("رفض محتوى معلق", "MODERATION_QUEUE", itemId)
            }
            _adminMessage.value = if (res.isSuccess) {
                "تم رفض المحتوى وحذف الصورة من التخزين"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر رفض المحتوى"
            }
        }
    }

    fun liftUserPenaltyAndApproveAppeal(targetUid: String, resetStrikes: Boolean = false) {
        viewModelScope.launch {
            val res = repository.moderation().adminLiftPenaltyAndApproveAppeal(targetUid, resetStrikes)
            if (res.isSuccess) {
                logAction("رفع العقوبة وقبول الاعتراض", "USER", targetUid, "", if (resetStrikes) "مع تصفير المخالفات" else "")
            }
            _adminMessage.value = if (res.isSuccess) {
                "تم رفع العقوبة وتفعيل الحساب وقبول الاعتراض"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر رفع العقوبة"
            }
        }
    }

    fun rejectUserAppeal(targetUid: String) {
        viewModelScope.launch {
            val res = repository.moderation().adminRejectAppeal(targetUid)
            if (res.isSuccess) {
                logAction("رفض اعتراض مستخدم", "USER", targetUid)
            }
            _adminMessage.value = if (res.isSuccess) {
                "تم رفض الاعتراض والإبقاء على العقوبة"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر رفض الاعتراض"
            }
        }
    }

    fun saveModerationConfig(config: ModerationConfig) {
        if (_isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.moderation().saveModerationConfig(config)
            _isSubmitting.value = false
            if (res.isSuccess) {
                logAction("تحديث إعدادات الرقابة", "CONFIG", "moderation_config", "", "${config.bannedWords.size} كلمة محظورة")
            }
            _adminMessage.value = if (res.isSuccess) {
                "تم حفظ قائمة الكلمات المحظورة وإعدادات العقوبات بنجاح"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر حفظ إعدادات الفلترة"
            }
        }
    }

    fun seedCommunityContent() {
        if (_isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.seedCommunityIfNeeded(force = true)
            _isSubmitting.value = false
            res.fold(
                onSuccess = { summary ->
                    _adminMessage.value = if (summary.alreadySeeded) {
                        "المحتوى التفاعلي والمحادثات مفعّلة بالكامل في كل المستويات والشعب والولايات."
                    } else {
                        "تمت تعبئة ${summary.createdPosts} منشوراً و ${summary.createdComments} تعليقاً و ${summary.createdMessages} رسالة بالدارجة بنجاح!"
                    }
                },
                onFailure = { err ->
                    _adminMessage.value = formatFirestoreUserMessage(err, "تعذر تعبئة المحتوى التفاعلي")
                }
            )
        }
    }
}

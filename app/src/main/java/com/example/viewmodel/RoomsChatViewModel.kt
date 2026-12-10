package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FirestoreRepository
import com.example.data.QueuedForModerationNotice
import com.example.data.formatFirestoreUserMessage
import com.example.model.AlgerianData
import com.example.model.CohortMessage
import com.example.model.DirectConversation
import com.example.model.DirectMessage
import com.example.model.PrivateRoom
import com.example.model.ReportTargetType
import com.example.model.RoomMessage
import com.example.model.UiState
import com.example.model.UserProfile
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class RoomsChatViewModel(
    private val repository: FirestoreRepository,
    private val currentUserId: String
) : ViewModel() {

    val roomsState: StateFlow<UiState<List<PrivateRoom>>> = repository.observeMyRooms()
        .map<List<PrivateRoom>, UiState<List<PrivateRoom>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error(formatFirestoreUserMessage(firestoreError ?: error, "تعذر تحميل الغرف")))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val publicRoomsState: StateFlow<UiState<List<PrivateRoom>>> = repository.observePublicRooms()
        .map<List<PrivateRoom>, UiState<List<PrivateRoom>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error(formatFirestoreUserMessage(firestoreError ?: error, "تعذر تحميل المجموعات العامة")))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val conversationsState: StateFlow<UiState<List<DirectConversation>>> = repository.observeMyConversations()
        .map<List<DirectConversation>, UiState<List<DirectConversation>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error(formatFirestoreUserMessage(firestoreError ?: error, "تعذر تحميل المحادثات")))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private var currentUserProfile: UserProfile? = null
    private val _activeCohortId = MutableStateFlow("3AS_SCI")
    val activeCohortId: StateFlow<String> = _activeCohortId.asStateFlow()

    private val _pendingCohortMessages = MutableStateFlow<Map<String, List<CohortMessage>>>(emptyMap())
    private val _pendingTeacherGroupMessages = MutableStateFlow<Map<String, List<CohortMessage>>>(emptyMap())
    private val _pendingRoomMessages = MutableStateFlow<Map<String, List<RoomMessage>>>(emptyMap())
    private val _pendingDirectMessages = MutableStateFlow<Map<String, List<DirectMessage>>>(emptyMap())

    private val _olderCohortMessages = MutableStateFlow<List<CohortMessage>>(emptyList())
    private val _hasMoreOlderCohort = MutableStateFlow(true)
    val hasMoreOlderCohort: StateFlow<Boolean> = _hasMoreOlderCohort.asStateFlow()
    private val _isLoadingOlderCohort = MutableStateFlow(false)
    val isLoadingOlderCohort: StateFlow<Boolean> = _isLoadingOlderCohort.asStateFlow()

    val cohortMessagesState: StateFlow<UiState<List<CohortMessage>>> = _activeCohortId
        .flatMapLatest { cohortId ->
            _olderCohortMessages.value = emptyList()
            _hasMoreOlderCohort.value = true
            _isLoadingOlderCohort.value = false
            combine(
                repository.observeCohortMessages(cohortId, limitCount = 20L),
                _olderCohortMessages,
                _pendingCohortMessages
            ) { live, older, pendingMap ->
                val pending = pendingMap[cohortId].orEmpty().filter { p ->
                    live.none { s ->
                        s.authorId == currentUserId &&
                            s.content == p.content &&
                            s.imageBase64 == p.imageBase64
                    }
                }
                val merged = (older + live + pending)
                    .distinctBy { it.id }
                    .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                if (older.isEmpty() && live.size < 20) {
                    _hasMoreOlderCohort.value = false
                }
                merged
            }
                .map<List<CohortMessage>, UiState<List<CohortMessage>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(UiState.Error(formatFirestoreUserMessage(firestoreError ?: error, "تعذر تحميل الدردشة العامة")))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private var lockedTeacherSubject: String? = null
    private val _activeTeacherGroupId = MutableStateFlow("TG_MATH_SEC")
    val activeTeacherGroupId: StateFlow<String> = _activeTeacherGroupId.asStateFlow()

    private val _olderTeacherGroupMessages = MutableStateFlow<List<CohortMessage>>(emptyList())
    private val _hasMoreOlderTeacherGroup = MutableStateFlow(true)
    val hasMoreOlderTeacherGroup: StateFlow<Boolean> = _hasMoreOlderTeacherGroup.asStateFlow()
    private val _isLoadingOlderTeacherGroup = MutableStateFlow(false)
    val isLoadingOlderTeacherGroup: StateFlow<Boolean> = _isLoadingOlderTeacherGroup.asStateFlow()

    val teacherGroupMessagesState: StateFlow<UiState<List<CohortMessage>>> = _activeTeacherGroupId
        .flatMapLatest { groupId ->
            _olderTeacherGroupMessages.value = emptyList()
            _hasMoreOlderTeacherGroup.value = true
            _isLoadingOlderTeacherGroup.value = false
            combine(
                repository.observeCohortMessages(groupId, limitCount = 20L),
                _olderTeacherGroupMessages,
                _pendingTeacherGroupMessages
            ) { live, older, pendingMap ->
                val pending = pendingMap[groupId].orEmpty().filter { p ->
                    live.none { s ->
                        s.authorId == currentUserId &&
                            s.content == p.content &&
                            s.imageBase64 == p.imageBase64
                    }
                }
                val merged = (older + live + pending)
                    .distinctBy { it.id }
                    .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                if (older.isEmpty() && live.size < 20) {
                    _hasMoreOlderTeacherGroup.value = false
                }
                merged
            }
                .map<List<CohortMessage>, UiState<List<CohortMessage>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(UiState.Error(formatFirestoreUserMessage(firestoreError ?: error, "تعذر تحميل مجموعة الأساتذة")))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _activeRoomId = MutableStateFlow<String?>(null)

    private val _olderRoomMessages = MutableStateFlow<List<RoomMessage>>(emptyList())
    private val _hasMoreOlderRoom = MutableStateFlow(true)
    val hasMoreOlderRoom: StateFlow<Boolean> = _hasMoreOlderRoom.asStateFlow()
    private val _isLoadingOlderRoom = MutableStateFlow(false)
    val isLoadingOlderRoom: StateFlow<Boolean> = _isLoadingOlderRoom.asStateFlow()

    val activeRoomState: StateFlow<UiState<PrivateRoom?>> = _activeRoomId
        .flatMapLatest { roomId ->
            if (roomId == null) {
                flow { emit(UiState.Success(null)) }
            } else {
                repository.observeRoom(roomId)
                    .map<PrivateRoom?, UiState<PrivateRoom?>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        emit(UiState.Error(formatFirestoreUserMessage(firestoreError ?: error, "تعذر تحميل الغرفة")))
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val roomMessagesState: StateFlow<UiState<List<RoomMessage>>> = _activeRoomId
        .flatMapLatest { roomId ->
            _olderRoomMessages.value = emptyList()
            _hasMoreOlderRoom.value = true
            _isLoadingOlderRoom.value = false
            if (roomId == null) {
                flow { emit(UiState.Success(emptyList())) }
            } else {
                combine(
                    repository.observeRoomMessages(roomId, limitCount = 20L),
                    _olderRoomMessages,
                    _pendingRoomMessages
                ) { live, older, pendingMap ->
                    val pending = pendingMap[roomId].orEmpty().filter { p ->
                        live.none { s ->
                            s.authorId == currentUserId &&
                                s.content == p.content &&
                                s.imageBase64 == p.imageBase64
                        }
                    }
                    val merged = (older + live + pending)
                        .distinctBy { it.id }
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                    if (older.isEmpty() && live.size < 20) {
                        _hasMoreOlderRoom.value = false
                    }
                    merged
                }
                    .map<List<RoomMessage>, UiState<List<RoomMessage>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        emit(UiState.Error(formatFirestoreUserMessage(firestoreError ?: error, "تعذر تحميل رسائل الغرفة")))
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _activeDirectConvId = MutableStateFlow<String?>(null)

    private val _olderDirectMessages = MutableStateFlow<List<DirectMessage>>(emptyList())
    private val _hasMoreOlderDirect = MutableStateFlow(true)
    val hasMoreOlderDirect: StateFlow<Boolean> = _hasMoreOlderDirect.asStateFlow()
    private val _isLoadingOlderDirect = MutableStateFlow(false)
    val isLoadingOlderDirect: StateFlow<Boolean> = _isLoadingOlderDirect.asStateFlow()

    val activeDirectConversationState: StateFlow<UiState<DirectConversation?>> = _activeDirectConvId
        .flatMapLatest { convId ->
            if (convId == null) {
                flow { emit(UiState.Success(null)) }
            } else {
                repository.observeConversation(convId)
                    .map<DirectConversation?, UiState<DirectConversation?>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        emit(UiState.Error(formatFirestoreUserMessage(firestoreError ?: error, "تعذر تحميل المحادثة")))
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val directMessagesState: StateFlow<UiState<List<DirectMessage>>> = _activeDirectConvId
        .flatMapLatest { convId ->
            _olderDirectMessages.value = emptyList()
            _hasMoreOlderDirect.value = true
            _isLoadingOlderDirect.value = false
            if (convId == null) {
                flow { emit(UiState.Success(emptyList())) }
            } else {
                combine(
                    repository.observeDirectMessages(convId, limitCount = 20L),
                    _olderDirectMessages,
                    _pendingDirectMessages
                ) { live, older, pendingMap ->
                    val pending = pendingMap[convId].orEmpty().filter { p ->
                        live.none { s ->
                            s.senderId == currentUserId &&
                                s.content == p.content &&
                                s.imageBase64 == p.imageBase64
                        }
                    }
                    val merged = (older + live + pending)
                        .distinctBy { it.id }
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                    if (older.isEmpty() && live.size < 20) {
                        _hasMoreOlderDirect.value = false
                    }
                    merged
                }
                    .map<List<DirectMessage>, UiState<List<DirectMessage>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        emit(UiState.Error(formatFirestoreUserMessage(firestoreError ?: error, "تعذر تحميل الرسائل")))
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun clearMessage() {
        _statusMessage.value = null
    }

    fun setCohortId(
        cohortId: String,
        profileOverride: UserProfile? = currentUserProfile,
        bypassStudentLock: Boolean = false
    ) {
        if (cohortId.isBlank()) return
        val profile = profileOverride
        if (!bypassStudentLock && profile != null && !profile.isTeacherRole && profile.cohortKey.isNotBlank() && cohortId != profile.cohortKey) {
            _activeCohortId.value = profile.cohortKey
            _statusMessage.value = "لا يمكنك الدخول إلى مجموعة مستوى أو شعبة أخرى"
            return
        }
        _activeCohortId.value = cohortId
    }

    fun setTeacherGroup(
        subject: String,
        cycle: String,
        bypassSubjectLock: Boolean = false
    ) {
        val effectiveSubject = if (bypassSubjectLock) {
            subject.ifBlank { AlgerianData.subjects.first() }
        } else {
            lockedTeacherSubject?.takeIf { it.isNotBlank() }
                ?: subject.ifBlank { AlgerianData.subjects.first() }
        }
        _activeTeacherGroupId.value = AlgerianData.teacherGroupIdForCycle(effectiveSubject, cycle)
    }

    fun syncTeacherGroupFromProfile(profile: UserProfile) {
        currentUserProfile = profile
        if (!profile.isTeacherRole && profile.cohortKey.isNotBlank()) {
            _activeCohortId.value = profile.cohortKey
        }
        if (profile.isTeacherRole) {
            val subject = profile.subject.ifBlank { AlgerianData.subjects.first() }
            lockedTeacherSubject = subject
            val cycle = if (profile.cycle == "متوسط") "متوسط" else "ثانوي"
            _activeTeacherGroupId.value = AlgerianData.teacherGroupIdForCycle(subject, cycle)
        }
    }

    fun openRoom(roomId: String) {
        _activeRoomId.value = roomId
    }

    fun openDirectConversation(convId: String) {
        _activeDirectConvId.value = convId
    }

    fun loadOlderCohortMessages() {
        if (_isLoadingOlderCohort.value || !_hasMoreOlderCohort.value) return
        val earliest = (cohortMessagesState.value as? UiState.Success)?.data
            ?.firstOrNull()?.createdAt ?: return
        val cohortId = _activeCohortId.value
        viewModelScope.launch {
            _isLoadingOlderCohort.value = true
            val res = repository.loadOlderCohortMessages(cohortId, earliest, 20L)
            res.onSuccess { (older, hasMore) ->
                if (_activeCohortId.value == cohortId) {
                    _olderCohortMessages.value = (older + _olderCohortMessages.value)
                        .distinctBy { it.id }
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                    _hasMoreOlderCohort.value = hasMore && older.isNotEmpty()
                }
            }.onFailure {
                _statusMessage.value = formatFirestoreUserMessage(it, "تعذر تحميل رسائل أقدم")
            }
            _isLoadingOlderCohort.value = false
        }
    }

    fun loadOlderTeacherGroupMessages() {
        if (_isLoadingOlderTeacherGroup.value || !_hasMoreOlderTeacherGroup.value) return
        val earliest = (teacherGroupMessagesState.value as? UiState.Success)?.data
            ?.firstOrNull()?.createdAt ?: return
        val groupId = _activeTeacherGroupId.value
        viewModelScope.launch {
            _isLoadingOlderTeacherGroup.value = true
            val res = repository.loadOlderCohortMessages(groupId, earliest, 20L)
            res.onSuccess { (older, hasMore) ->
                if (_activeTeacherGroupId.value == groupId) {
                    _olderTeacherGroupMessages.value = (older + _olderTeacherGroupMessages.value)
                        .distinctBy { it.id }
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                    _hasMoreOlderTeacherGroup.value = hasMore && older.isNotEmpty()
                }
            }.onFailure {
                _statusMessage.value = formatFirestoreUserMessage(it, "تعذر تحميل رسائل أقدم")
            }
            _isLoadingOlderTeacherGroup.value = false
        }
    }

    fun loadOlderRoomMessages(roomId: String) {
        if (_isLoadingOlderRoom.value || !_hasMoreOlderRoom.value) return
        val earliest = (roomMessagesState.value as? UiState.Success)?.data
            ?.firstOrNull()?.createdAt ?: return
        viewModelScope.launch {
            _isLoadingOlderRoom.value = true
            val res = repository.loadOlderRoomMessages(roomId, earliest, 20L)
            res.onSuccess { (older, hasMore) ->
                if (_activeRoomId.value == roomId) {
                    _olderRoomMessages.value = (older + _olderRoomMessages.value)
                        .distinctBy { it.id }
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                    _hasMoreOlderRoom.value = hasMore && older.isNotEmpty()
                }
            }.onFailure {
                _statusMessage.value = formatFirestoreUserMessage(it, "تعذر تحميل رسائل أقدم")
            }
            _isLoadingOlderRoom.value = false
        }
    }

    fun loadOlderDirectMessages(convId: String) {
        if (_isLoadingOlderDirect.value || !_hasMoreOlderDirect.value) return
        val earliest = (directMessagesState.value as? UiState.Success)?.data
            ?.firstOrNull()?.createdAt ?: return
        viewModelScope.launch {
            _isLoadingOlderDirect.value = true
            val res = repository.loadOlderDirectMessages(convId, earliest, 20L)
            res.onSuccess { (older, hasMore) ->
                if (_activeDirectConvId.value == convId) {
                    _olderDirectMessages.value = (older + _olderDirectMessages.value)
                        .distinctBy { it.id }
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                    _hasMoreOlderDirect.value = hasMore && older.isNotEmpty()
                }
            }.onFailure {
                _statusMessage.value = formatFirestoreUserMessage(it, "تعذر تحميل رسائل أقدم")
            }
            _isLoadingOlderDirect.value = false
        }
    }

    fun markDirectChatRead(convId: String) {
        viewModelScope.launch {
            repository.markConversationRead(convId)
        }
    }

    fun startDirectChatWithUser(
        currentUser: UserProfile,
        peer: UserProfile,
        onReady: (String) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.ensureConversation(currentUser, peer)
            res.onSuccess { convId ->
                _activeDirectConvId.value = convId
                onReady(convId)
            }.onFailure {
                _statusMessage.value = formatFirestoreUserMessage(it, "تعذر فتح المحادثة")
            }
        }
    }

    fun startDirectChatByShortId(
        currentUser: UserProfile,
        rawShortId: String,
        onReady: (String) -> Unit
    ) {
        viewModelScope.launch {
            val entryRes = repository.findUserByShortId(rawShortId)
            if (entryRes.isFailure) {
                _statusMessage.value = formatFirestoreUserMessage(entryRes.exceptionOrNull(), "تعذر البحث عن المستخدم")
                return@launch
            }
            val entry = entryRes.getOrNull()
            if (entry == null) {
                _statusMessage.value = "لم يتم العثور على مستخدم بالمعرف #${rawShortId.trim().removePrefix("#").uppercase()}"
                return@launch
            }
            if (entry.uid == currentUser.uid) {
                _statusMessage.value = "لا يمكنك فتح محادثة مع نفسك"
                return@launch
            }
            val peerRes = repository.getUserProfile(entry.uid)
            val peer = peerRes.getOrNull()
            if (peer == null) {
                _statusMessage.value = formatFirestoreUserMessage(peerRes.exceptionOrNull(), "تعذر تحميل بيانات المستخدم")
                return@launch
            }
            val res = repository.ensureConversation(currentUser, peer)
            res.onSuccess { convId ->
                _activeDirectConvId.value = convId
                onReady(convId)
            }.onFailure {
                _statusMessage.value = formatFirestoreUserMessage(it, "تعذر فتح المحادثة")
            }
        }
    }

    fun createRoom(
        teacher: UserProfile,
        title: String,
        subject: String,
        description: String,
        publicRoom: Boolean = false,
        broadcastOnly: Boolean = false,
        onCreated: (String) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.createRoom(teacher, title, subject, description, publicRoom, broadcastOnly)
            res.onSuccess { id ->
                _statusMessage.value = when {
                    publicRoom && broadcastOnly -> "تم إنشاء القناة التعليمية العامة بنجاح، ويمكن للتلاميذ إيجادها في البحث"
                    publicRoom -> "تم إنشاء المجموعة العامة بنجاح، ويمكن للتلاميذ إيجادها في البحث"
                    broadcastOnly -> "تم إنشاء القناة الخاصة بنجاح"
                    else -> "تم إنشاء الغرفة الخاصة بنجاح"
                }
                onCreated(id)
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "تعذر إنشاء المجموعة"
            }
        }
    }

    fun joinPublicRoom(roomId: String, onJoined: () -> Unit = {}) {
        viewModelScope.launch {
            repository.joinPublicRoom(roomId)
                .onSuccess {
                    _statusMessage.value = "تم انضمامك إلى المجموعة بنجاح"
                    onJoined()
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "تعذر الانضمام إلى المجموعة"
                }
        }
    }

    fun toggleRoomVisibility(roomId: String, publicRoom: Boolean) {
        viewModelScope.launch {
            repository.updateRoomVisibility(roomId, publicRoom)
                .onSuccess {
                    _statusMessage.value = if (publicRoom) {
                        "أصبحت المجموعة عامة وتظهر للتلاميذ في البحث"
                    } else {
                        "أصبحت المجموعة خاصة (بالدعوة فقط)"
                    }
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "تعذر تحديث حالة المجموعة"
                }
        }
    }

    fun toggleRoomBroadcastMode(roomId: String, broadcastOnly: Boolean) {
        viewModelScope.launch {
            repository.updateRoomBroadcastMode(roomId, broadcastOnly)
                .onSuccess {
                    _statusMessage.value = if (broadcastOnly) {
                        "تحولت إلى قناة بث (الأستاذ فقط ينشر)"
                    } else {
                        "تحولت إلى مجموعة دردشة (يمكن للتلاميذ التفاعل)"
                    }
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "تعذر تغيير نمط القناة"
                }
        }
    }

    fun addStudentByShortId(
        room: PrivateRoom,
        teacher: UserProfile,
        shortId: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.addStudentToRoomByShortId(room, teacher, shortId)
            res.onSuccess { entry ->
                _statusMessage.value = "تمت إضافة ${entry.fullName} إلى الغرفة"
                onSuccess()
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "تعذر إضافة التلميذ"
            }
        }
    }

    fun leaveRoom(roomId: String, onLeft: () -> Unit) {
        viewModelScope.launch {
            repository.leaveRoom(roomId)
                .onSuccess {
                    _statusMessage.value = "تمت مغادرة الغرفة"
                    onLeft()
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "تعذر مغادرة الغرفة"
                }
        }
    }

    fun sendRoomMessage(
        room: PrivateRoom,
        author: UserProfile,
        content: String,
        imageBase64: String = "",
        audioBase64: String = "",
        audioDurationSec: Long = 0L,
        replyToId: String = "",
        replyToAuthorName: String = "",
        replyToPreview: String = "",
        onSent: () -> Unit
    ) {
        val cleanText = content.trim().take(3000)
        val cleanAudio = audioBase64.trim()
        if (cleanText.isEmpty() && imageBase64.isEmpty() && cleanAudio.isEmpty()) return
        if (imageBase64.length > 220_000) {
            _statusMessage.value = "حجم الصورة كبير جداً، يرجى اختيار صورة أصغر"
            return
        }
        if (cleanAudio.length > 180_000) {
            _statusMessage.value = "حجم المقطع الصوتي كبير جداً"
            return
        }

        val pendingId = "pending_${UUID.randomUUID()}"
        val pendingMsg = RoomMessage(
            id = pendingId,
            roomId = room.id,
            authorId = author.uid,
            authorName = author.fullName,
            authorVerifiedTeacher = author.verifiedTeacher,
            content = cleanText,
            imageBase64 = imageBase64,
            audioBase64 = cleanAudio,
            audioDurationSec = if (cleanAudio.isNotBlank()) audioDurationSec.coerceIn(1L, 60L) else 0L,
            replyToId = replyToId,
            replyToAuthorName = replyToAuthorName.trim().take(80),
            replyToPreview = replyToPreview.trim().take(120),
            createdAt = Timestamp.now()
        )
        _pendingRoomMessages.value = _pendingRoomMessages.value.toMutableMap().apply {
            put(room.id, get(room.id).orEmpty() + pendingMsg)
        }
        onSent()

        viewModelScope.launch {
            val res = repository.sendRoomMessage(
                room = room,
                author = author,
                content = cleanText,
                imageBase64 = imageBase64,
                audioBase64 = cleanAudio,
                audioDurationSec = audioDurationSec,
                replyToId = replyToId,
                replyToAuthorName = replyToAuthorName,
                replyToPreview = replyToPreview
            )
            res.onSuccess { msgId ->
                delay(350L)
                if (cleanText.isNotBlank()) {
                    launch {
                        val verdict = repository.moderation().moderateTextAsyncWithGemini(
                            sender = author,
                            sourceLocation = com.example.model.ModerationSourceLocation.ROOM,
                            textContent = cleanText
                        )
                        if (!verdict.safe && !verdict.isServiceFailure) {
                            repository.deleteRoomMessage(room.id, msgId)
                            _statusMessage.value = "تم حذف الرسالة تلقائياً بالذكاء الاصطناعي: ${verdict.reason}"
                        }
                    }
                }
                if (cleanAudio.isNotBlank()) {
                    launch {
                        val voiceVerdict = repository.moderation().moderateVoiceAsyncWithGemini(
                            sender = author,
                            sourceLocation = com.example.model.ModerationSourceLocation.ROOM,
                            audioBase64 = cleanAudio,
                            durationSec = audioDurationSec,
                            caption = cleanText
                        )
                        if (!voiceVerdict.safe && !voiceVerdict.isServiceFailure) {
                            repository.deleteRoomMessage(room.id, msgId)
                            _statusMessage.value = "تم حذف الرسالة الصوتية تلقائياً لمخالفة المعايير: ${voiceVerdict.reason}"
                        }
                    }
                }
            }.onFailure { err ->
                _statusMessage.value = formatFirestoreUserMessage(err, "تعذر إرسال الرسالة")
            }
            _pendingRoomMessages.value = _pendingRoomMessages.value.toMutableMap().apply {
                val updated = get(room.id).orEmpty().filterNot { it.id == pendingId }
                if (updated.isEmpty()) remove(room.id) else put(room.id, updated)
            }
        }
    }

    fun toggleRoomReaction(roomId: String, msg: RoomMessage, emoji: String) {
        viewModelScope.launch {
            repository.toggleRoomMessageReaction(roomId, msg.id, msg.reactions, emoji)
                .onSuccess {
                    _olderRoomMessages.value = _olderRoomMessages.value.map { olderMsg ->
                        if (olderMsg.id == msg.id) {
                            val updated = olderMsg.reactions.toMutableMap()
                            if (updated[currentUserId] == emoji) updated.remove(currentUserId) else updated[currentUserId] = emoji
                            olderMsg.copy(reactions = updated)
                        } else olderMsg
                    }
                }
                .onFailure { _statusMessage.value = formatFirestoreUserMessage(it, "تعذر إضافة التفاعل") }
        }
    }

    fun deleteRoomMessage(roomId: String, msgId: String) {
        viewModelScope.launch {
            repository.deleteRoomMessage(roomId, msgId)
                .onSuccess {
                    _olderRoomMessages.value = _olderRoomMessages.value.filterNot { it.id == msgId }
                    _statusMessage.value = "تم حذف الرسالة"
                }
                .onFailure { _statusMessage.value = formatFirestoreUserMessage(it, "تعذر حذف الرسالة") }
        }
    }

    fun sendCohortMessage(
        author: UserProfile,
        content: String,
        imageBase64: String = "",
        audioBase64: String = "",
        audioDurationSec: Long = 0L,
        replyToId: String = "",
        replyToAuthorName: String = "",
        replyToPreview: String = "",
        bypassStudentLock: Boolean = false,
        onSent: () -> Unit
    ) {
        val cohortId = _activeCohortId.value
        if (!bypassStudentLock && !author.isTeacherRole && cohortId != author.cohortKey) {
            _statusMessage.value = "لا يمكنك الإرسال إلا في مجموعة مستواك وشعبتك"
            return
        }
        val cleanText = content.trim().take(1500)
        val cleanAudio = audioBase64.trim()
        if (cleanText.isEmpty() && imageBase64.isEmpty() && cleanAudio.isEmpty()) return
        if (imageBase64.length > 220_000) {
            _statusMessage.value = "حجم الصورة كبير جداً، يرجى اختيار صورة أصغر"
            return
        }
        if (cleanAudio.length > 180_000) {
            _statusMessage.value = "حجم المقطع الصوتي كبير جداً"
            return
        }

        val pendingId = "pending_${UUID.randomUUID()}"
        val pendingMsg = CohortMessage(
            id = pendingId,
            cohortId = cohortId,
            authorId = author.uid,
            authorName = author.fullName,
            authorVerifiedTeacher = author.verifiedTeacher,
            authorWilaya = author.wilayaName,
            content = cleanText,
            imageBase64 = imageBase64,
            audioBase64 = cleanAudio,
            audioDurationSec = if (cleanAudio.isNotBlank()) audioDurationSec.coerceIn(1L, 60L) else 0L,
            replyToId = replyToId,
            replyToAuthorName = replyToAuthorName.trim().take(80),
            replyToPreview = replyToPreview.trim().take(120),
            createdAt = Timestamp.now()
        )
        _pendingCohortMessages.value = _pendingCohortMessages.value.toMutableMap().apply {
            put(cohortId, get(cohortId).orEmpty() + pendingMsg)
        }
        onSent()

        viewModelScope.launch {
            val res = repository.sendCohortMessage(
                cohortId = cohortId,
                author = author,
                content = cleanText,
                imageBase64 = imageBase64,
                audioBase64 = cleanAudio,
                audioDurationSec = audioDurationSec,
                replyToId = replyToId,
                replyToAuthorName = replyToAuthorName,
                replyToPreview = replyToPreview,
                bypassLock = bypassStudentLock
            )
            res.onSuccess { msgId ->
                delay(350L)
                if (cleanText.isNotBlank()) {
                    launch {
                        val verdict = repository.moderation().moderateTextAsyncWithGemini(
                            sender = author,
                            sourceLocation = com.example.model.ModerationSourceLocation.COHORT,
                            textContent = cleanText
                        )
                        if (!verdict.safe && !verdict.isServiceFailure) {
                            repository.deleteCohortMessage(cohortId, msgId)
                            _statusMessage.value = "تم حذف الرسالة تلقائياً بالذكاء الاصطناعي: ${verdict.reason}"
                        }
                    }
                }
                if (cleanAudio.isNotBlank()) {
                    launch {
                        val voiceVerdict = repository.moderation().moderateVoiceAsyncWithGemini(
                            sender = author,
                            sourceLocation = com.example.model.ModerationSourceLocation.COHORT,
                            audioBase64 = cleanAudio,
                            durationSec = audioDurationSec,
                            caption = cleanText
                        )
                        if (!voiceVerdict.safe && !voiceVerdict.isServiceFailure) {
                            repository.deleteCohortMessage(cohortId, msgId)
                            _statusMessage.value = "تم حذف الرسالة الصوتية تلقائياً لمخالفة المعايير: ${voiceVerdict.reason}"
                        }
                    }
                }
            }.onFailure { err ->
                _statusMessage.value = formatFirestoreUserMessage(err, "تعذر إرسال الرسالة")
            }
            _pendingCohortMessages.value = _pendingCohortMessages.value.toMutableMap().apply {
                val updated = get(cohortId).orEmpty().filterNot { it.id == pendingId }
                if (updated.isEmpty()) remove(cohortId) else put(cohortId, updated)
            }
        }
    }

    fun toggleCohortReaction(msg: CohortMessage, emoji: String) {
        viewModelScope.launch {
            repository.toggleCohortMessageReaction(_activeCohortId.value, msg.id, msg.reactions, emoji)
                .onSuccess {
                    _olderCohortMessages.value = _olderCohortMessages.value.map { olderMsg ->
                        if (olderMsg.id == msg.id) {
                            val updated = olderMsg.reactions.toMutableMap()
                            if (updated[currentUserId] == emoji) updated.remove(currentUserId) else updated[currentUserId] = emoji
                            olderMsg.copy(reactions = updated)
                        } else olderMsg
                    }
                }
                .onFailure { _statusMessage.value = formatFirestoreUserMessage(it, "تعذر إضافة التفاعل") }
        }
    }

    fun deleteCohortMessage(msgId: String) {
        viewModelScope.launch {
            repository.deleteCohortMessage(_activeCohortId.value, msgId)
                .onSuccess {
                    _olderCohortMessages.value = _olderCohortMessages.value.filterNot { it.id == msgId }
                    _statusMessage.value = "تم حذف الرسالة"
                }
                .onFailure { _statusMessage.value = formatFirestoreUserMessage(it, "تعذر حذف الرسالة") }
        }
    }

    fun sendTeacherGroupMessage(
        author: UserProfile,
        content: String,
        imageBase64: String = "",
        audioBase64: String = "",
        audioDurationSec: Long = 0L,
        replyToId: String = "",
        replyToAuthorName: String = "",
        replyToPreview: String = "",
        onSent: () -> Unit
    ) {
        val groupId = _activeTeacherGroupId.value
        val cleanText = content.trim().take(1500)
        val cleanAudio = audioBase64.trim()
        if (cleanText.isEmpty() && imageBase64.isEmpty() && cleanAudio.isEmpty()) return
        if (imageBase64.length > 220_000) {
            _statusMessage.value = "حجم الصورة كبير جداً، يرجى اختيار صورة أصغر"
            return
        }
        if (cleanAudio.length > 180_000) {
            _statusMessage.value = "حجم المقطع الصوتي كبير جداً"
            return
        }

        val pendingId = "pending_${UUID.randomUUID()}"
        val pendingMsg = CohortMessage(
            id = pendingId,
            cohortId = groupId,
            authorId = author.uid,
            authorName = author.fullName,
            authorVerifiedTeacher = author.verifiedTeacher,
            authorWilaya = author.wilayaName,
            content = cleanText,
            imageBase64 = imageBase64,
            audioBase64 = cleanAudio,
            audioDurationSec = if (cleanAudio.isNotBlank()) audioDurationSec.coerceIn(1L, 60L) else 0L,
            replyToId = replyToId,
            replyToAuthorName = replyToAuthorName.trim().take(80),
            replyToPreview = replyToPreview.trim().take(120),
            createdAt = Timestamp.now()
        )
        _pendingTeacherGroupMessages.value = _pendingTeacherGroupMessages.value.toMutableMap().apply {
            put(groupId, get(groupId).orEmpty() + pendingMsg)
        }
        onSent()

        viewModelScope.launch {
            val res = repository.sendCohortMessage(
                cohortId = groupId,
                author = author,
                content = cleanText,
                imageBase64 = imageBase64,
                audioBase64 = cleanAudio,
                audioDurationSec = audioDurationSec,
                replyToId = replyToId,
                replyToAuthorName = replyToAuthorName,
                replyToPreview = replyToPreview
            )
            res.onSuccess { msgId ->
                delay(350L)
                if (cleanText.isNotBlank()) {
                    launch {
                        val verdict = repository.moderation().moderateTextAsyncWithGemini(
                            sender = author,
                            sourceLocation = com.example.model.ModerationSourceLocation.COHORT,
                            textContent = cleanText
                        )
                        if (!verdict.safe && !verdict.isServiceFailure) {
                            repository.deleteCohortMessage(groupId, msgId)
                            _statusMessage.value = "تم حذف الرسالة تلقائياً بالذكاء الاصطناعي: ${verdict.reason}"
                        }
                    }
                }
                if (cleanAudio.isNotBlank()) {
                    launch {
                        val voiceVerdict = repository.moderation().moderateVoiceAsyncWithGemini(
                            sender = author,
                            sourceLocation = com.example.model.ModerationSourceLocation.COHORT,
                            audioBase64 = cleanAudio,
                            durationSec = audioDurationSec,
                            caption = cleanText
                        )
                        if (!voiceVerdict.safe && !voiceVerdict.isServiceFailure) {
                            repository.deleteCohortMessage(groupId, msgId)
                            _statusMessage.value = "تم حذف الرسالة الصوتية تلقائياً لمخالفة المعايير: ${voiceVerdict.reason}"
                        }
                    }
                }
            }.onFailure { err ->
                _statusMessage.value = formatFirestoreUserMessage(err, "تعذر إرسال الرسالة")
            }
            _pendingTeacherGroupMessages.value = _pendingTeacherGroupMessages.value.toMutableMap().apply {
                val updated = get(groupId).orEmpty().filterNot { it.id == pendingId }
                if (updated.isEmpty()) remove(groupId) else put(groupId, updated)
            }
        }
    }

    fun toggleTeacherGroupReaction(msg: CohortMessage, emoji: String) {
        viewModelScope.launch {
            repository.toggleCohortMessageReaction(_activeTeacherGroupId.value, msg.id, msg.reactions, emoji)
                .onSuccess {
                    _olderTeacherGroupMessages.value = _olderTeacherGroupMessages.value.map { olderMsg ->
                        if (olderMsg.id == msg.id) {
                            val updated = olderMsg.reactions.toMutableMap()
                            if (updated[currentUserId] == emoji) updated.remove(currentUserId) else updated[currentUserId] = emoji
                            olderMsg.copy(reactions = updated)
                        } else olderMsg
                    }
                }
                .onFailure { _statusMessage.value = formatFirestoreUserMessage(it, "تعذر إضافة التفاعل") }
        }
    }

    fun deleteTeacherGroupMessage(msgId: String) {
        viewModelScope.launch {
            repository.deleteCohortMessage(_activeTeacherGroupId.value, msgId)
                .onSuccess {
                    _olderTeacherGroupMessages.value = _olderTeacherGroupMessages.value.filterNot { it.id == msgId }
                    _statusMessage.value = "تم حذف الرسالة"
                }
                .onFailure { _statusMessage.value = formatFirestoreUserMessage(it, "تعذر حذف الرسالة") }
        }
    }

    fun sendDirectMessage(
        convId: String,
        sender: UserProfile,
        peerUid: String,
        content: String,
        imageBase64: String = "",
        audioBase64: String = "",
        audioDurationSec: Long = 0L,
        replyToId: String = "",
        replyToAuthorName: String = "",
        replyToPreview: String = "",
        onSent: () -> Unit
    ) {
        val cleanText = content.trim().take(2000)
        val cleanAudio = audioBase64.trim()
        if (cleanText.isEmpty() && imageBase64.isEmpty() && cleanAudio.isEmpty()) return
        if (imageBase64.length > 220_000) {
            _statusMessage.value = "حجم الصورة كبير جداً، يرجى اختيار صورة أصغر"
            return
        }
        if (cleanAudio.length > 180_000) {
            _statusMessage.value = "حجم المقطع الصوتي كبير جداً"
            return
        }

        val pendingId = "pending_${UUID.randomUUID()}"
        val pendingMsg = DirectMessage(
            id = pendingId,
            conversationId = convId,
            senderId = sender.uid,
            senderName = sender.fullName,
            senderVerifiedTeacher = sender.verifiedTeacher,
            content = cleanText,
            imageBase64 = imageBase64,
            audioBase64 = cleanAudio,
            audioDurationSec = if (cleanAudio.isNotBlank()) audioDurationSec.coerceIn(1L, 60L) else 0L,
            replyToId = replyToId,
            replyToAuthorName = replyToAuthorName.trim().take(80),
            replyToPreview = replyToPreview.trim().take(120),
            createdAt = Timestamp.now()
        )
        _pendingDirectMessages.value = _pendingDirectMessages.value.toMutableMap().apply {
            put(convId, get(convId).orEmpty() + pendingMsg)
        }
        onSent()

        viewModelScope.launch {
            val res = repository.sendDirectMessage(
                convId = convId,
                sender = sender,
                peerUid = peerUid,
                content = cleanText,
                imageBase64 = imageBase64,
                audioBase64 = cleanAudio,
                audioDurationSec = audioDurationSec,
                replyToId = replyToId,
                replyToAuthorName = replyToAuthorName,
                replyToPreview = replyToPreview
            )
            res.onSuccess { msgId ->
                delay(350L)
                if (cleanText.isNotBlank()) {
                    launch {
                        val verdict = repository.moderation().moderateTextAsyncWithGemini(
                            sender = sender,
                            sourceLocation = com.example.model.ModerationSourceLocation.DM,
                            textContent = cleanText
                        )
                        if (!verdict.safe && !verdict.isServiceFailure) {
                            repository.deleteDirectMessage(convId, msgId)
                            _statusMessage.value = "تم حذف الرسالة تلقائياً بالذكاء الاصطناعي: ${verdict.reason}"
                        }
                    }
                }
                if (cleanAudio.isNotBlank()) {
                    launch {
                        val voiceVerdict = repository.moderation().moderateVoiceAsyncWithGemini(
                            sender = sender,
                            sourceLocation = com.example.model.ModerationSourceLocation.DM,
                            audioBase64 = cleanAudio,
                            durationSec = audioDurationSec,
                            caption = cleanText
                        )
                        if (!voiceVerdict.safe && !voiceVerdict.isServiceFailure) {
                            repository.deleteDirectMessage(convId, msgId)
                            _statusMessage.value = "تم حذف الرسالة الصوتية تلقائياً لمخالفة المعايير: ${voiceVerdict.reason}"
                        }
                    }
                }
            }.onFailure { err ->
                _statusMessage.value = formatFirestoreUserMessage(err, "تعذر إرسال الرسالة")
            }
            _pendingDirectMessages.value = _pendingDirectMessages.value.toMutableMap().apply {
                val updated = get(convId).orEmpty().filterNot { it.id == pendingId }
                if (updated.isEmpty()) remove(convId) else put(convId, updated)
            }
        }
    }

    fun toggleDirectReaction(convId: String, msg: DirectMessage, emoji: String) {
        viewModelScope.launch {
            repository.toggleDirectMessageReaction(convId, msg.id, msg.reactions, emoji)
                .onSuccess {
                    _olderDirectMessages.value = _olderDirectMessages.value.map { olderMsg ->
                        if (olderMsg.id == msg.id) {
                            val updated = olderMsg.reactions.toMutableMap()
                            if (updated[currentUserId] == emoji) updated.remove(currentUserId) else updated[currentUserId] = emoji
                            olderMsg.copy(reactions = updated)
                        } else olderMsg
                    }
                }
                .onFailure { _statusMessage.value = formatFirestoreUserMessage(it, "تعذر إضافة التفاعل") }
        }
    }

    fun deleteDirectMessage(convId: String, msgId: String) {
        viewModelScope.launch {
            repository.deleteDirectMessage(convId, msgId)
                .onSuccess {
                    _olderDirectMessages.value = _olderDirectMessages.value.filterNot { it.id == msgId }
                    _statusMessage.value = "تم حذف الرسالة"
                }
                .onFailure { _statusMessage.value = formatFirestoreUserMessage(it, "تعذر حذف الرسالة") }
        }
    }

    fun submitReport(
        reporter: UserProfile,
        targetType: ReportTargetType,
        targetId: String,
        parentId: String,
        targetAuthorId: String,
        targetAuthorName: String,
        preview: String,
        reason: String,
        details: String,
        imageBase64: String = ""
    ) {
        viewModelScope.launch {
            val res = repository.submitReport(
                reporter, targetType, targetId, parentId,
                targetAuthorId, targetAuthorName, preview, reason, details, imageBase64
            )
            _statusMessage.value = if (res.isSuccess) {
                "تم إرسال البلاغ للإدارة"
            } else {
                formatFirestoreUserMessage(res.exceptionOrNull(), "تعذر إرسال البلاغ")
            }
        }
    }
}

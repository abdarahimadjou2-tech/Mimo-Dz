package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FirestoreRepository
import com.example.data.QueuedForModerationNotice
import com.example.model.AlgerianData
import com.example.model.CohortMessage
import com.example.model.DirectConversation
import com.example.model.DirectMessage
import com.example.model.PrivateRoom
import com.example.model.ReportTargetType
import com.example.model.RoomMessage
import com.example.model.UiState
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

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
            emit(UiState.Error((firestoreError ?: error).localizedMessage ?: "تعذر تحميل الغرف"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val conversationsState: StateFlow<UiState<List<DirectConversation>>> = repository.observeMyConversations()
        .map<List<DirectConversation>, UiState<List<DirectConversation>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).localizedMessage ?: "تعذر تحميل المحادثات"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _activeCohortId = MutableStateFlow("3AS_SCI")
    val activeCohortId: StateFlow<String> = _activeCohortId.asStateFlow()

    val cohortMessagesState: StateFlow<UiState<List<CohortMessage>>> = _activeCohortId
        .flatMapLatest { cohortId ->
            repository.observeCohortMessages(cohortId)
                .map<List<CohortMessage>, UiState<List<CohortMessage>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(UiState.Error((firestoreError ?: error).localizedMessage ?: "تعذر تحميل الدردشة العامة"))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private var lockedTeacherSubject: String? = null
    private val _activeTeacherGroupId = MutableStateFlow("TG_MATH_SEC")
    val activeTeacherGroupId: StateFlow<String> = _activeTeacherGroupId.asStateFlow()

    val teacherGroupMessagesState: StateFlow<UiState<List<CohortMessage>>> = _activeTeacherGroupId
        .flatMapLatest { groupId ->
            repository.observeCohortMessages(groupId)
                .map<List<CohortMessage>, UiState<List<CohortMessage>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(UiState.Error((firestoreError ?: error).localizedMessage ?: "تعذر تحميل مجموعة الأساتذة"))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _activeRoomId = MutableStateFlow<String?>(null)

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
                        emit(UiState.Error((firestoreError ?: error).localizedMessage ?: "تعذر تحميل الغرفة"))
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val roomMessagesState: StateFlow<UiState<List<RoomMessage>>> = _activeRoomId
        .flatMapLatest { roomId ->
            if (roomId == null) {
                flow { emit(UiState.Success(emptyList())) }
            } else {
                repository.observeRoomMessages(roomId)
                    .map<List<RoomMessage>, UiState<List<RoomMessage>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        emit(UiState.Error((firestoreError ?: error).localizedMessage ?: "تعذر تحميل رسائل الغرفة"))
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _activeDirectConvId = MutableStateFlow<String?>(null)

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
                        emit(UiState.Error((firestoreError ?: error).localizedMessage ?: "تعذر تحميل المحادثة"))
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val directMessagesState: StateFlow<UiState<List<DirectMessage>>> = _activeDirectConvId
        .flatMapLatest { convId ->
            if (convId == null) {
                flow { emit(UiState.Success(emptyList())) }
            } else {
                repository.observeDirectMessages(convId)
                    .map<List<DirectMessage>, UiState<List<DirectMessage>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        emit(UiState.Error((firestoreError ?: error).localizedMessage ?: "تعذر تحميل الرسائل"))
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun clearMessage() {
        _statusMessage.value = null
    }

    fun setCohortId(cohortId: String) {
        if (cohortId.isNotBlank()) {
            _activeCohortId.value = cohortId
        }
    }

    fun setTeacherGroup(subject: String, cycle: String) {
        val effectiveSubject = lockedTeacherSubject?.takeIf { it.isNotBlank() }
            ?: subject.ifBlank { AlgerianData.subjects.first() }
        _activeTeacherGroupId.value = AlgerianData.teacherGroupIdForCycle(effectiveSubject, cycle)
    }

    fun syncTeacherGroupFromProfile(profile: UserProfile) {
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
                _statusMessage.value = it.localizedMessage ?: "تعذر فتح المحادثة"
            }
        }
    }

    fun startDirectChatByShortId(
        currentUser: UserProfile,
        rawShortId: String,
        onReady: (String) -> Unit
    ) {
        viewModelScope.launch {
            val entry = repository.findUserByShortId(rawShortId).getOrNull()
            if (entry == null) {
                _statusMessage.value = "لم يتم العثور على مستخدم بالمعرف #${rawShortId.trim().removePrefix("#").uppercase()}"
                return@launch
            }
            if (entry.uid == currentUser.uid) {
                _statusMessage.value = "لا يمكنك فتح محادثة مع نفسك"
                return@launch
            }
            val peer = repository.getUserProfile(entry.uid).getOrNull()
            if (peer == null) {
                _statusMessage.value = "تعذر تحميل بيانات المستخدم"
                return@launch
            }
            val res = repository.ensureConversation(currentUser, peer)
            res.onSuccess { convId ->
                _activeDirectConvId.value = convId
                onReady(convId)
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "تعذر فتح المحادثة"
            }
        }
    }

    fun createRoom(
        teacher: UserProfile,
        title: String,
        subject: String,
        description: String,
        onCreated: (String) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.createRoom(teacher, title, subject, description)
            res.onSuccess { id ->
                _statusMessage.value = "تم إنشاء الغرفة بنجاح"
                onCreated(id)
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "تعذر إنشاء الغرفة"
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
        replyToId: String = "",
        replyToAuthorName: String = "",
        replyToPreview: String = "",
        onSent: () -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.sendRoomMessage(
                room = room,
                author = author,
                content = content,
                imageBase64 = imageBase64,
                replyToId = replyToId,
                replyToAuthorName = replyToAuthorName,
                replyToPreview = replyToPreview
            )
            res.onSuccess { onSent() }
                .onFailure { err ->
                    if (err is QueuedForModerationNotice) onSent()
                    _statusMessage.value = err.localizedMessage ?: "تعذر إرسال الرسالة"
                }
        }
    }

    fun toggleRoomReaction(roomId: String, msg: RoomMessage, emoji: String) {
        viewModelScope.launch {
            repository.toggleRoomMessageReaction(roomId, msg.id, msg.reactions, emoji)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر إضافة التفاعل" }
        }
    }

    fun deleteRoomMessage(roomId: String, msgId: String) {
        viewModelScope.launch {
            repository.deleteRoomMessage(roomId, msgId)
                .onSuccess { _statusMessage.value = "تم حذف الرسالة" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر حذف الرسالة" }
        }
    }

    fun sendCohortMessage(
        author: UserProfile,
        content: String,
        imageBase64: String = "",
        replyToId: String = "",
        replyToAuthorName: String = "",
        replyToPreview: String = "",
        onSent: () -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.sendCohortMessage(
                cohortId = _activeCohortId.value,
                author = author,
                content = content,
                imageBase64 = imageBase64,
                replyToId = replyToId,
                replyToAuthorName = replyToAuthorName,
                replyToPreview = replyToPreview
            )
            res.onSuccess { onSent() }
                .onFailure { err ->
                    if (err is QueuedForModerationNotice) onSent()
                    _statusMessage.value = err.localizedMessage ?: "تعذر إرسال الرسالة"
                }
        }
    }

    fun toggleCohortReaction(msg: CohortMessage, emoji: String) {
        viewModelScope.launch {
            repository.toggleCohortMessageReaction(_activeCohortId.value, msg.id, msg.reactions, emoji)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر إضافة التفاعل" }
        }
    }

    fun deleteCohortMessage(msgId: String) {
        viewModelScope.launch {
            repository.deleteCohortMessage(_activeCohortId.value, msgId)
                .onSuccess { _statusMessage.value = "تم حذف الرسالة" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر حذف الرسالة" }
        }
    }

    fun sendTeacherGroupMessage(
        author: UserProfile,
        content: String,
        imageBase64: String = "",
        replyToId: String = "",
        replyToAuthorName: String = "",
        replyToPreview: String = "",
        onSent: () -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.sendCohortMessage(
                cohortId = _activeTeacherGroupId.value,
                author = author,
                content = content,
                imageBase64 = imageBase64,
                replyToId = replyToId,
                replyToAuthorName = replyToAuthorName,
                replyToPreview = replyToPreview
            )
            res.onSuccess { onSent() }
                .onFailure { err ->
                    if (err is QueuedForModerationNotice) onSent()
                    _statusMessage.value = err.localizedMessage ?: "تعذر إرسال الرسالة"
                }
        }
    }

    fun toggleTeacherGroupReaction(msg: CohortMessage, emoji: String) {
        viewModelScope.launch {
            repository.toggleCohortMessageReaction(_activeTeacherGroupId.value, msg.id, msg.reactions, emoji)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر إضافة التفاعل" }
        }
    }

    fun deleteTeacherGroupMessage(msgId: String) {
        viewModelScope.launch {
            repository.deleteCohortMessage(_activeTeacherGroupId.value, msgId)
                .onSuccess { _statusMessage.value = "تم حذف الرسالة" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر حذف الرسالة" }
        }
    }

    fun sendDirectMessage(
        convId: String,
        sender: UserProfile,
        peerUid: String,
        content: String,
        imageBase64: String = "",
        replyToId: String = "",
        replyToAuthorName: String = "",
        replyToPreview: String = "",
        onSent: () -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.sendDirectMessage(
                convId = convId,
                sender = sender,
                peerUid = peerUid,
                content = content,
                imageBase64 = imageBase64,
                replyToId = replyToId,
                replyToAuthorName = replyToAuthorName,
                replyToPreview = replyToPreview
            )
            res.onSuccess { onSent() }
                .onFailure { err ->
                    if (err is QueuedForModerationNotice) onSent()
                    _statusMessage.value = err.localizedMessage ?: "تعذر إرسال الرسالة"
                }
        }
    }

    fun toggleDirectReaction(convId: String, msg: DirectMessage, emoji: String) {
        viewModelScope.launch {
            repository.toggleDirectMessageReaction(convId, msg.id, msg.reactions, emoji)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر إضافة التفاعل" }
        }
    }

    fun deleteDirectMessage(convId: String, msgId: String) {
        viewModelScope.launch {
            repository.deleteDirectMessage(convId, msgId)
                .onSuccess { _statusMessage.value = "تم حذف الرسالة" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر حذف الرسالة" }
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
                res.exceptionOrNull()?.localizedMessage ?: "تعذر إرسال البلاغ"
            }
        }
    }
}

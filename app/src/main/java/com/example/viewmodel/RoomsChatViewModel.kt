package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FirestoreRepository
import com.example.model.CohortMessage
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

    fun openRoom(roomId: String) {
        _activeRoomId.value = roomId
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

    fun sendRoomMessage(room: PrivateRoom, author: UserProfile, content: String, onSent: () -> Unit) {
        viewModelScope.launch {
            val res = repository.sendRoomMessage(room, author, content)
            res.onSuccess { onSent() }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر إرسال الرسالة" }
        }
    }

    fun sendCohortMessage(author: UserProfile, content: String, onSent: () -> Unit) {
        viewModelScope.launch {
            val res = repository.sendCohortMessage(_activeCohortId.value, author, content)
            res.onSuccess { onSent() }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر إرسال الرسالة" }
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
        details: String
    ) {
        viewModelScope.launch {
            val res = repository.submitReport(
                reporter, targetType, targetId, parentId,
                targetAuthorId, targetAuthorName, preview, reason, details
            )
            _statusMessage.value = if (res.isSuccess) {
                "تم إرسال البلاغ للإدارة"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر إرسال البلاغ"
            }
        }
    }
}

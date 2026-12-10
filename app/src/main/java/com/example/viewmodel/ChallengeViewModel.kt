package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChallengeRepository
import com.example.data.formatFirestoreUserMessage
import com.example.model.ChallengeMessage
import com.example.model.ChallengeRoom
import com.example.model.ChallengeRoomMode
import com.example.model.ChallengeRoomStatus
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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ChallengeViewModel(
    private val repository: ChallengeRepository,
    private val currentUserId: String
) : ViewModel() {

    private val sessionStartedMs = System.currentTimeMillis()
    private val dismissedCallRoomIds = MutableStateFlow<Set<String>>(emptySet())

    val myChallengesState: StateFlow<UiState<List<ChallengeRoom>>> =
        repository.observeMyChallengeRooms()
            .map<List<ChallengeRoom>, UiState<List<ChallengeRoom>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(UiState.Error(formatFirestoreUserMessage(firestoreError ?: error, "تعذر تحميل غرف التحدي")))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val publicChallengesState: StateFlow<UiState<List<ChallengeRoom>>> =
        repository.observePublicChallengeRooms()
            .map<List<ChallengeRoom>, UiState<List<ChallengeRoom>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(UiState.Error(formatFirestoreUserMessage(firestoreError ?: error, "تعذر تحميل التحديات العامة")))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _activeChallengeId = MutableStateFlow<String?>(null)
    val activeChallengeId: StateFlow<String?> = _activeChallengeId.asStateFlow()

    val incomingCallRoom: StateFlow<ChallengeRoom?> = combine(
        publicChallengesState,
        dismissedCallRoomIds,
        _activeChallengeId
    ) { pubState, dismissedIds, activeId ->
        val rooms = (pubState as? UiState.Success)?.data.orEmpty()
        rooms
            .filter { room ->
                room.publicInvite &&
                    room.status == ChallengeRoomStatus.ACTIVE.name &&
                    room.hostId != currentUserId &&
                    currentUserId !in room.kickedIds &&
                    currentUserId !in room.speakerIds &&
                    room.id !in dismissedIds &&
                    room.id != activeId &&
                    room.broadcastSentAtMs >= (sessionStartedMs - 90_000L)
            }
            .maxByOrNull { it.broadcastSentAtMs }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val activeChallengeState: StateFlow<UiState<ChallengeRoom?>> = _activeChallengeId
        .flatMapLatest { roomId ->
            if (roomId.isNullOrBlank()) {
                flowOf(UiState.Success(null))
            } else {
                repository.observeChallengeRoom(roomId)
                    .map<ChallengeRoom?, UiState<ChallengeRoom?>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        emit(UiState.Error(formatFirestoreUserMessage(firestoreError ?: error, "تعذر تحميل غرفة التحدي")))
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val challengeMessagesState: StateFlow<UiState<List<ChallengeMessage>>> = _activeChallengeId
        .flatMapLatest { roomId ->
            if (roomId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeChallengeMessages(roomId)
                    .map<List<ChallengeMessage>, UiState<List<ChallengeMessage>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        emit(UiState.Error(formatFirestoreUserMessage(firestoreError ?: error, "تعذر تحميل رسائل التحدي")))
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _busyAction = MutableStateFlow(false)
    val busyAction: StateFlow<Boolean> = _busyAction.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun clearMessage() {
        _statusMessage.value = null
    }

    fun openChallenge(roomId: String) {
        if (roomId.isNotBlank()) {
            dismissedCallRoomIds.value = dismissedCallRoomIds.value + roomId
            _activeChallengeId.value = roomId
        }
    }

    fun closeChallenge() {
        _activeChallengeId.value = null
    }

    fun dismissIncomingCall(roomId: String) {
        if (roomId.isNotBlank()) {
            dismissedCallRoomIds.value = dismissedCallRoomIds.value + roomId
        }
    }

    fun createChallengeRoom(
        host: UserProfile,
        title: String,
        subject: String,
        description: String,
        topicImageBase64: String,
        mode: ChallengeRoomMode,
        allowSpectators: Boolean,
        difficulty: String = com.example.model.ChallengeDifficulty.MEDIUM.name,
        rewardPoints: Long = 20L,
        onCreated: (ChallengeRoom) -> Unit
    ) {
        if (_busyAction.value) return
        viewModelScope.launch {
            _busyAction.value = true
            val res = repository.createChallengeRoom(
                host = host,
                title = title,
                subject = subject,
                description = description,
                topicImageBase64 = topicImageBase64,
                mode = mode,
                allowSpectators = allowSpectators,
                difficulty = difficulty,
                rewardPoints = rewardPoints
            )
            _busyAction.value = false
            res.onSuccess { room ->
                dismissedCallRoomIds.value = dismissedCallRoomIds.value + room.id
                _activeChallengeId.value = room.id
                _statusMessage.value = if (mode == ChallengeRoomMode.PUBLIC_CALL) {
                    "تم فتح التحدي وإرسال دعوة عامة للمستخدمين"
                } else {
                    "تم إنشاء التحدي! رمز الدعوة: ${room.inviteCode}"
                }
                onCreated(room)
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "تعذر إنشاء غرفة التحدي"
            }
        }
    }

    fun joinByCode(
        rawCode: String,
        user: UserProfile,
        onJoined: (ChallengeRoom) -> Unit
    ) {
        if (_busyAction.value) return
        viewModelScope.launch {
            _busyAction.value = true
            val res = repository.joinChallengeByCode(rawCode, user)
            _busyAction.value = false
            res.onSuccess { room ->
                dismissedCallRoomIds.value = dismissedCallRoomIds.value + room.id
                _activeChallengeId.value = room.id
                onJoined(room)
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "رمز الدعوة غير صحيح أو الغرفة غير متاحة"
            }
        }
    }

    fun joinPublicChallenge(
        roomId: String,
        user: UserProfile,
        asSpeaker: Boolean,
        onJoined: (ChallengeRoom) -> Unit
    ) {
        if (_busyAction.value) return
        viewModelScope.launch {
            _busyAction.value = true
            dismissedCallRoomIds.value = dismissedCallRoomIds.value + roomId
            val res = repository.joinPublicChallenge(roomId, user, asSpeaker)
            _busyAction.value = false
            res.onSuccess { room ->
                _activeChallengeId.value = room.id
                onJoined(room)
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "تعذر دخول غرفة التحدي"
            }
        }
    }

    fun requestToSpeak(room: ChallengeRoom, user: UserProfile) {
        viewModelScope.launch {
            repository.requestToSpeak(room, user)
                .onSuccess { _statusMessage.value = "تم إرسال طلب الصعود لصاحب الغرفة" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر إرسال الطلب" }
        }
    }

    fun cancelSpeakRequest(room: ChallengeRoom) {
        viewModelScope.launch {
            repository.cancelSpeakRequest(room)
                .onSuccess { _statusMessage.value = "تم إلغاء طلب الصعود" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر إلغاء الطلب" }
        }
    }

    fun approveSpeakerRequest(room: ChallengeRoom, targetUid: String) {
        viewModelScope.launch {
            repository.approveSpeakerRequest(room, targetUid)
                .onSuccess { _statusMessage.value = "تم قبول طلب الصعود للمنصة" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر قبول الطلب" }
        }
    }

    fun rejectSpeakRequest(room: ChallengeRoom, targetUid: String) {
        viewModelScope.launch {
            repository.rejectSpeakRequest(room, targetUid)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر رفض الطلب" }
        }
    }

    fun demoteSpeakerToViewer(room: ChallengeRoom, targetUid: String) {
        viewModelScope.launch {
            repository.demoteSpeakerToViewer(room, targetUid)
                .onSuccess { _statusMessage.value = "تم إنزال المشارك إلى وضع المشاهدة" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر تنفيذ العملية" }
        }
    }

    fun kickParticipant(room: ChallengeRoom, targetUid: String) {
        viewModelScope.launch {
            repository.kickParticipant(room, targetUid)
                .onSuccess { _statusMessage.value = "تم طرد المستخدم من الغرفة" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر طرد المستخدم" }
        }
    }

    fun toggleGlobalMicLock(room: ChallengeRoom, lockAll: Boolean) {
        viewModelScope.launch {
            repository.toggleGlobalMicLock(room, lockAll)
                .onSuccess {
                    _statusMessage.value = if (lockAll) "تم قفل المايك للجميع" else "تم فتح المايك للمتحدثين"
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر تحديث حالة المايك" }
        }
    }

    fun toggleSpeakerMicMute(room: ChallengeRoom, targetUid: String, mute: Boolean) {
        viewModelScope.launch {
            repository.toggleSpeakerMicMute(room, targetUid, mute)
                .onSuccess {
                    _statusMessage.value = if (mute) "تم كتم المايك لهذا المشارك" else "تم فتح المايك للمشارك"
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر تحديث كتم المايك" }
        }
    }

    fun setRoomStatus(room: ChallengeRoom, active: Boolean) {
        viewModelScope.launch {
            repository.setRoomStatus(room, active)
                .onSuccess {
                    _statusMessage.value = if (active) "تمت إعادة تشغيل الغرفة" else "تم إيقاف الغرفة"
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر تحديث حالة الغرفة" }
        }
    }

    fun broadcastPublicCall(room: ChallengeRoom, host: UserProfile) {
        viewModelScope.launch {
            repository.broadcastPublicCall(room, host)
                .onSuccess { _statusMessage.value = "تم إرسال نداء دعوة عام للمستخدمين" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر إرسال النداء العام" }
        }
    }

    fun updateTopicImage(
        room: ChallengeRoom,
        host: UserProfile,
        imageBase64: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.updateTopicImage(room, host, imageBase64)
                .onSuccess {
                    _statusMessage.value = "تم تحديث صورة الموضوع بنجاح"
                    onDone()
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر تحديث الصورة" }
        }
    }

    fun deleteChallengeRoom(room: ChallengeRoom, onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.deleteChallengeRoom(room)
                .onSuccess {
                    if (_activeChallengeId.value == room.id) _activeChallengeId.value = null
                    _statusMessage.value = "تم حذف غرفة التحدي"
                    onDeleted()
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر حذف الغرفة" }
        }
    }

    fun leaveChallengeRoom(room: ChallengeRoom, onLeft: () -> Unit) {
        viewModelScope.launch {
            repository.leaveChallengeRoom(room)
                .onSuccess {
                    if (_activeChallengeId.value == room.id) _activeChallengeId.value = null
                    onLeft()
                }
                .onFailure {
                    if (_activeChallengeId.value == room.id) _activeChallengeId.value = null
                    onLeft()
                }
        }
    }

    fun setSpeakingState(roomId: String, speaking: Boolean, speakerName: String) {
        viewModelScope.launch {
            repository.updateActiveSpeaker(roomId, speaking, speakerName)
        }
    }

    fun sendMessage(
        room: ChallengeRoom,
        author: UserProfile,
        content: String,
        imageBase64: String = "",
        audioBase64: String = "",
        audioDurationSec: Long = 0L,
        replyToId: String = "",
        replyToAuthorName: String = "",
        replyToPreview: String = "",
        onSent: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.sendChallengeMessage(
                room = room,
                author = author,
                content = content,
                imageBase64 = imageBase64,
                audioBase64 = audioBase64,
                audioDurationSec = audioDurationSec,
                replyToId = replyToId,
                replyToAuthorName = replyToAuthorName,
                replyToPreview = replyToPreview
            ).onSuccess { msgId ->
                onSent()
                val cleanText = content.trim()
                val cleanAudio = audioBase64.trim()
                if (cleanText.isNotBlank()) {
                    launch {
                        val verdict = repository.moderation().moderateTextAsyncWithGemini(
                            sender = author,
                            sourceLocation = com.example.model.ModerationSourceLocation.CHALLENGE,
                            textContent = cleanText
                        )
                        if (!verdict.safe && !verdict.isServiceFailure) {
                            repository.deleteChallengeMessage(room.id, msgId)
                            _statusMessage.value = "تم حذف الرسالة تلقائياً بالذكاء الاصطناعي: ${verdict.reason}"
                        }
                    }
                }
                if (cleanAudio.isNotBlank()) {
                    launch {
                        val voiceVerdict = repository.moderation().moderateVoiceAsyncWithGemini(
                            sender = author,
                            sourceLocation = com.example.model.ModerationSourceLocation.CHALLENGE,
                            audioBase64 = cleanAudio,
                            durationSec = audioDurationSec,
                            caption = cleanText
                        )
                        if (!voiceVerdict.safe && !voiceVerdict.isServiceFailure) {
                            repository.deleteChallengeMessage(room.id, msgId)
                            _statusMessage.value = "تم حذف الرسالة الصوتية تلقائياً لمخالفة المعايير: ${voiceVerdict.reason}"
                        }
                    }
                }
            }.onFailure {
                _statusMessage.value = formatFirestoreUserMessage(it, "تعذر إرسال الرسالة")
            }
        }
    }

    fun toggleMessageReaction(roomId: String, message: ChallengeMessage, emoji: String) {
        viewModelScope.launch {
            repository.toggleChallengeMessageReaction(roomId, message, emoji)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر تحديث التفاعل" }
        }
    }

    fun launchQuizRound(
        room: ChallengeRoom,
        host: UserProfile,
        question: String,
        options: List<String>,
        correctOptionIndex: Int,
        durationSec: Long = 60L,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.launchQuizRound(room, host, question, options, correctOptionIndex, durationSec)
                .onSuccess {
                    _statusMessage.value = "تم إطلاق الجولة #${room.roundNumber + 1L} بنجاح!"
                    onDone()
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "تعذر إطلاق جولة المسابقة"
                }
        }
    }

    fun submitQuizAnswer(
        room: ChallengeRoom,
        optionIndex: Int,
        user: UserProfile
    ) {
        viewModelScope.launch {
            repository.submitQuizAnswer(room, optionIndex, user)
                .onSuccess { isCorrect ->
                    _statusMessage.value = when {
                        room.correctOptionIndex < 0 -> "تم تسجيل تصويتك (+5 XP)"
                        isCorrect -> "إجابة صحيحة! أحسنت (+${room.rewardPoints} XP)"
                        else -> "إجابة مسجلة! واصل المحاولة (+2 XP للمشاركة)"
                    }
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "تعذر تسجيل الإجابة"
                }
        }
    }

    fun awardParticipantPoints(room: ChallengeRoom, targetUid: String, delta: Long) {
        viewModelScope.launch {
            repository.awardParticipantPoints(room, targetUid, delta)
                .onSuccess {
                    val name = room.participantNames[targetUid].orEmpty().ifBlank { "المشارك" }
                    _statusMessage.value = "تم منح $name +$delta نقطة تشجيعية"
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "تعذر منح النقاط"
                }
        }
    }

    fun deleteMessage(roomId: String, msgId: String) {
        viewModelScope.launch {
            repository.deleteChallengeMessage(roomId, msgId)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "تعذر حذف الرسالة" }
        }
    }
}

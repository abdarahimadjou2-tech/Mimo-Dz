package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class UserRole {
    STUDENT,
    TEACHER
}

enum class ReportTargetType {
    POST,
    COMMENT,
    CHAT_MESSAGE,
    ROOM_MESSAGE,
    DIRECT_MESSAGE,
    IMAGE,
    USER,
    CHALLENGE_ROOM,
    CHALLENGE_MESSAGE
}

enum class ReportStatus {
    PENDING,
    RESOLVED,
    DISMISSED
}

enum class NotificationType {
    LIKE,
    COMMENT,
    FOLLOW,
    ROOM_INVITE,
    CHALLENGE_INVITE,
    MESSAGE,
    NEW_POST
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val uid: String = "",
    val shortId: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val role: String = UserRole.STUDENT.name,
    val verifiedTeacher: Boolean = false,
    val wilayaCode: Long = 16L,
    val wilayaName: String = "16 الجزائر",
    val level: String = "",
    val stream: String = "",
    val cycle: String = "",
    val subject: String = "",
    val cohortKey: String = "3AS_SCI",
    val bio: String = "",
    val avatarBase64: String = "",
    val online: Boolean = false,
    val lastActiveAtMs: Long = 0L,
    val studyPoints: Long = 0L,
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    val postsCount: Long = 0L,
    val suspended: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val fullName: String
        get() = "$firstName $lastName".trim()

    val isTeacherRole: Boolean
        get() = role == UserRole.TEACHER.name

    fun isCurrentlyOnline(nowMs: Long = System.currentTimeMillis()): Boolean {
        return online && (lastActiveAtMs == 0L || (nowMs - lastActiveAtMs) <= 180_000L)
    }

    val subtitleLabel: String
        get() = if (isTeacherRole) {
            "أستاذ $subject ($cycle) • $wilayaName"
        } else {
            val streamPart = if (stream.isNotBlank()) " - $stream" else ""
            "$level$streamPart • $wilayaName"
        }
}

@Keep
@IgnoreExtraProperties
data class ShortIdEntry(
    @DocumentId val id: String = "",
    val uid: String = "",
    val shortId: String = "",
    val fullName: String = "",
    val role: String = UserRole.STUDENT.name,
    val level: String = "",
    val wilayaName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Post(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorShortId: String = "",
    val authorVerifiedTeacher: Boolean = false,
    val authorAvatarBase64: String = "",
    val authorSubject: String = "",
    val authorWilaya: String = "",
    val authorLevel: String = "",
    val authorStream: String = "",
    val cohortKey: String = "3AS_SCI",
    val wilayaCode: Long = 16L,
    val subjectTag: String = "",
    val title: String = "",
    val postType: String = "ملخص",
    val content: String = "",
    val imageBase64: String = "",
    val imageListBase64: List<String> = emptyList(),
    val videoUrl: String = "",
    val videoThumbnailBase64: String = "",
    val videoDurationSec: Long = 0L,
    val videoSizeBytes: Long = 0L,
    val reelPost: Boolean = false,
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    val viewsCount: Long = 0L,
    val pollQuestion: String = "",
    val pollOptions: List<String> = emptyList(),
    val pollCorrectIndex: Long = -1L,
    val pollVotes: Map<String, Long> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun allImages(): List<String> {
        val list = imageListBase64.map { it.trim() }.filter { it.isNotBlank() }
        return if (list.isNotEmpty()) {
            list
        } else {
            val single = imageBase64.trim()
            if (single.isNotBlank()) listOf(single) else emptyList()
        }
    }

    fun hasVideo(): Boolean = videoUrl.trim().isNotBlank()

    fun isReelVideo(): Boolean = hasVideo() && reelPost

    fun hasPoll(): Boolean = pollQuestion.isNotBlank() && pollOptions.size >= 2

    fun totalPollVotes(): Int = pollVotes.size
}

@Keep
@IgnoreExtraProperties
data class Comment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorVerifiedTeacher: Boolean = false,
    val authorAvatarBase64: String = "",
    val authorSubject: String = "",
    val content: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PrivateRoom(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "",
    val description: String = "",
    val publicRoom: Boolean = false,
    val broadcastOnly: Boolean = false,
    val teacherId: String = "",
    val teacherName: String = "",
    val memberIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun isPublic(): Boolean = publicRoom

    fun isBroadcastChannel(): Boolean = broadcastOnly
}

@Keep
@IgnoreExtraProperties
data class RoomMessage(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorVerifiedTeacher: Boolean = false,
    val content: String = "",
    val imageBase64: String = "",
    val audioBase64: String = "",
    val audioDurationSec: Long = 0L,
    val replyToId: String = "",
    val replyToAuthorName: String = "",
    val replyToPreview: String = "",
    val reactions: Map<String, String> = emptyMap(),
    val memberIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun hasVoiceNote(): Boolean = audioBase64.isNotBlank()
}

@Keep
@IgnoreExtraProperties
data class CohortMessage(
    @DocumentId val id: String = "",
    val cohortId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorVerifiedTeacher: Boolean = false,
    val authorWilaya: String = "",
    val content: String = "",
    val imageBase64: String = "",
    val audioBase64: String = "",
    val audioDurationSec: Long = 0L,
    val replyToId: String = "",
    val replyToAuthorName: String = "",
    val replyToPreview: String = "",
    val reactions: Map<String, String> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun hasVoiceNote(): Boolean = audioBase64.isNotBlank()
}

@Keep
@IgnoreExtraProperties
data class DirectConversation(
    @DocumentId val id: String = "",
    val participantIds: List<String> = emptyList(),
    val participantNames: Map<String, String> = emptyMap(),
    val participantVerified: Map<String, Boolean> = emptyMap(),
    val participantRoles: Map<String, String> = emptyMap(),
    val lastMessageText: String = "",
    val lastSenderId: String = "",
    val unreadBy: List<String> = emptyList(),
    @ServerTimestamp val lastMessageAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DirectMessage(
    @DocumentId val id: String = "",
    val conversationId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderVerifiedTeacher: Boolean = false,
    val content: String = "",
    val imageBase64: String = "",
    val audioBase64: String = "",
    val audioDurationSec: Long = 0L,
    val replyToId: String = "",
    val replyToAuthorName: String = "",
    val replyToPreview: String = "",
    val reactions: Map<String, String> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun hasVoiceNote(): Boolean = audioBase64.isNotBlank()
}

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val targetUserId: String = "",
    val actorId: String = "",
    val actorName: String = "",
    val actorAvatarBase64: String = "",
    val type: String = NotificationType.LIKE.name,
    val message: String = "",
    val referenceId: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Report(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val reporterName: String = "",
    val targetType: String = ReportTargetType.POST.name,
    val targetId: String = "",
    val parentId: String = "",
    val targetAuthorId: String = "",
    val targetAuthorName: String = "",
    val targetContentPreview: String = "",
    val reason: String = "",
    val details: String = "",
    val imageBase64: String = "",
    val status: String = ReportStatus.PENDING.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class AnnouncementPriority(val labelAr: String) {
    NORMAL("إشعار عادي"),
    IMPORTANT("تنبيه هام")
}

enum class TargetAudience(val labelAr: String) {
    ALL("الجميع (تلاميذ وأساتذة)"),
    STUDENTS("التلاميذ فقط"),
    TEACHERS("الأساتذة فقط")
}

enum class AdPlacement(val labelAr: String) {
    ALL("كل الأماكن (رئيسية + سفلي + بيني)"),
    BOTH("الرئيسية + الشريط السفلي"),
    FEED_NATIVE("بطاقة داخل الرئيسية"),
    BOTTOM_BANNER("شريط إعلاني سفلي"),
    INTERSTITIAL("إعلان بيني (ملء الشاشة)")
}

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val priority: String = AnnouncementPriority.NORMAL.name,
    val targetAudience: String = TargetAudience.ALL.name,
    val targetWilayaCode: Long = 0L,
    val targetCohortKey: String = "ALL",
    val senderId: String = "",
    val senderName: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun matchesUser(user: UserProfile): Boolean {
        if (!active) return false
        val audienceOk = when (targetAudience) {
            TargetAudience.STUDENTS.name -> !user.isTeacherRole
            TargetAudience.TEACHERS.name -> user.isTeacherRole
            else -> true
        }
        val wilayaOk = targetWilayaCode == 0L || targetWilayaCode == user.wilayaCode
        val cohortOk = targetCohortKey == "ALL" || targetCohortKey.isBlank() ||
            user.isTeacherRole && targetAudience == TargetAudience.TEACHERS.name ||
            targetCohortKey == user.cohortKey
        return audienceOk && wilayaOk && cohortOk
    }
}

@Keep
@IgnoreExtraProperties
data class SponsoredAd(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val advertiserName: String = "",
    val ctaText: String = "",
    val targetUrl: String = "",
    val imageBase64: String = "",
    val placement: String = AdPlacement.ALL.name,
    val targetAudience: String = TargetAudience.ALL.name,
    val targetWilayaCode: Long = 0L,
    val targetCohortKey: String = "ALL",
    val active: Boolean = true,
    val clicksCount: Long = 0L,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val hasTargetUrl: Boolean
        get() = targetUrl.trim().let {
            it.startsWith("https://", ignoreCase = true) || it.startsWith("http://", ignoreCase = true)
        }

    fun matchesUser(user: UserProfile): Boolean {
        if (!active) return false
        val audienceOk = when (targetAudience) {
            TargetAudience.STUDENTS.name -> !user.isTeacherRole
            TargetAudience.TEACHERS.name -> user.isTeacherRole
            else -> true
        }
        val wilayaOk = targetWilayaCode == 0L || targetWilayaCode == user.wilayaCode
        val cohortOk = targetCohortKey == "ALL" || targetCohortKey.isBlank() ||
            (user.isTeacherRole && targetAudience == TargetAudience.TEACHERS.name) ||
            targetCohortKey == user.cohortKey
        return audienceOk && wilayaOk && cohortOk
    }

    fun supportsPlacement(slot: AdPlacement): Boolean {
        return when (placement) {
            AdPlacement.ALL.name -> true
            AdPlacement.BOTH.name -> slot == AdPlacement.FEED_NATIVE || slot == AdPlacement.BOTTOM_BANNER
            else -> placement == slot.name
        }
    }
}

@Keep
@IgnoreExtraProperties
data class AdSettings(
    val interstitialEnabled: Boolean = true,
    val showOnAppOpen: Boolean = true,
    val interstitialCooldownSeconds: Long = 35L,
    val interstitialEveryActions: Long = 2L,
    val bannerRotateSeconds: Long = 8L,
    val feedAdInterval: Long = 3L,
    val admobEnabled: Boolean = true,
    val admobBannerEnabled: Boolean = true,
    val admobInterstitialEnabled: Boolean = true,
    val admobNativeEnabled: Boolean = true,
    val admobBannerUnitId: String = DEFAULT_ADMOB_BANNER_UNIT_ID,
    val admobInterstitialUnitId: String = DEFAULT_ADMOB_INTERSTITIAL_UNIT_ID,
    val admobNativeUnitId: String = DEFAULT_ADMOB_NATIVE_UNIT_ID,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun effectiveBannerUnitId(): String =
        admobBannerUnitId.trim().takeIf { isValidAdMobUnitId(it) }
            ?: DEFAULT_ADMOB_BANNER_UNIT_ID

    fun effectiveInterstitialUnitId(): String =
        admobInterstitialUnitId.trim().takeIf { isValidAdMobUnitId(it) }
            ?: DEFAULT_ADMOB_INTERSTITIAL_UNIT_ID

    fun effectiveNativeUnitId(): String =
        admobNativeUnitId.trim().takeIf { isValidAdMobUnitId(it) }
            ?: DEFAULT_ADMOB_NATIVE_UNIT_ID

    companion object {
        const val DEFAULT_ADMOB_APP_ID = "ca-app-pub-7577161318472863~4363763634"
        const val DEFAULT_ADMOB_BANNER_UNIT_ID = "ca-app-pub-7577161318472863/6617170695"
        const val DEFAULT_ADMOB_INTERSTITIAL_UNIT_ID = "ca-app-pub-7577161318472863/2540701020"
        const val DEFAULT_ADMOB_NATIVE_UNIT_ID = "ca-app-pub-7577161318472863/8698915260"

        const val TEST_ADMOB_BANNER_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
        const val TEST_ADMOB_INTERSTITIAL_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
        const val TEST_ADMOB_NATIVE_UNIT_ID = "ca-app-pub-3940256099942544/2247696110"

        private val ADMOB_UNIT_REGEX = Regex("^ca-app-pub-[0-9]{16}/[0-9]{10}$")

        fun isValidAdMobUnitId(raw: String): Boolean {
            return ADMOB_UNIT_REGEX.matches(raw.trim())
        }

        fun upgradeLegacySettings(raw: AdSettings, hasNativeField: Boolean): AdSettings {
            if (!hasNativeField) {
                val banner = raw.admobBannerUnitId.trim()
                    .takeIf { isValidAdMobUnitId(it) && it != TEST_ADMOB_BANNER_UNIT_ID }
                    ?: DEFAULT_ADMOB_BANNER_UNIT_ID
                val interstitial = raw.admobInterstitialUnitId.trim()
                    .takeIf { isValidAdMobUnitId(it) && it != TEST_ADMOB_INTERSTITIAL_UNIT_ID }
                    ?: DEFAULT_ADMOB_INTERSTITIAL_UNIT_ID
                val native = raw.admobNativeUnitId.trim()
                    .takeIf { isValidAdMobUnitId(it) && it != TEST_ADMOB_NATIVE_UNIT_ID }
                    ?: DEFAULT_ADMOB_NATIVE_UNIT_ID
                return raw.copy(
                    admobEnabled = true,
                    admobBannerEnabled = true,
                    admobInterstitialEnabled = true,
                    admobNativeEnabled = true,
                    admobBannerUnitId = banner,
                    admobInterstitialUnitId = interstitial,
                    admobNativeUnitId = native
                )
            }
            return raw.copy(
                admobBannerUnitId = raw.effectiveBannerUnitId(),
                admobInterstitialUnitId = raw.effectiveInterstitialUnitId(),
                admobNativeUnitId = raw.effectiveNativeUnitId()
            )
        }
    }
}

enum class MutualFollowStatus(val labelAr: String) {
    NONE("غير متابع"),
    FOLLOWING_ONLY("تتابعه"),
    FOLLOWS_YOU("يتابعك"),
    MUTUAL("متابعة متبادلة")
}

fun computeMutualFollowStatus(isFollowing: Boolean, followsYou: Boolean): MutualFollowStatus {
    return when {
        isFollowing && followsYou -> MutualFollowStatus.MUTUAL
        isFollowing -> MutualFollowStatus.FOLLOWING_ONLY
        followsYou -> MutualFollowStatus.FOLLOWS_YOU
        else -> MutualFollowStatus.NONE
    }
}

enum class ModerationDecision(val labelAr: String) {
    SAFE("آمن"),
    SUSPICIOUS("مشكوك فيه (للمراجعة)"),
    REJECTED("مرفوض"),
    SEVERE_THREAT("تهديد خطير")
}

enum class ModerationContentType {
    TEXT,
    IMAGE,
    VOICE,
    VIDEO
}

enum class ModerationSourceLocation(val labelAr: String) {
    DM("رسالة خاصة"),
    COHORT("دردشة الشعبة"),
    ROOM("غرفة خاصة"),
    POST("منشور"),
    COMMENT("تعليق"),
    CHALLENGE("غرفة تحدي")
}

enum class AppealStatus(val labelAr: String) {
    NONE("بدون اعتراض"),
    PENDING("قيد المراجعة"),
    APPROVED("مقبول"),
    REJECTED("مرفوض")
}

enum class ModerationQueueStatus {
    PENDING,
    APPROVED,
    REJECTED
}

@Keep
@IgnoreExtraProperties
data class BlockedUser(
    @DocumentId val id: String = "",
    val blockerId: String = "",
    val blockedId: String = "",
    val blockedName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserWarningStatus(
    @DocumentId val id: String = "",
    val uid: String = "",
    val userName: String = "",
    val warningsCount: Long = 0L,
    val restrictedUntilMs: Long = 0L,
    val suspended: Boolean = false,
    val lastViolationReason: String = "",
    val lastViolationAtMs: Long = 0L,
    val appealText: String = "",
    val appealStatus: String = AppealStatus.NONE.name,
    val appealSubmittedAtMs: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun isCurrentlyRestricted(nowMs: Long = System.currentTimeMillis()): Boolean {
        return suspended || (restrictedUntilMs > nowMs)
    }

    fun remainingRestrictionMinutes(nowMs: Long = System.currentTimeMillis()): Long {
        if (restrictedUntilMs <= nowMs) return 0L
        return ((restrictedUntilMs - nowMs) / 60_000L).coerceAtLeast(1L)
    }
}

@Keep
@IgnoreExtraProperties
data class ModerationLogEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userShortId: String = "",
    val userWilaya: String = "",
    val targetParentId: String = "",
    val contentType: String = ModerationContentType.TEXT.name,
    val sourceLocation: String = ModerationSourceLocation.DM.name,
    val decision: String = ModerationDecision.REJECTED.name,
    val category: String = "",
    val reason: String = "",
    val contentPreview: String = "",
    val severityScore: Long = 0L,
    val actionTaken: String = "DELETED",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ModerationQueueItem(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderVerifiedTeacher: Boolean = false,
    val senderWilaya: String = "",
    val targetType: String = ModerationSourceLocation.DM.name,
    val targetParentId: String = "",
    val peerUid: String = "",
    val contentType: String = ModerationContentType.TEXT.name,
    val content: String = "",
    val imageBase64: String = "",
    val replyToId: String = "",
    val replyToAuthorName: String = "",
    val replyToPreview: String = "",
    val reason: String = "",
    val category: String = "",
    val severityScore: Long = 0L,
    val status: String = ModerationQueueStatus.PENDING.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ModerationConfig(
    val bannedWords: List<String> = emptyList(),
    val autoRestrictStrikes: Long = 2L,
    val autoSuspendStrikes: Long = 3L,
    val restrictionMinutes: Long = 15L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UploadedImageRecord(
    @DocumentId val id: String = "",
    val uploaderId: String = "",
    val uploaderName: String = "",
    val sourceType: String = "POST", // POST, COHORT, ROOM, DM
    val sourceId: String = "",
    val parentId: String = "",
    val caption: String = "",
    val imageBase64: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminRoleRecord(
    @DocumentId val id: String = "",
    val uid: String = "",
    val fullName: String = "",
    val shortId: String = "",
    val role: String = UserRole.STUDENT.name,
    val addedBy: String = "",
    val addedByName: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupervisorActivityLog(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorName: String = "",
    val actorRole: String = "SUPERVISOR", // SUPER_ADMIN or SUPERVISOR
    val actionType: String = "",
    val targetType: String = "",
    val targetId: String = "",
    val targetName: String = "",
    val details: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

enum class ChallengeRoomMode(val labelAr: String) {
    INVITE_CODE("تحدي برمز دعوة"),
    PUBLIC_CALL("دعوة عامة للجميع")
}

enum class ChallengeRoomStatus(val labelAr: String) {
    ACTIVE("نشطة الآن"),
    STOPPED("متوقفة")
}

enum class ChallengeDifficulty(
    val labelAr: String,
    val defaultPoints: Long
) {
    EASY("مبتدئ (+10 XP)", 10L),
    MEDIUM("متوسط (+20 XP)", 20L),
    HARD("نخبة (+30 XP)", 30L)
}

@Keep
@IgnoreExtraProperties
data class ChallengeRoom(
    @DocumentId val id: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val hostAvatarBase64: String = "",
    val hostVerifiedTeacher: Boolean = false,
    val title: String = "",
    val subject: String = "",
    val cohortKey: String = "",
    val description: String = "",
    val topicImageBase64: String = "",
    val inviteCode: String = "",
    val mode: String = ChallengeRoomMode.INVITE_CODE.name,
    val publicInvite: Boolean = false,
    val allowSpectators: Boolean = true,
    val status: String = ChallengeRoomStatus.ACTIVE.name,
    val difficulty: String = ChallengeDifficulty.MEDIUM.name,
    val rewardPoints: Long = 20L,
    val micLockedAll: Boolean = false,
    val activeSpeakerUid: String = "",
    val activeSpeakerName: String = "",
    val speakerIds: List<String> = emptyList(),
    val viewerIds: List<String> = emptyList(),
    val requestSpeakerIds: List<String> = emptyList(),
    val mutedSpeakerIds: List<String> = emptyList(),
    val kickedIds: List<String> = emptyList(),
    val participantNames: Map<String, String> = emptyMap(),
    val participantVerified: Map<String, Boolean> = emptyMap(),
    val scoreboard: Map<String, Long> = emptyMap(),
    val activeQuestion: String = "",
    val quizOptions: List<String> = emptyList(),
    val correctOptionIndex: Long = -1L,
    val quizAnswers: Map<String, Long> = emptyMap(),
    val roundEndsAtMs: Long = 0L,
    val roundNumber: Long = 0L,
    val broadcastSentAtMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun isStopped(): Boolean = status != ChallengeRoomStatus.ACTIVE.name

    fun isPublicRoom(): Boolean = publicInvite

    fun totalOnlineParticipants(): Int = (speakerIds + viewerIds).distinct().size

    fun difficultyEnum(): ChallengeDifficulty {
        return ChallengeDifficulty.entries.firstOrNull { it.name == difficulty } ?: ChallengeDifficulty.MEDIUM
    }

    fun hasActiveQuiz(): Boolean = activeQuestion.isNotBlank() && quizOptions.size >= 2

    fun sortedScoreboard(): List<Pair<String, Long>> {
        val allUids = (scoreboard.keys + participantNames.keys + speakerIds + viewerIds).distinct()
        return allUids
            .map { uid -> uid to (scoreboard[uid] ?: 0L) }
            .sortedByDescending { it.second }
    }
}

@Keep
@IgnoreExtraProperties
data class ChallengeCodeEntry(
    @DocumentId val id: String = "",
    val inviteCode: String = "",
    val roomId: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val title: String = "",
    val subject: String = "",
    val status: String = ChallengeRoomStatus.ACTIVE.name,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChallengeMessage(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorVerifiedTeacher: Boolean = false,
    val content: String = "",
    val imageBase64: String = "",
    val audioBase64: String = "",
    val audioDurationSec: Long = 0L,
    val replyToId: String = "",
    val replyToAuthorName: String = "",
    val replyToPreview: String = "",
    val reactions: Map<String, String> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun hasVoiceNote(): Boolean = audioBase64.isNotBlank()
}

@Keep
@IgnoreExtraProperties
data class DailyVisitRecord(
    @DocumentId val id: String = "",
    val uid: String = "",
    val dateKey: String = "",
    val shortId: String = "",
    val fullName: String = "",
    val role: String = UserRole.STUDENT.name,
    val wilayaName: String = "",
    val cohortKey: String = "",
    val visitCount: Long = 1L,
    val lastSeenAtMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

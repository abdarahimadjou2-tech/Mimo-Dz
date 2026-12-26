package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class CourseMode(val labelAr: String) {
    ONLINE("عن بُعد (مباشر)"),
    IN_PERSON("حضوري"),
    RECORDED("مسجّلة")
}

enum class CourseAccentTheme(val labelAr: String) {
    COBALT("أزرق ملكي"),
    EMERALD("زمردي"),
    AMBER("ذهبي عنبري"),
    VIOLET("بنفسجي"),
    OBSIDIAN("كحلي ليلي")
}

enum class CourseEnrollmentStatus(val labelAr: String) {
    REGISTERED("مسجّل"),
    CONFIRMED("مؤكّد"),
    CANCELLED("ملغى")
}

@Keep
@IgnoreExtraProperties
data class Course(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "",
    val cohortKey: String = "ALL",
    val instructorName: String = "",
    val description: String = "",
    val scheduleText: String = "",
    val durationText: String = "",
    val mode: String = CourseMode.ONLINE.name,
    val priceLabel: String = "مجانية",
    val accentTheme: String = CourseAccentTheme.COBALT.name,
    val coverImageBase64: String = "",
    val maxSeats: Long = 0L,
    val enrolledCount: Long = 0L,
    val openForRegistration: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun modeEnum(): CourseMode =
        CourseMode.entries.firstOrNull { it.name == mode } ?: CourseMode.ONLINE

    fun accentEnum(): CourseAccentTheme =
        CourseAccentTheme.entries.firstOrNull { it.name == accentTheme } ?: CourseAccentTheme.COBALT

    fun isFreeCourse(): Boolean {
        val normalized = priceLabel.trim().lowercase()
        return normalized.isBlank() ||
            normalized == "مجانية" ||
            normalized == "مجاني" ||
            normalized == "0" ||
            normalized == "free"
    }

    fun isFull(): Boolean = maxSeats > 0L && enrolledCount >= maxSeats

    fun remainingSeats(): Long? = if (maxSeats > 0L) (maxSeats - enrolledCount).coerceAtLeast(0L) else null

    fun seatProgressFraction(): Float {
        if (maxSeats <= 0L) return 0f
        return (enrolledCount.toFloat() / maxSeats.toFloat()).coerceIn(0f, 1f)
    }

    fun cohortDisplayLabel(): String {
        return if (cohortKey.isBlank() || cohortKey == "ALL") {
            "جميع السنوات والشعب"
        } else {
            AlgerianData.cohortLabel(cohortKey)
        }
    }

    fun cohortShortLabel(): String {
        return if (cohortKey.isBlank() || cohortKey == "ALL") {
            "كل الشعب"
        } else {
            AlgerianData.allChatCohorts.firstOrNull { it.id == cohortKey }?.labelAr
                ?: AlgerianData.cohortLabel(cohortKey)
        }
    }

    fun matchesCohort(targetCohortKey: String): Boolean {
        if (targetCohortKey.isBlank() || targetCohortKey == "ALL") return true
        return cohortKey == "ALL" || cohortKey == targetCohortKey
    }
}

@Keep
@IgnoreExtraProperties
data class CourseEnrollment(
    @DocumentId val id: String = "",
    val courseId: String = "",
    val userId: String = "",
    val studentName: String = "",
    val studentShortId: String = "",
    val wilayaName: String = "",
    val cohortKey: String = "",
    val phoneNumber: String = "",
    val note: String = "",
    val status: String = CourseEnrollmentStatus.REGISTERED.name,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun statusEnum(): CourseEnrollmentStatus =
        CourseEnrollmentStatus.entries.firstOrNull { it.name == status }
            ?: CourseEnrollmentStatus.REGISTERED
}

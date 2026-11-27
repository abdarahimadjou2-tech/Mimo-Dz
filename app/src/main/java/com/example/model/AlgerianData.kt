package com.example.model

data class Wilaya(
    val code: Int,
    val nameAr: String
) {
    val displayName: String
        get() = "${code.toString().padStart(2, '0')} $nameAr"
}

data class EducationLevel(
    val code: String,
    val labelAr: String,
    val isSecondary: Boolean
)

data class CohortOption(
    val id: String,
    val labelAr: String
)

object AlgerianData {

    val wilayas: List<Wilaya> = listOf(
        Wilaya(1, "أدرار"),
        Wilaya(2, "الشلف"),
        Wilaya(3, "الأغواط"),
        Wilaya(4, "أم البواقي"),
        Wilaya(5, "باتنة"),
        Wilaya(6, "بجاية"),
        Wilaya(7, "بسكرة"),
        Wilaya(8, "بشار"),
        Wilaya(9, "البليدة"),
        Wilaya(10, "البويرة"),
        Wilaya(11, "تمنراست"),
        Wilaya(12, "تبسة"),
        Wilaya(13, "تلمسان"),
        Wilaya(14, "تيارت"),
        Wilaya(15, "تيزي وزو"),
        Wilaya(16, "الجزائر"),
        Wilaya(17, "الجلفة"),
        Wilaya(18, "جيجل"),
        Wilaya(19, "سطيف"),
        Wilaya(20, "سعيدة"),
        Wilaya(21, "سكيكدة"),
        Wilaya(22, "سيدي بلعباس"),
        Wilaya(23, "عنابة"),
        Wilaya(24, "قالمة"),
        Wilaya(25, "قسنطينة"),
        Wilaya(26, "المدية"),
        Wilaya(27, "مستغانم"),
        Wilaya(28, "المسيلة"),
        Wilaya(29, "معسكر"),
        Wilaya(30, "ورقلة"),
        Wilaya(31, "وهران"),
        Wilaya(32, "البيض"),
        Wilaya(33, "إليزي"),
        Wilaya(34, "برج بوعريريج"),
        Wilaya(35, "بومرداس"),
        Wilaya(36, "الطارف"),
        Wilaya(37, "تندوف"),
        Wilaya(38, "تيسمسيلت"),
        Wilaya(39, "الوادي"),
        Wilaya(40, "خنشلة"),
        Wilaya(41, "سوق أهراس"),
        Wilaya(42, "تيبازة"),
        Wilaya(43, "ميلة"),
        Wilaya(44, "عين الدفلى"),
        Wilaya(45, "النعامة"),
        Wilaya(46, "عين تموشنت"),
        Wilaya(47, "غرداية"),
        Wilaya(48, "غليزان"),
        Wilaya(49, "تيميمون"),
        Wilaya(50, "برج باجي مختار"),
        Wilaya(51, "أولاد جلال"),
        Wilaya(52, "بني عباس"),
        Wilaya(53, "عين صالح"),
        Wilaya(54, "عين قزام"),
        Wilaya(55, "تقرت"),
        Wilaya(56, "جانت"),
        Wilaya(57, "المغير"),
        Wilaya(58, "المنيعة")
    )

    val levels: List<EducationLevel> = listOf(
        EducationLevel("1AM", "الأولى متوسط (1AM)", isSecondary = false),
        EducationLevel("2AM", "الثانية متوسط (2AM)", isSecondary = false),
        EducationLevel("3AM", "الثالثة متوسط (3AM)", isSecondary = false),
        EducationLevel("4AM", "الرابعة متوسط (4AM - BEM)", isSecondary = false),
        EducationLevel("1AS", "الأولى ثانوي (1AS)", isSecondary = true),
        EducationLevel("2AS", "الثانية ثانوي (2AS)", isSecondary = true),
        EducationLevel("3AS", "الثالثة ثانوي (3AS - BAC)", isSecondary = true)
    )

    val firstYearSecondaryStreams: List<String> = listOf(
        "جذع مشترك علوم وتكنولوجيا",
        "جذع مشترك آداب"
    )

    val upperSecondaryStreams: List<String> = listOf(
        "علوم تجريبية",
        "رياضيات",
        "تقني رياضي",
        "تسيير واقتصاد",
        "آداب وفلسفة",
        "لغات أجنبية"
    )

    fun streamsForLevel(levelCode: String): List<String> = when (levelCode) {
        "1AS" -> firstYearSecondaryStreams
        "2AS", "3AS" -> upperSecondaryStreams
        else -> emptyList()
    }

    val teacherCycles: List<String> = listOf("متوسط", "ثانوي")

    val subjects: List<String> = listOf(
        "رياضيات",
        "فيزياء",
        "علوم طبيعية",
        "لغة عربية",
        "فلسفة",
        "لغات أجنبية",
        "تاريخ وجغرافيا",
        "علوم إسلامية",
        "تسيير مالي واقتصاد",
        "هندسة ميكانيكية / كهربائية / مدنية",
        "معلوماتية"
    )

    val postTypes: List<String> = listOf(
        "ملخص",
        "درس",
        "تمرين",
        "سؤال"
    )

    val reportReasons: List<String> = listOf(
        "شتم أو إساءة لفظية",
        "محتوى عنفي أو تحريضي",
        "معلومات دراسية خاطئة أو مضللة",
        "إزعاج أو محتوى غير لائق"
    )

    fun cohortKeyForStudent(levelCode: String, stream: String): String {
        return when (levelCode) {
            "1AM" -> "1AM"
            "2AM" -> "2AM"
            "3AM" -> "3AM"
            "4AM" -> "4AM"
            "1AS" -> if (stream.contains("آداب")) "1AS_LIT" else "1AS_SCI"
            "2AS", "3AS" -> {
                val suffix = when {
                    stream.contains("علوم تجريبية") -> "SCI"
                    stream.contains("تقني") -> "TECH"
                    stream.contains("رياضيات") -> "MATH"
                    stream.contains("تسيير") -> "GEST"
                    stream.contains("آداب") -> "PHILO"
                    stream.contains("لغات") -> "LANG"
                    else -> "GEN"
                }
                "${levelCode}_$suffix"
            }
            else -> "GENERAL"
        }
    }

    fun teacherLevelsForCycle(cycle: String): List<EducationLevel> {
        return if (cycle == "متوسط") {
            levels.filter { !it.isSecondary }
        } else {
            levels.filter { it.isSecondary }
        }
    }

    fun levelLabelAr(levelCode: String): String {
        return levels.firstOrNull { it.code == levelCode }?.labelAr ?: levelCode
    }

    fun subjectAsciiCode(subject: String): String = when {
        subject.contains("رياضيات") -> "MATH"
        subject.contains("فيزياء") -> "PHYS"
        subject.contains("علوم طبيعية") -> "SCI"
        subject.contains("لغة عربية") -> "AR"
        subject.contains("فلسفة") -> "PHILO"
        subject.contains("لغات") -> "LANG"
        subject.contains("تاريخ") -> "HIST"
        subject.contains("إسلامية") -> "ISL"
        subject.contains("تسيير") -> "GEST"
        subject.contains("هندسة") -> "TECH"
        subject.contains("معلوماتية") -> "INFO"
        else -> "GEN"
    }

    fun normalizeTeacherCycle(cycleOrLevel: String): String {
        val clean = cycleOrLevel.trim().uppercase()
        return when {
            clean == "CEM" || clean == "متوسط" || clean.endsWith("AM") -> "CEM"
            else -> "SEC"
        }
    }

    fun teacherCycleLabelAr(cycleOrLevel: String): String {
        return if (normalizeTeacherCycle(cycleOrLevel) == "CEM") {
            "المستوى المتوسط"
        } else {
            "المستوى الثانوي"
        }
    }

    fun teacherGroupIdForCycle(subject: String, cycle: String): String {
        return "TG_${subjectAsciiCode(subject)}_${normalizeTeacherCycle(cycle)}"
    }

    fun teacherGroupId(subject: String, levelOrCycle: String): String {
        val clean = levelOrCycle.trim().uppercase()
        if (clean == "CEM" || clean == "SEC" ||
            levelOrCycle.trim() == "متوسط" || levelOrCycle.trim() == "ثانوي"
        ) {
            return "TG_${subjectAsciiCode(subject)}_${normalizeTeacherCycle(levelOrCycle)}"
        }
        val safeLevel = if (clean in listOf("1AM", "2AM", "3AM", "4AM", "1AS", "2AS", "3AS")) {
            clean
        } else {
            "SEC"
        }
        return "TG_${subjectAsciiCode(subject)}_$safeLevel"
    }

    fun teacherGroupLabel(subject: String, levelOrCycle: String): String {
        val cleanSubj = subject.ifBlank { subjects.first() }
        val trimmed = levelOrCycle.trim()
        val levelText = if (trimmed in listOf("1AM", "2AM", "3AM", "4AM", "1AS", "2AS", "3AS")) {
            levelLabelAr(trimmed)
        } else {
            teacherCycleLabelAr(trimmed)
        }
        return "أساتذة $cleanSubj • $levelText"
    }

    fun cohortKeyForTeacher(cycle: String, subject: String, levelCode: String = ""): String {
        val cleanLevel = levelCode.trim()
        if (cleanLevel in listOf("1AM", "2AM", "3AM", "4AM")) return cleanLevel
        if (cleanLevel in listOf("1AS", "2AS", "3AS")) return "${cleanLevel}_SCI"
        return if (cycle == "متوسط") "4AM" else "3AS_SCI"
    }

    val allChatCohorts: List<CohortOption> = listOf(
        CohortOption("3AS_SCI", "3AS - علوم تجريبية"),
        CohortOption("3AS_MATH", "3AS - رياضيات"),
        CohortOption("3AS_TECH", "3AS - تقني رياضي"),
        CohortOption("3AS_GEST", "3AS - تسيير واقتصاد"),
        CohortOption("3AS_PHILO", "3AS - آداب وفلسفة"),
        CohortOption("3AS_LANG", "3AS - لغات أجنبية"),
        CohortOption("2AS_SCI", "2AS - علوم تجريبية"),
        CohortOption("2AS_MATH", "2AS - رياضيات"),
        CohortOption("2AS_TECH", "2AS - تقني رياضي"),
        CohortOption("2AS_GEST", "2AS - تسيير واقتصاد"),
        CohortOption("2AS_PHILO", "2AS - آداب وفلسفة"),
        CohortOption("2AS_LANG", "2AS - لغات أجنبية"),
        CohortOption("1AS_SCI", "1AS - جذع مشترك علوم"),
        CohortOption("1AS_LIT", "1AS - جذع مشترك آداب"),
        CohortOption("4AM", "4AM - الرابعة متوسط (BEM)"),
        CohortOption("3AM", "3AM - الثالثة متوسط"),
        CohortOption("2AM", "2AM - الثانية متوسط"),
        CohortOption("1AM", "1AM - الأولى متوسط")
    )

    const val GENERAL_COHORT_KEY = "GENERAL"

    fun cohortLabel(cohortKey: String): String {
        if (cohortKey == GENERAL_COHORT_KEY) return "المنشورات العامة • للجميع"
        return allChatCohorts.firstOrNull { it.id == cohortKey }?.labelAr ?: cohortKey
    }
}

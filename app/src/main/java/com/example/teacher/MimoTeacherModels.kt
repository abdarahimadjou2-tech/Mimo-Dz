package com.example.teacher

import com.example.model.AlgerianData

enum class BacSubject(
    val code: String,
    val labelAr: String,
    val shortLabelAr: String,
    val emoji: String,
    val accentHex: Long,
    val accentDarkHex: Long,
    val streams: Set<BacStream> = BacStream.ALL_STREAMS,
    val usesNotebookMath: Boolean = false
) {
    MATH(
        code = "MATH",
        labelAr = "الرياضيات",
        shortLabelAr = "رياضيات",
        emoji = "📐",
        accentHex = 0xFF1877F2,
        accentDarkHex = 0xFF145DBB,
        streams = BacStream.ALL_STREAMS,
        usesNotebookMath = true
    ),
    PHYSICS(
        code = "PHYSICS",
        labelAr = "العلوم الفيزيائية",
        shortLabelAr = "فيزياء",
        emoji = "⚛️",
        accentHex = 0xFF7C3AED,
        accentDarkHex = 0xFF5B21B6,
        streams = BacStream.SCIENTIFIC_ONLY,
        usesNotebookMath = true
    ),
    NATURAL_SCI(
        code = "NATURAL_SCI",
        labelAr = "علوم الطبيعة والحياة",
        shortLabelAr = "علوم",
        emoji = "🧬",
        accentHex = 0xFF059669,
        accentDarkHex = 0xFF047857,
        streams = setOf(BacStream.SCI, BacStream.MATH),
        usesNotebookMath = false
    ),
    ARABIC(
        code = "ARABIC",
        labelAr = "اللغة العربية وآدابها",
        shortLabelAr = "عربية",
        emoji = "✒️",
        accentHex = 0xFF0F766E,
        accentDarkHex = 0xFF115E59,
        streams = BacStream.ALL_STREAMS,
        usesNotebookMath = false
    ),
    PHILOSOPHY(
        code = "PHILOSOPHY",
        labelAr = "الفلسفة",
        shortLabelAr = "فلسفة",
        emoji = "🧠",
        accentHex = 0xFF6D28D9,
        accentDarkHex = 0xFF4C1D95,
        streams = BacStream.ALL_STREAMS,
        usesNotebookMath = false
    ),
    ISLAMIC(
        code = "ISLAMIC",
        labelAr = "العلوم الإسلامية",
        shortLabelAr = "إسلامية",
        emoji = "🕌",
        accentHex = 0xFF15803D,
        accentDarkHex = 0xFF166534,
        streams = BacStream.ALL_STREAMS,
        usesNotebookMath = false
    ),
    HISTORY(
        code = "HISTORY",
        labelAr = "التاريخ",
        shortLabelAr = "تاريخ",
        emoji = "📜",
        accentHex = 0xFFB45309,
        accentDarkHex = 0xFF92400E,
        streams = BacStream.ALL_STREAMS,
        usesNotebookMath = false
    ),
    GEOGRAPHY(
        code = "GEOGRAPHY",
        labelAr = "الجغرافيا",
        shortLabelAr = "جغرافيا",
        emoji = "🌍",
        accentHex = 0xFF0284C7,
        accentDarkHex = 0xFF0369A1,
        streams = BacStream.ALL_STREAMS,
        usesNotebookMath = false
    ),
    FRENCH(
        code = "FRENCH",
        labelAr = "اللغة الفرنسية",
        shortLabelAr = "فرنسية",
        emoji = "🇫🇷",
        accentHex = 0xFF2563EB,
        accentDarkHex = 0xFF1E40AF,
        streams = BacStream.ALL_STREAMS,
        usesNotebookMath = false
    ),
    ENGLISH(
        code = "ENGLISH",
        labelAr = "اللغة الإنجليزية",
        shortLabelAr = "إنجليزية",
        emoji = "🇬🇧",
        accentHex = 0xFFDC2626,
        accentDarkHex = 0xFF991B1B,
        streams = BacStream.ALL_STREAMS,
        usesNotebookMath = false
    ),
    GESTION_ECO(
        code = "GESTION_ECO",
        labelAr = "المحاسبة والاقتصاد والقانون",
        shortLabelAr = "تسيير",
        emoji = "📊",
        accentHex = 0xFF0891B2,
        accentDarkHex = 0xFF0E7490,
        streams = setOf(BacStream.GEST),
        usesNotebookMath = true
    ),
    TECHNOLOGY(
        code = "TECHNOLOGY",
        labelAr = "التكنولوجيا (الهندسات الأربع)",
        shortLabelAr = "تكنولوجيا",
        emoji = "⚙️",
        accentHex = 0xFFEA580C,
        accentDarkHex = 0xFF9A3412,
        streams = setOf(BacStream.TECH),
        usesNotebookMath = true
    ),
    THIRD_LANG(
        code = "THIRD_LANG",
        labelAr = "اللغة الأجنبية الثالثة",
        shortLabelAr = "لغة 3",
        emoji = "🗣️",
        accentHex = 0xFFBE185D,
        accentDarkHex = 0xFF831843,
        streams = setOf(BacStream.LANG),
        usesNotebookMath = false
    );

    val isNonMath: Boolean get() = !usesNotebookMath
    val isHistGeo: Boolean get() = this == HISTORY || this == GEOGRAPHY
    val isStrictMath: Boolean get() = this == MATH

    fun isOfficialFor(stream: BacStream): Boolean = stream in streams

    companion object {
        fun subjectsFor(stream: BacStream): List<BacSubject> = entries.filter { stream in it.streams }
    }
}

enum class BacStream(
    val code: String,
    val labelAr: String,
    val shortLabelAr: String,
    val mathCoefficient: Int,
    val examDurationLabel: String,
    val emoji: String,
    val examBlueprintAr: String,
    val priorityTopicsAr: String,
    val coachTipAr: String
) {
    SCI(
        code = "SCI",
        labelAr = "علوم تجريبية",
        shortLabelAr = "علوم",
        mathCoefficient = 5,
        examDurationLabel = "3 سا 30 د",
        emoji = "🔬",
        examBlueprintAr = "4 تمارين: مسألة دوال (7ن) + متتاليات (4ن) + احتمالات (4ن) + أعداد مركبة/فضاء (5ن)",
        priorityTopicsAr = "الدالة الأسية واللوغاريتمية • المتتاليات • الاحتمالات • الأعداد المركبة",
        coachTipAr = "اضمن نقاط المتتاليات والاحتمالات أولاً (8ن سهلة)، ثم اجمع نقاط دراسة الدالة!"
    ),
    MATH(
        code = "MATH",
        labelAr = "رياضيات",
        shortLabelAr = "رياضيات",
        mathCoefficient = 7,
        examDurationLabel = "4 سا 30 د",
        emoji = "📐",
        examBlueprintAr = "موضوعان عميقان: دوال وتكامل (7ن) + متتاليات (4ن) + حسابيات و ℤ (4ن) + مركبة/فضاء (5ن)",
        priorityTopicsAr = "الحسابيات وبيزو وغوص • التكاملات • الأعداد المركبة والتحويلات • الدوال بالوسيط",
        coachTipAr = "معامل 7! ساعة يومياً على الحسابيات والوسيط m تصنع فرقاً ضخماً في المعدل العام."
    ),
    TECH(
        code = "TECH",
        labelAr = "تقني رياضي",
        shortLabelAr = "تقني",
        mathCoefficient = 6,
        examDurationLabel = "4 سا 30 د",
        emoji = "⚙️",
        examBlueprintAr = "4 تمارين: دوال أسية/لوغاريتمية (7ن) + متتاليات (4ن) + حسابيات/موافقات (4ن) + مركبة/احتمالات (5ن)",
        priorityTopicsAr = "الموافقات وPGCD • الدوال الأسية واللوغاريتمية • المتتاليات • الأعداد المركبة",
        coachTipAr = "ركّز على التمارين الكلاسيكية المتكررة في الموافقات والمتتاليات لأنها نقاط مضمونة!"
    ),
    GEST(
        code = "GEST",
        labelAr = "تسيير واقتصاد",
        shortLabelAr = "تسيير",
        mathCoefficient = 5,
        examDurationLabel = "3 سا 30 د",
        emoji = "📊",
        examBlueprintAr = "4 تمارين: دوال وتكاليف (7ن) + متتاليات مالية (4ن) + احتمالات (4ن) + إحصاء/انحدار (5ن)",
        priorityTopicsAr = "الإحصاء والانحدار الخطي • الرياضيات المالية والفوائد • الدوال • المتتاليات",
        coachTipAr = "الانحدار الخطي والفوائد المركبة والمتتاليات = 13 نقطة تقدر تجيبها كاملة بالتركيز!"
    ),
    PHILO(
        code = "PHILO",
        labelAr = "آداب وفلسفة",
        shortLabelAr = "آداب",
        mathCoefficient = 2,
        examDurationLabel = "2 سا 30 د",
        emoji = "📚",
        examBlueprintAr = "3 تمارين: الموافقات (6ن) + المتتاليات الحسابية/الهندسية (6ن) + دراسة دالة كثير حدود/تناظرية (8ن)",
        priorityTopicsAr = "الموافقات ودورية البواقي • المتتاليات • الدوال كثير حدود والتناظرية • المعادلات Δ",
        coachTipAr = "والله غير 20/20 في متناولك! 3 محاور ثابتة كل عام، أحفظ خطوات الحل واكسب نقاط مجانية!"
    ),
    LANG(
        code = "LANG",
        labelAr = "لغات أجنبية",
        shortLabelAr = "لغات",
        mathCoefficient = 2,
        examDurationLabel = "2 سا 30 د",
        emoji = "🌍",
        examBlueprintAr = "3 تمارين: الموافقات (6ن) + المتتاليات (6ن) + دراسة دالة ومماس وجدول تغيرات (8ن)",
        priorityTopicsAr = "دورية البواقي • المتتاليات الحسابية والهندسية • المشتقة والمماس • أساسيات المعادلات",
        coachTipAr = "جلسة 15 دقيقة يومياً مع المعلم MIMO تكفيك باش ترفع علامة الرياضيات فوق 17!"
    );

    companion object {
        val ALL_STREAMS: Set<BacStream> = entries.toSet()
        val SCIENTIFIC_AND_GEST: Set<BacStream> = setOf(SCI, MATH, TECH, GEST)
        val SCIENTIFIC_ONLY: Set<BacStream> = setOf(SCI, MATH, TECH)
        val MATH_TECH: Set<BacStream> = setOf(MATH, TECH)
        val LIT_AND_LANG: Set<BacStream> = setOf(PHILO, LANG)

        fun fromCohortKey(cohortKey: String): BacStream {
            val upper = cohortKey.uppercase()
            return when {
                upper.contains("MATH") -> MATH
                upper.contains("TECH") -> TECH
                upper.contains("GEST") -> GEST
                upper.contains("PHILO") -> PHILO
                upper.contains("LANG") -> LANG
                else -> SCI
            }
        }
    }

    fun coefficientFor(subject: BacSubject): Int = when (subject) {
        BacSubject.MATH -> mathCoefficient
        BacSubject.PHYSICS -> when (this) {
            MATH, TECH -> 6
            SCI -> 5
            else -> 0
        }
        BacSubject.NATURAL_SCI -> when (this) {
            SCI -> 6
            MATH -> 2
            else -> 0
        }
        BacSubject.ARABIC -> when (this) {
            PHILO -> 6
            LANG -> 5
            else -> 3
        }
        BacSubject.PHILOSOPHY -> when (this) {
            PHILO -> 6
            else -> 2
        }
        BacSubject.ISLAMIC -> 2
        BacSubject.HISTORY, BacSubject.GEOGRAPHY -> when (this) {
            PHILO, GEST -> 4
            else -> 2
        }
        BacSubject.FRENCH, BacSubject.ENGLISH -> when (this) {
            LANG -> 5
            PHILO -> 3
            else -> 2
        }
        BacSubject.GESTION_ECO -> if (this == GEST) 6 else 0 // المحاسبة 6 (الاقتصاد 5، القانون 2)
        BacSubject.TECHNOLOGY -> if (this == TECH) 7 else 0
        BacSubject.THIRD_LANG -> if (this == LANG) 4 else 0
    }

    fun examDurationFor(subject: BacSubject): String = when (subject) {
        BacSubject.MATH -> examDurationLabel
        BacSubject.PHYSICS -> if (this == SCI) "3 سا 30 د" else "4 سا 30 د"
        BacSubject.NATURAL_SCI -> if (this == SCI) "4 سا 30 د" else "2 سا 30 د"
        BacSubject.ARABIC -> when (this) {
            PHILO -> "4 سا 30 د"
            LANG -> "3 سا 30 د"
            else -> "2 سا 30 د"
        }
        BacSubject.PHILOSOPHY -> if (this == PHILO) "4 سا 30 د" else "3 سا 30 د"
        BacSubject.ISLAMIC -> "2 سا 30 د"
        BacSubject.HISTORY, BacSubject.GEOGRAPHY -> when (this) {
            PHILO, GEST -> "3 سا 30 د"
            else -> "2 سا 30 د"
        }
        BacSubject.FRENCH, BacSubject.ENGLISH -> when (this) {
            LANG -> "3 سا 30 د"
            PHILO -> "2 سا 30 د"
            else -> "2 سا 30 د"
        }
        BacSubject.GESTION_ECO -> "4 سا 30 د"
        BacSubject.TECHNOLOGY -> "4 سا 30 د"
        BacSubject.THIRD_LANG -> "3 سا 30 د"
    }

    fun examBlueprintFor(subject: BacSubject): String = when (subject) {
        BacSubject.MATH -> examBlueprintAr
        BacSubject.PHYSICS -> "3 تمارين: كيمياء (متابعة زمنية/أحماض وأسس) + كهرباء/نووي + ميكانيك (نيوتن/قذيفة/أقمار)"
        BacSubject.NATURAL_SCI -> if (this == SCI) {
            "3 تمارين (استرجاع 5ن + استدلال 7ن + مسعى علمي 8ن): بروتين/إنزيمات/مناعة/عصب/طاقة"
        } else {
            "تمرينان: استرجاع منظم + استدلال علمي مبسط (تركيب البروتين، إنزيمات، مناعة، عصب)"
        }
        BacSubject.ARABIC -> "البناء الفكري (10–12ن) + البناء اللغوي (6–8ن) + التقييم النقدي (للآداب واللغات)"
        BacSubject.PHILOSOPHY -> "اختر موضوعاً من 3: جدلية • استقصاء بالوضع/الرفع • تحليل نص فلسفي"
        BacSubject.ISLAMIC -> "الجزء الأول (12ن): آية/حديث + استخراج أحكام وفوائد + شروح | الجزء الثاني (8ن): وضعية/تحليل"
        BacSubject.HISTORY -> when (this) {
            PHILO, GEST -> "جزء أول (6ن): مصطلحات + شخصيات + تواريخ معلمية | جزء ثانٍ (4ن): مقال تاريخي (مقدمة + عرض + خاتمة)"
            else -> "جزء أول (6ن): مصطلحات وشخصيات وتواريخ أساسية | جزء ثانٍ (4ن): مقال تاريخي موجز ودقيق"
        }
        BacSubject.GEOGRAPHY -> when (this) {
            PHILO, GEST -> "جزء أول (6ن): مصطلحات + تعليق/رسم بياني أو خريطة | جزء ثانٍ (4ن): مقال جغرافي منهجي"
            else -> "جزء أول (6ن): مصطلحات + دائرة نسبية/أعمدة أو خريطة | جزء ثانٍ (4ن): مقال جغرافي منظم"
        }
        BacSubject.FRENCH -> "Compréhension (14 pts) + Production écrite: Compte rendu / Texte argumentatif (6 pts)"
        BacSubject.ENGLISH -> "Reading & Comprehension (15 pts) + Written Expression (5–6 pts)"
        BacSubject.GESTION_ECO -> "محاسبة (معامل 6: اهتلاكات، تنازل، نتائج، ميزانية) + اقتصاد (5) + قانون (2)"
        BacSubject.TECHNOLOGY -> "موضوع هندسي تطبيقي متكامل (20/20): دراسة تقنية + حسابات + تخطيط/تنفيذ"
        BacSubject.THIRD_LANG -> "فهم النص + قواعد ومعجم + وضعية إدماجية (إسبانية / ألمانية / إيطالية)"
    }

    fun coachTipFor(subject: BacSubject): String = when (subject) {
        BacSubject.MATH -> coachTipAr
        BacSubject.PHYSICS -> "في الفيزياء: اكتب القانون الحرفي قبل التعويض + تحقق من الوحدات الدولية (SI) لتضمن نقاطاً كاملة!"
        BacSubject.NATURAL_SCI -> "في العلوم: كل جملة تحليلية تبدأ بـ «يمثل المنحنى... نلاحظ... يدل على... نستنتج أن...» = نقطة كاملة!"
        BacSubject.ARABIC -> "البناء اللغوي (إعراب إذا/إذ/لو + الجمل + الصور البيانية) كنز مضمون يرفع معدلك بسرعة!"
        BacSubject.PHILOSOPHY -> "اضبط المنهجيات الأربع + قولين لكل مقالة = ورقة فلسفة مرتبة تقنع أي مصحح!"
        BacSubject.ISLAMIC -> "العلوم الإسلامية أسهل مادة لرفع المعدل (18–20)! اضبط الشواهد والأحكام والفوائد ومقاصد الشريعة!"
        BacSubject.HISTORY -> when (this) {
            PHILO, GEST -> "معامل 4! التواريخ + الشخصيات + المصطلحات + حيل الحفظ = علامة عالية جداً قبل المقال!"
            else -> "اضبط تواريخ الحرب الباردة والثورة + حيل الأسئلة غير المباشرة واضمن 18–20 في التاريخ!"
        }
        BacSubject.GEOGRAPHY -> when (this) {
            PHILO, GEST -> "معامل 4! الدائرة النسبية (×3.6) + التعليق المنهجي + الخرائط = نقاط مضمونة وسهلة!"
            else -> "الجغرافيا منقذة المعدل: اضبط منهجية الجدول والخريطة وخذ علامتك الكاملة!"
        }
        BacSubject.FRENCH -> "احفظ قالب Le compte rendu objectif (4–5 نقاط مضمونة بلا حفظ نص طويل)!"
        BacSubject.ENGLISH -> "تأكد من حفظ Vocabulary لوحدة Ethics + نطق -ed/-s وقالب الفقرة الحجاجية!"
        BacSubject.GESTION_ECO -> "المحاسبة (6) + الاقتصاد (5) + القانون (2) = 13 معامل كامل! ركّز على الجداول النظيفة والقوانين."
        BacSubject.TECHNOLOGY -> "معامل 7! التكنولوجيا هي قاطرة معدلك في التقني رياضي — تمرّن على خطوات الحساب الهندسي المنظم."
        BacSubject.THIRD_LANG -> "معامل 4 في اللغات! اضبط الأزمنة الأساسية ومفردات الحياة والعمل وقالب الفقرة!"
    }
}

enum class ExerciseDifficulty(
    val labelAr: String,
    val badgeColorHex: Long,
    val xpReward: Int
) {
    EASY("سهل • تسخين", 0xFF10B981, 20),
    MEDIUM("متوسط • تثبيت", 0xFF1877F2, 35),
    HARD("قوي • أبطال", 0xFFF59E0B, 55),
    BAC("مستوى بكالوريا", 0xFFDC2626, 80)
}

enum class MathMascotMood {
    HAPPY,
    THINKING,
    CELEBRATING,
    TEASING
}

data class MathLessonStep(
    val id: String,
    val title: String,
    val body: String,
    val formula: String = "",
    val funnyTip: String = "",
    val commonTrap: String = "",
    val quickExample: String = "",
    val checkQuestion: String = "",
    val checkOptions: List<String> = emptyList(),
    val checkCorrectIndex: Int = 0,
    val checkExplanation: String = ""
)

data class MathExercise(
    val id: String,
    val unitId: String,
    val title: String,
    val difficulty: ExerciseDifficulty,
    val tag: String,
    val streams: Set<BacStream>,
    val statement: String,
    val formulaDisplay: String = "",
    val subQuestions: List<String>,
    val hints: List<String>,
    val solutionSteps: List<String>,
    val finalAnswer: String,
    val funnyEncouragement: String = "يعطيك الصحة! الخطوة الصعبة مرّت، كمّل على هاد النسق!",
    val xpReward: Int = difficulty.xpReward
)

data class MathQuizQuestion(
    val id: String,
    val unitId: String,
    val question: String,
    val formulaDisplay: String = "",
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val funnyRight: String = "صحّيت! ضربة معلم في الباك إن شاء الله!",
    val funnyWrong: String = "معليش خويا/ختي، هادي فخ مشهور… شوف الشرح وتفهمها طاير!",
    val difficulty: ExerciseDifficulty = ExerciseDifficulty.EASY,
    val streams: Set<BacStream> = BacStream.ALL_STREAMS,
    val xpReward: Int = 15
)

data class MathFormulaCard(
    val id: String,
    val unitId: String,
    val category: String,
    val title: String,
    val formula: String,
    val memoryTrick: String,
    val streams: Set<BacStream> = BacStream.ALL_STREAMS
)

data class MathUnit(
    val id: String,
    val order: Int,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val accentHex: Long,
    val accentDarkHex: Long,
    val symbolBadge: String,
    val estimatedMinutes: Int,
    val streams: Set<BacStream>,
    val funIntro: String,
    val lessons: List<MathLessonStep>,
    val exercises: List<MathExercise>,
    val quizzes: List<MathQuizQuestion>,
    val formulas: List<MathFormulaCard>,
    val subject: BacSubject = BacSubject.MATH
) {
    fun lessonsFor(stream: BacStream): List<MathLessonStep> = lessons
    fun exercisesFor(stream: BacStream): List<MathExercise> =
        exercises.filter { stream in it.streams }.ifEmpty { exercises }
    fun quizzesFor(stream: BacStream): List<MathQuizQuestion> =
        quizzes.filter { stream in it.streams }.ifEmpty { quizzes }
    fun formulasFor(stream: BacStream): List<MathFormulaCard> =
        formulas.filter { stream in it.streams }.ifEmpty { formulas }
}

data class MimoTeacherRank(
    val titleAr: String,
    val badgeSymbol: String,
    val minXp: Int,
    val nextRankXp: Int
)

object MimoTeacherRanks {
    val ranks = listOf(
        MimoTeacherRank("تلميذ طموح", "🌱", 0, 150),
        MimoTeacherRank("صائد النقاط", "⚡", 150, 400),
        MimoTeacherRank("مروّض الدوال", "📈", 400, 800),
        MimoTeacherRank("وحش المتتاليات", "🔥", 800, 1400),
        MimoTeacherRank("مهندس الأعداد المركبة", "🧠", 1400, 2200),
        MimoTeacherRank("أسطورة البكالوريا", "🏆", 2200, 3500),
        MimoTeacherRank("بروفيسور MIMO", "👑", 3500, 5000)
    )

    fun rankForXp(xp: Int): MimoTeacherRank {
        return ranks.lastOrNull { xp >= it.minXp } ?: ranks.first()
    }
}

data class MimoTeacherProgress(
    val xp: Int = 0,
    val streakDays: Int = 0,
    val bestCombo: Int = 0,
    val selectedStream: BacStream = BacStream.SCI,
    val selectedSubject: BacSubject = BacSubject.MATH,
    val studentNickname: String = "",
    val completedLessonIds: Set<String> = emptySet(),
    val solvedExerciseIds: Set<String> = emptySet(),
    val masteredQuizIds: Set<String> = emptySet(),
    val wrongQuizIds: Set<String> = emptySet(),
    val bookmarkedFormulaIds: Set<String> = emptySet(),
    val humorEnabled: Boolean = true,
    val totalQuizAnswered: Int = 0,
    val totalQuizCorrect: Int = 0,
    val lastStudyEpochDay: Long = 0L,
    val todayXpEarned: Int = 0,
    val todayXpEpochDay: Long = 0L,
    val dailyGoalXp: Int = 60,
    val dailyStudyMinutes: Int = 45,
    val dreamMajor: String = "",
    val homeWilayaCode: Int = 16,
    val stampedStationIds: Set<String> = emptySet(),
    val selectedYear: String = "3AS",
    val academySetupCompleted: Boolean = false
) {
    val rank: MimoTeacherRank get() = MimoTeacherRanks.rankForXp(xp)

    val accuracyPercent: Int
        get() = if (totalQuizAnswered == 0) 0 else ((totalQuizCorrect * 100f) / totalQuizAnswered).toInt()

    val dailyGoalProgress: Float
        get() = (todayXpEarned.toFloat() / dailyGoalXp.coerceAtLeast(1)).coerceIn(0f, 1f)

    val isDailyGoalMet: Boolean
        get() = todayXpEarned >= dailyGoalXp
}

fun resolveDefaultStreamFromProfile(cohortKey: String, stream: String): BacStream {
    val combined = "$cohortKey $stream"
    return when {
        combined.contains("رياضيات", ignoreCase = false) || combined.contains("MATH", ignoreCase = true) -> BacStream.MATH
        combined.contains("تقني", ignoreCase = false) || combined.contains("TECH", ignoreCase = true) -> BacStream.TECH
        combined.contains("تسيير", ignoreCase = false) || combined.contains("GEST", ignoreCase = true) -> BacStream.GEST
        combined.contains("آداب", ignoreCase = false) || combined.contains("PHILO", ignoreCase = true) -> BacStream.PHILO
        combined.contains("لغات", ignoreCase = false) || combined.contains("LANG", ignoreCase = true) -> BacStream.LANG
        else -> {
            // Also check AlgerianData helper if needed
            val key = AlgerianData.cohortKeyForStudent("3AS", stream)
            BacStream.fromCohortKey(key)
        }
    }
}

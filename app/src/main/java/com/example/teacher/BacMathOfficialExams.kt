package com.example.teacher

/**
 * Authentic Algerian Baccalaureate Mathematics exam models matching official ONEC structure
 * AND the renowned "Oqba Ibn Nafi" ("عقبة بن نافع") mock exam methodology:
 *  - Full `/20` exam papers built per stream (SCI, MATH, TECH, GEST, PHILO, LANG)
 *  - Strict separation between Question Sheet ("نص الموضوع") and Model Correction ("التصحيح النموذجي")
 *  - Explicit methodological rubric tips & "Golden Ideas" ("أفكار ذهبية مقترحة")
 *  - Optional Variation Table specs drawn directly inside corrections
 */

data class BacExamQuestion(
    val number: String,
    val prompt: String,
    val formula: String = "",
    val points: Float,
    val correctionText: String,
    val correctionFormula: String = ""
)

data class BacExamPart(
    val label: String,
    val intro: String = "",
    val introFormula: String = "",
    val questions: List<BacExamQuestion>
)

data class BacVariationTableSpec(
    val title: String,
    val xValues: List<String>,
    val signSegments: List<String>,
    val variationPoints: List<Pair<String, Boolean>>
)

data class BacOfficialExamPaper(
    val id: String,
    val code: String,
    val title: String,
    val totalPoints: Float,
    val streams: Set<BacStream>,
    val topicBadge: String,
    val accentHex: Long,
    val difficultyLabel: String,
    val intro: String,
    val parts: List<BacExamPart>,
    val variationTable: BacVariationTableSpec? = null,
    val gradingTip: String
)

/** A complete suggested `/20` Algerian BAC exam paper containing 3–4 full exercises. */
data class BacFullSuggestedExam(
    val id: String,
    val editionBadge: String,
    val title: String,
    val stream: BacStream,
    val durationMinutes: Int,
    val coefficient: Int,
    val accentHex: Long,
    val goldenIdeas: List<String>,
    val exercises: List<BacOfficialExamPaper>,
    val subject: BacSubject = BacSubject.MATH,
    val allStreams: Set<BacStream> = setOf(stream)
) {
    val totalPoints: Float get() = exercises.sumOf { it.totalPoints.toDouble() }.toFloat()
    val durationLabel: String get() {
        val h = durationMinutes / 60
        val m = durationMinutes % 60
        return if (m == 0) "$h سا" else "$h سا $m د"
    }
}

object BacMathOfficialExams {
    val fullExams: List<BacFullSuggestedExam> by lazy {
        BacSuggestedExamsScientific.exams +
            BacSuggestedExamsGestAndLit.exams +
            BacSuggestedExamsHistGeo.exams +
            BacSuggestedExamsSciences.exams +
            BacSuggestedExamsLitAndSpec.exams
    }

    fun fullExamsFor(subject: BacSubject, stream: BacStream): List<BacFullSuggestedExam> {
        val bySubject = fullExams.filter { it.subject == subject }
        val filtered = bySubject.filter { stream in it.allStreams }
        return filtered.ifEmpty { bySubject }
    }

    fun fullExamsFor(stream: BacStream): List<BacFullSuggestedExam> =
        fullExamsFor(BacSubject.MATH, stream)

    /** Backwards-compatible flat list of exercises for tests & quick access. */
    val papers: List<BacOfficialExamPaper> by lazy {
        fullExams.flatMap { it.exercises }
    }

    fun papersFor(stream: BacStream): List<BacOfficialExamPaper> =
        fullExamsFor(stream).flatMap { it.exercises }
}

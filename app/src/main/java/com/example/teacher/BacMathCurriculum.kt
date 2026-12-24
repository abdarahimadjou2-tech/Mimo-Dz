package com.example.teacher

data class CurriculumStats(
    val unitCount: Int,
    val lessonCount: Int,
    val exerciseCount: Int,
    val quizCount: Int,
    val formulaCount: Int
)

data class CurriculumSearchResult(
    val units: List<MathUnit>,
    val exercises: List<MathExercise>,
    val formulas: List<MathFormulaCard>
)

data class RecommendedLesson(
    val unit: MathUnit,
    val lesson: MathLessonStep
)

object BacMathCurriculum {
    val mathUnits: List<MathUnit> = listOf(
        BacMathFunctionsUnit.unit,
        BacMathExpLnUnit.unit,
        BacMathSequencesUnit.unit,
        BacMathIntegralsUnit.unit,
        BacMathComplexUnit.unit,
        BacMathProbabilityUnit.unit,
        BacMathArithmeticUnit.unit,
        BacMathSpaceAndDiffUnit.unit,
        BacMathFinanceGestUnit.unit,
        BacMathFoundationsUnit.unit
    ).map { BacMathStreamExpansions.enrich(it) }.sortedBy { it.order }

    val historyUnits: List<MathUnit> = listOf(
        BacHistColdWarUnit.unit,
        BacHistAlgeriaRevUnit.unit,
        BacHistLiberationPalestineUnit.unit,
        BacHistPeopleDatesUnit.unit,
        BacHistTricksIndirectUnit.unit
    ).sortedBy { it.order }

    val geographyUnits: List<MathUnit> = listOf(
        BacGeoWorldTradeUnit.unit,
        BacGeoPowersUnit.unit,
        BacGeoAlgeriaSouthUnit.unit,
        BacGeoMapsAndMethodologyUnit.unit,
        BacGeoTricksIndirectUnit.unit
    ).sortedBy { it.order }

    val physicsUnits: List<MathUnit> = (BacPhysicsUnitsPart1.units + BacPhysicsUnitsPart2.units).sortedBy { it.order }

    val naturalSciUnits: List<MathUnit> = BacNaturalSciUnits.units.sortedBy { it.order }

    val arabicUnits: List<MathUnit> = BacArabicUnits.units.sortedBy { it.order }

    val philosophyUnits: List<MathUnit> = BacPhilosophyUnits.units.sortedBy { it.order }

    val islamicUnits: List<MathUnit> = BacIslamicUnits.units.sortedBy { it.order }

    val frenchUnits: List<MathUnit> = BacFrenchUnits.units.sortedBy { it.order }

    val englishUnits: List<MathUnit> = BacEnglishUnits.units.sortedBy { it.order }

    val gestionEcoUnits: List<MathUnit> = BacGestionEcoUnits.units.sortedBy { it.order }

    val technologyUnits: List<MathUnit> = BacTechnologyUnits.units.sortedBy { it.order }

    val thirdLangUnits: List<MathUnit> = BacThirdLangUnits.units.sortedBy { it.order }

    val histGeoUnits: List<MathUnit> = historyUnits + geographyUnits

    val totalSubjectsCount: Int = BacSubject.entries.size

    val allUnits: List<MathUnit> = mathUnits +
        physicsUnits +
        naturalSciUnits +
        arabicUnits +
        philosophyUnits +
        islamicUnits +
        historyUnits +
        geographyUnits +
        frenchUnits +
        englishUnits +
        gestionEcoUnits +
        technologyUnits +
        thirdLangUnits

    fun allUnitsFor(subject: BacSubject): List<MathUnit> = when (subject) {
        BacSubject.MATH -> mathUnits
        BacSubject.PHYSICS -> physicsUnits
        BacSubject.NATURAL_SCI -> naturalSciUnits
        BacSubject.ARABIC -> arabicUnits
        BacSubject.PHILOSOPHY -> philosophyUnits
        BacSubject.ISLAMIC -> islamicUnits
        BacSubject.HISTORY -> historyUnits
        BacSubject.GEOGRAPHY -> geographyUnits
        BacSubject.FRENCH -> frenchUnits
        BacSubject.ENGLISH -> englishUnits
        BacSubject.GESTION_ECO -> gestionEcoUnits
        BacSubject.TECHNOLOGY -> technologyUnits
        BacSubject.THIRD_LANG -> thirdLangUnits
    }

    fun unitsFor(subject: BacSubject, stream: BacStream): List<MathUnit> {
        val allForSubj = allUnitsFor(subject)
        val filtered = allForSubj.filter { stream in it.streams }
        return filtered.ifEmpty { allForSubj }
    }

    fun unitsForStream(stream: BacStream): List<MathUnit> = unitsFor(BacSubject.MATH, stream)

    fun unitById(id: String): MathUnit? = allUnits.firstOrNull { it.id == id }

    fun allExercisesFor(subject: BacSubject, stream: BacStream): List<MathExercise> {
        return unitsFor(subject, stream).flatMap { it.exercisesFor(stream) }
    }

    fun allExercisesFor(stream: BacStream): List<MathExercise> = allExercisesFor(BacSubject.MATH, stream)

    fun allQuizzesFor(subject: BacSubject, stream: BacStream): List<MathQuizQuestion> {
        return unitsFor(subject, stream).flatMap { it.quizzesFor(stream) }
    }

    fun allQuizzesFor(stream: BacStream): List<MathQuizQuestion> = allQuizzesFor(BacSubject.MATH, stream)

    fun allFormulasFor(subject: BacSubject, stream: BacStream): List<MathFormulaCard> {
        return unitsFor(subject, stream).flatMap { it.formulasFor(stream) }
    }

    fun allFormulasFor(stream: BacStream): List<MathFormulaCard> = allFormulasFor(BacSubject.MATH, stream)

    fun wrongQuizzesFor(subject: BacSubject, stream: BacStream, wrongQuizIds: Set<String>): List<MathQuizQuestion> {
        if (wrongQuizIds.isEmpty()) return emptyList()
        return allQuizzesFor(subject, stream).filter { it.id in wrongQuizIds }
    }

    fun wrongQuizzesFor(stream: BacStream, wrongQuizIds: Set<String>): List<MathQuizQuestion> =
        wrongQuizzesFor(BacSubject.MATH, stream, wrongQuizIds)

    fun nextRecommendedLesson(
        subject: BacSubject,
        stream: BacStream,
        completedLessonIds: Set<String>
    ): RecommendedLesson? {
        unitsFor(subject, stream).forEach { unit ->
            val pending = unit.lessonsFor(stream).firstOrNull { it.id !in completedLessonIds }
            if (pending != null) return RecommendedLesson(unit, pending)
        }
        return null
    }

    fun nextRecommendedLesson(stream: BacStream, completedLessonIds: Set<String>): RecommendedLesson? =
        nextRecommendedLesson(BacSubject.MATH, stream, completedLessonIds)

    fun statsFor(subject: BacSubject, stream: BacStream): CurriculumStats {
        val units = unitsFor(subject, stream)
        return CurriculumStats(
            unitCount = units.size,
            lessonCount = units.sumOf { it.lessonsFor(stream).size },
            exerciseCount = units.sumOf { it.exercisesFor(stream).size },
            quizCount = units.sumOf { it.quizzesFor(stream).size },
            formulaCount = units.sumOf { it.formulasFor(stream).size }
        )
    }

    fun statsFor(stream: BacStream): CurriculumStats = statsFor(BacSubject.MATH, stream)

    fun subjectGlobalStats(subject: BacSubject): CurriculumStats {
        val units = allUnitsFor(subject)
        return CurriculumStats(
            unitCount = units.size,
            lessonCount = units.sumOf { it.lessons.size },
            exerciseCount = units.sumOf { it.exercises.size },
            quizCount = units.sumOf { it.quizzes.size },
            formulaCount = units.sumOf { it.formulas.size }
        )
    }

    fun totalGlobalStats(): CurriculumStats {
        return CurriculumStats(
            unitCount = allUnits.size,
            lessonCount = allUnits.sumOf { it.lessons.size },
            exerciseCount = allUnits.sumOf { it.exercises.size },
            quizCount = allUnits.sumOf { it.quizzes.size },
            formulaCount = allUnits.sumOf { it.formulas.size }
        )
    }

    /** Picks a deterministic daily challenge question per subject and stream based on current epoch day. */
    fun dailyQuizFor(
        subject: BacSubject,
        stream: BacStream,
        epochDay: Long = System.currentTimeMillis() / 86_400_000L
    ): MathQuizQuestion? {
        val pool = allQuizzesFor(subject, stream)
        if (pool.isEmpty()) return null
        val index = ((epochDay % pool.size) + pool.size).toInt() % pool.size
        return pool[index]
    }

    fun dailyQuizFor(stream: BacStream, epochDay: Long = System.currentTimeMillis() / 86_400_000L): MathQuizQuestion? =
        dailyQuizFor(BacSubject.MATH, stream, epochDay)

    private val arabicDiacriticsRegex = Regex("[\u064B-\u065F\u0670]")

    private fun normalizeForSearch(text: String): String {
        return text.replace(arabicDiacriticsRegex, "").lowercase()
    }

    fun searchAll(rawQuery: String, subject: BacSubject, stream: BacStream): CurriculumSearchResult {
        val q = rawQuery.trim()
        if (q.isEmpty()) {
            return CurriculumSearchResult(
                units = unitsFor(subject, stream),
                exercises = emptyList(),
                formulas = emptyList()
            )
        }
        val lower = normalizeForSearch(q)
        val units = unitsFor(subject, stream).filter { u ->
            normalizeForSearch(u.title).contains(lower) ||
                normalizeForSearch(u.subtitle).contains(lower) ||
                u.lessons.any {
                    normalizeForSearch(it.title).contains(lower) ||
                        normalizeForSearch(it.formula).contains(lower)
                }
        }
        val exercises = allExercisesFor(subject, stream).filter { ex ->
            normalizeForSearch(ex.title).contains(lower) ||
                normalizeForSearch(ex.statement).contains(lower) ||
                normalizeForSearch(ex.tag).contains(lower) ||
                normalizeForSearch(ex.formulaDisplay).contains(lower)
        }
        val formulas = allFormulasFor(subject, stream).filter { f ->
            normalizeForSearch(f.title).contains(lower) ||
                normalizeForSearch(f.category).contains(lower) ||
                normalizeForSearch(f.formula).contains(lower) ||
                normalizeForSearch(f.memoryTrick).contains(lower)
        }
        return CurriculumSearchResult(units = units, exercises = exercises, formulas = formulas)
    }

    fun searchAll(rawQuery: String, stream: BacStream): CurriculumSearchResult =
        searchAll(rawQuery, BacSubject.MATH, stream)
}

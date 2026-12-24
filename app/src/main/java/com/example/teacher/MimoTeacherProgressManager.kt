package com.example.teacher

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.TimeUnit

object MimoTeacherProgressManager {
    private const val PREFS_NAME = "mimo_teacher_progress_prefs"
    private const val KEY_XP = "xp"
    private const val KEY_STREAK = "streak_days"
    private const val KEY_BEST_COMBO = "best_combo"
    private const val KEY_STREAM = "selected_stream"
    private const val KEY_SUBJECT = "selected_subject"
    private const val KEY_NICKNAME = "student_nickname"
    private const val KEY_LESSONS = "completed_lessons"
    private const val KEY_EXERCISES = "solved_exercises"
    private const val KEY_QUIZZES = "mastered_quizzes"
    private const val KEY_WRONG_QUIZZES = "wrong_quizzes"
    private const val KEY_BOOKMARKS = "bookmarked_formulas"
    private const val KEY_HUMOR = "humor_enabled"
    private const val KEY_QUIZ_TOTAL = "quiz_total"
    private const val KEY_QUIZ_CORRECT = "quiz_correct"
    private const val KEY_LAST_DAY = "last_study_day"
    private const val KEY_TODAY_XP = "today_xp"
    private const val KEY_TODAY_XP_DAY = "today_xp_day"
    private const val KEY_STUDY_MINUTES = "daily_study_minutes"
    private const val KEY_DREAM_MAJOR = "dream_major"
    private const val KEY_HOME_WILAYA = "home_wilaya_code"
    private const val KEY_STAMPS = "stamped_station_ids"
    private const val KEY_SELECTED_YEAR = "selected_year"
    private const val KEY_SETUP_DONE = "academy_setup_completed"

    private val _progress = MutableStateFlow(MimoTeacherProgress())
    val progress: StateFlow<MimoTeacherProgress> = _progress.asStateFlow()

    @Volatile
    private var loaded = false

    fun ensureLoaded(context: Context, fallbackStream: BacStream? = null) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val savedStreamName = prefs.getString(KEY_STREAM, null)
            val stream = runCatching {
                if (savedStreamName != null) BacStream.valueOf(savedStreamName) else null
            }.getOrNull() ?: fallbackStream ?: BacStream.SCI

            val today = currentEpochDay()
            val lastDay = prefs.getLong(KEY_LAST_DAY, 0L)
            val rawStreak = prefs.getInt(KEY_STREAK, 0)
            val adjustedStreak = when {
                lastDay == 0L -> 0
                today - lastDay <= 1L -> rawStreak
                else -> 0
            }

            val savedSubjectName = prefs.getString(KEY_SUBJECT, null)
            val subject = when (savedSubjectName) {
                "HIST_GEO" -> BacSubject.HISTORY
                null -> BacSubject.MATH
                else -> runCatching { BacSubject.valueOf(savedSubjectName) }.getOrNull() ?: BacSubject.MATH
            }

            val savedTodayDay = prefs.getLong(KEY_TODAY_XP_DAY, 0L)
            val todayXp = if (savedTodayDay == today) prefs.getInt(KEY_TODAY_XP, 0) else 0

            _progress.value = MimoTeacherProgress(
                xp = prefs.getInt(KEY_XP, 0),
                streakDays = adjustedStreak,
                bestCombo = prefs.getInt(KEY_BEST_COMBO, 0),
                selectedStream = stream,
                selectedSubject = subject,
                studentNickname = prefs.getString(KEY_NICKNAME, "").orEmpty(),
                completedLessonIds = prefs.getStringSet(KEY_LESSONS, emptySet()).orEmpty().toSet(),
                solvedExerciseIds = prefs.getStringSet(KEY_EXERCISES, emptySet()).orEmpty().toSet(),
                masteredQuizIds = prefs.getStringSet(KEY_QUIZZES, emptySet()).orEmpty().toSet(),
                wrongQuizIds = prefs.getStringSet(KEY_WRONG_QUIZZES, emptySet()).orEmpty().toSet(),
                bookmarkedFormulaIds = prefs.getStringSet(KEY_BOOKMARKS, emptySet()).orEmpty().toSet(),
                humorEnabled = prefs.getBoolean(KEY_HUMOR, true),
                totalQuizAnswered = prefs.getInt(KEY_QUIZ_TOTAL, 0),
                totalQuizCorrect = prefs.getInt(KEY_QUIZ_CORRECT, 0),
                lastStudyEpochDay = lastDay,
                todayXpEarned = todayXp,
                todayXpEpochDay = today,
                dailyStudyMinutes = prefs.getInt(KEY_STUDY_MINUTES, 45).coerceIn(15, 180),
                dreamMajor = prefs.getString(KEY_DREAM_MAJOR, "").orEmpty(),
                homeWilayaCode = prefs.getInt(KEY_HOME_WILAYA, 16).coerceIn(1, 58),
                stampedStationIds = prefs.getStringSet(KEY_STAMPS, emptySet()).orEmpty().toSet(),
                selectedYear = prefs.getString(KEY_SELECTED_YEAR, "3AS").orEmpty().ifBlank { "3AS" },
                academySetupCompleted = prefs.getBoolean(KEY_SETUP_DONE, false)
            )
            loaded = true
        }
    }

    private fun persist(context: Context, next: MimoTeacherProgress) {
        _progress.value = next
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putInt(KEY_XP, next.xp)
            .putInt(KEY_STREAK, next.streakDays)
            .putInt(KEY_BEST_COMBO, next.bestCombo)
            .putString(KEY_STREAM, next.selectedStream.name)
            .putString(KEY_SUBJECT, next.selectedSubject.name)
            .putString(KEY_NICKNAME, next.studentNickname)
            .putStringSet(KEY_LESSONS, next.completedLessonIds)
            .putStringSet(KEY_EXERCISES, next.solvedExerciseIds)
            .putStringSet(KEY_QUIZZES, next.masteredQuizIds)
            .putStringSet(KEY_WRONG_QUIZZES, next.wrongQuizIds)
            .putStringSet(KEY_BOOKMARKS, next.bookmarkedFormulaIds)
            .putBoolean(KEY_HUMOR, next.humorEnabled)
            .putInt(KEY_QUIZ_TOTAL, next.totalQuizAnswered)
            .putInt(KEY_QUIZ_CORRECT, next.totalQuizCorrect)
            .putLong(KEY_LAST_DAY, next.lastStudyEpochDay)
            .putInt(KEY_TODAY_XP, next.todayXpEarned)
            .putLong(KEY_TODAY_XP_DAY, next.todayXpEpochDay)
            .putInt(KEY_STUDY_MINUTES, next.dailyStudyMinutes)
            .putString(KEY_DREAM_MAJOR, next.dreamMajor)
            .putInt(KEY_HOME_WILAYA, next.homeWilayaCode)
            .putStringSet(KEY_STAMPS, next.stampedStationIds)
            .putString(KEY_SELECTED_YEAR, next.selectedYear)
            .putBoolean(KEY_SETUP_DONE, next.academySetupCompleted)
            .apply()
    }

    private fun updatedTodayXp(curr: MimoTeacherProgress, gain: Int, today: Long): Int {
        val base = if (curr.todayXpEpochDay == today) curr.todayXpEarned else 0
        return base + gain.coerceAtLeast(0)
    }

    private fun currentEpochDay(): Long = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())

    private fun bumpStreak(current: MimoTeacherProgress): Pair<Int, Long> {
        val today = currentEpochDay()
        val last = current.lastStudyEpochDay
        val newStreak = when {
            last == today -> current.streakDays.coerceAtLeast(1)
            last == today - 1L -> current.streakDays + 1
            else -> 1
        }
        return newStreak to today
    }

    fun selectStream(context: Context, stream: BacStream) {
        ensureLoaded(context, stream)
        persist(context, _progress.value.copy(selectedStream = stream))
    }

    fun selectSubject(context: Context, subject: BacSubject) {
        ensureLoaded(context)
        persist(context, _progress.value.copy(selectedSubject = subject))
    }

    fun setNickname(context: Context, nickname: String) {
        ensureLoaded(context)
        persist(context, _progress.value.copy(studentNickname = nickname.trim().take(24)))
    }

    fun toggleHumor(context: Context) {
        ensureLoaded(context)
        val curr = _progress.value
        persist(context, curr.copy(humorEnabled = !curr.humorEnabled))
    }

    fun setDailyStudyMinutes(context: Context, minutes: Int) {
        ensureLoaded(context)
        persist(context, _progress.value.copy(dailyStudyMinutes = minutes.coerceIn(15, 180)))
    }

    fun setDreamMajor(context: Context, major: String) {
        ensureLoaded(context)
        persist(context, _progress.value.copy(dreamMajor = major.trim().take(40)))
    }

    fun setHomeWilaya(context: Context, wilayaCode: Int) {
        ensureLoaded(context)
        persist(context, _progress.value.copy(homeWilayaCode = wilayaCode.coerceIn(1, 58)))
    }

    fun completeAcademySetup(
        context: Context,
        year: String,
        stream: BacStream,
        wilayaCode: Int,
        nickname: String,
        dreamMajor: String,
        dailyStudyMinutes: Int
    ) {
        ensureLoaded(context, stream)
        val curr = _progress.value
        val validSubject = if (curr.selectedSubject.isOfficialFor(stream)) {
            curr.selectedSubject
        } else {
            BacSubject.subjectsFor(stream).maxByOrNull { stream.coefficientFor(it) } ?: BacSubject.MATH
        }
        persist(
            context,
            curr.copy(
                selectedYear = year.ifBlank { "3AS" },
                selectedStream = stream,
                selectedSubject = validSubject,
                homeWilayaCode = wilayaCode.coerceIn(1, 58),
                studentNickname = nickname.trim().take(24),
                dreamMajor = dreamMajor.trim().take(40),
                dailyStudyMinutes = dailyStudyMinutes.coerceIn(15, 180),
                academySetupCompleted = true
            )
        )
    }

    fun awardStationStamp(context: Context, stationId: String, bonusXp: Int = 25): Boolean {
        ensureLoaded(context)
        val curr = _progress.value
        val isNew = stationId !in curr.stampedStationIds
        val (streak, day) = bumpStreak(curr)
        persist(
            context,
            curr.copy(
                xp = curr.xp + if (isNew) bonusXp else 5,
                streakDays = streak,
                lastStudyEpochDay = day,
                todayXpEarned = updatedTodayXp(curr, if (isNew) bonusXp else 5, day),
                todayXpEpochDay = day,
                stampedStationIds = curr.stampedStationIds + stationId
            )
        )
        return isNew
    }

    fun markLessonCompleted(context: Context, lessonId: String, bonusXp: Int = 20): Boolean {
        ensureLoaded(context)
        val curr = _progress.value
        if (lessonId in curr.completedLessonIds) return false
        val (streak, day) = bumpStreak(curr)
        persist(
            context,
            curr.copy(
                xp = curr.xp + bonusXp,
                streakDays = streak,
                lastStudyEpochDay = day,
                todayXpEarned = updatedTodayXp(curr, bonusXp, day),
                todayXpEpochDay = day,
                completedLessonIds = curr.completedLessonIds + lessonId
            )
        )
        return true
    }

    fun toggleExerciseSolved(context: Context, exerciseId: String, rewardXp: Int): Boolean {
        ensureLoaded(context)
        val curr = _progress.value
        val already = exerciseId in curr.solvedExerciseIds
        return if (already) {
            persist(context, curr.copy(solvedExerciseIds = curr.solvedExerciseIds - exerciseId))
            false
        } else {
            val (streak, day) = bumpStreak(curr)
            persist(
                context,
                curr.copy(
                    xp = curr.xp + rewardXp,
                    streakDays = streak,
                    lastStudyEpochDay = day,
                    todayXpEarned = updatedTodayXp(curr, rewardXp, day),
                    todayXpEpochDay = day,
                    solvedExerciseIds = curr.solvedExerciseIds + exerciseId
                )
            )
            true
        }
    }

    fun recordQuizAnswer(
        context: Context,
        quizId: String,
        isCorrect: Boolean,
        xpEarned: Int,
        combo: Int
    ) {
        ensureLoaded(context)
        val curr = _progress.value
        val (streak, day) = bumpStreak(curr)
        val gain = if (isCorrect) xpEarned else 2 // tiny effort XP so no one feels discouraged
        val updatedMastered = if (isCorrect) curr.masteredQuizIds + quizId else curr.masteredQuizIds
        val updatedWrong = if (isCorrect) curr.wrongQuizIds - quizId else curr.wrongQuizIds + quizId
        persist(
            context,
            curr.copy(
                xp = curr.xp + gain,
                streakDays = streak,
                lastStudyEpochDay = day,
                todayXpEarned = updatedTodayXp(curr, gain, day),
                todayXpEpochDay = day,
                bestCombo = maxOf(curr.bestCombo, combo),
                masteredQuizIds = updatedMastered,
                wrongQuizIds = updatedWrong,
                totalQuizAnswered = curr.totalQuizAnswered + 1,
                totalQuizCorrect = curr.totalQuizCorrect + if (isCorrect) 1 else 0
            )
        )
    }

    fun toggleFormulaBookmark(context: Context, formulaId: String) {
        ensureLoaded(context)
        val curr = _progress.value
        val nextSet = if (formulaId in curr.bookmarkedFormulaIds) {
            curr.bookmarkedFormulaIds - formulaId
        } else {
            curr.bookmarkedFormulaIds + formulaId
        }
        persist(context, curr.copy(bookmarkedFormulaIds = nextSet))
    }

    fun unitCompletionPercent(unit: MathUnit, stream: BacStream, progress: MimoTeacherProgress): Int {
        val lessons = unit.lessonsFor(stream)
        val exercises = unit.exercisesFor(stream)
        val quizzes = unit.quizzesFor(stream)
        val total = lessons.size + exercises.size + quizzes.size
        if (total == 0) return 0
        val done = lessons.count { it.id in progress.completedLessonIds } +
            exercises.count { it.id in progress.solvedExerciseIds } +
            quizzes.count { it.id in progress.masteredQuizIds }
        return ((done * 100f) / total).toInt().coerceIn(0, 100)
    }
}

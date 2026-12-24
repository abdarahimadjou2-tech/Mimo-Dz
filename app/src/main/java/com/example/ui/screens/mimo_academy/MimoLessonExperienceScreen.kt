package com.example.ui.screens.mimo_academy

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.teacher.BacStream
import com.example.teacher.BacSubject
import com.example.teacher.ExerciseDifficulty
import com.example.teacher.MathExercise
import com.example.teacher.MathFormulaCard
import com.example.teacher.MathLessonStep
import com.example.teacher.MathMascotMood
import com.example.teacher.MathQuizQuestion
import com.example.teacher.MathUnit
import com.example.teacher.MimoTeacherProgressManager
import com.example.ui.screens.mimo_teacher.MimoPaperMathText
import com.example.ui.screens.mimo_teacher.MimoScratchpadDialog
import com.example.ui.screens.mimo_teacher.MimoTeacherMascot
import com.example.ui.theme.AcademyBorder
import com.example.ui.theme.AcademyNavy
import com.example.ui.theme.AcademyTeal
import com.example.ui.theme.AcademyTealContainer
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.TajawalFontFamily
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedGoldContainer

@Composable
fun MimoLessonExperienceScreen(
    unit: MathUnit,
    stream: BacStream,
    studentName: String,
    nextUnit: MathUnit? = null,
    onOpenNextUnit: ((MathUnit) -> Unit)? = null,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val progress by MimoTeacherProgressManager.progress.collectAsState()
    val lessons = remember(unit, stream) { unit.lessonsFor(stream) }
    val exercises = remember(unit, stream) { unit.exercisesFor(stream) }
    val quizzes = remember(unit, stream) { unit.quizzesFor(stream) }
    val formulas = remember(unit, stream) { unit.formulasFor(stream) }
    val isHistGeo = unit.subject.isNonMath
    val accent = Color(unit.accentHex)
    val accentDark = Color(unit.accentDarkHex)
    val displayName = remember(progress.studentNickname, studentName) {
        progress.studentNickname.ifBlank { studentName.trim().split(" ").firstOrNull().orEmpty().ifBlank { "بطل" } }
    }
    val completion = remember(unit, stream, progress) {
        MimoTeacherProgressManager.unitCompletionPercent(unit, stream, progress)
    }

    var selectedTab by remember(unit.id) { mutableIntStateOf(0) } // 0=Lessons, 1=Exercises, 2=Practice Arena, 3=Summary
    var openLessonIndex by remember(unit.id) { mutableStateOf<Int?>(null) }
    var showScratchpad by remember { mutableStateOf(false) }
    var showStationComplete by remember(unit.id) { mutableStateOf(false) }
    var diffFilter by remember(unit.id) { mutableStateOf<ExerciseDifficulty?>(null) }

    val formulaTabTitle = when (unit.subject) {
        BacSubject.HISTORY -> "التواريخ"
        BacSubject.GEOGRAPHY -> "الخرائط"
        BacSubject.PHILOSOPHY -> "الأقوال"
        BacSubject.ISLAMIC -> "المقاصد"
        BacSubject.ARABIC, BacSubject.FRENCH, BacSubject.ENGLISH, BacSubject.THIRD_LANG -> "القواعد"
        else -> "القوانين"
    }

    // If student tapped a lesson, launch the rich Full-Screen Interactive Lesson Reader
    val readingIdx = openLessonIndex
    if (readingIdx != null && readingIdx in lessons.indices) {
        InteractiveLessonReaderOverlay(
            unit = unit,
            lessons = lessons,
            startIndex = readingIdx,
            isHistGeo = isHistGeo,
            accent = accent,
            studentName = displayName,
            completedIds = progress.completedLessonIds,
            onMarkCompleted = { lessonId ->
                MimoTeacherProgressManager.markLessonCompleted(context, lessonId, bonusXp = 25)
            },
            onOpenScratchpad = { showScratchpad = true },
            onFinishUnit = {
                MimoTeacherProgressManager.awardStationStamp(context, unit.id, bonusXp = 30)
                openLessonIndex = null
                showStationComplete = true
            },
            onClose = { openLessonIndex = null }
        )
        if (showScratchpad) {
            MimoScratchpadDialog(
                studentName = displayName,
                pinnedTitle = lessons[readingIdx].title,
                pinnedFormula = lessons[readingIdx].formula,
                onDismiss = { showScratchpad = false }
            )
        }
        return
    }

    BackHandler(onBack = onClose)

    Scaffold(
        containerColor = SurfaceBackground
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Unit Hero Header
            item {
                AcademyHeroBanner(startColor = accentDark, endColor = accent) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            IconButton(
                                onClick = onClose,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .testTag("unit_hub_back_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${unit.subject.labelAr} • الوحدة ${unit.order}",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp
                                )
                                Text(
                                    text = unit.title,
                                    color = Color.White,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { showScratchpad = true },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .testTag("unit_hub_scratchpad_btn")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = "المسودة", tint = Color.White)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { completion / 100f },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                color = Color.White,
                                trackColor = Color.White.copy(alpha = 0.25f)
                            )
                            Text(
                                text = "$completion% مكتمل",
                                color = Color.White,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // 4-Mode Segmented Bar
            item {
                AcademySegmentedBar(
                    options = listOf(
                        "الدروس (${lessons.size})",
                        "التمارين (${exercises.size})",
                        "التدريب (${quizzes.size})",
                        "$formulaTabTitle (${formulas.size})"
                    ),
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it },
                    activeColor = accent,
                    tagPrefix = "unit_mode_tab"
                )
            }

            when (selectedTab) {
                // TAB 0: ALL LESSONS (Zero truncation!)
                0 -> {
                    if (unit.funIntro.isNotBlank()) {
                        item {
                            AcademyStatusBanner(
                                title = "تمهيد الوحدة يا $displayName",
                                subtitle = unit.funIntro,
                                accent = accent,
                                bg = accent.copy(alpha = 0.08f),
                                leadingEmoji = "✨"
                            )
                        }
                    }
                    item {
                        AcademyPrimaryButton(
                            text = "ابدأ القراءة التفاعلية من الدرس الأول ◀",
                            onClick = {
                                val nextIdx = lessons.indexOfFirst { it.id !in progress.completedLessonIds }.takeIf { it >= 0 } ?: 0
                                openLessonIndex = nextIdx
                            },
                            containerColor = accent,
                            testTag = "unit_start_interactive_btn"
                        )
                    }
                    itemsIndexed(lessons, key = { _, l -> l.id }) { idx, lesson ->
                        val done = lesson.id in progress.completedLessonIds
                        AcademyCard(
                            onClick = { openLessonIndex = idx },
                            borderColor = if (done) AcademyTeal.copy(alpha = 0.45f) else AcademyBorder,
                            testTag = "lesson_row_${lesson.id}"
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(if (done) AcademyTealContainer else accent.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (done) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = "مكتمل", tint = AcademyTeal)
                                    } else {
                                        Text(
                                            text = "${idx + 1}",
                                            color = accent,
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = lesson.title,
                                        color = AcademyNavy,
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (lesson.formula.isNotBlank()) {
                                            AcademyPillBadge("قاعدة", RoyalBlueContainer, RoyalBlue)
                                        }
                                        if (lesson.quickExample.isNotBlank()) {
                                            AcademyPillBadge("مثال", AcademyTealContainer, AcademyTeal)
                                        }
                                        if (lesson.checkQuestion.isNotBlank()) {
                                            AcademyPillBadge("تحقق فوري", VerifiedGoldContainer, VerifiedGold)
                                        }
                                    }
                                }
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "افتح الدرس", tint = accent)
                            }
                        }
                    }
                    if (nextUnit != null && onOpenNextUnit != null) {
                        item {
                            AcademyCard(
                                containerColor = AcademyTealContainer.copy(alpha = 0.45f),
                                borderColor = AcademyTeal.copy(alpha = 0.45f),
                                testTag = "unit_next_station_banner"
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(15.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "المحطة التالية في ${unit.subject.shortLabelAr}",
                                        color = AcademyTeal,
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = "الوحدة ${nextUnit.order}: ${nextUnit.title}",
                                        color = AcademyNavy,
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp
                                    )
                                    AcademyPrimaryButton(
                                        text = "الانتقال للمحطة التالية ◀",
                                        containerColor = AcademyTeal,
                                        onClick = {
                                            MimoTeacherProgressManager.awardStationStamp(context, unit.id, bonusXp = 25)
                                            onOpenNextUnit(nextUnit)
                                        },
                                        testTag = "unit_go_next_station_btn"
                                    )
                                }
                            }
                        }
                    }
                }

                // TAB 1: ALL EXERCISES with Progressive Hints & Solutions
                1 -> {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterPill(
                                    label = "الكل (${exercises.size})",
                                    selected = diffFilter == null,
                                    accent = accent,
                                    onClick = { diffFilter = null }
                                )
                            }
                            items(ExerciseDifficulty.entries) { diff ->
                                val count = exercises.count { it.difficulty == diff }
                                if (count > 0) {
                                    FilterPill(
                                        label = "${diff.labelAr} ($count)",
                                        selected = diffFilter == diff,
                                        accent = Color(diff.badgeColorHex),
                                        onClick = { diffFilter = if (diffFilter == diff) null else diff }
                                    )
                                }
                            }
                        }
                    }
                    val shown = if (diffFilter == null) exercises else exercises.filter { it.difficulty == diffFilter }
                    items(shown, key = { it.id }) { ex ->
                        InteractiveExerciseCard(
                            exercise = ex,
                            isSolved = ex.id in progress.solvedExerciseIds,
                            isHistGeo = isHistGeo,
                            onToggleSolved = {
                                MimoTeacherProgressManager.toggleExerciseSolved(context, ex.id, ex.xpReward)
                            },
                            onOpenScratchpad = { showScratchpad = true }
                        )
                    }
                }

                // TAB 2: INTERACTIVE PRACTICE ARENA (ALL quizzes + 3D Flashcards + Match + Letter Builder)
                2 -> {
                    item {
                        InteractivePracticeArena(
                            unitId = unit.id,
                            quizzes = quizzes,
                            formulas = formulas,
                            isHistGeo = isHistGeo,
                            accent = accent,
                            studentName = displayName,
                            nextUnit = nextUnit,
                            onOpenNextUnit = onOpenNextUnit,
                            onRecordAnswer = { quizId, correct, xp, combo ->
                                MimoTeacherProgressManager.recordQuizAnswer(context, quizId, correct, xp, combo)
                            },
                            onAwardMastery = {
                                MimoTeacherProgressManager.awardStationStamp(context, unit.id, bonusXp = 35)
                            }
                        )
                    }
                }

                // TAB 3: COMPLETE REFERENCE / FORMULAS / SUMMARY DECK
                3 -> {
                    items(formulas, key = { it.id }) { card ->
                        val bookmarked = card.id in progress.bookmarkedFormulaIds
                        AcademyCard(
                            borderColor = if (bookmarked) VerifiedGold.copy(alpha = 0.6f) else AcademyBorder
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (card.category.isNotBlank()) {
                                            AcademyPillBadge(
                                                text = card.category,
                                                backgroundColor = accent.copy(alpha = 0.12f),
                                                contentColor = accent
                                            )
                                            Spacer(Modifier.height(4.dp))
                                        }
                                        Text(
                                            text = card.title,
                                            color = AcademyNavy,
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.5.sp
                                        )
                                    }
                                    IconButton(
                                        onClick = { MimoTeacherProgressManager.toggleFormulaBookmark(context, card.id) },
                                        modifier = Modifier.testTag("bookmark_formula_${card.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                            contentDescription = "حفظ",
                                            tint = if (bookmarked) VerifiedGold else MutedSlate
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFF1F5F9))
                                        .padding(12.dp)
                                ) {
                                    MimoPaperMathText(
                                        text = card.formula,
                                        color = AcademyNavy,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        isHistGeo = isHistGeo
                                    )
                                }
                                if (card.memoryTrick.isNotBlank()) {
                                    Text(
                                        text = "💡 حيلة الحفظ: ${card.memoryTrick}",
                                        color = AcademyTeal,
                                        fontFamily = TajawalFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showStationComplete) {
        val wilayaName = remember(progress.homeWilayaCode) {
            com.example.model.AlgerianData.wilayas.firstOrNull { it.code == progress.homeWilayaCode }?.nameAr ?: "الجزائر"
        }
        Dialog(onDismissRequest = { showStationComplete = false }) {
            MimoTactileCard(
                containerColor = CardWhite,
                borderColor = com.example.ui.theme.MimoInkBorder,
                cornerRadius = 26.dp,
                shadowOffset = 5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MimoTeacherMascot(mood = MathMascotMood.CELEBRATING, size = 70.dp)
                    MimoWilayaAchievementBadge(
                        wilayaName = wilayaName,
                        stationLabel = "محطة ${unit.order}",
                        accentColor = AcademyTeal,
                        modifier = Modifier.size(116.dp)
                    )
                    Text(
                        text = "مبروك يا $displayName! 🎉",
                        color = AcademyNavy,
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    )
                    Text(
                        text = "أكملت جميع دروس محطة «${unit.shortTitle}» بنجاح!",
                        color = MutedSlate,
                        fontFamily = TajawalFontFamily,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatSummaryPill("+30 XP", "مكافأة", RoyalBlue, RoyalBlueContainer, Modifier.weight(1f))
                        StatSummaryPill("${progress.streakDays}", "سلسلة 🔥", VerifiedGold, VerifiedGoldContainer, Modifier.weight(1f))
                        StatSummaryPill("100%", "إتقان", AcademyTeal, AcademyTealContainer, Modifier.weight(1f))
                    }
                    if (nextUnit != null && onOpenNextUnit != null) {
                        MimoTactileButton(
                            text = "المحطة التالية: ${nextUnit.shortTitle} ◀",
                            containerColor = AcademyTeal,
                            ledgeColor = AcademyNavy,
                            onClick = {
                                showStationComplete = false
                                onOpenNextUnit(nextUnit)
                            },
                            testTag = "station_complete_next_btn"
                        )
                    }
                    AcademyTonalButton(
                        text = "اختبار فهمي في كويز الوحدة (${quizzes.size} سؤال)",
                        onClick = {
                            showStationComplete = false
                            selectedTab = 2
                        },
                        containerColor = RoyalBlueContainer,
                        contentColor = RoyalBlue
                    )
                    AcademyTonalButton(
                        text = "مراجعة تمارين الوحدة (${exercises.size})",
                        onClick = {
                            showStationComplete = false
                            selectedTab = 1
                        },
                        containerColor = Color(0xFFF1F5F9),
                        contentColor = AcademyNavy
                    )
                }
            }
        }
    }

    if (showScratchpad) {
        MimoScratchpadDialog(
            studentName = displayName,
            pinnedTitle = unit.title,
            onDismiss = { showScratchpad = false }
        )
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) accent else CardWhite,
        border = BorderStroke(1.dp, if (selected) accent else AcademyBorder)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else AcademyNavy,
            fontFamily = CairoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun InteractiveLessonReaderOverlay(
    unit: MathUnit,
    lessons: List<MathLessonStep>,
    startIndex: Int,
    isHistGeo: Boolean,
    accent: Color,
    studentName: String,
    completedIds: Set<String>,
    onMarkCompleted: (String) -> Unit,
    onOpenScratchpad: () -> Unit,
    onFinishUnit: () -> Unit,
    onClose: () -> Unit
) {
    var index by remember { mutableIntStateOf(startIndex.coerceIn(0, lessons.lastIndex)) }
    val step = lessons[index]
    var checkPicked by remember(step.id) { mutableIntStateOf(-1) }
    var fullSheetMode by remember { mutableStateOf(false) }
    var showTocDialog by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }
    val isDone = step.id in completedIds
    val hasCheck = step.checkQuestion.isNotBlank() && step.checkOptions.isNotEmpty()
    val checkCorrect = checkPicked == step.checkCorrectIndex

    BackHandler(onBack = { showExitConfirm = true })

    if (showExitConfirm) {
        MimoExitSessionDialog(
            title = "تخرج من الدرس؟",
            message = "إذا خرجت دوك، الخطوة غير المؤكدة في «${unit.shortTitle}» ما تتحسبش.",
            continueLabel = "نكمّل الدرس",
            exitLabel = "نخرج",
            onContinue = { showExitConfirm = false },
            onExit = {
                showExitConfirm = false
                onClose()
            }
        )
    }

    if (showTocDialog) {
        Dialog(onDismissRequest = { showTocDialog = false }) {
            MimoTactileCard(
                containerColor = CardWhite,
                borderColor = com.example.ui.theme.MimoInkBorder,
                cornerRadius = 24.dp,
                shadowOffset = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "فهرس دروس المحطة (${lessons.size})",
                            color = AcademyNavy,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                        IconButton(onClick = { showTocDialog = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = AcademyNavy)
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.height((lessons.size * 58).coerceAtMost(360).dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        itemsIndexed(lessons) { idx, ls ->
                            val current = idx == index
                            val done = ls.id in completedIds
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        index = idx
                                        fullSheetMode = false
                                        showTocDialog = false
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = if (current) accent.copy(alpha = 0.14f) else if (done) AcademyTealContainer.copy(alpha = 0.45f) else Color(0xFFF8FAFC),
                                border = BorderStroke(1.2.dp, if (current) accent else if (done) AcademyTeal else AcademyBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = if (done) "✓" else "${idx + 1}",
                                        color = if (done) AcademyTeal else accent,
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = ls.title,
                                        color = AcademyNavy,
                                        fontFamily = CairoFontFamily,
                                        fontWeight = if (current) FontWeight.Bold else FontWeight.SemiBold,
                                        fontSize = 12.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardWhite)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(onClick = { showExitConfirm = true }) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = AcademyNavy)
                    }
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { fullSheetMode = !fullSheetMode }
                            .testTag("reader_full_sheet_toggle"),
                        shape = RoundedCornerShape(50),
                        color = if (fullSheetMode) accent else RoyalBlueContainer,
                        border = BorderStroke(1.3.dp, com.example.ui.theme.MimoInkBorder)
                    ) {
                        Text(
                            text = if (fullSheetMode) "لقطة بلقطة" else "الورقة كاملة",
                            color = if (fullSheetMode) Color.White else AcademyNavy,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                    Text(
                        text = "${index + 1}/${lessons.size}",
                        color = AcademyNavy,
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { showTocDialog = true }, modifier = Modifier.testTag("reader_toc_btn")) {
                        Icon(Icons.Rounded.FormatListNumbered, contentDescription = "الفهرس", tint = AcademyNavy)
                    }
                    IconButton(onClick = onOpenScratchpad) {
                        Icon(Icons.Rounded.Edit, contentDescription = "المسودة", tint = accent)
                    }
                }
                if (!fullSheetMode) {
                    MimoTactileProgressSegments(
                        totalSteps = lessons.size,
                        currentStep = index,
                        activeColor = accent,
                        completedColor = AcademyTeal
                    )
                }
            }
        },
        bottomBar = {
            if (!fullSheetMode) {
                Surface(
                    color = CardWhite,
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.2.dp, com.example.ui.theme.MimoInkBorder.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (index > 0) {
                            MimoTactileButton(
                                text = "السابق",
                                onClick = { index-- },
                                containerColor = CardWhite,
                                contentColor = AcademyNavy,
                                ledgeColor = com.example.ui.theme.MimoInkBorder.copy(alpha = 0.25f),
                                fontSize = 13.5.sp,
                                modifier = Modifier.weight(0.34f)
                            )
                        }
                        MimoTactileButton(
                            text = when {
                                index < lessons.lastIndex -> "التالي ◀"
                                else -> "إنهاء المحطة واستلام الوسام 🏆"
                            },
                            containerColor = if (index < lessons.lastIndex) accent else AcademyTeal,
                            ledgeColor = AcademyNavy,
                            onClick = {
                                onMarkCompleted(step.id)
                                if (index < lessons.lastIndex) index++ else onFinishUnit()
                            },
                            fontSize = 14.sp,
                            modifier = Modifier.weight(0.66f),
                            testTag = "reader_next_lesson_btn"
                        )
                    }
                }
            }
        }
    ) { padding ->
        MimoTactileBackground(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (fullSheetMode) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        MimoHighlightedTitle(
                            text = "ملخص «${unit.shortTitle}» الكامل",
                            highlightColor = com.example.ui.theme.MimoHighlighterGold,
                            fontSize = 15.5.sp,
                            tiltDegrees = 0f
                        )
                    }
                    itemsIndexed(lessons) { idx, ls ->
                        MimoTactileCard(
                            containerColor = CardWhite,
                            borderColor = com.example.ui.theme.MimoInkBorder,
                            cornerRadius = 18.dp,
                            shadowOffset = 3.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${idx + 1}. ${ls.title}",
                                    color = accent,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.5.sp
                                )
                                MimoPaperMathText(
                                    text = ls.body,
                                    color = AcademyNavy,
                                    fontSize = 13.5.sp,
                                    isHistGeo = isHistGeo
                                )
                                if (ls.formula.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(RoyalBlueContainer)
                                            .padding(10.dp)
                                    ) {
                                        MimoPaperMathText(
                                            text = ls.formula,
                                            color = RoyalBlue,
                                            fontWeight = FontWeight.Bold,
                                            isHistGeo = isHistGeo
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                AnimatedContent(
                    targetState = step,
                    modifier = Modifier.fillMaxSize(),
                    label = "lesson_reader_content"
                ) { curr ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                // Lesson Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AcademyPillBadge(
                        text = "الدرس ${index + 1}",
                        backgroundColor = accent.copy(alpha = 0.14f),
                        contentColor = accent
                    )
                    if (isDone) {
                        AcademyPillBadge(
                            text = "مكتمل ✓",
                            backgroundColor = AcademyTealContainer,
                            contentColor = AcademyTeal
                        )
                    }
                }
                Text(
                    text = curr.title,
                    color = AcademyNavy,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 28.sp
                )

                // Core Explanation Card
                AcademyCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "الفكرة الأساسية",
                            color = RoyalBlue,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        MimoPaperMathText(
                            text = curr.body,
                            color = AcademyNavy,
                            fontSize = 15.sp,
                            lineHeight = 25.sp,
                            isHistGeo = isHistGeo
                        )
                    }
                }

                // Formula Spotlight
                if (curr.formula.isNotBlank()) {
                    AcademyCard(
                        containerColor = RoyalBlueContainer,
                        borderColor = RoyalBlue.copy(alpha = 0.35f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (isHistGeo) "النقطة الذهبية للحفظ" else "القانون / الصيغة الأساسية",
                                color = RoyalBlue,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                            MimoPaperMathText(
                                text = curr.formula,
                                color = AcademyNavy,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                isHistGeo = isHistGeo
                            )
                        }
                    }
                }

                // Worked Example
                if (curr.quickExample.isNotBlank()) {
                    AcademyCard(
                        containerColor = AcademyTealContainer.copy(alpha = 0.45f),
                        borderColor = AcademyTeal.copy(alpha = 0.35f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "مثال تطبيقي محلول",
                                color = AcademyTeal,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            MimoPaperMathText(
                                text = curr.quickExample,
                                color = AcademyNavy,
                                fontSize = 14.sp,
                                lineHeight = 22.sp,
                                isHistGeo = isHistGeo
                            )
                        }
                    }
                }

                // Memory Trick
                if (curr.funnyTip.isNotBlank()) {
                    AcademyStatusBanner(
                        title = "حيلة المعلم ميمو يا $studentName",
                        subtitle = curr.funnyTip,
                        accent = VerifiedGold,
                        bg = VerifiedGoldContainer,
                        leadingEmoji = "💡"
                    )
                }

                // Exam Trap Warning
                if (curr.commonTrap.isNotBlank()) {
                    AcademyStatusBanner(
                        title = "انتبه! فخ متكرر في البكالوريا",
                        subtitle = curr.commonTrap,
                        accent = DangerRed,
                        bg = DangerRedContainer,
                        leadingEmoji = "⚠️"
                    )
                }

                // Embedded Instant Check Question
                if (hasCheck) {
                    AcademyCard(borderColor = accent.copy(alpha = 0.45f), borderWidth = 1.4.dp) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "تحقق سريع من فهمك",
                                color = accent,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            MimoPaperMathText(
                                text = curr.checkQuestion,
                                color = AcademyNavy,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                isHistGeo = isHistGeo
                            )
                            curr.checkOptions.forEachIndexed { oIdx, opt ->
                                val picked = checkPicked == oIdx
                                val isRightOpt = checkPicked >= 0 && oIdx == curr.checkCorrectIndex
                                val isWrongOpt = picked && oIdx != curr.checkCorrectIndex
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = checkPicked < 0) {
                                            checkPicked = oIdx
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        isRightOpt -> AcademyTealContainer
                                        isWrongOpt -> DangerRedContainer
                                        else -> Color(0xFFF8FAFC)
                                    },
                                    border = BorderStroke(
                                        1.2.dp,
                                        when {
                                            isRightOpt -> AcademyTeal
                                            isWrongOpt -> DangerRed
                                            else -> AcademyBorder
                                        }
                                    )
                                ) {
                                    MimoPaperMathText(
                                        text = opt,
                                        color = AcademyNavy,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        isHistGeo = isHistGeo,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            if (checkPicked >= 0) {
                                Text(
                                    text = if (checkCorrect) "ممتاز يا $studentName! ${curr.checkExplanation}" else "فكرة ممتازة للمراجعة: ${curr.checkExplanation}",
                                    color = if (checkCorrect) AcademyTeal else DangerRed,
                                    fontFamily = TajawalFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }
                }
            }
            }
        }
    }
}
}

@Composable
private fun InteractiveExerciseCard(
    exercise: MathExercise,
    isSolved: Boolean,
    isHistGeo: Boolean,
    onToggleSolved: () -> Unit,
    onOpenScratchpad: () -> Unit
) {
    var expanded by remember(exercise.id) { mutableStateOf(false) }
    var revealedHints by remember(exercise.id) { mutableIntStateOf(0) }
    var showSolution by remember(exercise.id) { mutableStateOf(false) }
    val badgeColor = Color(exercise.difficulty.badgeColorHex)

    AcademyCard(
        borderColor = if (isSolved) AcademyTeal.copy(alpha = 0.45f) else AcademyBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        AcademyPillBadge(
                            text = exercise.difficulty.labelAr,
                            backgroundColor = badgeColor.copy(alpha = 0.14f),
                            contentColor = badgeColor
                        )
                        if (isSolved) {
                            AcademyPillBadge("محلول ✓", AcademyTealContainer, AcademyTeal)
                        }
                    }
                    Text(
                        text = exercise.title,
                        color = AcademyNavy,
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp
                    )
                }
                Icon(
                    if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = "توسيع التمرين",
                    tint = MutedSlate
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    MimoPaperMathText(
                        text = exercise.statement,
                        color = AcademyNavy,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        isHistGeo = isHistGeo
                    )
                    if (exercise.formulaDisplay.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(RoyalBlueContainer)
                                .padding(12.dp)
                        ) {
                            MimoPaperMathText(
                                text = exercise.formulaDisplay,
                                color = RoyalBlue,
                                fontWeight = FontWeight.Bold,
                                isHistGeo = isHistGeo
                            )
                        }
                    }
                    exercise.subQuestions.forEachIndexed { idx, sq ->
                        MimoPaperMathText(
                            text = "${idx + 1}. $sq",
                            color = AcademyNavy,
                            fontSize = 13.5.sp,
                            isHistGeo = isHistGeo
                        )
                    }

                    // Progressive Hint Reveal
                    if (exercise.hints.isNotEmpty() && revealedHints < exercise.hints.size) {
                        AcademyTonalButton(
                            text = "إظهار تلميح (${revealedHints + 1}/${exercise.hints.size}) 💡",
                            onClick = { revealedHints++ },
                            containerColor = VerifiedGoldContainer,
                            contentColor = VerifiedGold
                        )
                    }
                    for (i in 0 until revealedHints.coerceAtMost(exercise.hints.size)) {
                        Text(
                            text = "💡 تلميح ${i + 1}: ${exercise.hints[i]}",
                            color = Color(0xFF92400E),
                            fontFamily = TajawalFontFamily,
                            fontSize = 12.5.sp
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AcademyTonalButton(
                            text = if (showSolution) "إخفاء الحل" else "إظهار الحل النموذجي",
                            onClick = { showSolution = !showSolution },
                            modifier = Modifier.weight(1f)
                        )
                        AcademyTonalButton(
                            text = "مسودة",
                            onClick = onOpenScratchpad,
                            containerColor = Color(0xFFF1F5F9),
                            contentColor = AcademyNavy,
                            modifier = Modifier.weight(0.45f)
                        )
                    }

                    if (showSolution) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(AcademyTealContainer.copy(alpha = 0.45f))
                                .padding(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "الحل المفصل خطوة بخطوة:",
                                    color = AcademyTeal,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                exercise.solutionSteps.forEach { st ->
                                    MimoPaperMathText(text = "• $st", color = AcademyNavy, fontSize = 13.sp, isHistGeo = isHistGeo)
                                }
                                Text(
                                    text = "النتيجة النهائية: ${exercise.finalAnswer}",
                                    color = AcademyNavy,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    AcademyPrimaryButton(
                        text = if (isSolved) "تم إنجاز التمرين ✓" else "تأكيد الإنجاز (+${exercise.xpReward} XP)",
                        containerColor = if (isSolved) AcademyTeal else RoyalBlue,
                        onClick = onToggleSolved
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InteractivePracticeArena(
    unitId: String,
    quizzes: List<MathQuizQuestion>,
    formulas: List<MathFormulaCard>,
    isHistGeo: Boolean,
    accent: Color,
    studentName: String,
    nextUnit: MathUnit? = null,
    onOpenNextUnit: ((MathUnit) -> Unit)? = null,
    onRecordAnswer: (String, Boolean, Int, Int) -> Unit,
    onAwardMastery: () -> Unit
) {
    var mode by remember(unitId) { mutableIntStateOf(0) } // 0=MCQ, 1=Flashcards 3D, 2=Match Columns, 3=Word Builder
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { FilterPill("اختيار من متعدد (${quizzes.size})", mode == 0, accent) { mode = 0 } }
            item { FilterPill("بطاقات قلب 3D (${formulas.size})", mode == 1, AcademyTeal) { mode = 1 } }
            item { FilterPill("ربط المفاهيم", mode == 2, RoyalBlue) { mode = 2 } }
            item { FilterPill("رتّب الحروف", mode == 3, VerifiedGold) { mode = 3 } }
        }

        when (mode) {
            0 -> FullMcqArena(quizzes, isHistGeo, accent, studentName, nextUnit, onOpenNextUnit, onRecordAnswer, onAwardMastery)
            1 -> FullFlashcardsArena(formulas, isHistGeo, accent)
            2 -> FullMatchArena(formulas, onAwardMastery)
            3 -> FullWordBuilderArena(formulas, onAwardMastery)
        }
    }
}

@Composable
private fun FullMcqArena(
    quizzes: List<MathQuizQuestion>,
    isHistGeo: Boolean,
    accent: Color,
    studentName: String,
    nextUnit: MathUnit? = null,
    onOpenNextUnit: ((MathUnit) -> Unit)? = null,
    onRecordAnswer: (String, Boolean, Int, Int) -> Unit,
    onAwardMastery: () -> Unit
) {
    if (quizzes.isEmpty()) {
        AcademyEmptyStateCard("لا توجد أسئلة حالياً", "تصفّح قسم الشرح والتمارين.")
        return
    }
    var sessionLimit by remember(quizzes) { mutableIntStateOf(quizzes.size.coerceAtMost(10).coerceAtLeast(1)) }
    val activeQuizzes = remember(quizzes, sessionLimit) { quizzes.take(sessionLimit.coerceAtMost(quizzes.size)) }
    var qIdx by remember(activeQuizzes) { mutableIntStateOf(0) }
    var picked by remember(qIdx, activeQuizzes) { mutableIntStateOf(-1) }
    var combo by remember(activeQuizzes) { mutableIntStateOf(0) }
    var score by remember(activeQuizzes) { mutableIntStateOf(0) }
    var done by remember(activeQuizzes) { mutableStateOf(false) }

    val limitChoices = remember(quizzes.size) {
        buildList {
            if (quizzes.size > 5) add(5 to "5")
            if (quizzes.size > 10) add(10 to "10")
            if (quizzes.size > 20) add(20 to "20")
            add(quizzes.size to "الكل (${quizzes.size})")
        }
    }
    val optionLetters = listOf("أ", "ب", "ج", "د", "هـ")

    if (done) {
        MimoTactileCard(
            containerColor = CardWhite,
            borderColor = com.example.ui.theme.MimoInkBorder,
            cornerRadius = 24.dp,
            shadowOffset = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MimoTeacherMascot(mood = MathMascotMood.CELEBRATING, size = 76.dp)
                Text(
                    text = "أحسنت يا $studentName!",
                    color = AcademyNavy,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp
                )
                MimoHighlightedTitle(
                    text = "النتيجة: $score / ${activeQuizzes.size}",
                    highlightColor = AcademyTealContainer,
                    fontSize = 15.sp,
                    tiltDegrees = 0f
                )
                if (nextUnit != null && onOpenNextUnit != null) {
                    MimoTactileButton(
                        text = "المحطة التالية: ${nextUnit.shortTitle} ◀",
                        containerColor = AcademyTeal,
                        ledgeColor = AcademyNavy,
                        onClick = { onOpenNextUnit(nextUnit) },
                        testTag = "mcq_complete_next_station_btn"
                    )
                }
                AcademyTonalButton(
                    text = "إعادة التدريب",
                    onClick = {
                        qIdx = 0; picked = -1; combo = 0; score = 0; done = false
                    },
                    containerColor = RoyalBlueContainer,
                    contentColor = RoyalBlue
                )
            }
        }
        return
    }

    val safeIdx = qIdx.coerceIn(0, activeQuizzes.lastIndex)
    val q = activeQuizzes[safeIdx]
    val isRight = picked == q.correctIndex

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (limitChoices.size > 1) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(limitChoices) { (count, label) ->
                    val active = sessionLimit == count
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                sessionLimit = count
                                qIdx = 0; picked = -1; combo = 0; score = 0; done = false
                            },
                        shape = RoundedCornerShape(50),
                        color = if (active) accent else CardWhite,
                        border = BorderStroke(1.2.dp, if (active) com.example.ui.theme.MimoInkBorder else AcademyBorder)
                    ) {
                        Text(
                            text = label,
                            color = if (active) Color.White else AcademyNavy,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        MimoTactileCard(
            containerColor = CardWhite,
            borderColor = com.example.ui.theme.MimoInkBorder,
            cornerRadius = 22.dp,
            shadowOffset = 4.dp
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AcademyPillBadge("سؤال ${safeIdx + 1} / ${activeQuizzes.size}", accent.copy(alpha = 0.14f), accent)
                    if (combo >= 2) {
                        AcademyPillBadge("سلسلة ×$combo 🔥", VerifiedGoldContainer, VerifiedGold)
                    }
                }
                MimoTactileProgressSegments(
                    totalSteps = activeQuizzes.size.coerceAtMost(12),
                    currentStep = ((safeIdx * activeQuizzes.size.coerceAtMost(12)) / activeQuizzes.size.coerceAtLeast(1)),
                    activeColor = accent,
                    completedColor = AcademyTeal
                )
                MimoPaperMathText(
                    text = q.question,
                    color = AcademyNavy,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    isHistGeo = isHistGeo
                )
                if (q.formulaDisplay.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(RoyalBlueContainer)
                            .padding(10.dp)
                    ) {
                        MimoPaperMathText(text = q.formulaDisplay, color = RoyalBlue, fontWeight = FontWeight.Bold, isHistGeo = isHistGeo)
                    }
                }
                q.options.forEachIndexed { oIdx, opt ->
                    val isCorrectOpt = picked >= 0 && oIdx == q.correctIndex
                    val isWrongOpt = picked == oIdx && oIdx != q.correctIndex
                    val badgeLetter = optionLetters.getOrElse(oIdx) { "${oIdx + 1}" }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = picked < 0) {
                                picked = oIdx
                                val ok = oIdx == q.correctIndex
                                if (ok) { score++; combo++ } else { combo = 0 }
                                onRecordAnswer(q.id, ok, q.xpReward, combo)
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            isCorrectOpt -> AcademyTealContainer
                            isWrongOpt -> DangerRedContainer
                            else -> Color(0xFFF8FAFC)
                        },
                        border = BorderStroke(
                            1.5.dp,
                            when {
                                isCorrectOpt -> AcademyTeal
                                isWrongOpt -> DangerRed
                                else -> com.example.ui.theme.MimoInkBorder.copy(alpha = 0.55f)
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isCorrectOpt -> AcademyTeal
                                            isWrongOpt -> DangerRed
                                            else -> CardWhite
                                        }
                                    )
                                    .border(1.3.dp, com.example.ui.theme.MimoInkBorder.copy(alpha = 0.6f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = badgeLetter,
                                    color = if (isCorrectOpt || isWrongOpt) Color.White else AcademyNavy,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp
                                )
                            }
                            MimoPaperMathText(
                                text = opt,
                                color = AcademyNavy,
                                fontSize = 13.5.sp,
                                isHistGeo = isHistGeo,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                if (picked >= 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MimoTeacherMascot(
                            mood = if (isRight) MathMascotMood.CELEBRATING else MathMascotMood.THINKING,
                            size = 46.dp
                        )
                        AcademyStatusBanner(
                            title = if (isRight) q.funnyRight else q.funnyWrong,
                            subtitle = q.explanation,
                            accent = if (isRight) AcademyTeal else DangerRed,
                            bg = if (isRight) AcademyTealContainer.copy(alpha = 0.5f) else DangerRedContainer,
                            leadingEmoji = if (isRight) "✅" else "📌",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    MimoTactileButton(
                        text = if (safeIdx < activeQuizzes.lastIndex) "السؤال التالي ◀" else "عرض النتيجة واستلام الوسام 🏆",
                        containerColor = if (isRight) AcademyTeal else RoyalBlue,
                        ledgeColor = AcademyNavy,
                        onClick = {
                            if (safeIdx < activeQuizzes.lastIndex) {
                                qIdx++; picked = -1
                            } else {
                                onAwardMastery()
                                done = true
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FullFlashcardsArena(
    formulas: List<MathFormulaCard>,
    isHistGeo: Boolean,
    accent: Color
) {
    if (formulas.isEmpty()) {
        AcademyEmptyStateCard("لا توجد بطاقات مراجعة", "ستُضاف بطاقات لهذه الوحدة قريباً.")
        return
    }
    var idx by remember(formulas) { mutableIntStateOf(0) }
    var flipped by remember(idx) { mutableStateOf(false) }
    val card = formulas[idx]
    val rotation by animateFloatAsState(if (flipped) 180f else 0f, tween(380), label = "academy_flip")

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "بطاقة ${idx + 1} من ${formulas.size} — اضغط على البطاقة لقلبها",
            color = MutedSlate,
            fontFamily = TajawalFontFamily,
            fontSize = 12.5.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .graphicsLayer { rotationY = rotation; cameraDistance = 12f * density }
                .clickable { flipped = !flipped }
        ) {
            if (rotation <= 90f) {
                AcademyCard(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = AcademyNavy,
                    cornerRadius = 22.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        AcademyPillBadge(card.category.ifBlank { "بطاقة ذهبية" }, Color.White.copy(alpha = 0.16f), Color.White)
                        Spacer(Modifier.height(10.dp))
                        Text(card.title, color = Color.White, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(12.dp))
                        Icon(Icons.Rounded.Flip, contentDescription = "اقلب", tint = Color.White.copy(alpha = 0.8f))
                    }
                }
            } else {
                AcademyCard(
                    modifier = Modifier.fillMaxSize().graphicsLayer { rotationY = 180f },
                    containerColor = CardWhite,
                    borderColor = accent,
                    borderWidth = 1.6.dp,
                    cornerRadius = 22.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        MimoPaperMathText(card.formula, color = AcademyNavy, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, isHistGeo = isHistGeo)
                        if (card.memoryTrick.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text("💡 ${card.memoryTrick}", color = AcademyTeal, fontFamily = TajawalFontFamily, fontSize = 12.5.sp, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AcademyTonalButton(
                text = "السابقة",
                onClick = { if (idx > 0) idx-- },
                containerColor = Color(0xFFF1F5F9),
                contentColor = AcademyNavy,
                modifier = Modifier.weight(1f)
            )
            AcademyPrimaryButton(
                text = "التالية ◀",
                onClick = { idx = (idx + 1) % formulas.size },
                containerColor = accent,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun FullMatchArena(
    formulas: List<MathFormulaCard>,
    onAwardMastery: () -> Unit
) {
    val pairs = remember(formulas) {
        formulas.take(4).map { it.title.take(24) to (it.category.ifBlank { it.memoryTrick.take(22) }) }
    }
    if (pairs.size < 2) {
        AcademyEmptyStateCard("عدد البطاقات غير كافٍ للربط", "جرّب نمط الاختيار من متعدد أو بطاقات القلب.")
        return
    }
    val shuffledRight = remember(pairs) { pairs.mapIndexed { i, p -> i to p.second }.shuffled() }
    var selectedLeft by remember(pairs) { mutableIntStateOf(-1) }
    val matched = remember(pairs) { mutableStateMapOf<Int, Int>() }

    AcademyCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "اختر مفهوماً من اليمين ثم ما يوافقه من اليسار",
                color = AcademyNavy,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Box(modifier = Modifier.fillMaxWidth()) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val rowH = size.height / pairs.size.coerceAtLeast(1)
                    matched.forEach { (l, rOrig) ->
                        val rRow = shuffledRight.indexOfFirst { it.first == rOrig }.takeIf { it >= 0 } ?: 0
                        val p = Path().apply {
                            moveTo(size.width * 0.56f, rowH * (l + 0.5f))
                            cubicTo(size.width * 0.50f, rowH * (l + 0.5f), size.width * 0.50f, rowH * (rRow + 0.5f), size.width * 0.44f, rowH * (rRow + 0.5f))
                        }
                        drawPath(p, AcademyTeal, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    pairs.indices.forEach { rIdx ->
                        val leftDone = matched.containsKey(rIdx)
                        val (rightOrig, rightText) = shuffledRight[rIdx]
                        val rightDone = matched.values.contains(rightOrig)
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier.weight(0.44f).clickable(enabled = !leftDone) { selectedLeft = rIdx },
                                shape = RoundedCornerShape(10.dp),
                                color = when { leftDone -> AcademyTealContainer; selectedLeft == rIdx -> RoyalBlueContainer; else -> Color(0xFFF8FAFC) },
                                border = BorderStroke(1.2.dp, if (leftDone) AcademyTeal else if (selectedLeft == rIdx) RoyalBlue else AcademyBorder)
                            ) {
                                Text(pairs[rIdx].first, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = AcademyNavy, textAlign = TextAlign.Center, maxLines = 2, modifier = Modifier.padding(10.dp))
                            }
                            Spacer(Modifier.weight(0.12f))
                            Surface(
                                modifier = Modifier.weight(0.44f).clickable(enabled = !rightDone && selectedLeft >= 0) {
                                    if (selectedLeft == rightOrig) {
                                        matched[selectedLeft] = rightOrig
                                        selectedLeft = -1
                                        if (matched.size == pairs.size) onAwardMastery()
                                    } else {
                                        selectedLeft = -1
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (rightDone) AcademyTealContainer else Color(0xFFF8FAFC),
                                border = BorderStroke(1.2.dp, if (rightDone) AcademyTeal else AcademyBorder)
                            ) {
                                Text(rightText, fontSize = 11.5.sp, color = AcademyNavy, textAlign = TextAlign.Center, maxLines = 2, modifier = Modifier.padding(10.dp))
                            }
                        }
                    }
                }
            }
            if (matched.size == pairs.size) {
                AcademyStatusBanner("أحسنت! ربطت جميع المفاهيم بنجاح 🎉", "تم تسجيل نقاط الإتقان في حسابك.", AcademyTeal, AcademyTealContainer.copy(alpha = 0.55f), "✅")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FullWordBuilderArena(
    formulas: List<MathFormulaCard>,
    onAwardMastery: () -> Unit
) {
    val wordPair = remember(formulas) {
        formulas.firstNotNullOfOrNull { f ->
            val w = f.title.trim().split(" ").firstOrNull().orEmpty()
            if (w.length in 3..6 && w.all { ch -> ch in '\u0621'..'\u064A' }) w to f.memoryTrick else null
        }
    }
    if (wordPair == null) {
        AcademyEmptyStateCard("لا توجد كلمة قصيرة في هذه الوحدة", "جرّب نمط الاختيار من متعدد أو بطاقات القلب 3D.")
        return
    }
    val (targetWord, hint) = wordPair
    val letters = remember(targetWord) { targetWord.toList().mapIndexed { i, ch -> i to ch }.shuffled() }
    val picked = remember(targetWord) { mutableStateListOf<Int>() }
    val built = picked.mapNotNull { id -> letters.firstOrNull { it.first == id }?.second }.joinToString("")
    var submitted by remember(targetWord) { mutableStateOf(false) }

    AcademyCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("رتّب الحروف لتكوين المصطلح:", color = AcademyNavy, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            if (hint.isNotBlank()) Text("تلميح: $hint", color = MutedSlate, fontFamily = TajawalFontFamily, fontSize = 12.5.sp)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (submitted && built == targetWord) AcademyTealContainer else RoyalBlueContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(built.ifBlank { "اختر الحروف..." }, color = AcademyNavy, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    IconButton(onClick = { picked.clear(); submitted = false }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "إعادة", tint = AcademyNavy)
                    }
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                letters.forEach { (id, ch) ->
                    val used = id in picked
                    Surface(
                        modifier = Modifier.size(50.dp).clickable(enabled = !used && !submitted) { picked += id },
                        shape = RoundedCornerShape(12.dp),
                        color = if (used) Color(0xFFE2E8F0) else CardWhite,
                        border = BorderStroke(1.2.dp, if (used) AcademyBorder else RoyalBlue)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(ch.toString(), color = if (used) MutedSlate else RoyalBlue, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }
                    }
                }
            }
            AcademyPrimaryButton(
                text = "تحقق من الكلمة",
                enabled = picked.size == targetWord.length,
                onClick = {
                    submitted = true
                    if (built == targetWord) onAwardMastery()
                }
            )
            if (submitted) {
                Text(
                    text = if (built == targetWord) "إجابة صحيحة! الكلمة هي «$targetWord»" else "الكلمة الصحيحة هي «$targetWord»",
                    color = if (built == targetWord) AcademyTeal else DangerRed,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                )
            }
        }
    }
}

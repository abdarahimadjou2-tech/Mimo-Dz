package com.example.ui.screens.mimo_teacher

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.teacher.BacStream
import com.example.teacher.BacSubject
import com.example.teacher.ExerciseDifficulty
import com.example.teacher.MathLessonStep
import com.example.teacher.MathQuizQuestion
import com.example.teacher.MathUnit
import com.example.teacher.MimoTeacherProgress
import com.example.teacher.MimoTeacherProgressManager
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.SlateText
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedGoldContainer

@Composable
fun MimoTeacherUnitScreen(
    unit: MathUnit,
    stream: BacStream,
    progress: MimoTeacherProgress,
    studentName: String = "بطل",
    onBack: () -> Unit,
    onCompleteLesson: (lessonId: String) -> Unit,
    onToggleExerciseSolved: (exerciseId: String, xp: Int) -> Unit,
    onToggleFormulaBookmark: (formulaId: String) -> Unit,
    onStartQuiz: (title: String, questions: List<MathQuizQuestion>, bossSeconds: Int?) -> Unit
) {
    BackHandler(onBack = onBack)

    val accent = Color(unit.accentHex)
    val accentDark = Color(unit.accentDarkHex)
    val lessons = remember(unit, stream) { unit.lessonsFor(stream) }
    val exercises = remember(unit, stream) { unit.exercisesFor(stream) }
    val quizzes = remember(unit, stream) { unit.quizzesFor(stream) }
    val formulas = remember(unit, stream) { unit.formulasFor(stream) }

    val completion = remember(unit, stream, progress) {
        MimoTeacherProgressManager.unitCompletionPercent(unit, stream, progress)
    }

    var selectedTab by remember(unit.id) { mutableIntStateOf(0) }
    var diffFilter by remember(unit.id) { mutableStateOf<ExerciseDifficulty?>(null) }

    val isHistGeo = unit.subject.isNonMath
    val tabs = listOf(
        "الشرح",
        when (unit.subject) {
            BacSubject.MATH, BacSubject.PHYSICS, BacSubject.GESTION_ECO, BacSubject.TECHNOLOGY -> "التمارين"
            BacSubject.HISTORY, BacSubject.PHILOSOPHY -> "المقال"
            BacSubject.NATURAL_SCI -> "المسعى"
            BacSubject.ARABIC, BacSubject.FRENCH, BacSubject.ENGLISH, BacSubject.THIRD_LANG -> "التطبيق"
            BacSubject.ISLAMIC -> "المسائل"
            BacSubject.GEOGRAPHY -> "التطبيق"
        },
        "الكويز",
        when (unit.subject) {
            BacSubject.MATH, BacSubject.PHYSICS, BacSubject.GESTION_ECO, BacSubject.TECHNOLOGY -> "القوانين"
            BacSubject.HISTORY -> "التواريخ"
            BacSubject.GEOGRAPHY -> "الخرائط"
            BacSubject.PHILOSOPHY -> "الأقوال"
            BacSubject.ARABIC, BacSubject.FRENCH, BacSubject.ENGLISH, BacSubject.THIRD_LANG -> "القواعد"
            BacSubject.ISLAMIC -> "المقاصد"
            BacSubject.NATURAL_SCI -> "الخلاصة"
        }
    )

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(accentDark, accent)))
                    .padding(top = 10.dp, bottom = 14.dp, start = 8.dp, end = 14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("unit_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "الوحدة ${unit.order} • ${stream.labelAr}",
                                color = Color.White.copy(alpha = 0.85f),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = unit.shortTitle,
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Surface(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (isHistGeo) {
                                Text(
                                    text = unit.symbolBadge,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    fontSize = 13.sp
                                )
                            } else {
                                MimoInlineMath(
                                    formula = unit.symbolBadge,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { completion / 100f },
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.3f)
                        )
                        Text(
                            text = "$completion%",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Clean fixed 4-tab segmented bar
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(CardWhite)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        tabs.forEachIndexed { index, label ->
                            val active = selectedTab == index
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(11.dp))
                                    .clickable { selectedTab = index }
                                    .testTag("unit_tab_$index"),
                                color = if (active) accent else Color.Transparent,
                                shape = RoundedCornerShape(11.dp)
                            ) {
                                Text(
                                    text = label,
                                    color = if (active) Color.White else SlateText,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                )
                            }
                        }
                    }
                }

                when (selectedTab) {
                    // LESSONS TAB
                    0 -> {
                        if (progress.humorEnabled) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = accent.copy(alpha = 0.1f),
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    MimoPaperMathText(
                                        text = "😄 المعلم MIMO: ${unit.funIntro}",
                                        color = SlateText,
                                        mathColor = accent,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        isHistGeo = isHistGeo,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                        }
                        if (unit.id == "bac_functions") {
                            item {
                                MimoVariationTableCard(
                                    title = "نموذج جدول تغيرات كما يُرسم في الباك: f(x) = x³ − 3x",
                                    xValues = listOf("−∞", "−1", "1", "+∞"),
                                    signSegments = listOf("+", "0", "−", "0", "+"),
                                    variationPoints = listOf("−∞" to false, "2" to true, "−2" to false, "+∞" to true),
                                    accentColor = accent
                                )
                            }
                        } else if (unit.id == "bac_exp_ln") {
                            item {
                                MimoVariationTableCard(
                                    title = "نموذج جدول تغيرات: f(x) = x·eˣ",
                                    xValues = listOf("−∞", "−1", "+∞"),
                                    signSegments = listOf("−", "0", "+"),
                                    variationPoints = listOf("0⁻" to true, "−1/e" to false, "+∞" to true),
                                    accentColor = accent
                                )
                            }
                        }
                        items(lessons, key = { it.id }) { step ->
                            LessonStepInteractiveCard(
                                step = step,
                                index = lessons.indexOf(step) + 1,
                                isCompleted = step.id in progress.completedLessonIds,
                                humorEnabled = progress.humorEnabled,
                                isHistGeo = isHistGeo,
                                studentName = studentName,
                                accent = accent,
                                onComplete = { onCompleteLesson(step.id) }
                            )
                        }
                    }

                    // EXERCISES TAB
                    1 -> {
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    FilterChipPill("الكل", diffFilter == null, accent) { diffFilter = null }
                                }
                                items(ExerciseDifficulty.entries) { diff ->
                                    FilterChipPill(diff.labelAr, diffFilter == diff, Color(diff.badgeColorHex)) {
                                        diffFilter = diff
                                    }
                                }
                            }
                        }
                        val shownExercises = if (diffFilter == null) exercises else exercises.filter { it.difficulty == diffFilter }
                        if (shownExercises.isEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                                ) {
                                    Text(
                                        text = "لا توجد تمارين بهذا المستوى في هذه الوحدة. جرّب اختيار مستوى آخر أو «الكل»!",
                                        color = MutedSlate,
                                        modifier = Modifier.padding(20.dp),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            items(shownExercises, key = { it.id }) { ex ->
                                ExerciseExpandableCard(
                                    exercise = ex,
                                    isSolved = ex.id in progress.solvedExerciseIds,
                                    humorEnabled = progress.humorEnabled,
                                    accentColor = accent,
                                    studentName = studentName,
                                    onToggleSolved = { onToggleExerciseSolved(ex.id, ex.xpReward) }
                                )
                            }
                        }
                    }

                    // QUIZ TAB
                    2 -> {
                        item {
                            val masteredCount = quizzes.count { it.id in progress.masteredQuizIds }
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = CardWhite),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(Icons.Rounded.Quiz, contentDescription = null, tint = accent, modifier = Modifier.size(44.dp))
                                    Text(
                                        text = "تحدي كويز ${unit.shortTitle}",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = SlateText,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "أتقنت $masteredCount من أصل ${quizzes.size} سؤالاً في هذه الوحدة! الإجابات تتخلط تلقائياً في كل مرة باش تتمرّن بصحّ!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedSlate,
                                        textAlign = TextAlign.Center
                                    )
                                    Button(
                                        onClick = { onStartQuiz("كويز: ${unit.shortTitle}", quizzes, null) },
                                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("start_unit_quiz_btn"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = accent)
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("ابدأ الكويز الكامل (${quizzes.size} سؤال)", fontWeight = FontWeight.ExtraBold)
                                    }
                                    OutlinedButton(
                                        onClick = { onStartQuiz("تحدي السرعة: ${unit.shortTitle}", quizzes.shuffled().take(10), 60) },
                                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("start_unit_boss_btn"),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.2.dp, Color(0xFFDC2626))
                                    ) {
                                        Text("🔥 تحدي 60 ثانية (10 أسئلة سريعة)", color = Color(0xFFDC2626), fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }

                    // FORMULAS TAB
                    else -> {
                        item {
                            FormulaVaultView(
                                formulas = formulas,
                                bookmarkedIds = progress.bookmarkedFormulaIds,
                                accentColor = accent,
                                onToggleBookmark = onToggleFormulaBookmark
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    active: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = if (active) color else CardWhite,
        border = if (active) null else BorderStroke(1.dp, DividerGray),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = label,
            color = if (active) Color.White else SlateText,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun LessonStepInteractiveCard(
    step: MathLessonStep,
    index: Int,
    isCompleted: Boolean,
    humorEnabled: Boolean,
    isHistGeo: Boolean,
    studentName: String,
    accent: Color,
    onComplete: () -> Unit
) {
    val shuffledCheck = remember(step.id) {
        val indexed = step.checkOptions.mapIndexed { idx, txt -> idx to txt }.shuffled()
        indexed to indexed.indexOfFirst { it.first == step.checkCorrectIndex }.coerceAtLeast(0)
    }
    var pickedCheck by remember(step.id) { mutableStateOf<Int?>(null) }

    Card(
        modifier = Modifier.fillMaxWidth().testTag("lesson_card_${step.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(
            width = if (isCompleted) 1.5.dp else 1.dp,
            color = if (isCompleted) EmeraldGreen.copy(alpha = 0.6f) else DividerGray
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (isCompleted) EmeraldGreen else accent),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "مكتمل", tint = Color.White, modifier = Modifier.size(20.dp))
                    } else {
                        Text("$index", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                }
                MimoPaperMathText(
                    text = step.title,
                    color = SlateText,
                    mathColor = accent,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    isHistGeo = isHistGeo,
                    modifier = Modifier.weight(1f)
                )
            }

            MimoPaperMathText(
                text = step.body,
                color = SlateText,
                mathColor = accent,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                isHistGeo = isHistGeo
            )

            if (step.formula.isNotBlank()) {
                MimoNotebookFormulaCard(
                    formula = step.formula,
                    accentColor = accent,
                    title = if (isHistGeo) "📌 خلاصة الحفظ السريع" else "✍️ القاعدة كما تُكتب في الكراس",
                    isHistGeo = isHistGeo
                )
            }

            if (step.quickExample.isNotBlank()) {
                Surface(color = InputBackground, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    MimoPaperMathText(
                        text = "✍️ مثال سريع: ${step.quickExample}",
                        color = SlateText,
                        mathColor = Color(0xFF0F2B66),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        isHistGeo = isHistGeo,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (humorEnabled && step.funnyTip.isNotBlank()) {
                Surface(color = VerifiedGoldContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    MimoPaperMathText(
                        text = "😎 حيلة المعلم MIMO: ${step.funnyTip}",
                        color = SlateText,
                        mathColor = accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        isHistGeo = isHistGeo,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (step.commonTrap.isNotBlank()) {
                Surface(color = Color(0xFFFEF2F2), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = DangerRed, modifier = Modifier.size(18.dp))
                        MimoPaperMathText(
                            text = "احذر من الفخ: ${step.commonTrap}",
                            color = DangerRed,
                            mathColor = DangerRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            isHistGeo = isHistGeo,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Inline Mini Check
            if (step.checkQuestion.isNotBlank() && step.checkOptions.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFF8FAFC))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MimoPaperMathText(
                        text = "⚡ اختبر روحك فوراً: ${step.checkQuestion}",
                        color = SlateText,
                        mathColor = accent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        isHistGeo = isHistGeo
                    )
                    shuffledCheck.first.forEachIndexed { optIdx, pair ->
                        val picked = pickedCheck == optIdx
                        val isCorrectOpt = optIdx == shuffledCheck.second
                        val answered = pickedCheck != null
                        val bg = when {
                            !answered -> CardWhite
                            isCorrectOpt -> EmeraldGreenContainer
                            picked -> Color(0xFFFEE2E2)
                            else -> CardWhite
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = !answered) {
                                    pickedCheck = optIdx
                                    if (optIdx == shuffledCheck.second) onComplete()
                                },
                            color = bg,
                            border = BorderStroke(
                                1.dp,
                                when {
                                    answered && isCorrectOpt -> EmeraldGreen
                                    answered && picked -> DangerRed
                                    else -> DividerGray
                                }
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            MimoPaperMathText(
                                text = pair.second,
                                color = SlateText,
                                mathColor = Color(0xFF0F2B66),
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                isHistGeo = isHistGeo,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                    AnimatedVisibility(visible = pickedCheck != null) {
                        val right = pickedCheck == shuffledCheck.second
                        MimoPaperMathText(
                            text = if (right) {
                                "✅ ${MimoCoachEngine.quizCorrect(studentName, 1, humorEnabled, index)} (+20 XP) — ${step.checkExplanation}"
                            } else {
                                "😅 ${MimoCoachEngine.quizWrong(studentName, humorEnabled, index)} — ${step.checkExplanation}"
                            },
                            color = if (right) EmeraldGreen else Color(0xFFC2410C),
                            mathColor = if (right) EmeraldGreen else Color(0xFFC2410C),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            isHistGeo = isHistGeo
                        )
                    }
                }
            }

            if (!isCompleted) {
                Button(
                    onClick = onComplete,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("complete_lesson_${step.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent)
                ) {
                    Text("فهمت الدرس! علّمه مكتمل (+20 XP)", fontWeight = FontWeight.Bold)
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(EmeraldGreenContainer)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("أكملت هذا الدرس بنجاح!", color = EmeraldGreen, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

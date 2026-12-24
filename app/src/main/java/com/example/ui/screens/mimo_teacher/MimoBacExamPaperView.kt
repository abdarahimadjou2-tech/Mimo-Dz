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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.teacher.BacFullSuggestedExam
import com.example.teacher.BacOfficialExamPaper
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedGoldContainer
import kotlinx.coroutines.delay
import java.util.Locale

private fun formatExamCountdown(secondsLeft: Int): String {
    val safe = secondsLeft.coerceAtLeast(0)
    val h = safe / 3600
    val m = (safe % 3600) / 60
    val s = safe % 60
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}

/**
 * Summary card for a complete `/20` suggested Algerian Baccalaureate Mathematics exam
 * styled after official ONEC papers and Oqba Ibn Nafi ("عقبة بن نافع") mock exams.
 */
@Composable
fun MimoFullBacExamSummaryCard(
    exam: BacFullSuggestedExam,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(exam.accentHex)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("full_bac_exam_card_${exam.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Accent top ribbon matching official printed exam cover style
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(accent, accent.copy(alpha = 0.82f))))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = exam.editionBadge,
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = Color.White.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = String.format(Locale.US, "/ %.0f ن", exam.totalPoints),
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = exam.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = SlateText,
                    lineHeight = 22.sp
                )

                // Official metadata row: duration, coefficient, exercises count
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MetaPill(text = "⏱ ${exam.durationLabel}", bg = InputBackground, fg = SlateText)
                    MetaPill(text = "معامل ${exam.coefficient}", bg = accent.copy(alpha = 0.12f), fg = accent)
                    MetaPill(
                        text = if (exam.subject.isNonMath) "${exam.exercises.size} أجزاء كاملة" else "${exam.exercises.size} تمارين كاملة",
                        bg = VerifiedGoldContainer,
                        fg = Color(0xFF92400E)
                    )
                }

                // Exercise points breakdown pills
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    itemsIndexed(exam.exercises) { idx, ex ->
                        val shortLabel = if (idx == exam.exercises.lastIndex && ex.totalPoints >= 7f) {
                            "مسألة: ${String.format(Locale.US, "%.0f", ex.totalPoints)}ن"
                        } else {
                            "ت${idx + 1}: ${String.format(Locale.US, "%.0f", ex.totalPoints)}ن"
                        }
                        Surface(
                            color = Color(ex.accentHex).copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(0.8.dp, Color(ex.accentHex).copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = "$shortLabel • ${ex.topicBadge}",
                                color = Color(ex.accentHex),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Golden ideas preview count
                if (exam.goldenIdeas.isNotEmpty()) {
                    Surface(
                        color = Color(0xFFFFFBEB),
                        border = BorderStroke(1.dp, VerifiedGold.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFD97706),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${exam.goldenIdeas.size} أفكار ذهبية مقترحة • نص الموضوع منفصل عن التصحيح النموذجي",
                                color = Color(0xFF92400E),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Button(
                    onClick = onOpen,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("start_full_bac_exam_${exam.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ابدأ الموضوع المقترح (20/20)", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun MetaPill(text: String, bg: Color, fg: Color) {
    Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
        Text(
            text = text,
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

/**
 * Full-screen interactive Algerian Baccalaureate Exam runner:
 *  - Official printed paper header + stream/duration/coefficient metadata
 *  - Optional live countdown timer matching real ONEC exam duration
 *  - Live `/20.00` self-grading rubric summed across ALL exercises
 *  - Collapsible "أفكار ذهبية مقترحة" (Oqba Ibn Nafi methodology)
 *  - Exercise tabs (`ت1` | `ت2` | `ت3` | `مسألة`)
 *  - Strict separation between Question Paper and Detailed Model Correction
 */
@Composable
fun MimoFullBacExamScreen(
    exam: BacFullSuggestedExam,
    studentName: String,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val accent = Color(exam.accentHex)
    var selectedExIndex by remember(exam.id) { mutableIntStateOf(0) }
    var showCorrection by remember(exam.id) { mutableStateOf(false) }
    var showGoldenIdeas by remember(exam.id) { mutableStateOf(false) }
    var showScratchpad by remember(exam.id) { mutableStateOf(false) }

    // Optional official countdown timer
    val initialSeconds = remember(exam.id) { exam.durationMinutes * 60 }
    var secondsLeft by remember(exam.id) { mutableIntStateOf(initialSeconds) }
    var timerRunning by remember(exam.id) { mutableStateOf(false) }

    LaunchedEffect(timerRunning, exam.id) {
        while (timerRunning && secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        }
        if (secondsLeft == 0) timerRunning = false
    }

    // Track checked self-grading rubric scores across ALL exercises in the exam
    val checkedScores = remember(exam.id) { mutableStateMapOf<String, Boolean>() }
    val earnedTotalPoints = exam.exercises.sumOf { ex ->
        val qs = ex.parts.flatMap { it.questions }
        qs.indices.sumOf { idx ->
            if (checkedScores["${ex.id}_$idx"] == true) qs[idx].points.toDouble() else 0.0
        }
    }.toFloat()
    val scoreProgress = (earnedTotalPoints / exam.totalPoints.coerceAtLeast(1f)).coerceIn(0f, 1f)

    val activeExercise = exam.exercises.getOrElse(selectedExIndex) { exam.exercises.first() }
    val activeAccent = Color(activeExercise.accentHex)

    if (showScratchpad) {
        val firstFormula = activeExercise.parts.firstOrNull()?.introFormula.orEmpty()
        MimoScratchpadDialog(
            studentName = studentName,
            pinnedTitle = activeExercise.title,
            pinnedFormula = firstFormula,
            onDismiss = { showScratchpad = false }
        )
    }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            Surface(color = CardWhite, shadowElevation = 2.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("full_exam_back_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = SlateText)
                            }
                            Column {
                                Text(
                                    text = if (exam.allStreams.size >= 6) "جميع الشعب • ${exam.subject.labelAr}" else exam.stream.labelAr,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SlateText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "معامل ${exam.coefficient} • المدة الرسمية: ${exam.durationLabel}",
                                    fontSize = 11.sp,
                                    color = MutedSlate
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Timer pill
                            Surface(
                                color = if (timerRunning) Color(0xFFFEF2F2) else InputBackground,
                                border = BorderStroke(1.dp, if (timerRunning) Color(0xFFEF4444).copy(alpha = 0.5f) else DividerGray),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { timerRunning = !timerRunning }
                                    .testTag("full_exam_timer_toggle")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (timerRunning) Icons.Rounded.Pause else Icons.Rounded.Timer,
                                        contentDescription = if (timerRunning) "إيقاف المؤقت" else "تشغيل المؤقت",
                                        tint = if (timerRunning) Color(0xFFDC2626) else SlateText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = formatExamCountdown(secondsLeft),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (timerRunning) Color(0xFFDC2626) else SlateText
                                    )
                                }
                            }

                            if (secondsLeft < initialSeconds) {
                                IconButton(
                                    onClick = {
                                        timerRunning = false
                                        secondsLeft = initialSeconds
                                    },
                                    modifier = Modifier.testTag("full_exam_timer_reset")
                                ) {
                                    Icon(
                                        Icons.Rounded.Refresh,
                                        contentDescription = "إعادة المؤقت",
                                        tint = MutedSlate,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { showScratchpad = true }
                                    .testTag("full_exam_scratchpad_btn"),
                                color = RoyalBlueContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = if (exam.subject.isNonMath) "✏️ خطة" else "✏️ مسودة",
                                    color = Color(0xFF1D4ED8),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    // Live /20 self-grading progress strip
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFFFBEB))
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "التقييم الذاتي الشامل بالباريم الرسمي (يا $studentName):",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF92400E)
                            )
                            Text(
                                text = String.format(Locale.US, "%.2f / %.0f ن", earnedTotalPoints, exam.totalPoints),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (earnedTotalPoints >= exam.totalPoints * 0.65f) EmeraldGreen else Color(0xFFB45309)
                            )
                        }
                        LinearProgressIndicator(
                            progress = { scoreProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            color = if (earnedTotalPoints >= exam.totalPoints * 0.65f) EmeraldGreen else VerifiedGold,
                            trackColor = Color(0xFFFDE68A)
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 700.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Official Algerian Printed BAC Exam Cover Header
                item {
                    Surface(
                        color = Color(0xFFFFFDF7),
                        border = BorderStroke(1.2.dp, Color(0xFFCBD5E1)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "الجمهورية الجزائرية الديمقراطية الشعبية",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF475569)
                            )
                            Text(
                                text = "وزارة التربية الوطنية — اختبار مقترح في مادة ${exam.subject.labelAr}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0F2B66),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "${exam.editionBadge} • شعبة: ${if (exam.allStreams.size >= 6) "جميع الشعب" else exam.stream.labelAr}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Collapsible Golden Ideas (Oqba Ibn Nafi style)
                if (exam.goldenIdeas.isNotEmpty()) {
                    item {
                        Surface(
                            color = Color(0xFFFFFBEB),
                            border = BorderStroke(1.dp, VerifiedGold.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { showGoldenIdeas = !showGoldenIdeas }
                                .testTag("golden_ideas_toggle_${exam.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = Color(0xFFD97706),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "أفكار ذهبية مقترحة (أسلوب عقبة بن نافع)",
                                            color = Color(0xFF92400E),
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp
                                        )
                                    }
                                    Icon(
                                        imageVector = if (showGoldenIdeas) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = if (showGoldenIdeas) "إخفاء الأفكار" else "عرض الأفكار",
                                        tint = Color(0xFFD97706)
                                    )
                                }
                                AnimatedVisibility(visible = showGoldenIdeas) {
                                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        exam.goldenIdeas.forEachIndexed { idx, idea ->
                                            Text(
                                                text = "★ ${idx + 1}. $idea",
                                                color = Color(0xFF78350F),
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                lineHeight = 19.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Exercise Tabs (`ت1` | `ت2` | `ت3` | `مسألة`)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(CardWhite)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        exam.exercises.forEachIndexed { idx, ex ->
                            val selected = idx == selectedExIndex
                            val tabColor = Color(ex.accentHex)
                            val exQs = ex.parts.flatMap { it.questions }
                            val exEarned = exQs.indices.sumOf { qIdx ->
                                if (checkedScores["${ex.id}_$qIdx"] == true) exQs[qIdx].points.toDouble() else 0.0
                            }.toFloat()
                            val label = when {
                                exam.subject.isNonMath && idx == 0 -> "جزء 1"
                                exam.subject.isNonMath && idx == 1 -> "المقال"
                                idx == exam.exercises.lastIndex && ex.totalPoints >= 7f -> "مسألة"
                                else -> "ت${idx + 1}"
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(11.dp))
                                    .clickable { selectedExIndex = idx }
                                    .testTag("full_exam_ex_tab_$idx"),
                                color = if (selected) tabColor else Color.Transparent,
                                shape = RoundedCornerShape(11.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "$label (${String.format(Locale.US, "%.0fن", ex.totalPoints)})",
                                        color = if (selected) Color.White else SlateText,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        maxLines = 1
                                    )
                                    if (exEarned > 0f) {
                                        Text(
                                            text = String.format(Locale.US, "%.2g/%.0f", exEarned, ex.totalPoints),
                                            color = if (selected) Color.White.copy(alpha = 0.9f) else EmeraldGreen,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Strict Separation Toggle: Question Paper vs. Detailed Model Correction
                item {
                    Surface(
                        color = if (showCorrection) EmeraldGreenContainer.copy(alpha = 0.65f) else Color(0xFFEFF6FF),
                        border = BorderStroke(1.dp, if (showCorrection) EmeraldGreen.copy(alpha = 0.45f) else Color(0xFF93C5FD)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (showCorrection) "وضع التصحيح النموذجي المفصل" else "وضع ورقة الامتحان (حاول وحدك أولاً!)",
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (showCorrection) Color(0xFF065F46) else Color(0xFF1E3A8A),
                                    fontSize = 12.5.sp
                                )
                                Text(
                                    text = if (showCorrection) "اضغط على علامة النقطة بجانب كل سؤال لاحتساب علامتك" else "التصحيح مخفي مؤقتاً تماماً مثل حقيبة عقبة بن نافع",
                                    color = if (showCorrection) Color(0xFF065F46).copy(alpha = 0.8f) else Color(0xFF1E3A8A).copy(alpha = 0.8f),
                                    fontSize = 11.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { showCorrection = !showCorrection },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (showCorrection) SlateText else EmeraldGreen
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("full_exam_toggle_correction")
                            ) {
                                Icon(
                                    imageVector = if (showCorrection) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (showCorrection) "إخفاء" else "التصحيح",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                // Active Exercise Content Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        border = BorderStroke(1.2.dp, activeAccent.copy(alpha = 0.4f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MetaPill(text = activeExercise.topicBadge, bg = activeAccent.copy(alpha = 0.14f), fg = activeAccent)
                                    MetaPill(text = activeExercise.difficultyLabel, bg = Color(0xFFFEF2F2), fg = Color(0xFFDC2626))
                                }
                                Text(
                                    text = activeExercise.code,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSlate,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = activeExercise.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SlateText
                                )
                                if (activeExercise.intro.isNotBlank()) {
                                    MimoPaperMathText(
                                        text = activeExercise.intro,
                                        color = SlateText,
                                        mathColor = Color(0xFF0F2B66),
                                        fontSize = 13.sp,
                                        isHistGeo = exam.subject.isNonMath
                                    )
                                }
                            }

                            HorizontalDivider(color = DividerGray)

                            var qCounter = 0
                            activeExercise.parts.forEach { part ->
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        color = activeAccent.copy(alpha = 0.1f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = part.label,
                                            color = activeAccent,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.5.sp,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                    if (part.intro.isNotBlank()) {
                                        MimoPaperMathText(
                                            text = part.intro,
                                            color = SlateText,
                                            mathColor = Color(0xFF0F2B66),
                                            fontSize = 13.sp,
                                            isHistGeo = exam.subject.isNonMath
                                        )
                                    }
                                    if (part.introFormula.isNotBlank()) {
                                        MimoNotebookFormulaCard(
                                            formula = part.introFormula,
                                            accentColor = activeAccent,
                                            compact = true
                                        )
                                    }

                                    part.questions.forEach { q ->
                                        val key = "${activeExercise.id}_$qCounter"
                                        qCounter++
                                        val ticked = checkedScores[key] == true
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (ticked) EmeraldGreenContainer.copy(alpha = 0.45f) else InputBackground.copy(alpha = 0.55f),
                                            border = BorderStroke(1.dp, if (ticked) EmeraldGreen.copy(alpha = 0.5f) else DividerGray),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(11.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.Top
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        MimoPaperMathText(
                                                            text = "${q.number}) ${q.prompt}",
                                                            color = SlateText,
                                                            mathColor = Color(0xFF0F2B66),
                                                            fontSize = 13.5.sp,
                                                            isHistGeo = exam.subject.isNonMath
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Surface(
                                                        color = Color.White,
                                                        shape = RoundedCornerShape(8.dp),
                                                        border = BorderStroke(1.dp, DividerGray),
                                                        modifier = Modifier
                                                            .minimumInteractiveComponentSize()
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .clickable { checkedScores[key] = !ticked }
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = if (ticked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                                                contentDescription = "تحقق من النقطة",
                                                                tint = if (ticked) EmeraldGreen else MutedSlate,
                                                                modifier = Modifier.size(15.dp)
                                                            )
                                                            Text(
                                                                text = String.format(Locale.US, "%.2g ن", q.points),
                                                                color = if (ticked) EmeraldGreen else Color(0xFFDC2626),
                                                                fontWeight = FontWeight.ExtraBold,
                                                                fontSize = 11.sp
                                                            )
                                                        }
                                                    }
                                                }
                                                if (q.formula.isNotBlank()) {
                                                    MimoDisplayEquationPill(
                                                        formula = q.formula,
                                                        inkColor = Color(0xFF0F2B66),
                                                        fontSize = 14.5.sp
                                                    )
                                                }

                                                AnimatedVisibility(visible = showCorrection) {
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .background(Color.White)
                                                            .padding(10.dp),
                                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Text(
                                                            text = "التصحيح النموذجي المفصل:",
                                                            color = EmeraldGreen,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.ExtraBold
                                                        )
                                                        MimoPaperMathText(
                                                            text = q.correctionText,
                                                            color = SlateText,
                                                            mathColor = Color(0xFF065F46),
                                                            fontSize = 12.5.sp,
                                                            isHistGeo = exam.subject.isNonMath
                                                        )
                                                        if (q.correctionFormula.isNotBlank()) {
                                                            MimoNotebookFormulaCard(
                                                                formula = q.correctionFormula,
                                                                accentColor = EmeraldGreen,
                                                                compact = true
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (showCorrection && activeExercise.variationTable != null) {
                                val vt = activeExercise.variationTable
                                MimoVariationTableCard(
                                    title = vt.title,
                                    xValues = vt.xValues,
                                    signSegments = vt.signSegments,
                                    variationPoints = vt.variationPoints,
                                    accentColor = activeAccent
                                )
                            }

                            // Grading rubric tip
                            Surface(
                                color = Color(0xFFF0F9FF),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "💡 نصيحة منهجية للمصحح: ${activeExercise.gradingTip}",
                                    color = Color(0xFF0369A1),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 18.sp,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }

                            // Bottom quick navigation buttons between exercises
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { if (selectedExIndex > 0) selectedExIndex-- },
                                    enabled = selectedExIndex > 0,
                                    modifier = Modifier.weight(1f).height(46.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("التمرين السابق", fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                                Button(
                                    onClick = {
                                        if (selectedExIndex < exam.exercises.lastIndex) {
                                            selectedExIndex++
                                        } else {
                                            showCorrection = true
                                        }
                                    },
                                    modifier = Modifier.weight(1.2f).height(46.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = activeAccent)
                                ) {
                                    Text(
                                        text = if (selectedExIndex < exam.exercises.lastIndex) {
                                            if (exam.subject.isNonMath) "الجزء التالي" else "التمرين التالي"
                                        } else {
                                            "عرض التصحيح الكامل"
                                        },
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1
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

/**
 * Displays an authentic Algerian Baccalaureate exam paper ("موضوع بكالوريا نموذجي"):
 *  - Official paper header with total points & stream
 *  - Clean Part I / Part II layout with isolated LTR equation blocks
 *  - Interactive self-grading rubric ("قيّم روحك بالباريم الرسمي")
 *  - Toggleable Official Model Correction ("الإجابة النموذجية وسلم التنقيط") + Variation Table!
 */
@Composable
fun MimoBacExamPaperCard(
    paper: BacOfficialExamPaper,
    studentName: String,
    modifier: Modifier = Modifier
) {
    val accent = Color(paper.accentHex)
    var expanded by remember(paper.id) { mutableStateOf(false) }
    var showCorrection by remember(paper.id) { mutableStateOf(false) }
    var showScratchpad by remember(paper.id) { mutableStateOf(false) }
    val checkedScores = remember(paper.id) { mutableStateMapOf<String, Boolean>() }

    val totalQuestions = remember(paper) { paper.parts.flatMap { it.questions } }
    val earnedPoints = totalQuestions.indices.sumOf { idx ->
        val q = totalQuestions[idx]
        if (checkedScores["${paper.id}_$idx"] == true) q.points.toDouble() else 0.0
    }.toFloat()

    if (showScratchpad) {
        val firstFormula = paper.parts.firstOrNull()?.introFormula.orEmpty()
        MimoScratchpadDialog(
            studentName = studentName,
            pinnedTitle = paper.title,
            pinnedFormula = firstFormula,
            onDismiss = { showScratchpad = false }
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("bac_paper_card_${paper.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.2.dp, if (expanded) accent.copy(alpha = 0.55f) else DividerGray),
        elevation = CardDefaults.cardElevation(defaultElevation = if (expanded) 3.dp else 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = accent.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = paper.topicBadge,
                                color = accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(color = Color(0xFFFEF2F2), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = String.format(Locale.US, "/ %.0f نقاط", paper.totalPoints),
                                color = Color(0xFFDC2626),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = paper.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = SlateText
                    )
                    Text(
                        text = paper.code,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlate
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "إغلاق الموضوع" else "فتح الموضوع",
                    tint = accent,
                    modifier = Modifier.size(28.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    HorizontalDivider(color = DividerGray)

                    Surface(
                        color = Color(0xFFFFFDF7),
                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "الجمهورية الجزائرية الديمقراطية الشعبية",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF475569)
                            )
                            Text(
                                text = "موضوع بكالوريا نموذجي • الرياضيات",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0F2B66)
                            )
                            MimoPaperMathText(
                                text = paper.intro,
                                color = SlateText,
                                mathColor = Color(0xFF0F2B66),
                                fontSize = 12.5.sp
                            )
                        }
                    }

                    var qCounter = 0
                    paper.parts.forEach { part ->
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                color = accent.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = part.label,
                                    color = accent,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                            if (part.intro.isNotBlank()) {
                                Text(
                                    text = part.intro,
                                    color = SlateText,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 21.sp
                                )
                            }
                            if (part.introFormula.isNotBlank()) {
                                MimoNotebookFormulaCard(
                                    formula = part.introFormula,
                                    accentColor = accent,
                                    compact = true
                                )
                            }

                            part.questions.forEach { q ->
                                val key = "${paper.id}_$qCounter"
                                qCounter++
                                val ticked = checkedScores[key] == true
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (ticked) EmeraldGreenContainer.copy(alpha = 0.45f) else InputBackground.copy(alpha = 0.55f),
                                    border = BorderStroke(1.dp, if (ticked) EmeraldGreen.copy(alpha = 0.5f) else DividerGray),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Text(
                                                text = "${q.number}) ${q.prompt}",
                                                color = SlateText,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                lineHeight = 21.sp,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Surface(
                                                color = Color.White,
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, DividerGray),
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable { checkedScores[key] = !ticked }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (ticked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                                        contentDescription = "تحقق من النقطة",
                                                        tint = if (ticked) EmeraldGreen else MutedSlate,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = String.format(Locale.US, "%.2g ن", q.points),
                                                        color = if (ticked) EmeraldGreen else Color(0xFFDC2626),
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 11.sp
                                                    )
                                                }
                                            }
                                        }
                                        if (q.formula.isNotBlank()) {
                                            MimoDisplayEquationPill(
                                                formula = q.formula,
                                                inkColor = Color(0xFF0F2B66),
                                                fontSize = 14.5.sp
                                            )
                                        }
                                        AnimatedVisibility(visible = showCorrection) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(Color.White)
                                                    .padding(9.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = "التصحيح النموذجي:",
                                                    color = EmeraldGreen,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                                Text(
                                                    text = q.correctionText,
                                                    color = SlateText,
                                                    fontSize = 12.5.sp,
                                                    lineHeight = 19.sp
                                                )
                                                if (q.correctionFormula.isNotBlank()) {
                                                    MimoNotebookFormulaCard(
                                                        formula = q.correctionFormula,
                                                        accentColor = EmeraldGreen,
                                                        compact = true
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Surface(
                        color = VerifiedGoldContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "تقييمك الذاتي بالباريم:",
                                fontWeight = FontWeight.Bold,
                                color = SlateText,
                                fontSize = 12.5.sp
                            )
                            Text(
                                text = String.format(Locale.US, "%.2f / %.0f ن", earnedPoints, paper.totalPoints),
                                fontWeight = FontWeight.ExtraBold,
                                color = if (earnedPoints >= paper.totalPoints * 0.7f) EmeraldGreen else Color(0xFFB45309),
                                fontSize = 14.sp
                            )
                        }
                    }

                    if (showCorrection && paper.variationTable != null) {
                        val vt = paper.variationTable
                        MimoVariationTableCard(
                            title = vt.title,
                            xValues = vt.xValues,
                            signSegments = vt.signSegments,
                            variationPoints = vt.variationPoints,
                            accentColor = accent
                        )
                    }

                    Surface(
                        color = Color(0xFFF0F9FF),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "💡 نصيحة المصحح: ${paper.gradingTip}",
                            color = Color(0xFF0369A1),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showScratchpad = true },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("✏️ مسودة الحل", fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        Button(
                            onClick = { showCorrection = !showCorrection },
                            modifier = Modifier.weight(1.3f).height(46.dp).testTag("toggle_correction_${paper.id}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = if (showCorrection) SlateText else accent)
                        ) {
                            Text(
                                text = if (showCorrection) "إخفاء التصحيح" else "عرض التصحيح النموذجي",
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

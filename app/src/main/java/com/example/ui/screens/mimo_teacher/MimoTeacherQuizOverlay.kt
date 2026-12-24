package com.example.ui.screens.mimo_teacher

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Timer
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.teacher.MathMascotMood
import com.example.teacher.MathQuizQuestion
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedGoldContainer
import kotlinx.coroutines.delay

private data class ShuffledQuizItem(
    val question: MathQuizQuestion,
    val shuffledOptions: List<String>,
    val shuffledCorrectIndex: Int
)

@Composable
fun MimoTeacherQuizOverlay(
    title: String,
    questions: List<MathQuizQuestion>,
    humorEnabled: Boolean,
    bossModeSeconds: Int? = null,
    studentName: String = "بطل",
    isHistGeo: Boolean = false,
    onAnswerRecorded: (quizId: String, isCorrect: Boolean, xpEarned: Int, combo: Int) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    val haptic = LocalHapticFeedback.current
    var roundKey by remember { mutableIntStateOf(0) }
    val items = remember(questions, roundKey) {
        questions.map { q ->
            val indexed = q.options.mapIndexed { idx, txt -> idx to txt }.shuffled()
            val newCorrect = indexed.indexOfFirst { it.first == q.correctIndex }.coerceAtLeast(0)
            ShuffledQuizItem(
                question = q,
                shuffledOptions = indexed.map { it.second },
                shuffledCorrectIndex = newCorrect
            )
        }
    }

    var currentIndex by remember(roundKey) { mutableIntStateOf(0) }
    var selectedOption by remember(roundKey) { mutableStateOf<Int?>(null) }
    var correctCount by remember(roundKey) { mutableIntStateOf(0) }
    var currentCombo by remember(roundKey) { mutableIntStateOf(0) }
    var bestSessionCombo by remember(roundKey) { mutableIntStateOf(0) }
    var totalSessionXp by remember(roundKey) { mutableIntStateOf(0) }
    var finished by remember(roundKey) { mutableStateOf(items.isEmpty()) }
    var remainingSeconds by remember(roundKey) { mutableIntStateOf(bossModeSeconds ?: 0) }

    // Countdown timer for Speed Boss Mode
    LaunchedEffect(bossModeSeconds, finished) {
        if (bossModeSeconds != null && !finished) {
            while (remainingSeconds > 0 && !finished) {
                delay(1000L)
                remainingSeconds--
            }
            if (remainingSeconds <= 0) {
                finished = true
            }
        }
    }

    val progressFraction by animateFloatAsState(
        targetValue = if (items.isEmpty()) 0f else (currentIndex + if (selectedOption != null) 1 else 0).toFloat() / items.size,
        label = "quiz_progress"
    )

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            Surface(color = CardWhite, shadowElevation = 2.dp) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_quiz_button")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "إغلاق الكويز", tint = SlateText)
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = SlateText,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )
                        if (bossModeSeconds != null && !finished) {
                            Surface(
                                color = if (remainingSeconds <= 15) Color(0xFFFEE2E2) else VerifiedGoldContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Timer,
                                        contentDescription = null,
                                        tint = if (remainingSeconds <= 15) DangerRed else VerifiedGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${remainingSeconds}ث",
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (remainingSeconds <= 15) DangerRed else SlateText,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.width(48.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = if (bossModeSeconds != null) Color(0xFFDC2626) else RoyalBlue,
                        trackColor = InputBackground
                    )
                }
            }
        }
    ) { padding ->
        if (finished || items.isEmpty()) {
            val pct = if (items.isEmpty()) 0 else (correctCount * 100) / items.size
            val mood = when {
                pct >= 80 -> MathMascotMood.CELEBRATING
                pct >= 50 -> MathMascotMood.HAPPY
                else -> MathMascotMood.TEASING
            }
            val verdict = MimoCoachEngine.quizVerdict(studentName, pct)

            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    MimoTeacherMascot(mood = mood, size = 128.dp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = verdict,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = SlateText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            QuizSummaryStat("النتيجة", "$correctCount/${items.size}", EmeraldGreen)
                            QuizSummaryStat("النسبة", "$pct%", RoyalBlue)
                            QuizSummaryStat("XP المكتسب", "+$totalSessionXp", VerifiedGold)
                            QuizSummaryStat("أعلى كومبو", "x$bestSessionCombo", Color(0xFFEA580C))
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("finish_quiz_done_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                    ) {
                        Text("رجوع إلى المعلم MIMO", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { roundKey++ },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("retry_quiz_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("🔁 إعادة التحدي بترتيب جديد", color = RoyalBlue, fontWeight = FontWeight.ExtraBold)
                    }
                }
                if (pct >= 70 && items.isNotEmpty()) {
                    MimoTeacherConfettiOverlay(triggerKey = roundKey + 100 + correctCount)
                }
            }
        } else {
            val item = items[currentIndex]
            val q = item.question
            val answered = selectedOption != null
            val isRight = selectedOption == item.shuffledCorrectIndex
            val mascotMood = when {
                !answered -> MathMascotMood.THINKING
                isRight -> MathMascotMood.CELEBRATING
                else -> MathMascotMood.TEASING
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Status row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(color = RoyalBlueContainer, shape = RoundedCornerShape(10.dp)) {
                        Text(
                            text = "سؤال ${currentIndex + 1} من ${items.size}",
                            color = RoyalBlue,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (currentCombo >= 2) {
                            Surface(color = Color(0xFFFFEDD5), shape = RoundedCornerShape(10.dp)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Color(0xFFEA580C), modifier = Modifier.size(16.dp))
                                    Text("كومبو x${currentCombo.coerceAtMost(3)}", color = Color(0xFFC2410C), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                }
                            }
                        }
                        Surface(color = VerifiedGoldContainer, shape = RoundedCornerShape(10.dp)) {
                            Text(
                                text = "+$totalSessionXp XP",
                                color = SlateText,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // Mascot + Question card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MimoTeacherMascot(mood = mascotMood, size = 66.dp)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = when {
                                    !answered -> RoyalBlueContainer
                                    isRight -> EmeraldGreenContainer
                                    else -> Color(0xFFFFF7ED)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = when {
                                        !answered -> MimoCoachEngine.quizThinking(studentName, currentIndex)
                                        isRight -> MimoCoachEngine.quizCorrect(studentName, currentCombo, humorEnabled, currentIndex)
                                        else -> MimoCoachEngine.quizWrong(studentName, humorEnabled, currentIndex)
                                    },
                                    color = when {
                                        !answered -> RoyalBlue
                                        isRight -> EmeraldGreen
                                        else -> Color(0xFFC2410C)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                )
                            }
                        }
                        MimoPaperMathText(
                            text = q.question,
                            color = SlateText,
                            mathColor = Color(0xFF0F2B66),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            isHistGeo = isHistGeo,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (q.formulaDisplay.isNotBlank()) {
                            MimoNotebookFormulaCard(
                                formula = q.formulaDisplay,
                                isHistGeo = isHistGeo
                            )
                        }
                    }
                }

                // Options
                item.shuffledOptions.forEachIndexed { idx, optText ->
                    val isSelected = selectedOption == idx
                    val isOptionCorrect = idx == item.shuffledCorrectIndex
                    val bgColor = when {
                        !answered -> CardWhite
                        isOptionCorrect -> EmeraldGreenContainer
                        isSelected && !isOptionCorrect -> Color(0xFFFEE2E2)
                        else -> CardWhite
                    }
                    val borderColor = when {
                        !answered -> DividerGray
                        isOptionCorrect -> EmeraldGreen
                        isSelected && !isOptionCorrect -> DangerRed
                        else -> DividerGray
                    }
                    val letter = listOf("أ", "ب", "ج", "د").getOrElse(idx) { "${idx + 1}" }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !answered) {
                                selectedOption = idx
                                val correct = idx == item.shuffledCorrectIndex
                                haptic.performHapticFeedback(
                                    if (correct) HapticFeedbackType.TextHandleMove else HapticFeedbackType.LongPress
                                )
                                val nextCombo = if (correct) currentCombo + 1 else 0
                                val multiplier = nextCombo.coerceIn(1, 3)
                                val xp = if (correct) q.xpReward * multiplier else 0
                                currentCombo = nextCombo
                                if (nextCombo > bestSessionCombo) bestSessionCombo = nextCombo
                                if (correct) {
                                    correctCount++
                                    totalSessionXp += xp
                                }
                                onAnswerRecorded(q.id, correct, xp, nextCombo)
                            }
                            .testTag("quiz_option_$idx"),
                        shape = RoundedCornerShape(16.dp),
                        color = bgColor,
                        border = BorderStroke(if (answered && (isOptionCorrect || isSelected)) 2.dp else 1.dp, borderColor)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            answered && isOptionCorrect -> EmeraldGreen
                                            answered && isSelected && !isOptionCorrect -> DangerRed
                                            else -> InputBackground
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = letter,
                                    color = if (answered && (isOptionCorrect || isSelected)) Color.White else SlateText,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            MimoPaperMathText(
                                text = optText,
                                color = SlateText,
                                mathColor = Color(0xFF0F2B66),
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                mathFontWeight = FontWeight.ExtraBold,
                                isHistGeo = isHistGeo,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Explanation & Funny Reaction
                AnimatedVisibility(visible = answered) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isRight) EmeraldGreenContainer else Color(0xFFFFF7ED))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val headline = if (isRight) {
                            MimoCoachEngine.quizCorrect(studentName, currentCombo, humorEnabled, currentIndex)
                        } else {
                            MimoCoachEngine.quizWrong(studentName, humorEnabled, currentIndex)
                        }
                        Text(
                            text = if (isRight) "🎉 $headline" else "😅 $headline",
                            color = if (isRight) EmeraldGreen else Color(0xFFC2410C),
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleSmall
                        )
                        MimoPaperMathText(
                            text = "💡 الشرح: ${q.explanation}",
                            color = SlateText,
                            mathColor = Color(0xFF0F2B66),
                            fontSize = 14.sp,
                            isHistGeo = isHistGeo
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                if (answered) {
                    Button(
                        onClick = {
                            if (currentIndex + 1 >= items.size) {
                                finished = true
                            } else {
                                currentIndex++
                                selectedOption = null
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("quiz_next_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                    ) {
                        Text(
                            text = if (currentIndex + 1 >= items.size) "عرض النتيجة النهائية 🏆" else "السؤال التالي ⬅",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            if (currentIndex + 1 >= items.size) finished = true else currentIndex++
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("تخطي هذا السؤال", color = MutedSlate, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizSummaryStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(value, color = color, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        Text(label, color = MutedSlate, style = MaterialTheme.typography.labelSmall)
    }
}

package com.example.ui.screens.mimo_teacher

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.teacher.BacMathCurriculum
import com.example.teacher.BacSubject
import com.example.teacher.MathExercise
import com.example.teacher.MathFormulaCard
import com.example.teacher.MathMascotMood
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedGoldContainer

@Composable
fun FormulaFlipCard(
    card: MathFormulaCard,
    isBookmarked: Boolean,
    accentColor: Color,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var flipped by remember(card.id) { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(durationMillis = 420),
        label = "formula_flip"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                flipped = !flipped
            }
            .testTag("formula_card_${card.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (rotation <= 90f) CardWhite else accentColor.copy(alpha = 0.08f)
        ),
        border = BorderStroke(1.dp, if (rotation <= 90f) DividerGray else accentColor.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (flipped) 3.dp else 1.dp)
    ) {
        if (rotation <= 90f) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = accentColor.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = card.category,
                            color = accentColor,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("bookmark_formula_${card.id}")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (isBookmarked) "إزالة من المفضلة" else "حفظ القانون",
                            tint = if (isBookmarked) VerifiedGold else MutedSlate
                        )
                    }
                }
                Text(
                    text = card.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = SlateText
                )
                val isHistGeoCard = remember(card.unitId) {
                    BacMathCurriculum.unitById(card.unitId)?.subject?.isNonMath == true
                }
                MimoNotebookFormulaCard(
                    formula = card.formula,
                    accentColor = accentColor,
                    isHistGeo = isHistGeoCard
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = MutedSlate, modifier = Modifier.size(16.dp))
                    Text(
                        text = "اضغط على البطاقة باش تقلبها وتشوف الحيلة الذكية!",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlate
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { rotationY = 180f }
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "💡 كيفاش تحفظها في ثانية؟",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor
                )
                MimoPaperMathText(
                    text = card.memoryTrick,
                    color = SlateText,
                    mathColor = accentColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    isHistGeo = remember(card.unitId) {
                        BacMathCurriculum.unitById(card.unitId)?.subject?.isNonMath == true
                    }
                )
                val isHistGeoBack = remember(card.unitId) {
                    BacMathCurriculum.unitById(card.unitId)?.subject?.isNonMath == true
                }
                MimoNotebookFormulaCard(
                    formula = card.formula,
                    accentColor = accentColor,
                    isHistGeo = isHistGeoBack,
                    compact = true
                )
            }
        }
    }
}

@Composable
fun FormulaVaultView(
    formulas: List<MathFormulaCard>,
    bookmarkedIds: Set<String>,
    accentColor: Color = RoyalBlue,
    onToggleBookmark: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = remember(formulas) {
        listOf("الكل", "المحفوظة") + formulas.map { it.category }.distinct()
    }
    var selectedCategory by remember(formulas) { mutableStateOf("الكل") }

    val filtered = remember(formulas, bookmarkedIds, selectedCategory) {
        when (selectedCategory) {
            "الكل" -> formulas
            "المحفوظة" -> formulas.filter { it.id in bookmarkedIds }
            else -> formulas.filter { it.category == selectedCategory }
        }
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(categories) { cat ->
                val active = cat == selectedCategory
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { selectedCategory = cat },
                    color = if (active) accentColor else CardWhite,
                    border = if (active) null else BorderStroke(1.dp, DividerGray),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (cat == "المحفوظة") "⭐ المحفوظة (${formulas.count { it.id in bookmarkedIds }})" else cat,
                        color = if (active) Color.White else SlateText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite)
            ) {
                Text(
                    text = "ما زال ما حفظتش قوانين هنا. اضغط على أيقونة الحفظ ⭐ في أي قانون باش ترجع له بسرعة ليلة الباك!",
                    color = MutedSlate,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(20.dp)
                )
            }
        } else {
            filtered.forEach { card ->
                FormulaFlipCard(
                    card = card,
                    isBookmarked = card.id in bookmarkedIds,
                    accentColor = accentColor,
                    onToggleBookmark = { onToggleBookmark(card.id) }
                )
            }
        }
    }
}

@Composable
fun ExerciseExpandableCard(
    exercise: MathExercise,
    isSolved: Boolean,
    humorEnabled: Boolean,
    accentColor: Color,
    onToggleSolved: () -> Unit,
    studentName: String = "بطل",
    modifier: Modifier = Modifier
) {
    var expanded by remember(exercise.id) { mutableStateOf(false) }
    var hintsShown by remember(exercise.id) { mutableIntStateOf(0) }
    var stepsShown by remember(exercise.id) { mutableIntStateOf(0) }
    var showScratchpad by remember(exercise.id) { mutableStateOf(false) }
    val isHistGeoEx = remember(exercise.unitId) {
        BacMathCurriculum.unitById(exercise.unitId)?.subject?.isNonMath == true
    }

    val diffColor = Color(exercise.difficulty.badgeColorHex)
    val haptic = LocalHapticFeedback.current

    if (showScratchpad) {
        MimoScratchpadDialog(
            studentName = studentName,
            pinnedTitle = exercise.title,
            pinnedFormula = exercise.formulaDisplay,
            onDismiss = { showScratchpad = false }
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("exercise_card_${exercise.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSolved) EmeraldGreenContainer.copy(alpha = 0.45f) else CardWhite
        ),
        border = BorderStroke(
            width = if (isSolved) 1.5.dp else 1.dp,
            color = if (isSolved) EmeraldGreen.copy(alpha = 0.6f) else DividerGray
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = diffColor.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = exercise.difficulty.labelAr,
                                color = diffColor,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            color = InputBackground,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "+${exercise.xpReward} XP",
                                color = VerifiedGold,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                    MimoPaperMathText(
                        text = exercise.title,
                        color = SlateText,
                        mathColor = accentColor,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        isHistGeo = isHistGeoEx
                    )
                    Text(
                        text = exercise.tag,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlate
                    )
                }

                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "طي التمرين" else "فتح التمرين",
                    tint = MutedSlate,
                    modifier = Modifier.size(28.dp)
                )
            }

            if (exercise.formulaDisplay.isNotBlank() && !expanded) {
                MimoNotebookFormulaCard(
                    formula = exercise.formulaDisplay,
                    accentColor = accentColor,
                    isHistGeo = isHistGeoEx,
                    compact = true
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider(color = DividerGray)
                    MimoPaperMathText(
                        text = exercise.statement,
                        color = SlateText,
                        mathColor = accentColor,
                        fontSize = 14.sp,
                        isHistGeo = isHistGeoEx
                    )
                    if (exercise.formulaDisplay.isNotBlank()) {
                        MimoNotebookFormulaCard(
                            formula = exercise.formulaDisplay,
                            accentColor = accentColor,
                            title = if (isHistGeoEx) "📌 إطار المنهجية" else "✍️ كما تُكتب في ورقة الامتحان",
                            isHistGeo = isHistGeoEx
                        )
                    }

                    // Sub-questions
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        exercise.subQuestions.forEachIndexed { idx, sq ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(accentColor.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        color = accentColor,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                MimoPaperMathText(
                                    text = sq,
                                    color = SlateText,
                                    mathColor = accentColor,
                                    fontSize = 14.sp,
                                    isHistGeo = isHistGeoEx,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Scratchpad button for Math exercises (write like on exam paper!)
                    if (!isHistGeoEx) {
                        OutlinedButton(
                            onClick = { showScratchpad = true },
                            modifier = Modifier.fillMaxWidth().height(46.dp).testTag("open_scratchpad_${exercise.id}"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, Color(0xFF0F2B66).copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "✏️ افتح مسودة الكراس وجرّب الحل بيدك!",
                                color = Color(0xFF0F2B66),
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    // Progressive hints & Step-by-step solution buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (exercise.hints.isNotEmpty() && hintsShown < exercise.hints.size) {
                            OutlinedButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    hintsShown++
                                },
                                modifier = Modifier.weight(1f).testTag("hint_btn_${exercise.id}"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp), tint = VerifiedGold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تلميح (${hintsShown}/${exercise.hints.size})", fontWeight = FontWeight.Bold)
                            }
                        }
                        val allStepsShown = stepsShown >= exercise.solutionSteps.size
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                stepsShown = if (allStepsShown) 0 else (stepsShown + 1)
                            },
                            modifier = Modifier.weight(1f).testTag("solution_btn_${exercise.id}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                        ) {
                            Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    allStepsShown -> "إخفاء الحل"
                                    stepsShown == 0 -> "أول خطوة من الحل"
                                    else -> "الخطوة التالية (${stepsShown}/${exercise.solutionSteps.size})"
                                },
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    if (stepsShown in 1 until exercise.solutionSteps.size) {
                        OutlinedButton(
                            onClick = { stepsShown = exercise.solutionSteps.size },
                            modifier = Modifier.fillMaxWidth().height(42.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("اعرض باقي الحل دفعة واحدة", color = accentColor, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    // Revealed hints with personalized MIMO reaction
                    if (hintsShown > 0) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(VerifiedGoldContainer)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("💡 ${MimoCoachEngine.hintReact(studentName)}", fontWeight = FontWeight.ExtraBold, color = SlateText, style = MaterialTheme.typography.labelMedium)
                            exercise.hints.take(hintsShown).forEachIndexed { idx, h ->
                                MimoPaperMathText(
                                    text = "• (${idx + 1}) $h",
                                    color = SlateText,
                                    mathColor = accentColor,
                                    fontSize = 12.5.sp,
                                    isHistGeo = isHistGeoEx
                                )
                            }
                        }
                    }

                    // Revealed step-by-step notebook solution
                    AnimatedVisibility(visible = stepsShown > 0) {
                        val allRevealed = stepsShown >= exercise.solutionSteps.size
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFFFFDF7))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MimoTeacherMascot(
                                    mood = if (allRevealed) MathMascotMood.CELEBRATING else MathMascotMood.HAPPY,
                                    size = 36.dp
                                )
                                Text(
                                    text = MimoCoachEngine.exerciseStepReact(studentName, stepsShown, exercise.solutionSteps.size),
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            exercise.solutionSteps.take(stepsShown).forEachIndexed { idx, step ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = CardWhite,
                                    border = BorderStroke(1.dp, DividerGray),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = "${idx + 1})",
                                            color = accentColor,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.5.sp
                                        )
                                        MimoPaperMathText(
                                            text = step,
                                            color = SlateText,
                                            mathColor = Color(0xFF0F2B66),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            isHistGeo = isHistGeoEx,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                            if (allRevealed) {
                                Surface(
                                    color = EmeraldGreenContainer,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    MimoPaperMathText(
                                        text = "✅ الخلاصة: ${exercise.finalAnswer}",
                                        color = EmeraldGreen,
                                        mathColor = EmeraldGreen,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        isHistGeo = isHistGeoEx,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                if (humorEnabled && exercise.funnyEncouragement.isNotBlank()) {
                                    MimoPaperMathText(
                                        text = "😄 ${exercise.funnyEncouragement}",
                                        color = MutedSlate,
                                        mathColor = accentColor,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        isHistGeo = isHistGeoEx
                                    )
                                }
                            }
                        }
                    }

                    // Solved toggle button
                    OutlinedButton(
                        onClick = onToggleSolved,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("solve_toggle_${exercise.id}"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, if (isSolved) EmeraldGreen else DividerGray)
                    ) {
                        Icon(
                            imageVector = if (isSolved) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isSolved) EmeraldGreen else MutedSlate,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isSolved) "تم الحل بنجاح! (كسبت +${exercise.xpReward} XP)" else "علّمه كمُحلول واكسب +${exercise.xpReward} XP",
                            color = if (isSolved) EmeraldGreen else SlateText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

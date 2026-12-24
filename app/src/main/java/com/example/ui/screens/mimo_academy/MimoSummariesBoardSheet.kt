package com.example.ui.screens.mimo_academy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.teacher.BacFullSuggestedExam
import com.example.teacher.BacMathCurriculum
import com.example.teacher.BacStream
import com.example.teacher.BacSubject
import com.example.teacher.MathUnit
import com.example.teacher.MimoTeacherProgressManager
import com.example.teacher.MimoTeacherProgress
import com.example.ui.theme.AcademyNavy
import com.example.ui.theme.AcademyTeal
import com.example.ui.theme.AcademyTealContainer
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.CardWhite
import com.example.ui.theme.MimoHighlighterGold
import com.example.ui.theme.MimoInkBorder
import com.example.ui.theme.MimoTintAmber
import com.example.ui.theme.MimoTintCyan
import com.example.ui.theme.MimoTintLavender
import com.example.ui.theme.MimoTintMint
import com.example.ui.theme.MimoTintRose
import com.example.ui.theme.MimoTintSky
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.TajawalFontFamily

fun mimoPastelTintForIndex(index: Int): Color {
    val palette = listOf(MimoTintSky, MimoTintMint, MimoTintAmber, MimoTintLavender, MimoTintCyan, MimoTintRose)
    return palette[index % palette.size]
}

/**
 * Modal drawer displaying a subject's organized Units & Summaries by Term.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MimoSubjectSummariesSheet(
    subject: BacSubject,
    stream: BacStream,
    progress: MimoTeacherProgress,
    onOpenUnit: (MathUnit) -> Unit,
    onOpenFullSubject: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val units = remember(subject, stream) { BacMathCurriculum.unitsFor(subject, stream) }
    var termFilter by remember(subject) { mutableIntStateOf(0) } // 0=All, 1=T1, 2=T2, 3=T3
    val accent = Color(subject.accentHex)

    val filteredUnits = remember(units, termFilter) {
        if (termFilter == 0 || units.size <= 3) units
        else {
            val chunkSize = ((units.size + 2) / 3).coerceAtLeast(1)
            val start = (termFilter - 1) * chunkSize
            val end = (start + chunkSize).coerceAtMost(units.size)
            if (start < units.size) units.subList(start, end) else emptyList()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 580.dp)
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accent.copy(alpha = 0.14f))
                            .border(1.5.dp, MimoInkBorder, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(subject.emoji, fontSize = 22.sp)
                    }
                    Column {
                        Text(
                            text = "ملخصات ${subject.labelAr}",
                            color = AcademyNavy,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "${units.size} وحدة • معامل ${stream.coefficientFor(subject)}",
                            color = MutedSlate,
                            fontFamily = TajawalFontFamily,
                            fontSize = 12.sp
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = AcademyNavy)
                }
            }

            if (units.size > 3) {
                val terms = listOf("الكل", "الفصل 1", "الفصل 2", "الفصل 3")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(terms) { idx, label ->
                        val selected = idx == termFilter
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable { termFilter = idx },
                            shape = RoundedCornerShape(50),
                            color = if (selected) accent else Color(0xFFF1F5F9),
                            border = BorderStroke(1.2.dp, if (selected) MimoInkBorder else Color.Transparent)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) Color.White else AcademyNavy,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(filteredUnits, key = { _, u -> u.id }) { idx, unit ->
                    val pct = MimoTeacherProgressManager.unitCompletionPercent(unit, stream, progress)
                    val lessonCount = unit.lessonsFor(stream).size
                    MimoTactileCard(
                        containerColor = if (pct >= 100) MimoTintMint else CardWhite,
                        borderColor = if (pct >= 100) AcademyTeal else MimoInkBorder.copy(alpha = 0.7f),
                        borderWidth = 1.3.dp,
                        cornerRadius = 16.dp,
                        shadowOffset = 2.5.dp,
                        onClick = {
                            onDismiss()
                            onOpenUnit(unit)
                        },
                        testTag = "sheet_unit_${unit.id}"
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.14f))
                                    .border(1.2.dp, accent, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    color = accent,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = unit.shortTitle.ifBlank { unit.title },
                                    color = AcademyNavy,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$lessonCount ملخص ودرس • إتقان $pct%",
                                    color = MutedSlate,
                                    fontFamily = TajawalFontFamily,
                                    fontSize = 11.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (pct >= 100) AcademyTeal else accent)
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (pct >= 100) "راجع" else "اقرأه",
                                    color = Color.White,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            MimoTactileButton(
                text = "فتح ملف ${subject.shortLabelAr} الكامل (التمارين + المواضيع) ◀",
                onClick = {
                    onDismiss()
                    onOpenFullSubject()
                },
                containerColor = accent,
                ledgeColor = AcademyNavy,
                fontSize = 13.sp
            )
        }
    }
}

/**
 * Organized /20 BAC Exam Bank pane with List/Grid toggle, subject filter chips, and progress bar.
 */
@Composable
fun MimoExamBankPane(
    stream: BacStream,
    subjects: List<BacSubject>,
    allExams: List<BacFullSuggestedExam>,
    onOpenExamPaper: (BacFullSuggestedExam) -> Unit
) {
    var selectedFilter by remember(stream) { mutableStateOf<BacSubject?>(null) }
    var isGridMode by remember { mutableStateOf(false) }

    val filtered = remember(allExams, selectedFilter) {
        if (selectedFilter == null) allExams else allExams.filter { it.subject == selectedFilter }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Progress + List/Grid toggle header
        MimoTactileCard(
            containerColor = CardWhite,
            borderColor = MimoInkBorder,
            cornerRadius = 18.dp,
            shadowOffset = 3.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "بنك مواضيع ${stream.labelAr} (${filtered.size})",
                        color = AcademyNavy,
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "مواضيع مقترحة ورسمية مع التصحيح النموذجي",
                        color = MutedSlate,
                        fontFamily = TajawalFontFamily,
                        fontSize = 11.sp
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFEEF2F8))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = { isGridMode = false },
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (!isGridMode) CardWhite else Color.Transparent)
                    ) {
                        Icon(
                            Icons.Rounded.ViewList,
                            contentDescription = "عرض القائمة",
                            tint = if (!isGridMode) RoyalBlue else MutedSlate
                        )
                    }
                    IconButton(
                        onClick = { isGridMode = true },
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (isGridMode) CardWhite else Color.Transparent)
                    ) {
                        Icon(
                            Icons.Rounded.GridView,
                            contentDescription = "عرض الجدول",
                            tint = if (isGridMode) RoyalBlue else MutedSlate
                        )
                    }
                }
            }
        }

        // Subject filter chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                val active = selectedFilter == null
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable { selectedFilter = null },
                    shape = RoundedCornerShape(50),
                    color = if (active) RoyalBlue else CardWhite,
                    border = BorderStroke(1.3.dp, if (active) MimoInkBorder else Color(0xFFCBD5E1))
                ) {
                    Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "الكل (${allExams.size})",
                            color = if (active) Color.White else AcademyNavy,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
            items(subjects, key = { it.name }) { subj ->
                val active = selectedFilter == subj
                val accent = Color(subj.accentHex)
                val cnt = allExams.count { it.subject == subj }
                if (cnt > 0) {
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedFilter = if (active) null else subj },
                        shape = RoundedCornerShape(50),
                        color = if (active) accent else CardWhite,
                        border = BorderStroke(1.3.dp, if (active) MimoInkBorder else accent.copy(alpha = 0.45f))
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = "${subj.emoji} ${subj.shortLabelAr} ($cnt)",
                                color = if (active) Color.White else AcademyNavy,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            AcademyEmptyStateCard(
                title = "لا توجد مواضيع مطابقة",
                message = "جرّب اختيار مادة أخرى أو عرض الكل."
            )
        } else if (isGridMode) {
            val rows = remember(filtered) { filtered.chunked(2) }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEachIndexed { colIdx, exam ->
                            val accent = Color(exam.subject.accentHex)
                            MimoTactileCard(
                                modifier = Modifier.weight(1f),
                                containerColor = mimoPastelTintForIndex(colIdx + exam.subject.ordinal),
                                borderColor = MimoInkBorder,
                                cornerRadius = 16.dp,
                                shadowOffset = 3.dp,
                                onClick = { onOpenExamPaper(exam) },
                                testTag = "exam_grid_${exam.id}"
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(exam.subject.emoji, fontSize = 18.sp)
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(MimoHighlighterGold)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = exam.durationLabel,
                                                color = AcademyNavy,
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.5.sp
                                            )
                                        }
                                    }
                                    Text(
                                        text = exam.title,
                                        color = AcademyNavy,
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        lineHeight = 16.sp
                                    )
                                    Text(
                                        text = "موضوع وتصحيح ◀",
                                        color = accent,
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Box(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                filtered.forEach { exam ->
                    val accent = Color(exam.subject.accentHex)
                    MimoTactileCard(
                        containerColor = CardWhite,
                        borderColor = MimoInkBorder.copy(alpha = 0.85f),
                        cornerRadius = 16.dp,
                        shadowOffset = 3.dp,
                        onClick = { onOpenExamPaper(exam) },
                        testTag = "exam_list_${exam.id}"
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(11.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(accent.copy(alpha = 0.14f))
                                    .border(1.3.dp, accent, RoundedCornerShape(13.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Assignment, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = exam.title,
                                    color = AcademyNavy,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${exam.subject.shortLabelAr} • ${exam.durationLabel} • مع سلم التنقيط /20",
                                    color = MutedSlate,
                                    fontFamily = TajawalFontFamily,
                                    fontSize = 11.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(RoyalBlueContainer)
                                    .padding(horizontal = 9.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "افتح",
                                    color = RoyalBlue,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

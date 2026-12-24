package com.example.ui.screens.mimo_academy

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import com.example.teacher.BacMathOfficialExams
import com.example.teacher.BacStream
import com.example.teacher.BacSubject
import com.example.teacher.MathMascotMood
import com.example.teacher.MathUnit
import com.example.teacher.MimoTeacherProgressManager
import com.example.ui.screens.mimo_teacher.MimoTeacherMascot
import com.example.ui.theme.AcademyNavy
import com.example.ui.theme.AcademyTeal
import com.example.ui.theme.AcademyTealContainer
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.MimoHighlighterGold
import com.example.ui.theme.MimoInkBorder
import com.example.ui.theme.MimoTintMint
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.TajawalFontFamily
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedGoldContainer

@Composable
fun MimoAcademySubjectsScreen(
    onOpenUnit: (MathUnit) -> Unit,
    onOpenExamPaper: (BacFullSuggestedExam) -> Unit,
    onEditStream: () -> Unit,
    initialSubject: BacSubject? = null,
    onInitialSubjectConsumed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val progress by MimoTeacherProgressManager.progress.collectAsState()
    val stream = progress.selectedStream
    val officialSubjects = remember(stream) { officialSubjectsSorted(stream) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedSubject by remember(stream) { mutableStateOf<BacSubject?>(null) }
    var sheetSubject by remember(stream) { mutableStateOf<BacSubject?>(null) }
    var viewTab by remember { mutableIntStateOf(0) } // 0=لوحة الملخصات, 1=كل المواد, 2=بنك الباك

    LaunchedEffect(initialSubject, officialSubjects) {
        if (initialSubject != null) {
            if (initialSubject in officialSubjects) {
                selectedSubject = initialSubject
            }
            onInitialSubjectConsumed()
        }
    }

    val activeSubject = selectedSubject
    if (activeSubject != null) {
        MimoSubjectDetailScreen(
            subject = activeSubject,
            stream = stream,
            onBack = { selectedSubject = null },
            onOpenUnit = onOpenUnit,
            onOpenExamPaper = onOpenExamPaper
        )
        return
    }

    val matchingUnits = remember(searchQuery, stream, officialSubjects) {
        val q = searchQuery.trim()
        if (q.isBlank()) emptyList()
        else officialSubjects.flatMap { subj ->
            BacMathCurriculum.unitsFor(subj, stream).filter { u ->
                u.title.contains(q, ignoreCase = true) ||
                    u.shortTitle.contains(q, ignoreCase = true) ||
                    u.lessonsFor(stream).any { it.title.contains(q, ignoreCase = true) }
            }
        }
    }

    val allStreamExams = remember(officialSubjects, stream) {
        officialSubjects.flatMap { BacMathOfficialExams.fullExamsFor(it, stream) }
    }

    MimoTactileBackground(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("academy_subjects_list"),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header with highlighted title & edit stream pill
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        MimoHighlightedTitle(
                            text = "مكتبة ${stream.labelAr}",
                            highlightColor = MimoHighlighterGold,
                            fontSize = 18.sp,
                            tiltDegrees = -1.2f
                        )
                        Text(
                            text = "${officialSubjects.size} مادة رسمية • مرتبة حسب المعامل",
                            color = MutedSlate,
                            fontFamily = TajawalFontFamily,
                            fontSize = 12.sp
                        )
                    }
                    MimoTactileCard(
                        containerColor = RoyalBlueContainer,
                        borderColor = RoyalBlue,
                        cornerRadius = 50.dp,
                        shadowOffset = 2.5.dp,
                        onClick = onEditStream,
                        testTag = "subjects_change_stream_btn"
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(16.dp))
                            Text(
                                text = "الشعبة",
                                color = RoyalBlue,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Segmented Tabs: لوحة الملخصات | كل المواد | بنك الباك
            item {
                AcademySegmentedBar(
                    options = listOf("لوحة الملخصات", "كل المواد", "بنك الباك (${allStreamExams.size})"),
                    selectedIndex = viewTab,
                    onSelect = { viewTab = it },
                    activeColor = RoyalBlue,
                    tagPrefix = "subjects_mode_tab"
                )
            }

            // Tactile Search Input (shown on Summaries Board & All Subjects)
            if (viewTab != 2) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = "ابحث عن درس أو وحدة داخل ${stream.labelAr}...",
                                fontFamily = TajawalFontFamily,
                                fontSize = 13.sp,
                                color = MutedSlate
                            )
                        },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = RoyalBlue) },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "مسح", tint = MutedSlate)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MimoInkBorder,
                            unfocusedBorderColor = MimoInkBorder.copy(alpha = 0.45f),
                            focusedContainerColor = CardWhite,
                            unfocusedContainerColor = CardWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("subjects_search_input")
                    )
                }
            }

            // If searching, show matching units directly
            if (searchQuery.isNotBlank() && viewTab != 2) {
                if (matchingUnits.isEmpty()) {
                    item {
                        AcademyEmptyStateCard(
                            title = "لا توجد نتائج مطابقة",
                            message = "جرّب كلمة بحث أخرى مثل: الدوال، البروتين، الثورة، المتتاليات."
                        )
                    }
                } else {
                    items(matchingUnits, key = { it.id }) { u ->
                        val accent = Color(u.subject.accentHex)
                        val pct = MimoTeacherProgressManager.unitCompletionPercent(u, stream, progress)
                        MimoTactileCard(
                            containerColor = CardWhite,
                            borderColor = MimoInkBorder,
                            cornerRadius = 16.dp,
                            shadowOffset = 3.dp,
                            onClick = { onOpenUnit(u) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(u.subject.emoji, fontSize = 22.sp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(u.title, color = AcademyNavy, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                    Text("${u.subject.shortLabelAr} • إتقان $pct%", color = MutedSlate, fontFamily = TajawalFontFamily, fontSize = 11.5.sp)
                                }
                                Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = accent)
                            }
                        }
                    }
                }
            } else {
                when (viewTab) {
                    // Tab 0: Pinned Tactile Summaries Board (2-column cards with colored pin dot & gentle tilt!)
                    0 -> {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MimoTeacherMascot(mood = MathMascotMood.HAPPY, size = 44.dp)
                                MimoSpeechBubble(
                                    text = "ملخصات الدروس — ورقة بورقة",
                                    subText = "اضغط على أي مادة لتفتح كل وحداتها مرتّبة بالفصل",
                                    accentColor = AcademyTeal,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        val pairs = officialSubjects.chunked(2)
                        itemsIndexed(pairs) { rowIdx, pair ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEachIndexed { colIdx, subj ->
                                    val globalIdx = rowIdx * 2 + colIdx
                                    val coeff = stream.coefficientFor(subj)
                                    val units = remember(subj, stream) { BacMathCurriculum.unitsFor(subj, stream) }
                                    val totalLessons = remember(units, stream) { units.sumOf { it.lessonsFor(stream).size } }
                                    val pct = remember(units, stream, progress) {
                                        if (units.isEmpty()) 0
                                        else units.sumOf { MimoTeacherProgressManager.unitCompletionPercent(it, stream, progress) } / units.size
                                    }
                                    val accent = Color(subj.accentHex)
                                    val tilt = if (globalIdx % 2 == 0) -1.2f else 1.2f

                                    MimoTactileCard(
                                        modifier = Modifier.weight(1f),
                                        containerColor = mimoPastelTintForIndex(globalIdx),
                                        borderColor = MimoInkBorder,
                                        shadowColor = accent.copy(alpha = 0.25f),
                                        cornerRadius = 20.dp,
                                        shadowOffset = 4.dp,
                                        tiltDegrees = tilt,
                                        showPinColor = accent,
                                        onClick = { sheetSubject = subj },
                                        testTag = "board_subject_${subj.name}"
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 12.dp),
                                            verticalArrangement = Arrangement.spacedBy(7.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(CardWhite)
                                                        .border(1.3.dp, accent, RoundedCornerShape(12.dp)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(subj.emoji, fontSize = 20.sp)
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(MimoHighlighterGold)
                                                        .border(1.dp, MimoInkBorder.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = "×$coeff",
                                                        color = AcademyNavy,
                                                        fontFamily = CairoFontFamily,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 11.sp
                                                    )
                                                }
                                            }
                                            Text(
                                                text = subj.labelAr,
                                                color = AcademyNavy,
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "$totalLessons ملخص واجد",
                                                color = accent,
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                            LinearProgressIndicator(
                                                progress = { (pct / 100f).coerceIn(0f, 1f) },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(5.dp)
                                                    .clip(RoundedCornerShape(4.dp)),
                                                color = accent,
                                                trackColor = CardWhite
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

                    // Tab 1: Detailed Subject Cards list
                    1 -> {
                        items(officialSubjects, key = { it.name }) { subj ->
                            val coeff = stream.coefficientFor(subj)
                            val units = remember(subj, stream) { BacMathCurriculum.unitsFor(subj, stream) }
                            val totalLessons = remember(units, stream) { units.sumOf { it.lessonsFor(stream).size } }
                            val totalExercises = remember(units, stream) { units.sumOf { it.exercisesFor(stream).size } }
                            val totalQuizzes = remember(units, stream) { units.sumOf { it.quizzesFor(stream).size } }
                            val totalExams = remember(subj, stream) { BacMathOfficialExams.fullExamsFor(subj, stream).size }
                            val pct = remember(units, stream, progress) {
                                if (units.isEmpty()) 0
                                else units.sumOf { MimoTeacherProgressManager.unitCompletionPercent(it, stream, progress) } / units.size
                            }
                            val accent = Color(subj.accentHex)

                            MimoTactileCard(
                                containerColor = CardWhite,
                                borderColor = MimoInkBorder,
                                cornerRadius = 20.dp,
                                shadowOffset = 3.5.dp,
                                onClick = { selectedSubject = subj },
                                testTag = "subject_card_${subj.name}"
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
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(accent.copy(alpha = 0.14f))
                                            .border(1.5.dp, accent, RoundedCornerShape(16.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(subj.emoji, fontSize = 26.sp)
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = subj.labelAr,
                                                color = AcademyNavy,
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 15.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            AcademyPillBadge(
                                                text = "معامل $coeff",
                                                backgroundColor = if (coeff >= 5) VerifiedGoldContainer else RoyalBlueContainer,
                                                contentColor = if (coeff >= 5) VerifiedGold else RoyalBlue
                                            )
                                        }
                                        Text(
                                            text = "${units.size} وحدات • $totalLessons درس • $totalExercises تمرين • $totalQuizzes كويز • $totalExams موضوع",
                                            color = MutedSlate,
                                            fontFamily = TajawalFontFamily,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        LinearProgressIndicator(
                                            progress = { (pct / 100f).coerceIn(0f, 1f) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(4.dp)),
                                            color = accent,
                                            trackColor = Color(0xFFE2E8F0)
                                        )
                                    }
                                    MasteryRing(
                                        percent = pct,
                                        size = 46.dp,
                                        strokeWidth = 4.5.dp,
                                        activeColor = accent,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    // Tab 2: Organized Exam Bank
                    2 -> {
                        item {
                            MimoExamBankPane(
                                stream = stream,
                                subjects = officialSubjects,
                                allExams = allStreamExams,
                                onOpenExamPaper = onOpenExamPaper
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal Sheet when tapping a subject card on the Summaries Board
    sheetSubject?.let { subj ->
        MimoSubjectSummariesSheet(
            subject = subj,
            stream = stream,
            progress = progress,
            onOpenUnit = onOpenUnit,
            onOpenFullSubject = { selectedSubject = subj },
            onDismiss = { sheetSubject = null }
        )
    }
}

@Composable
fun MimoSubjectDetailScreen(
    subject: BacSubject,
    stream: BacStream,
    onBack: () -> Unit,
    onOpenUnit: (MathUnit) -> Unit,
    onOpenExamPaper: (BacFullSuggestedExam) -> Unit
) {
    BackHandler(onBack = onBack)
    val progress by MimoTeacherProgressManager.progress.collectAsState()
    val units = remember(subject, stream) { BacMathCurriculum.unitsFor(subject, stream) }
    val exams = remember(subject, stream) { BacMathOfficialExams.fullExamsFor(subject, stream) }
    val accent = Color(subject.accentHex)
    val coeff = stream.coefficientFor(subject)
    val totalPct = remember(units, stream, progress) {
        if (units.isEmpty()) 0
        else units.sumOf { MimoTeacherProgressManager.unitCompletionPercent(it, stream, progress) } / units.size
    }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardWhite)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("subject_detail_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = AcademyNavy)
                }
                Text(subject.emoji, fontSize = 22.sp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = subject.labelAr,
                        color = AcademyNavy,
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${stream.labelAr} • معامل $coeff",
                        color = MutedSlate,
                        fontFamily = TajawalFontFamily,
                        fontSize = 11.5.sp
                    )
                }
                MasteryRing(
                    percent = totalPct,
                    size = 44.dp,
                    strokeWidth = 4.dp,
                    activeColor = accent,
                    fontSize = 10.5.sp
                )
            }
        }
    ) { innerPadding ->
        MimoTactileBackground(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    MimoTactileCard(
                        containerColor = accent.copy(alpha = 0.12f),
                        borderColor = accent,
                        cornerRadius = 20.dp,
                        shadowOffset = 3.5.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MimoTeacherMascot(mood = MathMascotMood.HAPPY, size = 56.dp)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "خطة التفوق في ${subject.shortLabelAr}",
                                    color = AcademyNavy,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.5.sp
                                )
                                Text(
                                    text = "${units.size} محطة مرتّبة • ${exams.size} موضوع بكالوريا مقترح مع التصحيح",
                                    color = MutedSlate,
                                    fontFamily = TajawalFontFamily,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                item {
                    MimoHighlightedTitle(
                        text = "الوحدات والدروس (${units.size})",
                        highlightColor = MimoHighlighterGold,
                        fontSize = 14.sp,
                        tiltDegrees = 0f
                    )
                }

                itemsIndexed(units, key = { _, u -> u.id }) { idx, unit ->
                    val pct = MimoTeacherProgressManager.unitCompletionPercent(unit, stream, progress)
                    val lessons = unit.lessonsFor(stream).size
                    val exercises = unit.exercisesFor(stream).size
                    val quizzes = unit.quizzesFor(stream).size
                    val isDone = pct >= 100

                    MimoTactileCard(
                        containerColor = if (isDone) MimoTintMint else CardWhite,
                        borderColor = if (isDone) AcademyTeal else MimoInkBorder,
                        cornerRadius = 18.dp,
                        shadowOffset = 3.dp,
                        onClick = { onOpenUnit(unit) },
                        testTag = "unit_card_${unit.id}"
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
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(if (isDone) AcademyTeal else accent)
                                    .border(1.6.dp, MimoInkBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isDone) "✓" else "${idx + 1}",
                                    color = Color.White,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = unit.title,
                                    color = AcademyNavy,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$lessons درس • $exercises تمرين • $quizzes كويز",
                                    color = MutedSlate,
                                    fontFamily = TajawalFontFamily,
                                    fontSize = 11.5.sp
                                )
                                LinearProgressIndicator(
                                    progress = { (pct / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = if (isDone) AcademyTeal else accent,
                                    trackColor = Color(0xFFE2E8F0)
                                )
                            }
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = accent)
                        }
                    }
                }

                if (exams.isNotEmpty()) {
                    item {
                        MimoHighlightedTitle(
                            text = "مواضيع البكالوريا المقترحة (${exams.size})",
                            highlightColor = AcademyTealContainer,
                            fontSize = 14.sp,
                            tiltDegrees = 0f
                        )
                    }
                    items(exams, key = { it.id }) { exam ->
                        MimoTactileCard(
                            containerColor = CardWhite,
                            borderColor = MimoInkBorder,
                            cornerRadius = 16.dp,
                            shadowOffset = 3.dp,
                            onClick = { onOpenExamPaper(exam) },
                            testTag = "subject_exam_${exam.id}"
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
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(DangerRedContainer)
                                        .border(1.2.dp, DangerRed, RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Assignment, contentDescription = null, tint = DangerRed)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = exam.title,
                                        color = AcademyNavy,
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp
                                    )
                                    Text(
                                        text = "المدة: ${exam.durationLabel} • مع الحل والتنقيط /20",
                                        color = MutedSlate,
                                        fontFamily = TajawalFontFamily,
                                        fontSize = 11.5.sp
                                    )
                                }
                                Icon(Icons.Rounded.Quiz, contentDescription = null, tint = accent)
                            }
                        }
                    }
                }
            }
        }
    }
}

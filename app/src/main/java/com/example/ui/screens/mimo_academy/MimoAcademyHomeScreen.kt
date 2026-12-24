package com.example.ui.screens.mimo_academy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AlgerianData
import com.example.teacher.BacMathCurriculum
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
import com.example.ui.theme.MimoHighlighterGold
import com.example.ui.theme.MimoInkBorder
import com.example.ui.theme.MimoShadowInk
import com.example.ui.theme.MimoTintAmber
import com.example.ui.theme.MimoTintMint
import com.example.ui.theme.MimoTintSky
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.TajawalFontFamily
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedGoldContainer
import kotlinx.coroutines.launch

@Composable
fun MimoAcademyHomeScreen(
    studentName: String,
    unreadNotificationsCount: Int,
    onOpenSubjectsTab: () -> Unit,
    onOpenSubject: (BacSubject) -> Unit,
    onOpenToolsTab: () -> Unit,
    onOpenCommunityTab: () -> Unit,
    onOpenUnit: (MathUnit) -> Unit,
    onOpenGpaCalculator: () -> Unit,
    onOpenStudyFocus: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenNotifications: () -> Unit,
    onEditSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress by MimoTeacherProgressManager.progress.collectAsState()
    val stream = progress.selectedStream
    val officialSubjects = remember(stream) { officialSubjectsSorted(stream) }
    var selectedSubject by remember(stream) {
        mutableStateOf(officialSubjects.firstOrNull() ?: BacSubject.MATH)
    }
    if (selectedSubject !in officialSubjects && officialSubjects.isNotEmpty()) {
        selectedSubject = officialSubjects.first()
    }

    val subjectUnits = remember(selectedSubject, stream) {
        BacMathCurriculum.unitsFor(selectedSubject, stream)
    }
    val allStreamUnits = remember(officialSubjects, stream) {
        officialSubjects.flatMap { BacMathCurriculum.unitsFor(it, stream) }
    }
    val activeStationIndex = remember(subjectUnits, stream, progress) {
        val idx = subjectUnits.indexOfFirst {
            MimoTeacherProgressManager.unitCompletionPercent(it, stream, progress) < 100
        }
        if (idx >= 0) idx else 0
    }
    val overallPct = remember(allStreamUnits, stream, progress) {
        if (allStreamUnits.isEmpty()) 0
        else allStreamUnits.sumOf { MimoTeacherProgressManager.unitCompletionPercent(it, stream, progress) } / allStreamUnits.size
    }
    val subjectPct = remember(subjectUnits, stream, progress) {
        if (subjectUnits.isEmpty()) 0
        else subjectUnits.sumOf { MimoTeacherProgressManager.unitCompletionPercent(it, stream, progress) } / subjectUnits.size
    }
    val wilayaName = remember(progress.homeWilayaCode) {
        AlgerianData.wilayas.firstOrNull { it.code == progress.homeWilayaCode }?.nameAr ?: "الجزائر"
    }
    val displayName = remember(progress.studentNickname, studentName) {
        progress.studentNickname.ifBlank {
            studentName.trim().split(" ").firstOrNull().orEmpty().ifBlank { "بطل الباك" }
        }
    }
    val daysLeft = remember { academyDaysUntilBac() }
    val dateLabel = remember { academyArabicDate() }
    val subjectAccent = Color(selectedSubject.accentHex)

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    MimoTactileBackground(modifier = modifier) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("academy_home_list"),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Slim tactile MIMO DZ brand bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(RoyalBlue)
                                .border(1.6.dp, MimoInkBorder, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "M",
                                color = Color.White,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp
                            )
                        }
                        Column {
                            Text(
                                text = "أكاديمية MIMO DZ",
                                color = AcademyNavy,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.5.sp,
                                lineHeight = 18.sp
                            )
                            Text(
                                text = dateLabel,
                                color = MutedSlate,
                                fontFamily = TajawalFontFamily,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenSearch,
                            modifier = Modifier.testTag("home_search_btn")
                        ) {
                            Icon(Icons.Outlined.Search, contentDescription = "بحث", tint = AcademyNavy)
                        }
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("home_notifications_btn")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotificationsCount > 0) {
                                        Badge(containerColor = DangerRed) {
                                            Text(
                                                if (unreadNotificationsCount > 9) "9+" else "$unreadNotificationsCount",
                                                color = Color.White,
                                                fontSize = 9.sp
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Outlined.Notifications, contentDescription = "الإشعارات", tint = AcademyNavy)
                            }
                        }
                    }
                }
            }

            // 2. Compact Personal Status + Mascot Welcome Card
            item {
                MimoTactileCard(
                    containerColor = CardWhite,
                    borderColor = MimoInkBorder,
                    cornerRadius = 22.dp,
                    shadowOffset = 4.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MimoTeacherMascot(
                                mood = if (progress.streakDays > 0) MathMascotMood.CELEBRATING else MathMascotMood.HAPPY,
                                size = 62.dp
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "أهلاً يا $displayName!",
                                        color = AcademyNavy,
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable(onClick = onEditSetup)
                                        .testTag("home_edit_stream_pill"),
                                    shape = RoundedCornerShape(50),
                                    color = RoyalBlueContainer,
                                    border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.35f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(stream.emoji, fontSize = 12.sp)
                                        Text(
                                            text = "${stream.labelAr} • $wilayaName",
                                            color = RoyalBlue,
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Icon(
                                            Icons.Rounded.Tune,
                                            contentDescription = "تعديل الشعبة والولاية",
                                            tint = RoyalBlue,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                            // Compact Days-Left Badge
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MimoHighlighterGold)
                                    .border(1.4.dp, MimoInkBorder, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "$daysLeft",
                                    color = AcademyNavy,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    lineHeight = 19.sp
                                )
                                Text(
                                    text = "يوم للباك",
                                    color = AcademyNavy,
                                    fontFamily = TajawalFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp
                                )
                            }
                        }

                        // Compact stats pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HomeMiniStatPill(
                                value = "${progress.streakDays}",
                                label = "سلسلة 🔥",
                                bg = MimoTintAmber,
                                accent = VerifiedGold,
                                modifier = Modifier.weight(1f)
                            )
                            HomeMiniStatPill(
                                value = "${progress.xp}",
                                label = "نقطة XP",
                                bg = MimoTintSky,
                                accent = RoyalBlue,
                                modifier = Modifier.weight(1f)
                            )
                            HomeMiniStatPill(
                                value = "$overallPct%",
                                label = "إتقانك العام",
                                bg = MimoTintMint,
                                accent = AcademyTeal,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 3. Color-coded Horizontal Subject Strip (1-tap journey switching!)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "اختر خريطة المادة",
                            color = AcademyNavy,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp
                        )
                        Text(
                            text = "كل المواد ◀",
                            color = RoyalBlue,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenSubjectsTab)
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(officialSubjects, key = { it.name }) { subj ->
                            val selected = subj == selectedSubject
                            val accent = Color(subj.accentHex)
                            val coeff = stream.coefficientFor(subj)
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .padding(bottom = if (selected) 3.dp else 1.dp)
                                    .testTag("home_subject_tab_${subj.name}")
                            ) {
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .offset(y = 3.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(MimoInkBorder)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) accent else CardWhite,
                                    border = BorderStroke(
                                        width = if (selected) 1.6.dp else 1.2.dp,
                                        color = if (selected) MimoInkBorder else accent.copy(alpha = 0.4f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .clickable { selectedSubject = subj }
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(subj.emoji, fontSize = 14.sp)
                                        Text(
                                            text = subj.shortLabelAr,
                                            color = if (selected) Color.White else AcademyNavy,
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            maxLines = 1
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    if (selected) Color.White.copy(alpha = 0.25f)
                                                    else accent.copy(alpha = 0.14f)
                                                )
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = "×$coeff",
                                                color = if (selected) Color.White else accent,
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Active Subject Journey Banner
            item {
                MimoTactileCard(
                    containerColor = subjectAccent.copy(alpha = 0.10f),
                    borderColor = subjectAccent,
                    shadowColor = subjectAccent.copy(alpha = 0.28f),
                    cornerRadius = 18.dp,
                    shadowOffset = 3.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MasteryRing(
                            percent = subjectPct,
                            size = 54.dp,
                            strokeWidth = 5.dp,
                            activeColor = subjectAccent,
                            trackColor = Color.White,
                            fontSize = 12.sp
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "رحلة ${selectedSubject.labelAr}",
                                color = AcademyNavy,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.5.sp
                            )
                            Text(
                                text = "${subjectUnits.size} محطة • معامل ${stream.coefficientFor(selectedSubject)} • اضغط على أي محطة للدخول",
                                color = MutedSlate,
                                fontFamily = TajawalFontFamily,
                                fontSize = 11.5.sp
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenSubject(selectedSubject) },
                            shape = RoundedCornerShape(12.dp),
                            color = CardWhite,
                            border = BorderStroke(1.2.dp, subjectAccent)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "الملف",
                                    color = subjectAccent,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // 5. Winding S-Curve Station Journey Map
            if (subjectUnits.isEmpty()) {
                item {
                    AcademyEmptyStateCard(
                        title = "لا توجد محطات في هذه المادة حالياً",
                        message = "تصفّح باقي مواد شعبتك من تبويب المواد."
                    )
                }
            } else {
                itemsIndexed(subjectUnits, key = { _, u -> u.id }) { idx, unit ->
                    val pct = MimoTeacherProgressManager.unitCompletionPercent(unit, stream, progress)
                    val isCurrent = idx == activeStationIndex && pct < 100
                    val isCompleted = pct >= 100
                    val isLast = idx == subjectUnits.lastIndex
                    val alignRight = idx % 2 == 0
                    val nextAlignRight = (idx + 1) % 2 == 0

                    JourneyStationNodeRow(
                        index = idx + 1,
                        unit = unit,
                        stream = stream,
                        percent = pct,
                        isCurrent = isCurrent,
                        isCompleted = isCompleted,
                        isLast = isLast,
                        alignRight = alignRight,
                        nextAlignRight = nextAlignRight,
                        accent = subjectAccent,
                        onOpenUnit = { onOpenUnit(unit) }
                    )
                }
            }

            // 6. Organized Quick Shortcuts strip at end of journey
            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "أدواتك السريعة",
                    color = AcademyNavy,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionTile("معدل الباك", Icons.Rounded.Assignment, RoyalBlue, MimoTintSky, onOpenGpaCalculator, Modifier.weight(1f), "home_quick_gpa")
                    QuickActionTile("التركيز", Icons.Rounded.Timer, AcademyTeal, MimoTintMint, onOpenStudyFocus, Modifier.weight(1f), "home_quick_focus")
                    QuickActionTile("المجتمع", Icons.Rounded.Groups, VerifiedGold, MimoTintAmber, onOpenCommunityTab, Modifier.weight(1f), "home_quick_community")
                }
            }
        }

        // Floating Quick Action Pill Bar (above bottom nav)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MimoTactileButton(
                text = "كل الدروس",
                onClick = onOpenSubjectsTab,
                containerColor = CardWhite,
                contentColor = AcademyNavy,
                ledgeColor = MimoInkBorder.copy(alpha = 0.25f),
                fontSize = 13.sp,
                cornerRadius = 50.dp,
                modifier = Modifier.weight(1f),
                testTag = "home_floating_all_lessons_btn"
            )
            MimoTactileButton(
                text = "روح لمحطتي ◀",
                onClick = {
                    val targetUnit = subjectUnits.getOrNull(activeStationIndex)
                    if (targetUnit != null) {
                        scope.launch {
                            // Items before stations: header(0), status(1), subjects(2), banner(3)
                            listState.animateScrollToItem((4 + activeStationIndex).coerceAtLeast(0))
                        }
                    }
                },
                containerColor = RoyalBlue,
                contentColor = Color.White,
                ledgeColor = AcademyNavy,
                fontSize = 13.sp,
                cornerRadius = 50.dp,
                modifier = Modifier.weight(1.15f),
                testTag = "home_floating_my_station_btn"
            )
        }
    }
}

@Composable
private fun JourneyStationNodeRow(
    index: Int,
    unit: MathUnit,
    stream: com.example.teacher.BacStream,
    percent: Int,
    isCurrent: Boolean,
    isCompleted: Boolean,
    isLast: Boolean,
    alignRight: Boolean,
    nextAlignRight: Boolean,
    accent: Color,
    onOpenUnit: () -> Unit
) {
    val lessonCount = remember(unit, stream) { unit.lessonsFor(stream).size }
    val exerciseCount = remember(unit, stream) { unit.exercisesFor(stream).size }
    val quizCount = remember(unit, stream) { unit.quizzesFor(stream).size }

    val nodeBg = when {
        isCompleted -> AcademyTeal
        isCurrent -> accent
        else -> CardWhite
    }
    val nodeBorder = MimoInkBorder
    val statusText = when {
        isCompleted -> "مكتملة ✓"
        isCurrent -> "محطتك الآن"
        percent > 0 -> "واصل $percent%"
        else -> "ابدأ المحطة"
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // If this is the active station, show MimoTeacherMascot with a crisp speech bubble
        if (isCurrent) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MimoTeacherMascot(mood = MathMascotMood.HAPPY, size = 48.dp)
                MimoSpeechBubble(
                    text = "هنا راك في المحطة $index! كمّلها وافتح اللي بعدها",
                    subText = "$lessonCount درس • $exerciseCount تمرين • $quizCount سؤال",
                    accentColor = accent,
                    borderColor = accent,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Row containing the numbered Station Circle and the Station Card (alternating sides for S-curve feel)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val circleNode: @Composable () -> Unit = {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(if (isCurrent) 68.dp else 58.dp)
                        .clickable(onClick = onOpenUnit)
                        .testTag("journey_station_node_${unit.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    // Solid shadow ledge
                    Box(
                        modifier = Modifier
                            .size(if (isCurrent) 62.dp else 52.dp)
                            .offset(y = 4.dp)
                            .clip(CircleShape)
                            .background(MimoShadowInk.copy(alpha = 0.22f))
                    )
                    // Main circle
                    Box(
                        modifier = Modifier
                            .size(if (isCurrent) 62.dp else 52.dp)
                            .clip(CircleShape)
                            .background(nodeBg)
                            .border(2.2.dp, nodeBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "مكتملة",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$index",
                                    color = if (isCurrent) Color.White else AcademyNavy,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = if (isCurrent) 20.sp else 17.sp,
                                    lineHeight = 20.sp
                                )
                                if (percent in 1..99) {
                                    Text(
                                        text = "$percent%",
                                        color = if (isCurrent) Color.White else accent,
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                    }
                    if (isCurrent) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(MimoHighlighterGold)
                                .border(1.4.dp, MimoInkBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Star,
                                contentDescription = null,
                                tint = AcademyNavy,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }

            val cardNode: @Composable () -> Unit = {
                MimoTactileCard(
                    modifier = Modifier.weight(1f),
                    containerColor = when {
                        isCurrent -> CardWhite
                        isCompleted -> MimoTintMint
                        else -> CardWhite
                    },
                    borderColor = if (isCurrent) accent else if (isCompleted) AcademyTeal else MimoInkBorder.copy(alpha = 0.72f),
                    borderWidth = if (isCurrent) 2.dp else 1.4.dp,
                    shadowColor = if (isCurrent) accent.copy(alpha = 0.25f) else MimoShadowInk.copy(alpha = 0.12f),
                    cornerRadius = 18.dp,
                    shadowOffset = if (isCurrent) 4.dp else 3.dp,
                    onClick = onOpenUnit,
                    testTag = "journey_station_card_${unit.id}"
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        when {
                                            isCompleted -> AcademyTealContainer
                                            isCurrent -> accent.copy(alpha = 0.14f)
                                            else -> Color(0xFFF1F5F9)
                                        }
                                    )
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = statusText,
                                    color = when {
                                        isCompleted -> AcademyTeal
                                        isCurrent -> accent
                                        else -> MutedSlate
                                    },
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                            Text(
                                text = "محطة $index",
                                color = MutedSlate,
                                fontFamily = TajawalFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            )
                        }
                        Text(
                            text = unit.shortTitle.ifBlank { unit.title },
                            color = AcademyNavy,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 18.sp
                        )
                        LinearProgressIndicator(
                            progress = { (percent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (isCompleted) AcademyTeal else accent,
                            trackColor = Color(0xFFE2E8F0)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$lessonCount درس • $quizCount كويز",
                                color = MutedSlate,
                                fontFamily = TajawalFontFamily,
                                fontSize = 10.5.sp
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (isCompleted) "راجع" else "ادخل",
                                    color = if (isCompleted) AcademyTeal else accent,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronLeft,
                                    contentDescription = null,
                                    tint = if (isCompleted) AcademyTeal else accent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (alignRight) {
                circleNode()
                cardNode()
            } else {
                cardNode()
                circleNode()
            }
        }

        // Smooth winding S-curve Bezier road connector to next station
        if (!isLast) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
            ) {
                val startX = if (alignRight) size.width - 34.dp.toPx() else 34.dp.toPx()
                val endX = if (nextAlignRight) size.width - 34.dp.toPx() else 34.dp.toPx()
                val path = Path().apply {
                    moveTo(startX, 0f)
                    cubicTo(
                        startX, size.height * 0.55f,
                        endX, size.height * 0.45f,
                        endX, size.height
                    )
                }
                drawPath(
                    path = path,
                    color = if (isCompleted) AcademyTeal else accent.copy(alpha = 0.45f),
                    style = Stroke(
                        width = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = if (isCompleted) null else PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                    )
                )
            }
        }
    }
}

@Composable
private fun HomeMiniStatPill(
    value: String,
    label: String,
    bg: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(vertical = 7.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = accent,
            fontFamily = CairoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            lineHeight = 16.sp
        )
        Text(
            text = label,
            color = AcademyNavy.copy(alpha = 0.8f),
            fontFamily = TajawalFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    MimoTactileCard(
        modifier = modifier,
        containerColor = bg,
        borderColor = MimoInkBorder.copy(alpha = 0.7f),
        borderWidth = 1.3.dp,
        cornerRadius = 16.dp,
        shadowOffset = 2.5.dp,
        onClick = onClick,
        testTag = testTag
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(22.dp))
            Text(
                text = label,
                color = AcademyNavy,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

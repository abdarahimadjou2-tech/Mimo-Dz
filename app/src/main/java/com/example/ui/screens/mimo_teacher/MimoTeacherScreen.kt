package com.example.ui.screens.mimo_teacher

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.UserProfile
import com.example.teacher.BacFullSuggestedExam
import com.example.teacher.BacMathCurriculum
import com.example.teacher.BacMathOfficialExams
import com.example.teacher.BacStream
import com.example.teacher.BacSubject
import com.example.teacher.ExerciseDifficulty
import com.example.teacher.MathMascotMood
import com.example.teacher.MathQuizQuestion
import com.example.teacher.MathUnit
import com.example.teacher.MimoTeacherProgressManager
import com.example.teacher.resolveDefaultStreamFromProfile
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.SlateText
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedGoldContainer

private data class ActiveQuizSession(
    val title: String,
    val questions: List<MathQuizQuestion>,
    val bossSeconds: Int? = null
)

@Composable
fun MimoTeacherScreen(
    currentUser: UserProfile?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(currentUser?.cohortKey, currentUser?.stream) {
        val defaultStream = if (currentUser != null) {
            resolveDefaultStreamFromProfile(currentUser.cohortKey, currentUser.stream)
        } else {
            BacStream.SCI
        }
        MimoTeacherProgressManager.ensureLoaded(context, defaultStream)
    }

    val progress by MimoTeacherProgressManager.progress.collectAsStateWithLifecycle()
    val stream = progress.selectedStream
    val subject = progress.selectedSubject
    val subjectAccent = Color(subject.accentHex)
    val isHistGeo = subject.isNonMath
    val studentName = remember(progress.studentNickname, currentUser?.fullName) {
        progress.studentNickname.ifBlank { MimoCoachEngine.friendlyName(currentUser?.fullName) }
    }

    var activeUnitId by remember { mutableStateOf<String?>(null) }
    var activeQuiz by remember { mutableStateOf<ActiveQuizSession?>(null) }
    var activeFullExam by remember { mutableStateOf<BacFullSuggestedExam?>(null) }
    // Clean 4-Tab Organization: 0=الدروس, 1=البكالوريا, 2=التدريب, 3=الملخص
    var selectedTab by remember { mutableIntStateOf(0) }
    var bacSubTab by remember { mutableIntStateOf(0) } // 0=مواضيع نموذجية, 1=بنك التمارين
    var summarySubTab by remember { mutableIntStateOf(0) } // 0=بطاقات الحفظ, 1=المختبر
    var searchQuery by remember { mutableStateOf("") }
    var exDiffFilter by remember { mutableStateOf<ExerciseDifficulty?>(null) }
    var mimoTapCount by remember { mutableIntStateOf(0) }
    var showNicknameDialog by remember { mutableStateOf(false) }
    var showScratchpadDialog by remember { mutableStateOf(false) }
    var showStreamPicker by remember { mutableStateOf(false) }
    var showAllSubjectsHub by remember { mutableStateOf(false) }
    var showGpaCalculator by remember { mutableStateOf(false) }
    var nicknameDraft by remember(studentName) { mutableStateOf(if (studentName == "بطل") "" else studentName) }

    if (showAllSubjectsHub) {
        MimoAllSubjectsHubDialog(
            stream = stream,
            currentSubject = subject,
            progress = progress,
            onSelectSubject = { subj ->
                if (subj != subject) {
                    MimoTeacherProgressManager.selectSubject(context, subj)
                    activeUnitId = null
                    searchQuery = ""
                    exDiffFilter = null
                    bacSubTab = 0
                }
            },
            onOpenGpa = { showGpaCalculator = true },
            onDismiss = { showAllSubjectsHub = false }
        )
    }

    if (showGpaCalculator) {
        MimoBacGpaCalculatorDialog(
            stream = stream,
            onDismiss = { showGpaCalculator = false }
        )
    }

    if (showScratchpadDialog) {
        MimoScratchpadDialog(
            studentName = studentName,
            pinnedTitle = "ورقة محاولة حرة",
            onDismiss = { showScratchpadDialog = false }
        )
    }

    if (showNicknameDialog) {
        AlertDialog(
            onDismissRequest = { showNicknameDialog = false },
            title = { Text("واش نحب نعيطلك يا صاحبي؟", fontWeight = FontWeight.ExtraBold) },
            text = {
                OutlinedTextField(
                    value = nicknameDraft,
                    onValueChange = { nicknameDraft = it.take(20) },
                    placeholder = { Text("اكتب اسمك (مثال: أمين، سارة…)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("mimo_nickname_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        MimoTeacherProgressManager.setNickname(context, nicknameDraft)
                        showNicknameDialog = false
                    },
                    modifier = Modifier.testTag("mimo_nickname_save")
                ) {
                    Text("حفظ", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNicknameDialog = false }) { Text("إلغاء") }
            }
        )
    }

    if (showStreamPicker) {
        AlertDialog(
            onDismissRequest = { showStreamPicker = false },
            title = {
                Text("اختر شعبتك في البكالوريا", fontWeight = FontWeight.ExtraBold, color = SlateText)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BacStream.entries.forEach { st ->
                        val active = st == stream
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    MimoTeacherProgressManager.selectStream(context, st)
                                    showStreamPicker = false
                                }
                                .testTag("stream_chip_${st.code}"),
                            color = if (active) subjectAccent.copy(alpha = 0.12f) else InputBackground,
                            border = BorderStroke(1.dp, if (active) subjectAccent else Color.Transparent),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${st.emoji} ${st.labelAr}",
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (active) subjectAccent else SlateText,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "معامل ${st.coefficientFor(subject)}",
                                        fontWeight = FontWeight.Bold,
                                        color = subjectAccent,
                                        fontSize = 12.sp
                                    )
                                }
                                Text(
                                    text = st.examBlueprintFor(subject),
                                    color = MutedSlate,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showStreamPicker = false }) { Text("تم", fontWeight = FontWeight.Bold) }
            }
        )
    }

    val quizSession = activeQuiz
    if (quizSession != null) {
        MimoTeacherQuizOverlay(
            title = quizSession.title,
            questions = quizSession.questions,
            humorEnabled = progress.humorEnabled,
            bossModeSeconds = quizSession.bossSeconds,
            studentName = studentName,
            isHistGeo = isHistGeo,
            onAnswerRecorded = { qId, isCorrect, xp, combo ->
                MimoTeacherProgressManager.recordQuizAnswer(context, qId, isCorrect, xp, combo)
            },
            onDismiss = { activeQuiz = null }
        )
        return
    }

    val openedExam = activeFullExam
    if (openedExam != null) {
        MimoFullBacExamScreen(
            exam = openedExam,
            studentName = studentName,
            onBack = { activeFullExam = null }
        )
        return
    }

    val openedUnit = activeUnitId?.let { BacMathCurriculum.unitById(it) }
    if (openedUnit != null) {
        MimoTeacherUnitScreen(
            unit = openedUnit,
            stream = stream,
            progress = progress,
            studentName = studentName,
            onBack = { activeUnitId = null },
            onCompleteLesson = { lessonId ->
                MimoTeacherProgressManager.markLessonCompleted(context, lessonId)
            },
            onToggleExerciseSolved = { exId, xp ->
                MimoTeacherProgressManager.toggleExerciseSolved(context, exId, xp)
            },
            onToggleFormulaBookmark = { fId ->
                MimoTeacherProgressManager.toggleFormulaBookmark(context, fId)
            },
            onStartQuiz = { title, qs, bossSec ->
                activeQuiz = ActiveQuizSession(title, qs, bossSec)
            }
        )
        return
    }

    BackHandler(onBack = onBack)

    val streamUnits = remember(subject, stream) { BacMathCurriculum.unitsFor(subject, stream) }
    val streamExercises = remember(subject, stream) { BacMathCurriculum.allExercisesFor(subject, stream) }
    val streamQuizzes = remember(subject, stream) { BacMathCurriculum.allQuizzesFor(subject, stream) }
    val streamFormulas = remember(subject, stream) { BacMathCurriculum.allFormulasFor(subject, stream) }
    val fullExams = remember(subject, stream) { BacMathOfficialExams.fullExamsFor(subject, stream) }
    val dailyQuiz = remember(subject, stream) { BacMathCurriculum.dailyQuizFor(subject, stream) }
    val wrongQuizzes = remember(subject, stream, progress.wrongQuizIds) {
        BacMathCurriculum.wrongQuizzesFor(subject, stream, progress.wrongQuizIds)
    }
    val nextLesson = remember(subject, stream, progress.completedLessonIds) {
        BacMathCurriculum.nextRecommendedLesson(subject, stream, progress.completedLessonIds)
    }
    val searchResults = remember(searchQuery, subject, stream) {
        BacMathCurriculum.searchAll(searchQuery, subject, stream)
    }

    val rank = progress.rank
    val rankSpan = (rank.nextRankXp - rank.minXp).coerceAtLeast(1)
    val rankProgress = ((progress.xp - rank.minXp).toFloat() / rankSpan).coerceIn(0f, 1f)

    val fixedTabs = listOf(
        "الدروس",
        "البكالوريا",
        "التدريب",
        "الملخص"
    )

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            Surface(color = CardWhite, shadowElevation = 1.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("mimo_teacher_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = SlateText)
                        }
                        Column {
                            Text(
                                text = "المعلم MIMO",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = SlateText
                            )
                            Text(
                                text = "${stream.shortLabelAr} • معامل ${stream.coefficientFor(subject)} • ${stream.examDurationFor(subject)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlate
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (!isHistGeo) {
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { showScratchpadDialog = true }
                                    .testTag("open_global_scratchpad_btn"),
                                color = RoyalBlueContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "✏️ مسودة",
                                    color = RoyalBlue,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { MimoTeacherProgressManager.toggleHumor(context) }
                                .testTag("toggle_humor_button"),
                            color = if (progress.humorEnabled) VerifiedGoldContainer else InputBackground,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.SentimentSatisfiedAlt,
                                    contentDescription = "تبديل أسلوب الفكاهة",
                                    tint = if (progress.humorEnabled) VerifiedGold else MutedSlate,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (progress.humorEnabled) "مرح" else "جاد",
                                    color = SlateText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Scrollable Official Subject Chips for active stream + "📚 الكل (13)" button
                item {
                    val officialSubjects = remember(stream) { BacSubject.subjectsFor(stream) }
                    val chips = remember(officialSubjects, subject) {
                        if (subject in officialSubjects) officialSubjects else listOf(subject) + officialSubjects
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LazyRow(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(chips, key = { it.code }) { subj ->
                                val active = subj == subject
                                Surface(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(11.dp))
                                        .clickable {
                                            if (!active) {
                                                MimoTeacherProgressManager.selectSubject(context, subj)
                                                activeUnitId = null
                                                searchQuery = ""
                                                exDiffFilter = null
                                                bacSubTab = 0
                                            }
                                        }
                                        .testTag("subject_chip_${subj.code}"),
                                    color = if (active) Color(subj.accentHex) else CardWhite,
                                    border = if (active) null else BorderStroke(1.dp, DividerGray),
                                    shape = RoundedCornerShape(11.dp)
                                ) {
                                    Text(
                                        text = "${subj.emoji} ${subj.shortLabelAr}",
                                        color = if (active) Color.White else SlateText,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 11.dp)
                                    )
                                }
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(11.dp))
                                .clickable { showAllSubjectsHub = true }
                                .testTag("open_hub_chip_btn"),
                            color = SlateText,
                            shape = RoundedCornerShape(11.dp)
                        ) {
                            Text(
                                text = "📚 13",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                modifier = Modifier.padding(vertical = 9.dp, horizontal = 10.dp)
                            )
                        }
                    }
                }

                // 2. Clean Compact Coach Card (MIMO + Personalized Greeting + Single XP Bar)
                item {
                    val tapState = remember(mimoTapCount, subject, studentName, progress.humorEnabled, progress.streakDays) {
                        if (mimoTapCount == 0) {
                            val m = if (progress.streakDays >= 2) MathMascotMood.CELEBRATING else MathMascotMood.HAPPY
                            m to MimoCoachEngine.greeting(studentName, subject, progress.humorEnabled, progress.streakDays)
                        } else {
                            MimoCoachEngine.tapPepTalk(studentName, subject, mimoTapCount)
                        }
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(subject.accentDarkHex), Color(subject.accentHex))
                                    )
                                )
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { mimoTapCount++ }
                                        .testTag("mimo_mascot_tap")
                                ) {
                                    MimoTeacherMascot(mood = tapState.first, size = 62.dp)
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Surface(
                                                color = Color.White.copy(alpha = 0.22f),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable { showNicknameDialog = true }
                                                    .testTag("edit_mimo_nickname_btn")
                                            ) {
                                                Text(
                                                    text = "$studentName ✎",
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                            Text(
                                                text = "🔥 ${progress.streakDays} يوم",
                                                color = Color(0xFFFDE047),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                        Surface(
                                            color = Color.White.copy(alpha = 0.22f),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { showStreamPicker = true }
                                                .testTag("open_stream_picker_btn")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${stream.emoji} ${stream.shortLabelAr}",
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    fontSize = 10.5.sp,
                                                    maxLines = 1
                                                )
                                                Icon(
                                                    Icons.Rounded.ArrowDropDown,
                                                    contentDescription = "تغيير الشعبة",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = tapState.second,
                                        color = Color.White,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        lineHeight = 18.sp,
                                        modifier = Modifier.clickable { mimoTapCount++ }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${rank.badgeSymbol} ${progress.xp} XP",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                LinearProgressIndicator(
                                    progress = { rankProgress },
                                    modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(6.dp)),
                                    color = Color(0xFFFBBF24),
                                    trackColor = Color.White.copy(alpha = 0.25f)
                                )
                                Text(
                                    text = "${rank.nextRankXp}",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // 3. Clean Fixed 4-Tab Segmented Bar (ALL visible, ZERO horizontal clutter!)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(CardWhite)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        fixedTabs.forEachIndexed { index, label ->
                            val active = selectedTab == index
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(11.dp))
                                    .clickable { selectedTab = index }
                                    .testTag("mimo_mode_tab_$index"),
                                color = if (active) SlateText else Color.Transparent,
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

                // 3.5 Global Mega-Library Stats Strip + GPA Simulator shortcut
                item {
                    MimoGlobalLibraryStatsStrip(
                        onOpenHub = { showAllSubjectsHub = true },
                        onOpenGpa = { showGpaCalculator = true }
                    )
                }

                // 4. Focused Tab Content
                when (selectedTab) {
                    // TAB 0: CLEAN UNITS ROADMAP
                    0 -> {
                        if (nextLesson != null) {
                            item {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { activeUnitId = nextLesson.unit.id }
                                        .testTag("continue_next_lesson_btn"),
                                    color = subjectAccent.copy(alpha = 0.1f),
                                    border = BorderStroke(1.dp, subjectAccent.copy(alpha = 0.3f)),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.size(34.dp).clip(CircleShape).background(subjectAccent),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("واصل من حيث توقفت", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = subjectAccent)
                                            Text(
                                                text = nextLesson.lesson.title,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = SlateText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        items(streamUnits, key = { it.id }) { unit ->
                            val pct = MimoTeacherProgressManager.unitCompletionPercent(unit, stream, progress)
                            UnitCard(
                                unit = unit,
                                stream = stream,
                                completionPercent = pct,
                                onClick = { activeUnitId = unit.id }
                            )
                        }
                    }

                    // TAB 1: OFFICIAL BAC EXAM PAPERS + EXERCISE BANK
                    1 -> {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SubTabPill(
                                    label = "مواضيع مقترحة (${fullExams.size})",
                                    active = bacSubTab == 0,
                                    accent = subjectAccent,
                                    modifier = Modifier.weight(1f),
                                    onClick = { bacSubTab = 0 }
                                )
                                SubTabPill(
                                    label = "تمارين مصنفة (${streamExercises.size})",
                                    active = bacSubTab == 1,
                                    accent = subjectAccent,
                                    modifier = Modifier.weight(1f),
                                    onClick = { bacSubTab = 1 }
                                )
                            }
                        }

                        if (bacSubTab == 0) {
                            items(fullExams, key = { it.id }) { exam ->
                                MimoFullBacExamSummaryCard(
                                    exam = exam,
                                    onOpen = { activeFullExam = exam }
                                )
                            }
                        } else {
                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    item {
                                        SubTabPill(
                                            label = "الكل (${streamExercises.size})",
                                            active = exDiffFilter == null,
                                            accent = subjectAccent,
                                            onClick = { exDiffFilter = null }
                                        )
                                    }
                                    items(ExerciseDifficulty.entries) { diff ->
                                        val cnt = streamExercises.count { it.difficulty == diff }
                                        SubTabPill(
                                            label = "${diff.labelAr} ($cnt)",
                                            active = exDiffFilter == diff,
                                            accent = Color(diff.badgeColorHex),
                                            onClick = { exDiffFilter = diff }
                                        )
                                    }
                                }
                            }
                            val shownEx = if (exDiffFilter == null) streamExercises else streamExercises.filter { it.difficulty == exDiffFilter }
                            items(shownEx, key = { it.id }) { ex ->
                                val unitColor = Color(BacMathCurriculum.unitById(ex.unitId)?.accentHex ?: 0xFF1877F2)
                                ExerciseExpandableCard(
                                    exercise = ex,
                                    isSolved = ex.id in progress.solvedExerciseIds,
                                    humorEnabled = progress.humorEnabled,
                                    accentColor = unitColor,
                                    studentName = studentName,
                                    onToggleSolved = { MimoTeacherProgressManager.toggleExerciseSolved(context, ex.id, ex.xpReward) }
                                )
                            }
                        }
                    }

                    // TAB 2: CLEAN QUIZ & PRACTICE ARENA
                    2 -> {
                        if (wrongQuizzes.isNotEmpty()) {
                            item {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            activeQuiz = ActiveQuizSession(
                                                title = "مراجعة الأخطاء (${wrongQuizzes.size})",
                                                questions = wrongQuizzes.shuffled()
                                            )
                                        }
                                        .testTag("review_mistakes_banner"),
                                    color = Color(0xFFFFF7ED),
                                    border = BorderStroke(1.2.dp, Color(0xFFEA580C).copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("🛠️ راجع أخطاءك (${wrongQuizzes.size} سؤال)", color = Color(0xFF9A3412), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                            Text("ثبّت النقاط التي أخطأت فيها سابقاً", color = Color(0xFF9A3412).copy(alpha = 0.8f), fontSize = 12.sp)
                                        }
                                        Surface(color = Color(0xFFEA580C), shape = RoundedCornerShape(10.dp)) {
                                            Text("ابدأ", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (dailyQuiz != null) {
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { activeQuiz = ActiveQuizSession("سؤال اليوم", listOf(dailyQuiz), null) }
                                            .testTag("daily_question_card"),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = VerifiedGoldContainer),
                                        border = BorderStroke(1.dp, VerifiedGold.copy(alpha = 0.4f))
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("☀️ سؤال اليوم", fontWeight = FontWeight.ExtraBold, color = SlateText, fontSize = 13.5.sp)
                                            Text("تحدٍّ سريع بـ 10 ثوانٍ", color = SlateText.copy(alpha = 0.75f), fontSize = 11.5.sp)
                                        }
                                    }
                                }
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            activeQuiz = ActiveQuizSession("تحدي السرعة", streamQuizzes.shuffled().take(12), 60)
                                        }
                                        .testTag("boss_mode_card"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                                    border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.35f))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Rounded.Timer, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
                                            Text("تحدي 60 ثانية", fontWeight = FontWeight.ExtraBold, color = Color(0xFF991B1B), fontSize = 13.5.sp)
                                        }
                                        Text("12 سؤال مع كومبو x3", color = Color(0xFF991B1B).copy(alpha = 0.8f), fontSize = 11.5.sp)
                                    }
                                }
                            }
                        }

                        item {
                            Button(
                                onClick = { activeQuiz = ActiveQuizSession("ماراثون سريع (15 سؤال)", streamQuizzes.shuffled().take(15)) },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("quiz_arena_marathon_btn"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = subjectAccent)
                            ) {
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ابدأ كويز عشوائي شامل (15 سؤال)", fontWeight = FontWeight.ExtraBold)
                            }
                        }

                        items(streamUnits, key = { "qz_${it.id}" }) { unit ->
                            val qs = unit.quizzesFor(stream)
                            val mastered = qs.count { it.id in progress.masteredQuizIds }
                            val accent = Color(unit.accentHex)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { activeQuiz = ActiveQuizSession("كويز: ${unit.shortTitle}", qs) },
                                color = CardWhite,
                                border = BorderStroke(1.dp, DividerGray),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(accent.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (unit.subject.isNonMath) {
                                            Text(unit.symbolBadge, color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                        } else {
                                            MimoInlineMath(formula = unit.symbolBadge, color = accent, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(unit.shortTitle, fontWeight = FontWeight.ExtraBold, color = SlateText, fontSize = 14.sp)
                                        Text("أتقنت $mastered من ${qs.size}", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                                    }
                                    Surface(color = accent, shape = RoundedCornerShape(10.dp)) {
                                        Text("العب", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp), fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    // TAB 3: CLEAN SUMMARY (FORMULAS/DATES VAULT + INTERACTIVE LABS)
                    else -> {
                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SubTabPill(
                                    label = when (subject) {
                                        BacSubject.MATH, BacSubject.PHYSICS, BacSubject.GESTION_ECO, BacSubject.TECHNOLOGY -> "ملخص القوانين (${streamFormulas.size})"
                                        BacSubject.HISTORY -> "تواريخ وحيل (${streamFormulas.size})"
                                        BacSubject.GEOGRAPHY -> "خرائط وحيل (${streamFormulas.size})"
                                        BacSubject.PHILOSOPHY -> "أقوال ومفاهيم (${streamFormulas.size})"
                                        BacSubject.ARABIC, BacSubject.FRENCH, BacSubject.ENGLISH, BacSubject.THIRD_LANG -> "قواعد وحيل (${streamFormulas.size})"
                                        BacSubject.ISLAMIC -> "مقاصد وأحكام (${streamFormulas.size})"
                                        BacSubject.NATURAL_SCI -> "ملخص ومصطلحات (${streamFormulas.size})"
                                    },
                                    active = summarySubTab == 0,
                                    accent = subjectAccent,
                                    modifier = Modifier.weight(1f),
                                    onClick = { summarySubTab = 0 }
                                )
                                SubTabPill(
                                    label = "المختبر التفاعلي",
                                    active = summarySubTab == 1,
                                    accent = subjectAccent,
                                    modifier = Modifier.weight(1f),
                                    onClick = { summarySubTab = 1 }
                                )
                            }
                        }

                        if (summarySubTab == 0) {
                            item {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = {
                                        Text(
                                            when (subject) {
                                                BacSubject.MATH -> "ابحث عن قانون أو نهاية…"
                                                BacSubject.HISTORY -> "ابحث عن تاريخ أو شخصية أو حيلة…"
                                                BacSubject.GEOGRAPHY -> "ابحث عن خريطة أو مصطلح أو مضيق…"
                                                BacSubject.PHYSICS -> "ابحث عن قانون RC/RL أو نيوتن أو وحدة…"
                                                BacSubject.NATURAL_SCI -> "ابحث عن مناعة أو إنزيم أو تركيب…"
                                                BacSubject.ARABIC -> "ابحث عن إعراب أو صورة بيانية أو شاعر…"
                                                BacSubject.PHILOSOPHY -> "ابحث عن فيلسوف أو مقالة أو منهجية…"
                                                BacSubject.ISLAMIC -> "ابحث عن ربا أو ميراث أو مقصد…"
                                                BacSubject.FRENCH -> "Rechercher une règle ou astuce…"
                                                BacSubject.ENGLISH -> "Search grammar rule or essay tip…"
                                                BacSubject.GESTION_ECO -> "ابحث عن اهتلاك أو FRNG أو قانون…"
                                                BacSubject.TECHNOLOGY -> "ابحث عن هندسة أو إجهاد أو استطاعة…"
                                                BacSubject.THIRD_LANG -> "ابحث عن قاعدة إسبانية/ألمانية/إيطالية…"
                                            },
                                            fontSize = 13.sp
                                        )
                                    },
                                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MutedSlate) },
                                    trailingIcon = {
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { searchQuery = "" }) {
                                                Icon(Icons.Rounded.Close, contentDescription = "مسح البحث", tint = MutedSlate)
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = CardWhite,
                                        unfocusedContainerColor = CardWhite,
                                        focusedBorderColor = subjectAccent,
                                        unfocusedBorderColor = DividerGray
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("mimo_search_input")
                                )
                            }
                            item {
                                val shownFormulas = if (searchQuery.isBlank()) streamFormulas else searchResults.formulas
                                FormulaVaultView(
                                    formulas = shownFormulas,
                                    bookmarkedIds = progress.bookmarkedFormulaIds,
                                    accentColor = subjectAccent,
                                    onToggleBookmark = { fId -> MimoTeacherProgressManager.toggleFormulaBookmark(context, fId) }
                                )
                            }
                        } else {
                            item {
                                MimoTeacherLabsView(
                                    subject = subject,
                                    onOpenGpa = { showGpaCalculator = true }
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun SubTabPill(
    label: String,
    active: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = if (active) accent else CardWhite,
        border = if (active) null else BorderStroke(1.dp, DividerGray),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = label,
            color = if (active) Color.White else SlateText,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
        )
    }
}

@Composable
private fun UnitCard(
    unit: MathUnit,
    stream: BacStream,
    completionPercent: Int,
    onClick: () -> Unit
) {
    val accent = Color(unit.accentHex)
    val exCount = unit.exercisesFor(stream).size
    val qCount = unit.quizzesFor(stream).size
    val lCount = unit.lessonsFor(stream).size

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("unit_card_${unit.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, if (completionPercent == 100) EmeraldGreen.copy(alpha = 0.5f) else DividerGray),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                if (unit.subject.isNonMath) {
                    Text(
                        text = unit.symbolBadge,
                        color = accent,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                } else {
                    MimoInlineMath(
                        formula = unit.symbolBadge,
                        color = accent,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الوحدة ${unit.order}",
                        color = accent,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (completionPercent == 100) "مكتملة ✅" else "$completionPercent%",
                        color = if (completionPercent == 100) EmeraldGreen else MutedSlate,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Text(
                    text = unit.shortTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = SlateText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$lCount دروس • $exCount تمارين • $qCount سؤالاً",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSlate
                )
                LinearProgressIndicator(
                    progress = { completionPercent / 100f },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(5.dp)),
                    color = if (completionPercent == 100) EmeraldGreen else accent,
                    trackColor = InputBackground
                )
            }
        }
    }
}

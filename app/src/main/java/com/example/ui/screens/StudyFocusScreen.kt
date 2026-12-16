package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.focus.InstalledStudyAppInfo
import com.example.focus.StudyFocusManager
import com.example.focus.drawableToImageBitmap
import com.example.focus.formatCountdownClock
import com.example.ui.components.findActivity
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.SlateText
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.WarningAmberBorder
import com.example.ui.theme.WarningAmberContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StudyFocusScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val focusState by StudyFocusManager.state.collectAsStateWithLifecycle()

    var installedApps by remember { mutableStateOf<List<InstalledStudyAppInfo>>(emptyList()) }
    var selectedPackages by remember { mutableStateOf<Set<String>>(emptySet()) }
    var durationMinutes by remember { mutableIntStateOf(focusState.durationMinutes.coerceIn(5, 180)) }
    var goalInput by remember { mutableStateOf(focusState.goalTitle) }
    var strictMode by remember { mutableStateOf(focusState.strictMode) }
    var appSearchQuery by remember { mutableStateOf("") }
    var accessibilityEnabled by remember {
        mutableStateOf(StudyFocusManager.isAccessibilityEnabled(context))
    }
    var showStopDialog by remember { mutableStateOf(false) }
    var showAccessibilityDisclosure by remember { mutableStateOf(false) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                accessibilityEnabled = StudyFocusManager.isAccessibilityEnabled(context)
                StudyFocusManager.refreshFromPrefs(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        StudyFocusManager.refreshFromPrefs(context)
        val loadedApps = withContext(Dispatchers.IO) {
            StudyFocusManager.loadLaunchableApps(context)
        }
        installedApps = loadedApps
        selectedPackages = if (StudyFocusManager.hasInitializedAllowedApps(context)) {
            StudyFocusManager.getSavedAllowedPackages(context)
        } else {
            val suggested = loadedApps.filter { it.isSuggestedStudyApp }.map { it.packageName }.toSet()
            val initial = suggested + context.packageName
            StudyFocusManager.saveAllowedPackages(context, initial)
            initial
        }
    }

    LaunchedEffect(focusState.isActive, focusState.endAtMs) {
        while (focusState.isCurrentlyRunning()) {
            nowMs = System.currentTimeMillis()
            StudyFocusManager.refreshFromPrefs(context)
            delay(1000L)
        }
    }

    val isRunning = focusState.isCurrentlyRunning(nowMs)
    val remainingMs = focusState.remainingMillis(nowMs)
    val filteredApps = remember(installedApps, appSearchQuery) {
        val q = appSearchQuery.trim()
        if (q.isBlank()) installedApps
        else installedApps.filter {
            it.label.contains(q, ignoreCase = true) || it.packageName.contains(q, ignoreCase = true)
        }
    }
    val allowedInstalledApps = remember(installedApps, focusState.allowedPackages) {
        installedApps.filter { it.packageName in focusState.allowedPackages }
    }

    Scaffold(
        containerColor = SurfaceBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "وقت الدراسة والتركيز",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = SlateText
                        )
                        Text(
                            text = if (isRunning) "الجلسة نشطة الآن" else "ابقِ تطبيقات الدراسة فقط واحظر البقية",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isRunning) EmeraldGreen else MutedSlate
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("study_focus_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CardWhite)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero stats banner
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(RoyalBlue, RoyalBlueDark, EmeraldGreen)
                                    )
                                )
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "وضع المذاكرة المركّزة",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "الجلسات المكتملة: ${focusState.totalCompletedSessions} • إجمالي التركيز: ${focusState.totalStudyMinutes} دقيقة",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.2f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Timer,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier
                                            .padding(10.dp)
                                            .size(26.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // System Blocker Permission / Status Card
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (accessibilityEnabled) EmeraldGreenContainer else WarningAmberContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (accessibilityEnabled) EmeraldGreen.copy(alpha = 0.35f) else WarningAmberBorder,
                                RoundedCornerShape(16.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (accessibilityEnabled) Icons.Filled.VerifiedUser else Icons.Filled.Shield,
                                    contentDescription = null,
                                    tint = if (accessibilityEnabled) EmeraldGreen else RoyalBlue,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (accessibilityEnabled) {
                                            "حظر التطبيقات على كامل الهاتف مفعّل"
                                        } else {
                                            "تفعيل حظر التطبيقات خارج MIMO DZ"
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = SlateText
                                    )
                                    Text(
                                        text = if (accessibilityEnabled) {
                                            "أي تطبيق غير مسموح به سيتم منعه تلقائياً طوال وقت الدراسة."
                                        } else {
                                            "فعّل خدمة «وقت الدراسة - MIMO DZ» من إمكانية الوصول لمنع فتح الألعاب ومواقع التواصل أثناء المراجعة."
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSlate
                                    )
                                }
                            }
                            if (!accessibilityEnabled) {
                                Button(
                                    onClick = { showAccessibilityDisclosure = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("study_focus_accessibility_button")
                                ) {
                                    Text("تفعيل الحظر الصارم من الإعدادات")
                                }
                            }
                        }
                    }
                }

                if (isRunning) {
                    // Active Study Focus Countdown Card
                    item {
                        val totalMs = (focusState.durationMinutes.coerceAtLeast(1) * 60_000L).toFloat()
                        val progress = (remainingMs.toFloat() / totalMs).coerceIn(0f, 1f)
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                if (focusState.goalTitle.isNotBlank()) {
                                    Surface(
                                        color = RoyalBlueContainer,
                                        shape = RoundedCornerShape(20.dp)
                                    ) {
                                        Text(
                                            text = focusState.goalTitle,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = RoyalBlue,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier.size(190.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val strokePx = 14.dp.toPx()
                                        drawArc(
                                            color = Color(0xFFE2E8F0),
                                            startAngle = -90f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                        )
                                        drawArc(
                                            brush = Brush.sweepGradient(
                                                listOf(RoyalBlue, EmeraldGreen, RoyalBlue)
                                            ),
                                            startAngle = -90f,
                                            sweepAngle = 360f * progress,
                                            useCenter = false,
                                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = formatCountdownClock(remainingMs),
                                            style = MaterialTheme.typography.headlineLarge.copy(
                                                fontWeight = FontWeight.Black,
                                                fontSize = 34.sp
                                            ),
                                            color = SlateText
                                        )
                                        Text(
                                            text = "المتبقي",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MutedSlate
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        val activity = context.findActivity()
                                        if (activity != null) {
                                            runCatching {
                                                activity.startLockTask()
                                                Toast.makeText(
                                                    context,
                                                    "تم تثبيت الشاشة للدراسة. لإلغائه اضغط مطولاً على زر الرجوع والملخصات.",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }.onFailure {
                                                Toast.makeText(
                                                    context,
                                                    "تثبيت الشاشة غير مفعّل في إعدادات هذا الهاتف.",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("study_focus_pin_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PushPin,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text("تثبيت شاشة الهاتف على التطبيق")
                                }

                                if (focusState.strictMode) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = null,
                                            tint = DangerRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "الوضع الصارم مُفعّل — لا يمكن إيقاف الحظر قبل انتهاء الوقت",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = DangerRed
                                        )
                                    }
                                } else {
                                    Button(
                                        onClick = { showStopDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("study_focus_stop_button")
                                    ) {
                                        Text("إنهاء جلسة الدراسة")
                                    }
                                }
                            }
                        }
                    }

                    // Allowed Study Apps Quick Launcher during Active Session
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Apps,
                                        contentDescription = null,
                                        tint = EmeraldGreen
                                    )
                                    Text(
                                        text = "التطبيقات المسموح لك بفتحها الآن (${allowedInstalledApps.size + 1})",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = SlateText
                                    )
                                }
                                Text(
                                    text = "• MIMO DZ (مفتوح دائماً للدروس والملخصات والأسئلة)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RoyalBlue
                                )
                                if (allowedInstalledApps.isEmpty()) {
                                    Text(
                                        text = "لم تحدد تطبيقات خارجية إضافية؛ يمكنك الدراسة داخل MIMO DZ فقط.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSlate
                                    )
                                } else {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        allowedInstalledApps.forEach { app ->
                                            val iconBmp = remember(app.packageName) { drawableToImageBitmap(app.icon) }
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = SurfaceBackground,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .clickable {
                                                        StudyFocusManager.launchAllowedApp(context, app.packageName)
                                                    }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    if (iconBmp != null) {
                                                        Image(
                                                            bitmap = iconBmp,
                                                            contentDescription = app.label,
                                                            modifier = Modifier
                                                                .size(28.dp)
                                                                .clip(RoundedCornerShape(8.dp))
                                                        )
                                                    } else {
                                                        Icon(
                                                            imageVector = Icons.Filled.MenuBook,
                                                            contentDescription = app.label,
                                                            tint = RoyalBlue,
                                                            modifier = Modifier.size(24.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = app.label,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = SlateText,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Session Setup Card
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "إعداد جلسة الدراسة",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SlateText
                                )

                                OutlinedTextField(
                                    value = goalInput,
                                    onValueChange = { if (it.length <= 80) goalInput = it },
                                    label = { Text("هدف الدراسة (اختياري، مثل: مراجعة الرياضيات)") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("study_focus_goal_input")
                                )

                                Text(
                                    text = "مدة الحظر والتركيز: $durationMinutes دقيقة",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = RoyalBlue
                                )

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(15, 25, 45, 60, 90, 120).forEach { mins ->
                                        val selected = durationMinutes == mins
                                        FilterChip(
                                            selected = selected,
                                            onClick = { durationMinutes = mins },
                                            label = { Text("$mins د") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = RoyalBlueContainer,
                                                selectedLabelColor = RoyalBlue
                                            )
                                        )
                                    }
                                }

                                Slider(
                                    value = durationMinutes.toFloat(),
                                    onValueChange = { durationMinutes = it.toInt().coerceIn(5, 180) },
                                    valueRange = 5f..180f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = RoyalBlue,
                                        activeTrackColor = RoyalBlue
                                    )
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "الوضع الصارم (إقفال كامل حتى انتهاء المؤقت)",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = SlateText
                                        )
                                        Text(
                                            text = "يمنع إيقاف المؤقت مبكراً حتى ينتهي الوقت المحدد",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MutedSlate
                                        )
                                    }
                                    Switch(
                                        checked = strictMode,
                                        onCheckedChange = { strictMode = it },
                                        modifier = Modifier.testTag("study_focus_strict_switch")
                                    )
                                }

                                Button(
                                    onClick = {
                                        StudyFocusManager.startSession(
                                            context = context,
                                            durationMinutes = durationMinutes,
                                            goalTitle = goalInput,
                                            strictMode = strictMode,
                                            allowedPackages = selectedPackages
                                        )
                                        Toast.makeText(
                                            context,
                                            "بدأ وقت الدراسة لمدة $durationMinutes دقيقة!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("study_focus_start_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Text(
                                        text = "بدء وقت الدراسة وحظر التطبيقات الأخرى",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }

                    // Whitelist Apps Selector Header
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            modifier = Modifier.fillMaxWidth()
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
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "التطبيقات المسموح بها أثناء الدراسة",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = SlateText
                                        )
                                        Text(
                                            text = "ضع علامة ✓ على التطبيقات التي تحتاجها فقط (الحاسبة، PDF، القاموس...). أي تطبيق غير محدد سيتم حظره.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MutedSlate
                                        )
                                    }
                                    Surface(
                                        color = EmeraldGreenContainer,
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        val count = (selectedPackages - context.packageName).size + 1
                                        Text(
                                            text = "$count مسموح",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = EmeraldGreen,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = appSearchQuery,
                                    onValueChange = { appSearchQuery = it },
                                    label = { Text("ابحث عن تطبيق في هاتفك...") },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Search, contentDescription = null)
                                    },
                                    trailingIcon = {
                                        if (appSearchQuery.isNotEmpty()) {
                                            IconButton(onClick = { appSearchQuery = "" }) {
                                                Icon(Icons.Filled.Close, contentDescription = "مسح البحث")
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                // Pinned MIMO DZ row
                                Surface(
                                    color = RoyalBlueContainer.copy(alpha = 0.65f),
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
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.MenuBook,
                                                contentDescription = "MIMO DZ",
                                                tint = RoyalBlue
                                            )
                                            Column {
                                                Text(
                                                    text = "MIMO DZ",
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = SlateText
                                                )
                                                Text(
                                                    text = "مسموح دائماً للدراسة والملخصات",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = RoyalBlue
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "مسموح",
                                            tint = EmeraldGreen
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Installed apps list
                    items(filteredApps, key = { it.packageName }) { app ->
                        val isAllowed = app.packageName in selectedPackages
                        val iconBmp = remember(app.packageName) { drawableToImageBitmap(app.icon) }
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    val updated = if (isAllowed) {
                                        selectedPackages - app.packageName
                                    } else {
                                        selectedPackages + app.packageName
                                    }
                                    selectedPackages = updated
                                    StudyFocusManager.saveAllowedPackages(context, updated)
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (iconBmp != null) {
                                    Image(
                                        bitmap = iconBmp,
                                        contentDescription = app.label,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Apps,
                                        contentDescription = app.label,
                                        tint = MutedSlate,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = app.label,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = SlateText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (app.isSuggestedStudyApp) {
                                        Text(
                                            text = "مقترح للدراسة",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldGreen
                                        )
                                    }
                                }
                                Checkbox(
                                    checked = isAllowed,
                                    onCheckedChange = { checked ->
                                        val updated = if (checked) {
                                            selectedPackages + app.packageName
                                        } else {
                                            selectedPackages - app.packageName
                                        }
                                        selectedPackages = updated
                                        StudyFocusManager.saveAllowedPackages(context, updated)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showStopDialog) {
        AlertDialog(
            onDismissRequest = { showStopDialog = false },
            title = { Text("إنهاء وقت الدراسة؟") },
            text = { Text("سيتم رفع الحظر عن جميع التطبيقات فوراً.") },
            confirmButton = {
                Button(
                    onClick = {
                        showStopDialog = false
                        StudyFocusManager.stopSessionEarly(context)
                        runCatching { context.findActivity()?.stopLockTask() }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("إيقاف الجلسة")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStopDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    if (showAccessibilityDisclosure) {
        AlertDialog(
            onDismissRequest = { showAccessibilityDisclosure = false },
            title = { Text("تفعيل حظر التطبيقات") },
            text = {
                Text(
                    "لتمكين «وقت الدراسة» من حظر التطبيقات المشتتة عند فتحها خارج MIMO DZ، يرجى تفعيل خدمة إمكانية الوصول الخاصة بـ MIMO DZ.\n\n" +
                        "يقرأ التطبيق اسم الحزمة (Package Name) فقط محلياً على هاتفك لإرجاعك لشاشة التركيز ولا يجمع أو يرسل أي محتوى أو بيانات شاشة."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAccessibilityDisclosure = false
                        StudyFocusManager.openAccessibilitySettings(context)
                    }
                ) {
                    Text("الانتقال للإعدادات")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAccessibilityDisclosure = false }) {
                    Text("لاحقاً")
                }
            }
        )
    }
}

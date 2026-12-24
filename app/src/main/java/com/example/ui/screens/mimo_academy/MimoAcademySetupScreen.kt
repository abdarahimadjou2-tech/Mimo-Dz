package com.example.ui.screens.mimo_academy

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AlgerianData
import com.example.teacher.BacStream
import com.example.teacher.MathMascotMood
import com.example.ui.screens.mimo_teacher.MimoTeacherMascot
import com.example.ui.theme.AcademyNavy
import com.example.ui.theme.AcademyTeal
import com.example.ui.theme.AcademyTealContainer
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.CardWhite
import com.example.ui.theme.MimoHighlighterGold
import com.example.ui.theme.MimoHighlighterMint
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
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.TajawalFontFamily
import com.example.ui.theme.VerifiedGold

private data class AcademicYearItem(
    val code: String,
    val titleAr: String,
    val subtitleAr: String,
    val unlocked: Boolean
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MimoAcademySetupScreen(
    initialStream: BacStream,
    initialWilayaCode: Int,
    initialNickname: String,
    initialDreamMajor: String,
    initialStudyMinutes: Int,
    isEditMode: Boolean = false,
    onCancel: (() -> Unit)? = null,
    onComplete: (
        year: String,
        stream: BacStream,
        wilayaCode: Int,
        nickname: String,
        dreamMajor: String,
        dailyStudyMinutes: Int
    ) -> Unit
) {
    // 6 super clean playful steps:
    // 0 = Level (3AS), 1 = Name + Live Cover Preview, 2 = Stream, 3 = Wilaya, 4 = Dream Major Signpost, 5 = Study Time Dial
    val totalSteps = 6
    var step by remember { mutableIntStateOf(if (isEditMode) 2 else 0) }
    var selectedYear by remember { mutableStateOf("3AS") }
    var selectedStream by remember { mutableStateOf(initialStream) }
    var selectedWilayaCode by remember { mutableIntStateOf(initialWilayaCode.coerceIn(1, 58)) }
    var nickname by remember { mutableStateOf(initialNickname) }
    var dreamMajor by remember { mutableStateOf(initialDreamMajor.ifBlank { ACADEMY_DREAM_MAJORS.first().nameAr }) }
    var studyMinutes by remember { mutableIntStateOf(initialStudyMinutes.coerceIn(15, 180)) }
    var wilayaSearch by remember { mutableStateOf("") }
    val daysLeft = remember { academyDaysUntilBac() }

    val handleBack: () -> Unit = {
        if (step > 0) step-- else onCancel?.invoke()
    }
    BackHandler(enabled = step > 0 || onCancel != null, onBack = handleBack)

    val years = remember {
        listOf(
            AcademicYearItem("3AS", "الثالثة ثانوي • بكالوريا", "مفتوحة بالكامل • كل المواد والدروس والتمارين", true),
            AcademicYearItem("2AS", "الثانية ثانوي", "قريباً بعد استكمال محتوى البكالوريا", false),
            AcademicYearItem("1AS", "الأولى ثانوي", "قريباً ضمن خارطة أكاديمية MIMO DZ", false),
            AcademicYearItem("4AM", "الرابعة متوسط • بيام", "قريباً ضمن المسار المتوسط", false)
        )
    }

    MimoTactileBackground(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Stepped Progress Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = handleBack,
                    modifier = Modifier.testTag("setup_back_btn")
                ) {
                    Icon(
                        imageVector = if (step == 0 && onCancel != null) Icons.Rounded.Close else Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "رجوع",
                        tint = AcademyNavy
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    MimoTactileProgressSegments(
                        totalSteps = totalSteps,
                        currentStep = step
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(RoyalBlueContainer)
                        .border(1.2.dp, MimoInkBorder.copy(alpha = 0.5f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "${step + 1}/$totalSteps",
                        color = RoyalBlue,
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp
                    )
                }
            }

            // Step Content
            Box(modifier = Modifier.weight(1f)) {
                AnimatedContent(targetState = step, label = "setup_step_anim") { currentStep ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        when (currentStep) {
                            // Step 0: Academic Level & Welcome
                            0 -> {
                                item {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        MimoTeacherMascot(mood = MathMascotMood.CELEBRATING, size = 82.dp)
                                        MimoHighlightedTitle(
                                            text = "مرحبا بك في MIMO DZ!",
                                            highlightColor = MimoHighlighterGold,
                                            fontSize = 21.sp,
                                            tiltDegrees = -1.5f
                                        )
                                        Text(
                                            text = "رحلتك المنظمة نحو البكالوريا تبدأ هنا • باقي $daysLeft يوم على الامتحان!",
                                            color = MutedSlate,
                                            fontFamily = TajawalFontFamily,
                                            fontSize = 13.5.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                                items(years.size) { idx ->
                                    val y = years[idx]
                                    val selected = selectedYear == y.code && y.unlocked
                                    MimoTactileCard(
                                        containerColor = if (selected) MimoTintMint else if (y.unlocked) CardWhite else Color(0xFFF1F5F9),
                                        borderColor = if (selected) AcademyTeal else if (y.unlocked) MimoInkBorder else Color(0xFFCBD5E1),
                                        cornerRadius = 18.dp,
                                        shadowOffset = if (y.unlocked) 3.5.dp else 1.dp,
                                        onClick = if (y.unlocked) ({ selectedYear = y.code }) else null,
                                        testTag = "setup_year_${y.code}"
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
                                                    .size(46.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(if (selected) AcademyTeal else if (y.unlocked) RoyalBlueContainer else Color(0xFFE2E8F0))
                                                    .border(1.3.dp, if (y.unlocked) MimoInkBorder else Color.Transparent, RoundedCornerShape(14.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (y.unlocked) {
                                                    Text(
                                                        text = y.code,
                                                        color = if (selected) Color.White else RoyalBlue,
                                                        fontFamily = CairoFontFamily,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 13.sp
                                                    )
                                                } else {
                                                    Icon(Icons.Rounded.Lock, contentDescription = "مقفل", tint = MutedSlate, modifier = Modifier.size(20.dp))
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = y.titleAr,
                                                    color = if (y.unlocked) AcademyNavy else MutedSlate,
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.5.sp
                                                )
                                                Text(
                                                    text = y.subtitleAr,
                                                    color = MutedSlate,
                                                    fontFamily = TajawalFontFamily,
                                                    fontSize = 11.5.sp
                                                )
                                            }
                                            if (selected) {
                                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = AcademyTeal, modifier = Modifier.size(24.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            // Step 1: Name + Live Personalized MIMO DZ Binder Cover Preview
                            1 -> {
                                item {
                                    MimoHighlightedTitle(
                                        text = "واش سميتك؟",
                                        highlightColor = MimoHighlighterGold,
                                        fontSize = 23.sp,
                                        tiltDegrees = -2f
                                    )
                                }
                                item {
                                    Text(
                                        text = "باش نخصّصلك غلاف مسارك في أكاديمية MIMO DZ",
                                        color = MutedSlate,
                                        fontFamily = TajawalFontFamily,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                item {
                                    // Live Personalized MIMO DZ Binder/Badge Cover Preview
                                    val previewName = nickname.trim().ifBlank { "اسمك هنا" }
                                    Box(
                                        modifier = Modifier
                                            .padding(vertical = 8.dp)
                                            .width(210.dp)
                                            .rotate(-1.8f),
                                        contentAlignment = Alignment.TopCenter
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 24.dp)
                                                .fillMaxWidth()
                                                .height(220.dp)
                                                .clip(RoundedCornerShape(22.dp))
                                                .background(
                                                    Brush.linearGradient(listOf(RoyalBlue, RoyalBlueDark))
                                                )
                                                .border(2.2.dp, MimoInkBorder, RoundedCornerShape(22.dp))
                                                .padding(18.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(CardWhite)
                                                    .border(1.4.dp, MimoInkBorder, RoundedCornerShape(16.dp))
                                                    .padding(horizontal = 14.dp, vertical = 18.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = "MIMO DZ",
                                                    color = RoyalBlue,
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 13.sp
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(1.5.dp)
                                                        .background(MimoHighlighterGold)
                                                )
                                                Text(
                                                    text = previewName,
                                                    color = AcademyNavy,
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 20.sp,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                    textAlign = TextAlign.Center
                                                )
                                                Text(
                                                    text = "مسار البكالوريا • 3AS",
                                                    color = MutedSlate,
                                                    fontFamily = TajawalFontFamily,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }
                                        // Mascot peeking over the top of the cover!
                                        MimoTeacherMascot(mood = MathMascotMood.HAPPY, size = 56.dp)
                                    }
                                }
                                item {
                                    OutlinedTextField(
                                        value = nickname,
                                        onValueChange = { if (it.length <= 24) nickname = it },
                                        label = { Text("اكتب اسمك أو لقبك", fontFamily = TajawalFontFamily) },
                                        placeholder = { Text("مثال: أمين / سارة / ياسين", fontFamily = TajawalFontFamily) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MimoInkBorder,
                                            unfocusedBorderColor = MimoInkBorder.copy(alpha = 0.55f),
                                            focusedContainerColor = CardWhite,
                                            unfocusedContainerColor = CardWhite
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("setup_nickname_input")
                                    )
                                }
                            }

                            // Step 2: Stream Picker (2-column bold tactile cards)
                            2 -> {
                                item {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        MimoHighlightedTitle(
                                            text = "واش شعبتك؟",
                                            highlightColor = MimoHighlighterMint,
                                            fontSize = 23.sp,
                                            tiltDegrees = -1.5f
                                        )
                                        Text(
                                            text = "التطبيق يعرضلك غير دروس وتمارين ومواضيع ومعاملات شعبتك!",
                                            color = MutedSlate,
                                            fontFamily = TajawalFontFamily,
                                            fontSize = 13.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                                val streamPairs = BacStream.entries.chunked(2)
                                items(streamPairs.size) { rowIdx ->
                                    val pair = streamPairs[rowIdx]
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        pair.forEachIndexed { colIdx, stream ->
                                            val selected = selectedStream == stream
                                            val tint = mimoPastelTintForIndex(rowIdx * 2 + colIdx)
                                            MimoTactileCard(
                                                modifier = Modifier.weight(1f),
                                                containerColor = if (selected) RoyalBlueContainer else tint,
                                                borderColor = if (selected) RoyalBlue else MimoInkBorder,
                                                borderWidth = if (selected) 2.2.dp else 1.4.dp,
                                                cornerRadius = 20.dp,
                                                shadowOffset = if (selected) 4.dp else 2.5.dp,
                                                onClick = { selectedStream = stream },
                                                testTag = "setup_stream_${stream.name}"
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(14.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(50.dp)
                                                            .clip(RoundedCornerShape(14.dp))
                                                            .background(if (selected) RoyalBlue else CardWhite)
                                                            .border(1.4.dp, MimoInkBorder, RoundedCornerShape(14.dp)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(stream.emoji, fontSize = 24.sp)
                                                    }
                                                    Text(
                                                        text = stream.labelAr,
                                                        color = AcademyNavy,
                                                        fontFamily = CairoFontFamily,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 13.sp,
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 2
                                                    )
                                                    if (selected) {
                                                        Box(
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(50))
                                                                .background(RoyalBlue)
                                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                                        ) {
                                                            Text(
                                                                text = "مختارة ✓",
                                                                color = Color.White,
                                                                fontFamily = CairoFontFamily,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 10.sp
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        if (pair.size == 1) Box(modifier = Modifier.weight(1f))
                                    }
                                }
                            }

                            // Step 3: Wilaya Picker (searchable 58 wilayas!)
                            3 -> {
                                val currentWilaya = AlgerianData.wilayas.firstOrNull { it.code == selectedWilayaCode }
                                val filteredWilayas = AlgerianData.wilayas.filter {
                                    val q = wilayaSearch.trim()
                                    q.isBlank() || it.nameAr.contains(q, ignoreCase = true) || it.code.toString().contains(q)
                                }.take(24)

                                item {
                                    MimoHighlightedTitle(
                                        text = "منين راك تقرا؟",
                                        highlightColor = MimoHighlighterGold,
                                        fontSize = 22.sp,
                                        tiltDegrees = -1.4f
                                    )
                                }
                                item {
                                    // Highlighted active Wilaya start-point banner
                                    MimoTactileCard(
                                        containerColor = MimoTintSky,
                                        borderColor = RoyalBlue,
                                        cornerRadius = 18.dp,
                                        shadowOffset = 3.dp
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                                    .background(RoyalBlue)
                                                    .border(1.4.dp, MimoInkBorder, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Color.White)
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "نقطة انطلاقك • ولاية ${currentWilaya?.code ?: selectedWilayaCode}",
                                                    color = MutedSlate,
                                                    fontFamily = TajawalFontFamily,
                                                    fontSize = 11.sp
                                                )
                                                Text(
                                                    text = currentWilaya?.nameAr ?: "الجزائر",
                                                    color = AcademyNavy,
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 17.sp
                                                )
                                            }
                                        }
                                    }
                                }
                                item {
                                    OutlinedTextField(
                                        value = wilayaSearch,
                                        onValueChange = { wilayaSearch = it },
                                        placeholder = { Text("ابحث عن ولايتك (الاسم أو الرقم)...", fontFamily = TajawalFontFamily) },
                                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = RoyalBlue) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MimoInkBorder,
                                            unfocusedBorderColor = MimoInkBorder.copy(alpha = 0.5f),
                                            focusedContainerColor = CardWhite,
                                            unfocusedContainerColor = CardWhite
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("setup_wilaya_search")
                                    )
                                }
                                item {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        filteredWilayas.forEach { w ->
                                            val active = w.code == selectedWilayaCode
                                            Surface(
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable { selectedWilayaCode = w.code }
                                                    .testTag("setup_wilaya_${w.code}"),
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (active) RoyalBlue else CardWhite,
                                                border = BorderStroke(1.3.dp, if (active) MimoInkBorder else Color(0xFFCBD5E1))
                                            ) {
                                                Text(
                                                    text = "${w.code} ${w.nameAr}",
                                                    color = if (active) Color.White else AcademyNavy,
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                                                    fontSize = 12.sp,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Step 4: Dream Major Directional Signpost!
                            4 -> {
                                item {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        MimoTeacherMascot(mood = MathMascotMood.HAPPY, size = 60.dp)
                                        MimoHighlightedTitle(
                                            text = "واش حلمك بعد الباك؟",
                                            highlightColor = MimoHighlighterGold,
                                            fontSize = 21.sp,
                                            tiltDegrees = -1.5f
                                        )
                                    }
                                }
                                item {
                                    // Directional Signpost Layout
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        // Center signpost pole
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopCenter)
                                                .width(8.dp)
                                                .height((ACADEMY_DREAM_MAJORS.size * 58).dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(RoyalBlueDark)
                                                .border(1.4.dp, MimoInkBorder, RoundedCornerShape(6.dp))
                                        )
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 6.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            ACADEMY_DREAM_MAJORS.forEachIndexed { idx, major ->
                                                val selected = dreamMajor == major.nameAr
                                                val alignRight = idx % 2 == 0
                                                val signTint = listOf(MimoTintSky, MimoTintMint, MimoTintAmber, MimoTintLavender, MimoTintCyan, MimoTintRose)[idx % 6]

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = if (alignRight) Arrangement.Start else Arrangement.End
                                                ) {
                                                    MimoTactileCard(
                                                        modifier = Modifier.fillMaxWidth(0.76f),
                                                        containerColor = if (selected) RoyalBlue else signTint,
                                                        borderColor = MimoInkBorder,
                                                        borderWidth = if (selected) 2.dp else 1.4.dp,
                                                        cornerRadius = 16.dp,
                                                        shadowOffset = if (selected) 4.dp else 2.5.dp,
                                                        tiltDegrees = if (alignRight) -1.2f else 1.2f,
                                                        onClick = { dreamMajor = major.nameAr },
                                                        testTag = "setup_major_$idx"
                                                    ) {
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            Text(major.emoji, fontSize = 20.sp)
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Text(
                                                                    text = major.nameAr,
                                                                    color = if (selected) Color.White else AcademyNavy,
                                                                    fontFamily = CairoFontFamily,
                                                                    fontWeight = FontWeight.ExtraBold,
                                                                    fontSize = 13.sp,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                                Text(
                                                                    text = "معدل مستهدف ≈ ${major.recommendedGpa}",
                                                                    color = if (selected) Color.White.copy(alpha = 0.85f) else MutedSlate,
                                                                    fontFamily = TajawalFontFamily,
                                                                    fontSize = 10.5.sp
                                                                )
                                                            }
                                                            if (selected) {
                                                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MimoHighlighterGold, modifier = Modifier.size(20.dp))
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Step 5: Interactive Circular Daily Study-Time Dial!
                            5 -> {
                                item {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        MimoHighlightedTitle(
                                            text = "قداش تقرا كل يوم؟",
                                            highlightColor = MimoHighlighterMint,
                                            fontSize = 22.sp,
                                            tiltDegrees = -1.2f
                                        )
                                        Text(
                                            text = "اضبط هدفك اليومي وشوف مجموع ساعاتك حتى يوم الباك",
                                            color = MutedSlate,
                                            fontFamily = TajawalFontFamily,
                                            fontSize = 13.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                                item {
                                    MimoTactileCard(
                                        containerColor = CardWhite,
                                        borderColor = MimoInkBorder,
                                        cornerRadius = 24.dp,
                                        shadowOffset = 4.dp
                                    ) {
                                        Box(modifier = Modifier.padding(16.dp)) {
                                            MimoStudyTimeDial(
                                                minutes = studyMinutes,
                                                daysUntilBac = daysLeft,
                                                onMinutesChange = { studyMinutes = it },
                                                accentColor = RoyalBlue
                                            )
                                        }
                                    }
                                }
                                item {
                                    MimoStickyNoteCard(
                                        title = "نصيحة MIMO DZ الذهبية",
                                        text = "الاستمرارية على $studyMinutes دقيقة يومياً أحسن من 5 ساعات متقطعة. تقدر تعدّل هدفك في أي وقت من الأدوات!"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Sticky Bottom Primary CTA
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = CardWhite.copy(alpha = 0.94f),
                shadowElevation = 6.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    MimoTactileButton(
                        text = if (step < totalSteps - 1) "التالي ◀" else if (isEditMode) "حفظ الإعدادات ✓" else "ابدأ رحلتي في MIMO DZ 🚀",
                        onClick = {
                            if (step < totalSteps - 1) {
                                step++
                            } else {
                                onComplete(
                                    selectedYear,
                                    selectedStream,
                                    selectedWilayaCode,
                                    nickname.trim().ifBlank { "بطل الباك" },
                                    dreamMajor,
                                    studyMinutes
                                )
                            }
                        },
                        containerColor = if (step == totalSteps - 1) AcademyTeal else RoyalBlue,
                        ledgeColor = AcademyNavy,
                        fontSize = 15.sp,
                        testTag = "setup_next_btn"
                    )
                }
            }
        }
    }
}

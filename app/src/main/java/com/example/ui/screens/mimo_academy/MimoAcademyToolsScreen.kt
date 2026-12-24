package com.example.ui.screens.mimo_academy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AlgerianData
import com.example.teacher.BacFullSuggestedExam
import com.example.teacher.BacMathCurriculum
import com.example.teacher.BacMathOfficialExams
import com.example.teacher.MimoTeacherProgressManager
import com.example.ui.theme.AcademyNavy
import com.example.ui.theme.AcademyTeal
import com.example.ui.theme.AcademyTealContainer
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.MimoHighlighterGold
import com.example.ui.theme.MimoInkBorder
import com.example.ui.theme.MimoTintAmber
import com.example.ui.theme.MimoTintMint
import com.example.ui.theme.MimoTintRose
import com.example.ui.theme.MimoTintSky
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.TajawalFontFamily
import com.example.ui.theme.VerifiedGold

@Composable
fun MimoAcademyToolsScreen(
    onOpenGpaCalculator: () -> Unit,
    onOpenScratchpad: () -> Unit,
    onOpenStudyFocus: () -> Unit,
    onOpenExamPaper: (BacFullSuggestedExam) -> Unit,
    onEditSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val progress by MimoTeacherProgressManager.progress.collectAsState()
    val stream = progress.selectedStream
    val officialSubjects = remember(stream) { officialSubjectsSorted(stream) }
    val streamExams = remember(officialSubjects, stream) {
        officialSubjects.flatMap { BacMathOfficialExams.fullExamsFor(it, stream) }.distinctBy { it.id }
    }
    val streamUnits = remember(officialSubjects, stream) {
        officialSubjects.flatMap { BacMathCurriculum.unitsFor(it, stream) }
    }
    val completedUnitsCount = remember(streamUnits, stream, progress) {
        streamUnits.count { MimoTeacherProgressManager.unitCompletionPercent(it, stream, progress) >= 80 }
    }
    val wilayaName = remember(progress.homeWilayaCode) {
        AlgerianData.wilayas.firstOrNull { it.code == progress.homeWilayaCode }?.displayName ?: "16 الجزائر"
    }
    val daysLeft = remember { academyDaysUntilBac() }

    MimoTactileBackground(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("academy_tools_list"),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        MimoHighlightedTitle(
                            text = "أدواتي وخطة المراجعة",
                            highlightColor = MimoHighlighterGold,
                            fontSize = 18.sp,
                            tiltDegrees = -1.2f
                        )
                        Text(
                            text = "${stream.labelAr} • $wilayaName",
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
                        onClick = onEditSetup,
                        testTag = "tools_edit_setup_btn"
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(16.dp))
                            Text(
                                text = "تعديل",
                                color = RoyalBlue,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Interactive Circular Study Time Dial right inside Tools!
            item {
                MimoTactileCard(
                    containerColor = CardWhite,
                    borderColor = MimoInkBorder,
                    cornerRadius = 24.dp,
                    shadowOffset = 4.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "ساعة هدفي اليومي",
                            color = AcademyNavy,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.5.sp
                        )
                        MimoStudyTimeDial(
                            minutes = progress.dailyStudyMinutes.coerceIn(15, 180),
                            daysUntilBac = daysLeft,
                            onMinutesChange = { mins ->
                                MimoTeacherProgressManager.setDailyStudyMinutes(context, mins)
                            },
                            accentColor = RoyalBlue
                        )
                    }
                }
            }

            // Primary Tool Cards
            item {
                Text(
                    text = "أدواتك الأساسية",
                    color = AcademyNavy,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ToolGridCard(
                        title = "حاسبة معدل الباك",
                        subtitle = "معاملات ${stream.labelAr}",
                        icon = Icons.Rounded.Calculate,
                        accent = RoyalBlue,
                        bg = MimoTintSky,
                        onClick = onOpenGpaCalculator,
                        modifier = Modifier.weight(1f),
                        testTag = "tools_open_gpa"
                    )
                    ToolGridCard(
                        title = "مؤقت التركيز",
                        subtitle = "بومودورو + حجب التشتيت",
                        icon = Icons.Rounded.Timer,
                        accent = AcademyTeal,
                        bg = MimoTintMint,
                        onClick = onOpenStudyFocus,
                        modifier = Modifier.weight(1f),
                        testTag = "tools_open_focus"
                    )
                }
            }

            item {
                ToolRowCard(
                    title = "المسودة الرقمية الذكية",
                    subtitle = "جرّب حلك ودوّن قوانينك وأفكارك قبل النظر للحل النموذجي",
                    icon = Icons.Rounded.Edit,
                    accent = VerifiedGold,
                    bg = MimoTintAmber,
                    onClick = onOpenScratchpad,
                    testTag = "tools_open_scratchpad"
                )
            }

            // Suggested Quick Exam Paper
            streamExams.firstOrNull()?.let { sampleExam ->
                item {
                    ToolRowCard(
                        title = "ابدأ اختبار /20 مقترح الآن",
                        subtitle = sampleExam.title,
                        icon = Icons.Rounded.Assignment,
                        accent = DangerRed,
                        bg = MimoTintRose,
                        onClick = { onOpenExamPaper(sampleExam) },
                        testTag = "tools_open_quick_exam"
                    )
                }
            }

            // Achievement Stamp / Seal Summary
            item {
                MimoTactileCard(
                    containerColor = AcademyTealContainer.copy(alpha = 0.45f),
                    borderColor = AcademyTeal,
                    cornerRadius = 22.dp,
                    shadowOffset = 3.5.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MimoWilayaAchievementBadge(
                            wilayaName = wilayaName,
                            stationLabel = "$completedUnitsCount/${streamUnits.size} محطة",
                            accentColor = AcademyTeal,
                            modifier = Modifier.size(92.dp)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "وسام التميز — ${stream.labelAr}",
                                color = AcademyNavy,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "أكملت $completedUnitsCount من أصل ${streamUnits.size} محطة • رصيدك ${progress.xp} XP • سلسلة ${progress.streakDays} يوم",
                                color = MutedSlate,
                                fontFamily = TajawalFontFamily,
                                fontSize = 11.5.sp,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolGridCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    MimoTactileCard(
        modifier = modifier,
        containerColor = bg,
        borderColor = MimoInkBorder,
        cornerRadius = 18.dp,
        shadowOffset = 3.5.dp,
        onClick = onClick,
        testTag = testTag
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(CardWhite)
                    .border(1.4.dp, accent, RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
            }
            Text(
                text = title,
                color = AcademyNavy,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = MutedSlate,
                fontFamily = TajawalFontFamily,
                fontSize = 11.sp,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun ToolRowCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    bg: Color,
    onClick: () -> Unit,
    testTag: String
) {
    MimoTactileCard(
        containerColor = bg,
        borderColor = MimoInkBorder,
        cornerRadius = 18.dp,
        shadowOffset = 3.dp,
        onClick = onClick,
        testTag = testTag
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
                    .clip(CircleShape)
                    .background(CardWhite)
                    .border(1.4.dp, accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    color = AcademyNavy,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
                Text(
                    text = subtitle,
                    color = MutedSlate,
                    fontFamily = TajawalFontFamily,
                    fontSize = 11.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = accent)
        }
    }
}

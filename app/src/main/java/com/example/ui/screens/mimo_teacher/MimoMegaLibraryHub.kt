package com.example.ui.screens.mimo_teacher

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.teacher.BacMathCurriculum
import com.example.teacher.BacMathOfficialExams
import com.example.teacher.BacStream
import com.example.teacher.BacSubject
import com.example.teacher.MimoTeacherProgress
import com.example.teacher.MimoTeacherProgressManager
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.SlateText
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.VerifiedGold
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Compact global mega-library summary strip showing live counts across all 13 BAC subjects.
 */
@Composable
fun MimoGlobalLibraryStatsStrip(
    onOpenHub: () -> Unit,
    onOpenGpa: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalStats = remember { BacMathCurriculum.totalGlobalStats() }
    val totalExams = remember { BacMathOfficialExams.fullExams.size }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = CardWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DividerGray)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📚 مكتبة البكالوريا الشاملة (كل الشعب)",
                    fontWeight = FontWeight.ExtraBold,
                    color = SlateText,
                    fontSize = 12.5.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(9.dp))
                            .clickable(onClick = onOpenGpa)
                            .testTag("open_gpa_calc_btn"),
                        color = Color(0xFFDCFCE7),
                        shape = RoundedCornerShape(9.dp)
                    ) {
                        Text(
                            text = "🧮 معدلي",
                            color = Color(0xFF166534),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(9.dp))
                            .clickable(onClick = onOpenHub)
                            .testTag("open_all_subjects_hub_btn"),
                        color = RoyalBlue.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(9.dp)
                    ) {
                        Text(
                            text = "الكل (13)",
                            color = RoyalBlue,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LibraryStatPill(label = "وحدة", value = "${totalStats.unitCount}", color = Color(0xFF1877F2), modifier = Modifier.weight(1f))
                LibraryStatPill(label = "درس", value = "${totalStats.lessonCount}", color = Color(0xFF059669), modifier = Modifier.weight(1f))
                LibraryStatPill(label = "تمرين", value = "${totalStats.exerciseCount}", color = Color(0xFF7C3AED), modifier = Modifier.weight(1f))
                LibraryStatPill(label = "سؤال", value = "${totalStats.quizCount}", color = Color(0xFFB45309), modifier = Modifier.weight(1f))
                LibraryStatPill(label = "بكالوريا", value = "$totalExams", color = Color(0xFFDC2626), modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun LibraryStatPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.09f))
            .padding(vertical = 6.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = value, color = color, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
        Text(text = label, color = SlateText.copy(alpha = 0.8f), fontSize = 9.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

/**
 * Full-width modal directory grid for browsing ALL 13 Algerian BAC subjects across all 6 streams.
 */
@Composable
fun MimoAllSubjectsHubDialog(
    stream: BacStream,
    currentSubject: BacSubject,
    progress: MimoTeacherProgress,
    onSelectSubject: (BacSubject) -> Unit,
    onOpenGpa: () -> Unit,
    onDismiss: () -> Unit
) {
    var filterMode by remember { mutableIntStateOf(0) } // 0 = كل المواد (13), 1 = مواد شعبتي
    val shownSubjects = remember(filterMode, stream) {
        if (filterMode == 1) BacSubject.subjectsFor(stream) else BacSubject.entries
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 680.dp)
                .clip(RoundedCornerShape(24.dp)),
            color = SurfaceBackground,
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(RoyalBlueDark, RoyalBlue)))
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "📚 مكتبة المعلم MIMO الكاملة",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "13 مادة • 6 شعب • ${BacMathCurriculum.allUnits.size} وحدة • ${BacMathOfficialExams.fullExams.size} بكالوريا مقترحة",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.5.sp
                            )
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_hub_dialog_btn")) {
                            Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = Color.White)
                        }
                    }
                }

                // Filter segmented toggle + GPA shortcut
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val myCount = BacSubject.subjectsFor(stream).size
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { filterMode = 0 }
                            .testTag("hub_filter_all"),
                        color = if (filterMode == 0) SlateText else CardWhite,
                        border = if (filterMode == 0) null else BorderStroke(1.dp, DividerGray),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "كل المواد (13)",
                            color = if (filterMode == 0) Color.White else SlateText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 9.dp)
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { filterMode = 1 }
                            .testTag("hub_filter_stream"),
                        color = if (filterMode == 1) RoyalBlue else CardWhite,
                        border = if (filterMode == 1) null else BorderStroke(1.dp, DividerGray),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "مواد شعبتي ($myCount)",
                            color = if (filterMode == 1) Color.White else SlateText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 9.dp)
                        )
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(shownSubjects, key = { it.code }) { subj ->
                        val active = subj == currentSubject
                        val accent = Color(subj.accentHex)
                        val isOfficial = subj.isOfficialFor(stream)
                        val coef = stream.coefficientFor(subj)
                        val units = BacMathCurriculum.allUnitsFor(subj)
                        val avgCompletion = if (units.isEmpty()) 0 else {
                            units.map { u -> MimoTeacherProgressManager.unitCompletionPercent(u, stream, progress) }.average().roundToInt()
                        }
                        val examCount = BacMathOfficialExams.fullExams.count { it.subject == subj }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectSubject(subj)
                                    onDismiss()
                                }
                                .testTag("hub_subject_${subj.code}"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (active) accent.copy(alpha = 0.08f) else CardWhite
                            ),
                            border = BorderStroke(if (active) 2.dp else 1.dp, if (active) accent else DividerGray)
                        ) {
                            Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = subj.emoji, fontSize = 20.sp)
                                    Surface(
                                        color = if (isOfficial) accent.copy(alpha = 0.14f) else InputBackground,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = if (isOfficial) "معامل $coef" else "إثرائي",
                                            color = if (isOfficial) accent else MutedSlate,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = subj.shortLabelAr,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SlateText,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${units.size} وحدات • $examCount باك",
                                    color = MutedSlate,
                                    fontSize = 10.5.sp
                                )
                                LinearProgressIndicator(
                                    progress = { avgCompletion / 100f },
                                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)),
                                    color = if (avgCompletion == 100) EmeraldGreen else accent,
                                    trackColor = InputBackground
                                )
                            }
                        }
                    }
                }

                // Bottom GPA launcher button
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            onDismiss()
                            onOpenGpa()
                        }
                        .testTag("hub_open_gpa_btn"),
                    color = Color(0xFF166534),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "🧮 افتح حاسبة معدل البكالوريا (${stream.shortLabelAr})",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }
        }
    }
}

private data class GpaSubjectEntry(
    val key: String,
    val labelAr: String,
    val emoji: String,
    val coef: Int,
    val isSport: Boolean = false
)

private fun officialGpaEntriesFor(stream: BacStream): List<GpaSubjectEntry> = when (stream) {
    BacStream.SCI -> listOf(
        GpaSubjectEntry("ns", "علوم الطبيعة والحياة", "🧬", 6),
        GpaSubjectEntry("phy", "العلوم الفيزيائية", "⚛️", 5),
        GpaSubjectEntry("math", "الرياضيات", "📐", 5),
        GpaSubjectEntry("ar", "اللغة العربية وآدابها", "✒️", 3),
        GpaSubjectEntry("hg", "التاريخ والجغرافيا", "📜", 2),
        GpaSubjectEntry("fr", "اللغة الفرنسية", "🇫🇷", 2),
        GpaSubjectEntry("en", "اللغة الإنجليزية", "🇬🇧", 2),
        GpaSubjectEntry("is", "العلوم الإسلامية", "🕌", 2),
        GpaSubjectEntry("ph", "الفلسفة", "🧠", 2),
        GpaSubjectEntry("sport", "التربية البدنية", "🏃", 1, isSport = true)
    )
    BacStream.MATH -> listOf(
        GpaSubjectEntry("math", "الرياضيات", "📐", 7),
        GpaSubjectEntry("phy", "العلوم الفيزيائية", "⚛️", 6),
        GpaSubjectEntry("ar", "اللغة العربية وآدابها", "✒️", 3),
        GpaSubjectEntry("ns", "علوم الطبيعة والحياة", "🧬", 2),
        GpaSubjectEntry("hg", "التاريخ والجغرافيا", "📜", 2),
        GpaSubjectEntry("fr", "اللغة الفرنسية", "🇫🇷", 2),
        GpaSubjectEntry("en", "اللغة الإنجليزية", "🇬🇧", 2),
        GpaSubjectEntry("is", "العلوم الإسلامية", "🕌", 2),
        GpaSubjectEntry("ph", "الفلسفة", "🧠", 2),
        GpaSubjectEntry("sport", "التربية البدنية", "🏃", 1, isSport = true)
    )
    BacStream.TECH -> listOf(
        GpaSubjectEntry("tech", "التكنولوجيا (الهندسة)", "⚙️", 7),
        GpaSubjectEntry("math", "الرياضيات", "📐", 6),
        GpaSubjectEntry("phy", "العلوم الفيزيائية", "⚛️", 6),
        GpaSubjectEntry("ar", "اللغة العربية وآدابها", "✒️", 3),
        GpaSubjectEntry("hg", "التاريخ والجغرافيا", "📜", 2),
        GpaSubjectEntry("fr", "اللغة الفرنسية", "🇫🇷", 2),
        GpaSubjectEntry("en", "اللغة الإنجليزية", "🇬🇧", 2),
        GpaSubjectEntry("is", "العلوم الإسلامية", "🕌", 2),
        GpaSubjectEntry("ph", "الفلسفة", "🧠", 2),
        GpaSubjectEntry("sport", "التربية البدنية", "🏃", 1, isSport = true)
    )
    BacStream.GEST -> listOf(
        GpaSubjectEntry("acc", "التسيير المحاسبي والمالي", "📊", 6),
        GpaSubjectEntry("eco", "الاقتصاد والمناجمنت", "💹", 5),
        GpaSubjectEntry("math", "الرياضيات", "📐", 5),
        GpaSubjectEntry("hg", "التاريخ والجغرافيا", "📜", 4),
        GpaSubjectEntry("ar", "اللغة العربية وآدابها", "✒️", 3),
        GpaSubjectEntry("law", "القانون", "⚖️", 2),
        GpaSubjectEntry("ph", "الفلسفة", "🧠", 2),
        GpaSubjectEntry("is", "العلوم الإسلامية", "🕌", 2),
        GpaSubjectEntry("fr", "اللغة الفرنسية", "🇫🇷", 2),
        GpaSubjectEntry("en", "اللغة الإنجليزية", "🇬🇧", 2),
        GpaSubjectEntry("sport", "التربية البدنية", "🏃", 1, isSport = true)
    )
    BacStream.PHILO -> listOf(
        GpaSubjectEntry("ph", "الفلسفة", "🧠", 6),
        GpaSubjectEntry("ar", "اللغة العربية وآدابها", "✒️", 6),
        GpaSubjectEntry("hg", "التاريخ والجغرافيا", "📜", 4),
        GpaSubjectEntry("fr", "اللغة الفرنسية", "🇫🇷", 3),
        GpaSubjectEntry("en", "اللغة الإنجليزية", "🇬🇧", 3),
        GpaSubjectEntry("is", "العلوم الإسلامية", "🕌", 2),
        GpaSubjectEntry("math", "الرياضيات", "📐", 2),
        GpaSubjectEntry("sport", "التربية البدنية", "🏃", 1, isSport = true)
    )
    BacStream.LANG -> listOf(
        GpaSubjectEntry("ar", "اللغة العربية وآدابها", "✒️", 5),
        GpaSubjectEntry("fr", "اللغة الفرنسية", "🇫🇷", 5),
        GpaSubjectEntry("en", "اللغة الإنجليزية", "🇬🇧", 5),
        GpaSubjectEntry("tl", "اللغة الأجنبية الثالثة", "🗣️", 4),
        GpaSubjectEntry("hg", "التاريخ والجغرافيا", "📜", 2),
        GpaSubjectEntry("is", "العلوم الإسلامية", "🕌", 2),
        GpaSubjectEntry("ph", "الفلسفة", "🧠", 2),
        GpaSubjectEntry("math", "الرياضيات", "📐", 2),
        GpaSubjectEntry("sport", "التربية البدنية", "🏃", 1, isSport = true)
    )
}

/**
 * Interactive Algerian BAC Weighted GPA Simulator ("حاسبة معدل البكالوريا").
 */
@Composable
fun MimoBacGpaCalculatorDialog(
    stream: BacStream,
    onDismiss: () -> Unit
) {
    val entries = remember(stream) { officialGpaEntriesFor(stream) }
    val grades = remember(stream) {
        mutableStateMapOf<String, Float>().apply {
            entries.forEach { put(it.key, if (it.isSport) 16f else 12f) }
        }
    }
    var sportExempt by remember { mutableStateOf(false) }

    val activeEntries = entries.filterNot { it.isSport && sportExempt }
    val totalCoef = activeEntries.sumOf { it.coef }
    val weightedSum = activeEntries.sumOf { (grades[it.key] ?: 10f).toDouble() * it.coef }
    val average = if (totalCoef > 0) (weightedSum / totalCoef).toFloat() else 0f

    val mention = when {
        average >= 18f -> "ممتاز 🏆" to Color(0xFF15803D)
        average >= 16f -> "جيد جداً 🔥" to Color(0xFF059669)
        average >= 14f -> "جيد ⭐" to Color(0xFF2563EB)
        average >= 12f -> "قريب من الجيد 👍" to Color(0xFF7C3AED)
        average >= 10f -> "مقبول (ناجح) ✅" to Color(0xFFB45309)
        else -> "تحتاج دفعة إضافية 💪" to Color(0xFFDC2626)
    }

    val topCoefKeys = remember(entries) { entries.sortedByDescending { it.coef }.take(3).map { it.key }.toSet() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 700.dp)
                .clip(RoundedCornerShape(24.dp)),
            color = SurfaceBackground,
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Live GPA Header Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Color(0xFF064E3B), mention.second)))
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "🧮 حاسبة معدل البكالوريا",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.5.sp
                                )
                                Text(
                                    text = "شعبة ${stream.labelAr} • مجموع المعاملات: $totalCoef",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 11.5.sp
                                )
                            }
                            IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_gpa_dialog_btn")) {
                                Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = Color.White)
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.18f))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.2f / 20", average),
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 24.sp
                            )
                            Surface(color = Color.White, shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    text = mention.first,
                                    color = mention.second,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // Sport Exemption Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = sportExempt,
                        onCheckedChange = { sportExempt = it },
                        colors = CheckboxDefaults.colors(checkedColor = RoyalBlue)
                    )
                    Text(
                        text = "معفى من التربية البدنية (يُستثنى المعامل 1 من المجموع)",
                        color = SlateText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(entries, key = { it.key }) { item ->
                        val disabled = item.isSport && sportExempt
                        val score = grades[item.key] ?: 12f
                        val isCore = item.key in topCoefKeys

                        Surface(
                            color = if (disabled) InputBackground else CardWhite,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isCore && !disabled) VerifiedGold.copy(alpha = 0.65f) else DividerGray
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(text = item.emoji, fontSize = 15.sp)
                                        Text(
                                            text = item.labelAr,
                                            color = if (disabled) MutedSlate else SlateText,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (isCore && !disabled) {
                                            Surface(
                                                color = VerifiedGold.copy(alpha = 0.2f),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = "أساسية",
                                                    color = Color(0xFF92400E),
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = "معامل ${item.coef}  •  ${if (disabled) "معفى" else String.format(Locale.US, "%.1f", score)}",
                                        color = if (disabled) MutedSlate else RoyalBlue,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp
                                    )
                                }
                                if (!disabled) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = { grades[item.key] = (score - 0.5f).coerceIn(0f, 20f) }
                                        ) {
                                            Icon(Icons.Rounded.Remove, contentDescription = "إنقاص نصف نقطة", modifier = Modifier.size(18.dp))
                                        }
                                        Slider(
                                            value = score,
                                            onValueChange = { raw ->
                                                grades[item.key] = (raw * 2f).roundToInt() / 2f
                                            },
                                            valueRange = 0f..20f,
                                            modifier = Modifier.weight(1f),
                                            colors = SliderDefaults.colors(
                                                thumbColor = if (isCore) Color(0xFFB45309) else RoyalBlue,
                                                activeTrackColor = if (isCore) Color(0xFFB45309) else RoyalBlue
                                            )
                                        )
                                        IconButton(
                                            onClick = { grades[item.key] = (score + 0.5f).coerceIn(0f, 20f) }
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = "إضافة نصف نقطة", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

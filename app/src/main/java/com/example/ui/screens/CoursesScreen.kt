package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AlgerianData
import com.example.model.Course
import com.example.model.CourseAccentTheme
import com.example.model.CourseMode
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.MimoMascot
import com.example.ui.components.MimoMascotMood
import com.example.ui.theme.AcademyNavy
import com.example.ui.theme.AcademyTeal
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.EmeraldGreenDark
import com.example.ui.theme.IbmPlexSansArabicFontFamily
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MimoInkBorder
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ReadexProFontFamily
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueBright
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.SlateText
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedGoldContainer
import com.example.util.rememberAsyncBase64Bitmap

internal fun courseGradientColors(theme: CourseAccentTheme): List<Color> = when (theme) {
    CourseAccentTheme.COBALT -> listOf(Color(0xFF0F2557), RoyalBlue, Color(0xFF3B82F6))
    CourseAccentTheme.EMERALD -> listOf(Color(0xFF064E3B), Color(0xFF059669), EmeraldGreen)
    CourseAccentTheme.AMBER -> listOf(Color(0xFF78350F), Color(0xFFD97706), AmberGold)
    CourseAccentTheme.VIOLET -> listOf(Color(0xFF2E1065), IndigoAccent, Color(0xFF8B5CF6))
    CourseAccentTheme.OBSIDIAN -> listOf(ObsidianNavy, ObsidianSurface, Color(0xFF1E3A5F))
}

internal fun courseAccentSolid(theme: CourseAccentTheme): Color = when (theme) {
    CourseAccentTheme.COBALT -> RoyalBlue
    CourseAccentTheme.EMERALD -> EmeraldGreenDark
    CourseAccentTheme.AMBER -> VerifiedGold
    CourseAccentTheme.VIOLET -> IndigoAccent
    CourseAccentTheme.OBSIDIAN -> ObsidianElevated
}

internal fun courseModeIcon(mode: CourseMode): ImageVector = when (mode) {
    CourseMode.ONLINE -> Icons.Filled.LiveTv
    CourseMode.IN_PERSON -> Icons.Filled.LocationOn
    CourseMode.RECORDED -> Icons.Filled.PlayCircle
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoursesScreen(
    currentUser: UserProfile,
    coursesState: UiState<List<Course>>,
    enrolledCourseIds: Set<String>,
    selectedCohortFilter: String,
    selectedSubjectFilter: String?,
    busy: Boolean,
    onSelectCohortFilter: (String) -> Unit,
    onSelectSubjectFilter: (String?) -> Unit,
    onEnrollInCourse: (course: Course, phoneNumber: String, note: String, onDone: () -> Unit) -> Unit,
    onCancelEnrollment: (course: Course, onDone: () -> Unit) -> Unit
) {
    var segmentIndex by remember { mutableIntStateOf(0) } // 0 = explore, 1 = my courses
    var showCohortPickerSheet by remember { mutableStateOf(false) }
    var selectedCourse by remember { mutableStateOf<Course?>(null) }
    var enrollingCourse by remember { mutableStateOf<Course?>(null) }
    var cancellingCourse by remember { mutableStateOf<Course?>(null) }

    val allCourses = (coursesState as? UiState.Success)?.data.orEmpty()
    val myCourses = remember(allCourses, enrolledCourseIds) {
        allCourses.filter { it.id in enrolledCourseIds }
    }
    val openCount = remember(allCourses) { allCourses.count { it.openForRegistration } }
    val filteredCourses = remember(allCourses, segmentIndex, enrolledCourseIds, selectedCohortFilter, selectedSubjectFilter) {
        val base = if (segmentIndex == 1) myCourses else allCourses
        base.filter { course ->
            val cohortOk = if (segmentIndex == 1) true else course.matchesCohort(selectedCohortFilter)
            val subjectOk = selectedSubjectFilter.isNullOrBlank() || course.subject == selectedSubjectFilter
            cohortOk && subjectOk
        }
    }

    val activeCohortLabel = remember(selectedCohortFilter, currentUser.cohortKey) {
        when {
            selectedCohortFilter == "ALL" -> "جميع السنوات والشعب"
            selectedCohortFilter == currentUser.cohortKey ->
                "شعبتي (${AlgerianData.allChatCohorts.firstOrNull { it.id == currentUser.cohortKey }?.labelAr ?: AlgerianData.cohortLabel(currentUser.cohortKey)})"
            else -> AlgerianData.cohortLabel(selectedCohortFilter)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("courses_screen_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Flagship Midnight Obsidian Hero Banner
        item(key = "courses_hero") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(26.dp),
                        ambientColor = ObsidianNavy.copy(alpha = 0.28f),
                        spotColor = RoyalBlue.copy(alpha = 0.26f)
                    ),
                shape = RoundedCornerShape(26.dp),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(ObsidianNavy, ObsidianSurface, Color(0xFF173068))
                            )
                        )
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(RoyalBlueBright.copy(alpha = 0.34f), Color.Transparent),
                                center = Offset(size.width * 0.14f, size.height * 0.12f),
                                radius = size.width * 0.5f
                            ),
                            center = Offset(size.width * 0.14f, size.height * 0.12f),
                            radius = size.width * 0.5f
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(EmeraldGreen.copy(alpha = 0.22f), Color.Transparent),
                                center = Offset(size.width * 0.92f, size.height * 0.88f),
                                radius = size.width * 0.45f
                            ),
                            center = Offset(size.width * 0.92f, size.height * 0.88f),
                            radius = size.width * 0.45f
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.White.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(EmeraldGreen)
                                        )
                                        Text(
                                            text = "منظمة حسب السنة والشعبة",
                                            fontFamily = ReadexProFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White.copy(alpha = 0.94f)
                                        )
                                    }
                                }
                                Text(
                                    text = "دورات MIMO DZ",
                                    fontFamily = ReadexProFontFamily,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "سجّل في الدورات المفتوحة التي تطرحها الإدارة حسب مستواك الدراسي وموادك.",
                                    fontFamily = IbmPlexSansArabicFontFamily,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color.White.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.School,
                                        contentDescription = null,
                                        tint = AmberGold,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HeroStatTile(
                                value = openCount.toString(),
                                label = "دورة مفتوحة",
                                accent = EmeraldGreen,
                                modifier = Modifier.weight(1f)
                            )
                            HeroStatTile(
                                value = myCourses.size.toString(),
                                label = "مسجّل فيها",
                                accent = AmberGold,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { segmentIndex = 1 }
                            )
                            HeroStatTile(
                                value = allCourses.size.toString(),
                                label = "إجمالي الدورات",
                                accent = RoyalBlueBright,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Segmented Toggle: Explore vs My Courses
        item(key = "courses_segment") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, MimoInkBorder),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val tabs = listOf("استكشاف الدورات", "دوراتي (${myCourses.size})")
                    tabs.forEachIndexed { idx, label ->
                        val active = segmentIndex == idx
                        val bg by animateColorAsState(
                            targetValue = if (active) ObsidianNavy else Color.Transparent,
                            animationSpec = tween(180),
                            label = "course_seg_bg"
                        )
                        val fg by animateColorAsState(
                            targetValue = if (active) Color.White else MutedSlate,
                            animationSpec = tween(180),
                            label = "course_seg_fg"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(bg)
                                .clickable { segmentIndex = idx }
                                .padding(vertical = 10.dp)
                                .testTag("courses_segment_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontFamily = ReadexProFontFamily,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp,
                                color = fg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Cohort (Year & Stream) + Subject Filters
        if (segmentIndex == 0) {
            item(key = "courses_cohort_filters") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { showCohortPickerSheet = true }
                                .testTag("courses_cohort_picker_button"),
                            shape = RoundedCornerShape(16.dp),
                            color = CardWhite,
                            border = BorderStroke(1.dp, if (selectedCohortFilter != "ALL") RoyalBlue.copy(alpha = 0.45f) else MimoInkBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.FilterList,
                                        contentDescription = null,
                                        tint = RoyalBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = activeCohortLabel,
                                        fontFamily = ReadexProFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = SlateText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.KeyboardArrowDown,
                                    contentDescription = "تغيير الشعبة",
                                    tint = MutedSlate,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        if (!currentUser.isTeacherRole && currentUser.cohortKey.isNotBlank() && selectedCohortFilter != currentUser.cohortKey) {
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectCohortFilter(currentUser.cohortKey) },
                                shape = RoundedCornerShape(16.dp),
                                color = RoyalBlueContainer,
                                border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.25f))
                            ) {
                                Text(
                                    text = "شعبتي",
                                    fontFamily = ReadexProFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = RoyalBlue,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                )
                            }
                        } else if (selectedCohortFilter != "ALL") {
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectCohortFilter("ALL") },
                                shape = RoundedCornerShape(16.dp),
                                color = InputBackground,
                                border = BorderStroke(1.dp, MimoInkBorder)
                            ) {
                                Text(
                                    text = "الكل",
                                    fontFamily = ReadexProFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = SlateText,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }

                    // Subject Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        item(key = "subj_all") {
                            FilterChip(
                                selected = selectedSubjectFilter == null,
                                onClick = { onSelectSubjectFilter(null) },
                                label = {
                                    Text(
                                        "كل المواد",
                                        fontFamily = ReadexProFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = if (selectedSubjectFilter == null) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalBlue,
                                    selectedLabelColor = Color.White,
                                    containerColor = CardWhite,
                                    labelColor = SlateText
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedSubjectFilter == null,
                                    borderColor = MimoInkBorder,
                                    selectedBorderColor = RoyalBlue
                                )
                            )
                        }
                        items(AlgerianData.subjects, key = { it }) { subject ->
                            val selected = selectedSubjectFilter == subject
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectSubjectFilter(if (selected) null else subject) },
                                label = {
                                    Text(
                                        subject,
                                        fontFamily = ReadexProFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalBlue,
                                    selectedLabelColor = Color.White,
                                    containerColor = CardWhite,
                                    labelColor = SlateText
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MimoInkBorder,
                                    selectedBorderColor = RoyalBlue
                                )
                            )
                        }
                    }
                }
            }
        }

        // Content States
        when (coursesState) {
            is UiState.Loading -> {
                item(key = "courses_loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = RoyalBlue)
                            Text(
                                text = "جاري تحميل الدورات...",
                                fontFamily = ReadexProFontFamily,
                                fontSize = 14.sp,
                                color = MutedSlate
                            )
                        }
                    }
                }
            }

            is UiState.Error -> {
                item(key = "courses_error") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = DangerRedContainer,
                        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = coursesState.message,
                            fontFamily = IbmPlexSansArabicFontFamily,
                            color = DangerRed,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(20.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            is UiState.Success -> {
                if (filteredCourses.isEmpty()) {
                    item(key = "courses_empty") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = CardWhite,
                            border = BorderStroke(1.dp, MimoInkBorder),
                            shadowElevation = 4.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MimoMascot(
                                    mood = if (segmentIndex == 1) MimoMascotMood.HAPPY else MimoMascotMood.THINKING,
                                    size = 76.dp,
                                    animate = false
                                )
                                Text(
                                    text = if (segmentIndex == 1) {
                                        "لم تسجّل في أي دورة بعد"
                                    } else {
                                        "لا توجد دورات مطابقة حالياً"
                                    },
                                    fontFamily = ReadexProFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = AcademyNavy,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (segmentIndex == 1) {
                                        "تصفّح الدورات المتاحة لشعبتك وسجّل بنقرة واحدة لتظهر هنا."
                                    } else if (selectedCohortFilter != "ALL" || selectedSubjectFilter != null) {
                                        "جرّب عرض جميع السنوات والشعب أو إزالة فلتر المادة."
                                    } else {
                                        "ستظهر الدورات هنا فور إضافتها من طرف إدارة MIMO DZ."
                                    },
                                    fontFamily = IbmPlexSansArabicFontFamily,
                                    fontSize = 13.sp,
                                    color = MutedSlate,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 20.sp
                                )
                                if (segmentIndex == 1) {
                                    Button(
                                        onClick = { segmentIndex = 0 },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                        modifier = Modifier.padding(top = 6.dp)
                                    ) {
                                        Text(
                                            "استكشاف الدورات",
                                            fontFamily = ReadexProFontFamily,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                } else if (selectedCohortFilter != "ALL" || selectedSubjectFilter != null) {
                                    OutlinedButton(
                                        onClick = {
                                            onSelectCohortFilter("ALL")
                                            onSelectSubjectFilter(null)
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.padding(top = 6.dp)
                                    ) {
                                        Text(
                                            "عرض جميع الدورات",
                                            fontFamily = ReadexProFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = RoyalBlue
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(filteredCourses, key = { it.id }) { course ->
                        val enrolled = course.id in enrolledCourseIds
                        FlagshipCourseCard(
                            course = course,
                            isEnrolled = enrolled,
                            onCardClick = { selectedCourse = course },
                            onActionClick = {
                                if (enrolled) {
                                    selectedCourse = course
                                } else {
                                    enrollingCourse = course
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Cohort Picker Bottom Sheet
    if (showCohortPickerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCohortPickerSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CardWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 28.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "اختر السنة والشعبة",
                    fontFamily = ReadexProFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = AcademyNavy
                )
                Text(
                    text = "تُنظَّم الدورات تلقائياً حسب مستواك وشعبتك.",
                    fontFamily = IbmPlexSansArabicFontFamily,
                    fontSize = 13.sp,
                    color = MutedSlate
                )
                Spacer(modifier = Modifier.height(4.dp))
                CohortOptionRow(
                    title = "جميع السنوات والشعب",
                    subtitle = "عرض كل الدورات المتاحة على المنصة",
                    selected = selectedCohortFilter == "ALL",
                    accent = ObsidianNavy,
                    onClick = {
                        onSelectCohortFilter("ALL")
                        showCohortPickerSheet = false
                    }
                )
                HorizontalDivider(color = DividerGray, modifier = Modifier.padding(vertical = 4.dp))
                val secondaryCohorts = AlgerianData.allChatCohorts.filter { it.id.contains("AS") }
                val middleCohorts = AlgerianData.allChatCohorts.filter { it.id.contains("AM") }
                if (secondaryCohorts.isNotEmpty()) {
                    Text(
                        text = "التعليم الثانوي",
                        fontFamily = ReadexProFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = RoyalBlue
                    )
                    secondaryCohorts.forEach { cohort ->
                        CohortOptionRow(
                            title = cohort.labelAr,
                            subtitle = if (cohort.id == currentUser.cohortKey) "شعبتك الحالية" else "التعليم الثانوي",
                            selected = selectedCohortFilter == cohort.id,
                            accent = if (cohort.id == currentUser.cohortKey) EmeraldGreenDark else RoyalBlue,
                            onClick = {
                                onSelectCohortFilter(cohort.id)
                                showCohortPickerSheet = false
                            }
                        )
                    }
                }
                if (middleCohorts.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "التعليم المتوسط",
                        fontFamily = ReadexProFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = AcademyTeal
                    )
                    middleCohorts.forEach { cohort ->
                        CohortOptionRow(
                            title = cohort.labelAr,
                            subtitle = if (cohort.id == currentUser.cohortKey) "شعبتك الحالية" else "التعليم المتوسط",
                            selected = selectedCohortFilter == cohort.id,
                            accent = if (cohort.id == currentUser.cohortKey) EmeraldGreenDark else AcademyTeal,
                            onClick = {
                                onSelectCohortFilter(cohort.id)
                                showCohortPickerSheet = false
                            }
                        )
                    }
                }
            }
        }
    }

    // Course Details Bottom Sheet
    selectedCourse?.let { liveCourse ->
        val freshCourse = allCourses.firstOrNull { it.id == liveCourse.id } ?: liveCourse
        val isEnrolled = freshCourse.id in enrolledCourseIds
        ModalBottomSheet(
            onDismissRequest = { selectedCourse = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CardWhite
        ) {
            CourseDetailsSheetContent(
                course = freshCourse,
                isEnrolled = isEnrolled,
                busy = busy,
                onClose = { selectedCourse = null },
                onRegisterClick = {
                    selectedCourse = null
                    enrollingCourse = freshCourse
                },
                onCancelClick = {
                    selectedCourse = null
                    cancellingCourse = freshCourse
                }
            )
        }
    }

    // Enrollment Dialog (optional phone & note)
    enrollingCourse?.let { course ->
        EnrollCourseDialog(
            course = course,
            currentUser = currentUser,
            busy = busy,
            onDismiss = { enrollingCourse = null },
            onConfirm = { phone, note ->
                onEnrollInCourse(course, phone, note) {
                    enrollingCourse = null
                }
            }
        )
    }

    // Cancel Enrollment Confirmation Dialog
    cancellingCourse?.let { course ->
        AlertDialog(
            onDismissRequest = { cancellingCourse = null },
            containerColor = CardWhite,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    "إلغاء التسجيل في الدورة؟",
                    fontFamily = ReadexProFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = AcademyNavy
                )
            },
            text = {
                Text(
                    "هل تريد إلغاء تسجيلك في دورة «${course.title}»؟ يمكنك إعادة التسجيل لاحقاً إذا توفرت مقاعد.",
                    fontFamily = IbmPlexSansArabicFontFamily,
                    color = MutedSlate,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCancelEnrollment(course) {
                            cancellingCourse = null
                        }
                    },
                    enabled = !busy,
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("إلغاء التسجيل", fontFamily = ReadexProFontFamily, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { cancellingCourse = null }) {
                    Text("تراجع", fontFamily = ReadexProFontFamily, color = MutedSlate)
                }
            }
        )
    }
}

@Composable
private fun HeroStatTile(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.09f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                fontFamily = ReadexProFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = accent
            )
            Text(
                text = label,
                fontFamily = IbmPlexSansArabicFontFamily,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CohortOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent.copy(alpha = 0.1f) else InputBackground,
        border = BorderStroke(1.dp, if (selected) accent else Color.Transparent)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = ReadexProFontFamily,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = AcademyNavy
                )
                Text(
                    text = subtitle,
                    fontFamily = IbmPlexSansArabicFontFamily,
                    fontSize = 12.sp,
                    color = MutedSlate
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "مختار",
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun FlagshipCourseCard(
    course: Course,
    isEnrolled: Boolean,
    onCardClick: () -> Unit,
    onActionClick: () -> Unit
) {
    val accentTheme = course.accentEnum()
    val gradient = remember(accentTheme) { courseGradientColors(accentTheme) }
    val accentSolid = remember(accentTheme) { courseAccentSolid(accentTheme) }
    val modeEnum = course.modeEnum()
    val coverBitmap = rememberAsyncBase64Bitmap(course.coverImageBase64)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = ObsidianNavy.copy(alpha = 0.10f),
                spotColor = accentSolid.copy(alpha = 0.16f)
            )
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onCardClick)
            .testTag("course_card_${course.id}"),
        shape = RoundedCornerShape(24.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, if (isEnrolled) EmeraldGreen.copy(alpha = 0.45f) else Color(0xFFE7EEF6))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Bold Gradient Cover Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .background(Brush.linearGradient(gradient))
            ) {
                if (coverBitmap != null) {
                    Image(
                        bitmap = coverBitmap,
                        contentDescription = course.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        ObsidianNavy.copy(alpha = 0.45f),
                                        ObsidianNavy.copy(alpha = 0.78f)
                                    )
                                )
                            )
                    )
                } else {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.09f),
                            radius = size.height * 0.75f,
                            center = Offset(size.width * 0.12f, size.height * 0.18f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.07f),
                            radius = size.height * 0.55f,
                            center = Offset(size.width * 0.88f, size.height * 0.92f)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = courseModeIcon(modeEnum),
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = modeEnum.labelAr,
                                    fontFamily = ReadexProFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        }

                        if (isEnrolled) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldGreen
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "مسجّل",
                                        fontFamily = ReadexProFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (course.isFreeCourse()) EmeraldGreen else AmberGold
                            ) {
                                Text(
                                    text = course.priceLabel.ifBlank { "مجانية" },
                                    fontFamily = ReadexProFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (course.isFreeCourse()) Color.White else ObsidianNavy,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "${course.subject} • ${course.cohortShortLabel()}",
                            fontFamily = ReadexProFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = course.title,
                            fontFamily = ReadexProFontFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Crisp Card Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(accentSolid.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = accentSolid,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = course.instructorName,
                                    fontFamily = ReadexProFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = AcademyNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = RoyalBlue,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = course.cohortDisplayLabel(),
                                fontFamily = IbmPlexSansArabicFontFamily,
                                fontSize = 11.sp,
                                color = MutedSlate,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Schedule & Duration Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarToday,
                            contentDescription = null,
                            tint = MutedSlate,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = course.scheduleText,
                            fontFamily = IbmPlexSansArabicFontFamily,
                            fontSize = 12.sp,
                            color = SlateText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (course.durationText.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccessTime,
                                contentDescription = null,
                                tint = MutedSlate,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = course.durationText,
                                fontFamily = IbmPlexSansArabicFontFamily,
                                fontSize = 12.sp,
                                color = MutedSlate,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Seats Progress Bar
                if (course.maxSeats > 0L) {
                    val remaining = course.remainingSeats() ?: 0L
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${course.enrolledCount} / ${course.maxSeats} مسجّل",
                                fontFamily = ReadexProFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SlateText
                            )
                            Text(
                                text = if (course.isFull()) "مكتملة" else "متبقي $remaining مقعد",
                                fontFamily = ReadexProFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (course.isFull()) DangerRed else EmeraldGreenDark
                            )
                        }
                        LinearProgressIndicator(
                            progress = { course.seatProgressFraction() },
                            color = if (course.isFull()) DangerRed else accentSolid,
                            trackColor = InputBackground,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Groups,
                            contentDescription = null,
                            tint = accentSolid,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${course.enrolledCount} تلميذ مسجّل • مقاعد مفتوحة",
                            fontFamily = IbmPlexSansArabicFontFamily,
                            fontSize = 12.sp,
                            color = MutedSlate
                        )
                    }
                }

                // Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onCardClick,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MimoInkBorder),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = "التفاصيل",
                            fontFamily = ReadexProFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = AcademyNavy
                        )
                    }

                    val canEnroll = !isEnrolled && course.openForRegistration && !course.isFull()
                    Button(
                        onClick = onActionClick,
                        enabled = isEnrolled || canEnroll,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                isEnrolled -> EmeraldGreenContainer
                                !course.openForRegistration -> InputBackground
                                course.isFull() -> DangerRedContainer
                                else -> accentSolid
                            },
                            contentColor = when {
                                isEnrolled -> EmeraldGreenDark
                                !course.openForRegistration -> MutedSlate
                                course.isFull() -> DangerRed
                                else -> Color.White
                            }
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .heightIn(min = 48.dp)
                            .testTag("course_action_${course.id}")
                    ) {
                        Text(
                            text = when {
                                isEnrolled -> "مسجّل ✓"
                                !course.openForRegistration -> "التسجيل مغلق"
                                course.isFull() -> "المقاعد مكتملة"
                                else -> "سجّل الآن"
                            },
                            fontFamily = ReadexProFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CourseDetailsSheetContent(
    course: Course,
    isEnrolled: Boolean,
    busy: Boolean,
    onClose: () -> Unit,
    onRegisterClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    val gradient = courseGradientColors(course.accentEnum())
    val mode = course.modeEnum()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(gradient))
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "${course.subject} • ${course.cohortShortLabel()}",
                            fontFamily = ReadexProFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = Color.White)
                    }
                }
                Text(
                    text = course.title,
                    fontFamily = ReadexProFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = Color.White
                )
                Text(
                    text = "بإشراف: ${course.instructorName}",
                    fontFamily = IbmPlexSansArabicFontFamily,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.88f)
                )
            }
        }

        // Info Grid
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = InputBackground
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DetailRow(Icons.Filled.School, "السنة والشعبة", course.cohortDisplayLabel())
                DetailRow(courseModeIcon(mode), "طريقة الدراسة", mode.labelAr)
                DetailRow(Icons.Filled.CalendarToday, "التوقيت والموعد", course.scheduleText)
                if (course.durationText.isNotBlank()) {
                    DetailRow(Icons.Filled.AccessTime, "المدة", course.durationText)
                }
                DetailRow(
                    Icons.Filled.Groups,
                    "المقاعد",
                    if (course.maxSeats > 0L) "${course.enrolledCount} / ${course.maxSeats} مسجّل" else "${course.enrolledCount} مسجّل (مفتوحة)"
                )
                DetailRow(Icons.Filled.MenuBook, "التكلفة", course.priceLabel.ifBlank { "مجانية" })
            }
        }

        if (course.description.isNotBlank()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "برنامج الدورة وتفاصيلها",
                    fontFamily = ReadexProFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = AcademyNavy
                )
                Text(
                    text = course.description,
                    fontFamily = IbmPlexSansArabicFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = SlateText
                )
            }
        }

        if (isEnrolled) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = EmeraldGreenContainer,
                border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.BookmarkAdded, contentDescription = null, tint = EmeraldGreenDark)
                    Text(
                        text = "أنت مسجّل في هذه الدورة. ستتواصل معك الإدارة أو يظهر الموعد عند البدء.",
                        fontFamily = IbmPlexSansArabicFontFamily,
                        fontSize = 13.sp,
                        color = EmeraldGreenDark
                    )
                }
            }
            OutlinedButton(
                onClick = onCancelClick,
                enabled = !busy,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
            ) {
                Text(
                    "إلغاء تسجيلي من الدورة",
                    fontFamily = ReadexProFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = DangerRed
                )
            }
        } else {
            val canEnroll = course.openForRegistration && !course.isFull()
            Button(
                onClick = onRegisterClick,
                enabled = canEnroll && !busy,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
            ) {
                Text(
                    text = when {
                        !course.openForRegistration -> "التسجيل مغلق حالياً"
                        course.isFull() -> "عذراً، المقاعد مكتملة"
                        else -> "تأكيد التسجيل في الدورة"
                    },
                    fontFamily = ReadexProFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
private fun DetailRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
        Text(
            text = "$label:",
            fontFamily = ReadexProFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MutedSlate
        )
        Text(
            text = value,
            fontFamily = ReadexProFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = AcademyNavy,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun EnrollCourseDialog(
    course: Course,
    currentUser: UserProfile,
    busy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (phone: String, note: String) -> Unit
) {
    var phone by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        containerColor = CardWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "التسجيل في الدورة",
                fontFamily = ReadexProFontFamily,
                fontWeight = FontWeight.ExtraBold,
                color = AcademyNavy
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RoyalBlueContainer
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = course.title,
                            fontFamily = ReadexProFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = AcademyNavy
                        )
                        Text(
                            text = "${currentUser.fullName} • ${currentUser.shortId} • ${currentUser.wilayaName}",
                            fontFamily = IbmPlexSansArabicFontFamily,
                            fontSize = 12.sp,
                            color = RoyalBlueDark
                        )
                    }
                }
                OutlinedTextField(
                    value = phone,
                    onValueChange = { if (it.length <= 20) phone = it },
                    label = { Text("رقم الهاتف / واتساب (اختياري)", fontFamily = ReadexProFontFamily) },
                    placeholder = { Text("05 / 06 / 07 ...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlue,
                        unfocusedBorderColor = MimoInkBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 250) note = it },
                    label = { Text("ملاحظة للإدارة (اختياري)", fontFamily = ReadexProFontFamily) },
                    placeholder = { Text("مثال: مستعد للموعد المسائي...") },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlue,
                        unfocusedBorderColor = MimoInkBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(phone, note) },
                enabled = !busy,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                modifier = Modifier.testTag("confirm_course_enroll_button")
            ) {
                if (busy) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Text("تأكيد التسجيل", fontFamily = ReadexProFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !busy) {
                Text("إلغاء", fontFamily = ReadexProFontFamily, color = MutedSlate)
            }
        }
    )
}

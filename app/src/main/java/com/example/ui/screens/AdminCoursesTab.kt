package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AlgerianData
import com.example.model.Course
import com.example.model.CourseAccentTheme
import com.example.model.CourseEnrollment
import com.example.model.CourseEnrollmentStatus
import com.example.model.CourseMode
import com.example.model.UiState
import com.example.ui.theme.AcademyNavy
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.EmeraldGreenDark
import com.example.ui.theme.IbmPlexSansArabicFontFamily
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MimoInkBorder
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.ReadexProFontFamily
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedGoldContainer
import com.example.ui.theme.formatTimestampAr
import com.example.util.ImageCompressionPreset
import com.example.util.compressImageWithStats
import com.example.util.rememberAsyncBase64Bitmap
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminCoursesTab(
    coursesState: UiState<List<Course>>,
    enrollmentsState: UiState<List<CourseEnrollment>>,
    isSubmitting: Boolean,
    onCreateCourse: (Course, onDone: () -> Unit) -> Unit,
    onUpdateCourse: (Course, onDone: () -> Unit) -> Unit,
    onToggleCourseOpen: (Course) -> Unit,
    onDeleteCourse: (String) -> Unit,
    onWatchEnrollments: (String) -> Unit,
    onStopWatchingEnrollments: () -> Unit,
    onUpdateEnrollmentStatus: (courseId: String, studentUid: String, status: CourseEnrollmentStatus) -> Unit
) {
    val courses = (coursesState as? UiState.Success)?.data.orEmpty()
    val openCount = remember(courses) { courses.count { it.openForRegistration } }
    val totalEnrolled = remember(courses) { courses.sumOf { it.enrolledCount } }

    var showEditorDialog by remember { mutableStateOf(false) }
    var editingCourse by remember { mutableStateOf<Course?>(null) }
    var courseToDelete by remember { mutableStateOf<Course?>(null) }
    var inspectingCourse by remember { mutableStateOf<Course?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_courses_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // KPI Summary Strip
        item(key = "admin_courses_kpis") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminCourseKpiTile("إجمالي الدورات", courses.size.toString(), ObsidianNavy, Modifier.weight(1f))
                AdminCourseKpiTile("مفتوحة", openCount.toString(), EmeraldGreenDark, Modifier.weight(1f))
                AdminCourseKpiTile("المسجّلون", totalEnrolled.toString(), RoyalBlue, Modifier.weight(1f))
            }
        }

        // Prominent Create Button
        item(key = "admin_add_course_btn") {
            Button(
                onClick = {
                    editingCourse = null
                    showEditorDialog = true
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("admin_add_course_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "إضافة دورة جديدة للتلاميذ",
                    fontFamily = ReadexProFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }

        when (coursesState) {
            is UiState.Loading -> {
                item(key = "admin_courses_loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = RoyalBlue)
                    }
                }
            }

            is UiState.Error -> {
                item(key = "admin_courses_error") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DangerRedContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = coursesState.message,
                            color = DangerRed,
                            fontFamily = IbmPlexSansArabicFontFamily,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            is UiState.Success -> {
                if (courses.isEmpty()) {
                    item(key = "admin_courses_empty") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = CardWhite,
                            border = BorderStroke(1.dp, MimoInkBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.School,
                                    contentDescription = null,
                                    tint = RoyalBlue,
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = "لا توجد دورات مضافة بعد",
                                    fontFamily = ReadexProFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = AcademyNavy
                                )
                                Text(
                                    text = "اضغط على «إضافة دورة جديدة» لتظهر مباشرة للتلاميذ حسب السنة والشعبة.",
                                    fontFamily = IbmPlexSansArabicFontFamily,
                                    fontSize = 13.sp,
                                    color = MutedSlate,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(courses, key = { it.id }) { course ->
                        AdminCourseManageCard(
                            course = course,
                            onEdit = {
                                editingCourse = course
                                showEditorDialog = true
                            },
                            onToggleOpen = { onToggleCourseOpen(course) },
                            onDelete = { courseToDelete = course },
                            onViewEnrollments = {
                                inspectingCourse = course
                                onWatchEnrollments(course.id)
                            }
                        )
                    }
                }
            }
        }
    }

    if (showEditorDialog) {
        CourseEditorDialog(
            initial = editingCourse,
            busy = isSubmitting,
            onDismiss = { if (!isSubmitting) showEditorDialog = false },
            onSave = { course ->
                if (editingCourse == null) {
                    onCreateCourse(course) { showEditorDialog = false }
                } else {
                    onUpdateCourse(course) { showEditorDialog = false }
                }
            }
        )
    }

    courseToDelete?.let { course ->
        AlertDialog(
            onDismissRequest = { courseToDelete = null },
            containerColor = CardWhite,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    "حذف الدورة نهائياً؟",
                    fontFamily = ReadexProFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = AcademyNavy
                )
            },
            text = {
                Text(
                    "سيتم حذف دورة «${course.title}» وقائمة المسجّلين فيها (${course.enrolledCount}).",
                    fontFamily = IbmPlexSansArabicFontFamily,
                    color = MutedSlate
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCourse(course.id)
                        courseToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("حذف", fontFamily = ReadexProFontFamily, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { courseToDelete = null }) {
                    Text("إلغاء", fontFamily = ReadexProFontFamily, color = MutedSlate)
                }
            }
        )
    }

    inspectingCourse?.let { course ->
        ModalBottomSheet(
            onDismissRequest = {
                inspectingCourse = null
                onStopWatchingEnrollments()
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CardWhite
        ) {
            CourseEnrollmentsSheetContent(
                course = course,
                enrollmentsState = enrollmentsState,
                onClose = {
                    inspectingCourse = null
                    onStopWatchingEnrollments()
                },
                onUpdateStatus = { studentUid, status ->
                    onUpdateEnrollmentStatus(course.id, studentUid, status)
                }
            )
        }
    }
}

@Composable
private fun AdminCourseKpiTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, MimoInkBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                fontFamily = ReadexProFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                color = color
            )
            Text(
                text = label,
                fontFamily = IbmPlexSansArabicFontFamily,
                fontSize = 11.sp,
                color = MutedSlate,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AdminCourseManageCard(
    course: Course,
    onEdit: () -> Unit,
    onToggleOpen: () -> Unit,
    onDelete: () -> Unit,
    onViewEnrollments: () -> Unit
) {
    val accent = courseAccentSolid(course.accentEnum())
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, MimoInkBorder),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp, 46.dp)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(courseGradientColors(course.accentEnum())))
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = course.title,
                        fontFamily = ReadexProFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = AcademyNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${course.subject} • ${course.cohortShortLabel()} • ${course.instructorName}",
                        fontFamily = IbmPlexSansArabicFontFamily,
                        fontSize = 12.sp,
                        color = MutedSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${course.scheduleText} • ${course.priceLabel}",
                        fontFamily = IbmPlexSansArabicFontFamily,
                        fontSize = 11.sp,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (course.openForRegistration) EmeraldGreenContainer else InputBackground
                ) {
                    Text(
                        text = if (course.openForRegistration) "مفتوحة" else "مغلقة",
                        fontFamily = ReadexProFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (course.openForRegistration) EmeraldGreenDark else MutedSlate,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onViewEnrollments,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalBlueContainer,
                        contentColor = RoyalBlue
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.Groups, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "المسجّلون (${course.enrolledCount})",
                        fontFamily = ReadexProFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
                IconButton(onClick = onToggleOpen, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = if (course.openForRegistration) Icons.Filled.Lock else Icons.Filled.LockOpen,
                        contentDescription = if (course.openForRegistration) "إغلاق التسجيل" else "فتح التسجيل",
                        tint = if (course.openForRegistration) VerifiedGold else EmeraldGreenDark
                    )
                }
                IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Edit, contentDescription = "تعديل الدورة", tint = RoyalBlue)
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف الدورة", tint = DangerRed)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CourseEditorDialog(
    initial: Course?,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSave: (Course) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var subject by remember { mutableStateOf(initial?.subject.orEmpty().ifBlank { AlgerianData.subjects.firstOrNull() ?: "الرياضيات" }) }
    var cohortKey by remember { mutableStateOf(initial?.cohortKey.orEmpty().ifBlank { "ALL" }) }
    var instructorName by remember { mutableStateOf(initial?.instructorName.orEmpty()) }
    var scheduleText by remember { mutableStateOf(initial?.scheduleText.orEmpty()) }
    var durationText by remember { mutableStateOf(initial?.durationText.orEmpty()) }
    var mode by remember { mutableStateOf(initial?.modeEnum() ?: CourseMode.ONLINE) }
    var priceLabel by remember { mutableStateOf(initial?.priceLabel.orEmpty().ifBlank { "مجانية" }) }
    var maxSeatsText by remember { mutableStateOf((initial?.maxSeats ?: 0L).toString()) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var accentTheme by remember { mutableStateOf(initial?.accentEnum() ?: CourseAccentTheme.COBALT) }
    var coverImageBase64 by remember { mutableStateOf(initial?.coverImageBase64.orEmpty()) }
    var openForRegistration by remember { mutableStateOf(initial?.openForRegistration ?: true) }
    var compressingCover by remember { mutableStateOf(false) }

    var subjectExpanded by remember { mutableStateOf(false) }
    var cohortExpanded by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                compressingCover = true
                val compressed = compressImageWithStats(context, uri, ImageCompressionPreset.BALANCED)
                compressingCover = false
                if (compressed != null) {
                    coverImageBase64 = compressed.base64
                } else {
                    Toast.makeText(context, "تعذّر معالجة الصورة المختارة", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val coverPreview = rememberAsyncBase64Bitmap(coverImageBase64)
    val cohortOptions = remember {
        listOf("ALL" to "جميع السنوات والشعب") + AlgerianData.allChatCohorts.map { it.id to it.labelAr }
    }
    val selectedCohortTitle = cohortOptions.firstOrNull { it.first == cohortKey }?.second ?: cohortKey
    val canSave = title.trim().length >= 2 &&
        instructorName.trim().length >= 2 &&
        scheduleText.trim().isNotEmpty() &&
        !busy && !compressingCover

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            shape = RoundedCornerShape(24.dp),
            color = CardWhite
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianNavy)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (initial == null) "إضافة دورة جديدة" else "تعديل الدورة",
                        fontFamily = ReadexProFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = Color.White
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = Color.White)
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 120) title = it },
                        label = { Text("عنوان الدورة *", fontFamily = ReadexProFontFamily) },
                        placeholder = { Text("مثال: دورة المراجعة النهائية في الدوال") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalBlue, unfocusedBorderColor = MimoInkBorder),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Subject dropdown
                    ExposedDropdownMenuBox(
                        expanded = subjectExpanded,
                        onExpandedChange = { subjectExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = subject,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("المادة الدراسية *", fontFamily = ReadexProFontFamily) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subjectExpanded) },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalBlue, unfocusedBorderColor = MimoInkBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = subjectExpanded,
                            onDismissRequest = { subjectExpanded = false }
                        ) {
                            AlgerianData.subjects.forEach { subj ->
                                DropdownMenuItem(
                                    text = { Text(subj, fontFamily = ReadexProFontFamily) },
                                    onClick = {
                                        subject = subj
                                        subjectExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Cohort dropdown
                    ExposedDropdownMenuBox(
                        expanded = cohortExpanded,
                        onExpandedChange = { cohortExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedCohortTitle,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("السنة والشعبة المستهدفة *", fontFamily = ReadexProFontFamily) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = cohortExpanded) },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalBlue, unfocusedBorderColor = MimoInkBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = cohortExpanded,
                            onDismissRequest = { cohortExpanded = false }
                        ) {
                            cohortOptions.forEach { (id, label) ->
                                DropdownMenuItem(
                                    text = { Text(label, fontFamily = ReadexProFontFamily) },
                                    onClick = {
                                        cohortKey = id
                                        cohortExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = instructorName,
                        onValueChange = { if (it.length <= 90) instructorName = it },
                        label = { Text("اسم الأستاذ / المؤطّر *", fontFamily = ReadexProFontFamily) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalBlue, unfocusedBorderColor = MimoInkBorder),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = scheduleText,
                            onValueChange = { if (it.length <= 120) scheduleText = it },
                            label = { Text("الموعد والتوقيت *", fontFamily = ReadexProFontFamily) },
                            placeholder = { Text("الجمعة 18:00") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalBlue, unfocusedBorderColor = MimoInkBorder),
                            modifier = Modifier.weight(1.2f)
                        )
                        OutlinedTextField(
                            value = durationText,
                            onValueChange = { if (it.length <= 80) durationText = it },
                            label = { Text("المدة", fontFamily = ReadexProFontFamily) },
                            placeholder = { Text("6 حصص") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalBlue, unfocusedBorderColor = MimoInkBorder),
                            modifier = Modifier.weight(0.8f)
                        )
                    }

                    // Mode Selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("طريقة تقديم الدورة", fontFamily = ReadexProFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlateText)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(CourseMode.entries) { m ->
                                val selected = mode == m
                                FilterChip(
                                    selected = selected,
                                    onClick = { mode = m },
                                    label = { Text(m.labelAr, fontFamily = ReadexProFontFamily, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RoyalBlue,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = priceLabel,
                            onValueChange = { if (it.length <= 40) priceLabel = it },
                            label = { Text("السعر / الرسوم", fontFamily = ReadexProFontFamily) },
                            placeholder = { Text("مجانية أو 1500 دج") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalBlue, unfocusedBorderColor = MimoInkBorder),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = maxSeatsText,
                            onValueChange = { txt -> maxSeatsText = txt.filter { it.isDigit() }.take(4) },
                            label = { Text("عدد المقاعد (0=مفتوح)", fontFamily = ReadexProFontFamily) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalBlue, unfocusedBorderColor = MimoInkBorder),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { if (it.length <= 1500) description = it },
                        label = { Text("برنامج الدورة والمحاور", fontFamily = ReadexProFontFamily) },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalBlue, unfocusedBorderColor = MimoInkBorder),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Accent Theme Picker
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("لون غلاف البطاقة", fontFamily = ReadexProFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlateText)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CourseAccentTheme.entries.forEach { t ->
                                val selected = accentTheme == t
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(courseGradientColors(t)))
                                        .then(
                                            if (selected) Modifier.border(3.dp, ObsidianNavy, CircleShape) else Modifier
                                        )
                                        .clickable { accentTheme = t },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            Icons.Filled.CheckCircle,
                                            contentDescription = t.labelAr,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Optional Cover Image
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            enabled = !compressingCover,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    compressingCover -> "جاري المعالجة..."
                                    coverImageBase64.isNotBlank() -> "تغيير صورة الغلاف"
                                    else -> "صورة غلاف (اختياري)"
                                },
                                fontFamily = ReadexProFontFamily,
                                fontSize = 12.sp
                            )
                        }
                        if (coverImageBase64.isNotBlank()) {
                            IconButton(onClick = { coverImageBase64 = "" }, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "إزالة الصورة", tint = DangerRed)
                            }
                        }
                    }
                    if (coverPreview != null) {
                        Image(
                            bitmap = coverPreview,
                            contentDescription = "معاينة الغلاف",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    }

                    // Open toggle
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = InputBackground
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "مفتوحة للتسجيل حالياً",
                                fontFamily = ReadexProFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = AcademyNavy
                            )
                            Switch(
                                checked = openForRegistration,
                                onCheckedChange = { openForRegistration = it },
                                colors = SwitchDefaults.colors(checkedTrackColor = EmeraldGreen)
                            )
                        }
                    }
                }

                // Footer Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !busy,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("إلغاء", fontFamily = ReadexProFontFamily, color = MutedSlate)
                    }
                    Button(
                        onClick = {
                            val parsedSeats = maxSeatsText.toLongOrNull()?.coerceIn(0L, 5000L) ?: 0L
                            val result = (initial ?: Course()).copy(
                                title = title.trim(),
                                subject = subject.trim(),
                                cohortKey = cohortKey.trim().ifBlank { "ALL" },
                                instructorName = instructorName.trim(),
                                scheduleText = scheduleText.trim(),
                                durationText = durationText.trim(),
                                mode = mode.name,
                                priceLabel = priceLabel.trim().ifBlank { "مجانية" },
                                maxSeats = parsedSeats,
                                description = description.trim(),
                                accentTheme = accentTheme.name,
                                coverImageBase64 = coverImageBase64,
                                openForRegistration = openForRegistration
                            )
                            onSave(result)
                        },
                        enabled = canSave,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        modifier = Modifier
                            .weight(1.4f)
                            .heightIn(min = 48.dp)
                    ) {
                        if (busy) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        } else {
                            Text(
                                text = if (initial == null) "نشر الدورة" else "حفظ التعديلات",
                                fontFamily = ReadexProFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CourseEnrollmentsSheetContent(
    course: Course,
    enrollmentsState: UiState<List<CourseEnrollment>>,
    onClose: () -> Unit,
    onUpdateStatus: (studentUid: String, status: CourseEnrollmentStatus) -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 260.dp, max = 560.dp)
            .padding(horizontal = 18.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "التلاميذ المسجّلون",
                    fontFamily = ReadexProFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = AcademyNavy
                )
                Text(
                    text = course.title,
                    fontFamily = IbmPlexSansArabicFontFamily,
                    fontSize = 13.sp,
                    color = MutedSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = MutedSlate)
            }
        }

        when (enrollmentsState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = RoyalBlue)
                }
            }

            is UiState.Error -> {
                Text(
                    text = enrollmentsState.message,
                    color = DangerRed,
                    fontFamily = IbmPlexSansArabicFontFamily,
                    modifier = Modifier.padding(16.dp)
                )
            }

            is UiState.Success -> {
                val list = enrollmentsState.data
                if (list.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "لا يوجد تلاميذ مسجّلون في هذه الدورة بعد.",
                            fontFamily = IbmPlexSansArabicFontFamily,
                            color = MutedSlate
                        )
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(list, key = { it.userId }) { entry ->
                            val status = entry.statusEnum()
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = InputBackground,
                                border = BorderStroke(1.dp, MimoInkBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = entry.studentName,
                                                fontFamily = ReadexProFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = AcademyNavy
                                            )
                                            Text(
                                                text = "#${entry.studentShortId} • ${entry.wilayaName} • ${AlgerianData.cohortLabel(entry.cohortKey)}",
                                                fontFamily = IbmPlexSansArabicFontFamily,
                                                fontSize = 11.sp,
                                                color = MutedSlate
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = when (status) {
                                                CourseEnrollmentStatus.CONFIRMED -> EmeraldGreenContainer
                                                CourseEnrollmentStatus.CANCELLED -> DangerRedContainer
                                                CourseEnrollmentStatus.REGISTERED -> VerifiedGoldContainer
                                            }
                                        ) {
                                            Text(
                                                text = status.labelAr,
                                                fontFamily = ReadexProFontFamily,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = when (status) {
                                                    CourseEnrollmentStatus.CONFIRMED -> EmeraldGreenDark
                                                    CourseEnrollmentStatus.CANCELLED -> DangerRed
                                                    CourseEnrollmentStatus.REGISTERED -> VerifiedGold
                                                },
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }

                                    if (entry.phoneNumber.isNotBlank()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Filled.Phone, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(14.dp))
                                            Text(
                                                text = entry.phoneNumber,
                                                fontFamily = ReadexProFontFamily,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = RoyalBlue
                                            )
                                            IconButton(
                                                onClick = {
                                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    cm.setPrimaryClip(ClipData.newPlainText("phone", entry.phoneNumber))
                                                    Toast.makeText(context, "تم نسخ رقم الهاتف", Toast.LENGTH_SHORT).show()
                                                },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(Icons.Filled.ContentCopy, contentDescription = "نسخ الرقم", tint = MutedSlate, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }

                                    if (entry.note.isNotBlank()) {
                                        Text(
                                            text = "ملاحظة: ${entry.note}",
                                            fontFamily = IbmPlexSansArabicFontFamily,
                                            fontSize = 12.sp,
                                            color = SlateText
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = formatTimestampAr(entry.createdAt),
                                            fontFamily = IbmPlexSansArabicFontFamily,
                                            fontSize = 11.sp,
                                            color = MutedSlate
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            if (status != CourseEnrollmentStatus.CONFIRMED) {
                                                TextButton(
                                                    onClick = {
                                                        onUpdateStatus(entry.userId, CourseEnrollmentStatus.CONFIRMED)
                                                    }
                                                ) {
                                                    Text(
                                                        "تأكيد",
                                                        fontFamily = ReadexProFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        color = EmeraldGreenDark,
                                                        fontSize = 12.sp
                                                    )
                                                }
                                            }
                                            if (status != CourseEnrollmentStatus.CANCELLED) {
                                                TextButton(
                                                    onClick = {
                                                        onUpdateStatus(entry.userId, CourseEnrollmentStatus.CANCELLED)
                                                    }
                                                ) {
                                                    Text(
                                                        "إلغاء",
                                                        fontFamily = ReadexProFontFamily,
                                                        color = DangerRed,
                                                        fontSize = 12.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

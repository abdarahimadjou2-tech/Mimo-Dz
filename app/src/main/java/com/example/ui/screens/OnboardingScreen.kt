package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AlgerianData
import com.example.model.UserRole
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.MimoDzLogo
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.SurfaceBackground

import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.filled.Lock
import androidx.compose.ui.graphics.Brush
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    isBusy: Boolean,
    errorMessage: String?,
    isDeviceBlockedByAnotherAccount: Boolean = false,
    onComplete: (
        firstName: String,
        lastName: String,
        role: UserRole,
        wilayaCode: Int,
        wilayaName: String,
        level: String,
        stream: String,
        cycle: String,
        subject: String,
        cohortKey: String
    ) -> Unit,
    onSignOut: () -> Unit
) {
    var role by remember { mutableStateOf(UserRole.STUDENT) }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var selectedWilaya by remember { mutableStateOf(AlgerianData.wilayas[15]) } // 16 الجزائر
    var selectedLevel by remember { mutableStateOf(AlgerianData.levels.last()) } // 3AS
    var selectedStream by remember { mutableStateOf(AlgerianData.upperSecondaryStreams.first()) }
    var selectedCycle by remember { mutableStateOf(AlgerianData.teacherCycles[1]) } // ثانوي
    var selectedTeacherLevel by remember {
        mutableStateOf(AlgerianData.teacherLevelsForCycle(AlgerianData.teacherCycles[1]).last())
    }
    var selectedSubject by remember { mutableStateOf(AlgerianData.subjects.first()) }
    var localError by remember { mutableStateOf<String?>(null) }

    val availableStreams = remember(selectedLevel.code) {
        AlgerianData.streamsForLevel(selectedLevel.code)
    }
    val availableTeacherLevels = remember(selectedCycle) {
        AlgerianData.teacherLevelsForCycle(selectedCycle)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(RoyalBlueContainer.copy(alpha = 0.42f), SurfaceBackground, SurfaceBackground)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MimoDzLogo(iconSize = 36.dp, compact = true)
                    TextButton(onClick = onSignOut) {
                        Text("تغيير الحساب", color = MutedSlate)
                    }
                }

                Text(
                    text = "إكمال ملفك الدراسي",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SlateText
                )
                Text(
                    text = "اختر صفتك وولايتك وشعبتك لتخصيص المنشورات والدردشة العامة تلقائياً.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate
                )

                if (isDeviceBlockedByAnotherAccount) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("device_lock_blocked_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = DangerRedContainer),
                        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = DangerRed
                                )
                                Text(
                                    text = "حساب واحد فقط لكل هاتف",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = DangerRed
                                )
                            }
                            Text(
                                text = "يُسمح بإنشاء حساب واحد فقط لكل هاتف — هذا الجهاز مسجل بالفعل بحساب آخر. يرجى تسجيل الدخول بحسابك الأصلي للمتابعة.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateText
                            )
                            Button(
                                onClick = onSignOut,
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("device_lock_sign_in_original_button")
                            ) {
                                Text("تسجيل الدخول بالحساب الأصلي")
                            }
                        }
                    }
                }

                // Role toggle: Student vs Teacher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RoleOptionCard(
                        title = "أنا تلميذ 🎓",
                        subtitle = "متوسط أو ثانوي",
                        selected = role == UserRole.STUDENT,
                        accent = RoyalBlue,
                        container = RoyalBlueContainer,
                        onClick = { role = UserRole.STUDENT },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("role_student_toggle")
                    )
                    RoleOptionCard(
                        title = "أنا أستاذ 👨‍🏫",
                        subtitle = "شارة توثيق + غرف خاصة",
                        selected = role == UserRole.TEACHER,
                        accent = EmeraldGreen,
                        container = EmeraldGreenContainer,
                        onClick = { role = UserRole.TEACHER },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("role_teacher_toggle")
                    )
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = firstName,
                                onValueChange = { if (it.length <= 40) firstName = it },
                                label = { Text("الاسم") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("first_name_input")
                            )
                            OutlinedTextField(
                                value = lastName,
                                onValueChange = { if (it.length <= 40) lastName = it },
                                label = { Text("اللقب") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("last_name_input")
                            )
                        }

                        // 58 Algerian Wilayas Dropdown
                        SelectorDropdown(
                            label = "الولاية (01 - 58)",
                            selectedText = selectedWilaya.displayName,
                            options = AlgerianData.wilayas.map { it.displayName },
                            onOptionSelected = { idx -> selectedWilaya = AlgerianData.wilayas[idx] },
                            testTag = "wilaya_dropdown"
                        )

                        if (role == UserRole.STUDENT) {
                            SelectorDropdown(
                                label = "المستوى الدراسي",
                                selectedText = selectedLevel.labelAr,
                                options = AlgerianData.levels.map { it.labelAr },
                                onOptionSelected = { idx ->
                                    val newLevel = AlgerianData.levels[idx]
                                    selectedLevel = newLevel
                                    val streams = AlgerianData.streamsForLevel(newLevel.code)
                                    selectedStream = streams.firstOrNull().orEmpty()
                                },
                                testTag = "level_dropdown"
                            )

                            AnimatedVisibility(visible = availableStreams.isNotEmpty()) {
                                SelectorDropdown(
                                    label = "الشعبة",
                                    selectedText = if (selectedStream in availableStreams) {
                                        selectedStream
                                    } else {
                                        availableStreams.firstOrNull().orEmpty()
                                    },
                                    options = availableStreams,
                                    onOptionSelected = { idx -> selectedStream = availableStreams[idx] },
                                    testTag = "stream_dropdown"
                                )
                            }
                        } else {
                            SelectorDropdown(
                                label = "الطور التعليمي",
                                selectedText = selectedCycle,
                                options = AlgerianData.teacherCycles,
                                onOptionSelected = { idx ->
                                    val newCycle = AlgerianData.teacherCycles[idx]
                                    selectedCycle = newCycle
                                    selectedTeacherLevel = AlgerianData.teacherLevelsForCycle(newCycle).last()
                                },
                                testTag = "cycle_dropdown"
                            )

                            SelectorDropdown(
                                label = "المستوى الدراسي الذي تدرّسه",
                                selectedText = if (selectedTeacherLevel in availableTeacherLevels) {
                                    selectedTeacherLevel.labelAr
                                } else {
                                    availableTeacherLevels.last().labelAr
                                },
                                options = availableTeacherLevels.map { it.labelAr },
                                onOptionSelected = { idx -> selectedTeacherLevel = availableTeacherLevels[idx] },
                                testTag = "teacher_level_dropdown"
                            )

                            SelectorDropdown(
                                label = "مادة التدريس",
                                selectedText = selectedSubject,
                                options = AlgerianData.subjects,
                                onOptionSelected = { idx -> selectedSubject = AlgerianData.subjects[idx] },
                                testTag = "subject_dropdown"
                            )

                            Surface(
                                color = EmeraldGreenContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldGreen
                                    )
                                    Text(
                                        text = "ستحصل تلقائياً على شارة أستاذ موثق، وتنضم مباشرة إلى مجموعة أساتذة $selectedSubject (${selectedTeacherLevel.code}) للتعاون وتبادل المواضيع مع الأساتذة، بالإضافة إلى غرفك الخاصة.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF065F46)
                                    )
                                }
                            }
                        }

                        val displayError = localError ?: errorMessage
                        if (!displayError.isNullOrBlank()) {
                            Text(
                                text = displayError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Button(
                            onClick = {
                                if (firstName.isBlank() || lastName.isBlank()) {
                                    localError = "يرجى إدخال الاسم واللقب للمتابعة"
                                    return@Button
                                }
                                localError = null
                                val finalLevel = if (role == UserRole.STUDENT) {
                                    selectedLevel.code
                                } else {
                                    if (selectedTeacherLevel in availableTeacherLevels) {
                                        selectedTeacherLevel.code
                                    } else {
                                        availableTeacherLevels.last().code
                                    }
                                }
                                val finalStream = if (role == UserRole.STUDENT && availableStreams.isNotEmpty()) {
                                    if (selectedStream in availableStreams) selectedStream else availableStreams.first()
                                } else ""
                                val finalCycle = if (role == UserRole.TEACHER) selectedCycle else ""
                                val finalSubject = if (role == UserRole.TEACHER) selectedSubject else ""
                                val cohortKey = if (role == UserRole.STUDENT) {
                                    AlgerianData.cohortKeyForStudent(finalLevel, finalStream)
                                } else {
                                    AlgerianData.cohortKeyForTeacher(finalCycle, finalSubject, finalLevel)
                                }
                                onComplete(
                                    firstName,
                                    lastName,
                                    role,
                                    selectedWilaya.code,
                                    selectedWilaya.displayName,
                                    finalLevel,
                                    finalStream,
                                    finalCycle,
                                    finalSubject,
                                    cohortKey
                                )
                            },
                            enabled = !isBusy && !isDeviceBlockedByAnotherAccount,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("complete_onboarding_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (role == UserRole.TEACHER) EmeraldGreen else RoyalBlue
                            )
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = "إنشاء الحساب والبدء",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun RoleOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    container: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) container else CardWhite,
        border = androidx.compose.foundation.BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) accent else Color(0xFFE4E6EB)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (accent == EmeraldGreen) Icons.Filled.MenuBook else Icons.Filled.School,
                contentDescription = null,
                tint = if (selected) accent else MutedSlate
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (selected) accent else SlateText
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MutedSlate
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorDropdown(
    label: String,
    selectedText: String,
    options: List<String>,
    onOptionSelected: (Int) -> Unit,
    testTag: String
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedText,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
                .testTag(testTag)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEachIndexed { index, option ->
                DropdownMenuItem(
                    text = { Text(option, style = MaterialTheme.typography.bodyMedium) },
                    onClick = {
                        onOptionSelected(index)
                        expanded = false
                    }
                )
            }
        }
    }
}

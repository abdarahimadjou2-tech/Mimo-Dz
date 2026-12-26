package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.unit.sp
import com.example.model.AlgerianData
import com.example.model.UserRole
import com.example.ui.components.MimoHighlightedTitle
import com.example.ui.components.MimoMascot
import com.example.ui.components.MimoMascotMood
import com.example.ui.components.MimoNotebookBackground
import com.example.ui.components.MimoNotebookButton
import com.example.ui.components.MimoNotebookCard
import com.example.ui.components.MimoStickyNote
import com.example.ui.theme.AcademyNavy
import com.example.ui.theme.AcademyTeal
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.ReadexProFontFamily
import com.example.ui.theme.MimoDzLogo
import com.example.ui.theme.MimoHighlighterGold
import com.example.ui.theme.MimoHighlighterMint
import com.example.ui.theme.MimoInkBorder
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.TajawalFontFamily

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

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = RoyalBlue,
        unfocusedBorderColor = MimoInkBorder.copy(alpha = 0.5f),
        focusedContainerColor = Color(0xFFF9FBFF),
        unfocusedContainerColor = Color(0xFFF9FBFF)
    )

    MimoNotebookBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MimoDzLogo(iconSize = 36.dp, compact = true)
                    TextButton(onClick = onSignOut) {
                        Text(
                            "تغيير الحساب",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MutedSlate
                        )
                    }
                }

                // Friendly Mascot Welcome Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MimoMascot(
                        mood = if (role == UserRole.TEACHER) MimoMascotMood.PROUD else MimoMascotMood.HAPPY,
                        size = 70.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        MimoHighlightedTitle(
                            text = "نكمّلو بطاقتك",
                            highlightColor = if (role == UserRole.TEACHER) MimoHighlighterMint else MimoHighlighterGold,
                            fontSize = 19.sp,
                            tiltDegrees = -1.2f
                        )
                        Text(
                            text = "اختر صفتك وولايتك وشعبتك لتخصيص المنشورات والدردشة العامة تلقائياً.",
                            fontFamily = TajawalFontFamily,
                            fontSize = 13.sp,
                            color = MutedSlate,
                            lineHeight = 19.sp
                        )
                    }
                }

                if (isDeviceBlockedByAnotherAccount) {
                    MimoNotebookCard(
                        containerColor = DangerRedContainer,
                        borderColor = DangerRed,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "device_lock_blocked_card"
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Lock, contentDescription = null, tint = DangerRed)
                                Text(
                                    text = "حساب واحد فقط لكل هاتف",
                                    fontFamily = ReadexProFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = DangerRed
                                )
                            }
                            Text(
                                text = "يُسمح بإنشاء حساب واحد فقط لكل هاتف — هذا الجهاز مسجل بالفعل بحساب آخر. يرجى تسجيل الدخول بحسابك الأصلي للمتابعة.",
                                fontFamily = TajawalFontFamily,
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

                // Role toggle cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RoleOptionCard(
                        title = "أنا تلميذ",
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
                        title = "أنا أستاذ",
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

                MimoNotebookCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = CardWhite,
                    cornerRadius = 22.dp,
                    shadowOffset = 4.dp,
                    showPinColor = if (role == UserRole.TEACHER) EmeraldGreen else RoyalBlue
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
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
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("first_name_input")
                            )
                            OutlinedTextField(
                                value = lastName,
                                onValueChange = { if (it.length <= 40) lastName = it },
                                label = { Text("اللقب") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("last_name_input")
                            )
                        }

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

                            MimoStickyNote(
                                title = "ميزة الأستاذ الموثق",
                                text = "ستحصل تلقائياً على شارة أستاذ موثق، وتنضم مباشرة إلى مجموعة أساتذة $selectedSubject (${selectedTeacherLevel.code}) بالإضافة إلى غرفك الخاصة.",
                                noteColor = EmeraldGreenContainer,
                                tapeColor = AcademyTeal.copy(alpha = 0.55f),
                                tiltDegrees = 0f
                            )
                        }

                        val displayError = localError ?: errorMessage
                        if (!displayError.isNullOrBlank()) {
                            Text(
                                text = displayError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = DangerRed,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        MimoNotebookButton(
                            text = if (isBusy) "جاري تجهيز حسابك..." else "إنشاء الحساب والبدء",
                            onClick = {
                                if (firstName.isBlank() || lastName.isBlank()) {
                                    localError = "يرجى إدخال الاسم واللقب للمتابعة"
                                    return@MimoNotebookButton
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
                            containerColor = if (role == UserRole.TEACHER) EmeraldGreen else RoyalBlue,
                            ledgeColor = AcademyNavy,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "complete_onboarding_button"
                        )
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
    MimoNotebookCard(
        modifier = modifier,
        containerColor = if (selected) container else CardWhite,
        borderColor = if (selected) RoyalBlue else MimoInkBorder,
        borderWidth = if (selected) 2.dp else 1.3.dp,
        shadowOffset = if (selected) 3.5.dp else 2.dp,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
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
                fontFamily = ReadexProFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = if (selected) accent else SlateText
            )
            Text(
                text = subtitle,
                fontFamily = TajawalFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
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
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RoyalBlue,
                unfocusedBorderColor = MimoInkBorder.copy(alpha = 0.5f),
                focusedContainerColor = Color(0xFFF9FBFF),
                unfocusedContainerColor = Color(0xFFF9FBFF)
            ),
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

package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AlgerianData
import com.example.model.UserProfile
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.util.ImageCompressionPreset
import com.example.util.compressImageWithStats
import com.example.util.recompressBase64Image
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostSheet(
    currentUser: UserProfile,
    isPublishing: Boolean,
    onDismiss: () -> Unit,
    onPublish: (
        subjectTag: String,
        title: String,
        postType: String,
        content: String,
        imageBase64: String,
        targetCohortKey: String
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var selectedType by remember {
        mutableStateOf(if (currentUser.isTeacherRole) "درس" else "ملخص")
    }
    var selectedSubject by remember {
        mutableStateOf(
            currentUser.subject.ifBlank { AlgerianData.subjects.first() }
        )
    }
    var selectedLevel by remember {
        mutableStateOf(
            if (currentUser.cycle == "متوسط") AlgerianData.levels[3] // 4AM
            else AlgerianData.levels.last() // 3AS
        )
    }
    var selectedStream by remember {
        mutableStateOf(AlgerianData.upperSecondaryStreams.first())
    }
    val availableStreams = remember(selectedLevel.code) {
        AlgerianData.streamsForLevel(selectedLevel.code)
    }
    var imageBase64 by remember { mutableStateOf("") }
    var imageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var compressionPreset by remember { mutableStateOf(ImageCompressionPreset.BALANCED) }
    var compressionSummary by remember { mutableStateOf("") }
    var isCompressingImage by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            isCompressingImage = true
            scope.launch {
                val res = compressImageWithStats(context, uri, compressionPreset)
                isCompressingImage = false
                if (res != null) {
                    imageBase64 = res.base64
                    imageBitmap = res.bitmap
                    compressionSummary = res.formattedSummaryAr()
                } else {
                    Toast.makeText(context, "تعذر قراءة الصورة، جرب صورة أخرى", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "مشاركة درس أو ملخص",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = SlateText
                    )
                    Text(
                        text = "أضف عنواناً واضحاً ومحتوى منظماً ليستفيد زملاؤك",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlate
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "إغلاق")
                }
            }

            Text(
                text = "نوع المحتوى:",
                style = MaterialTheme.typography.labelLarge,
                color = SlateText
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(AlgerianData.postTypes) { type ->
                    val typeIcon = when (type) {
                        "درس" -> Icons.Filled.MenuBook
                        "ملخص" -> Icons.Filled.Description
                        "تمرين" -> Icons.Filled.EditNote
                        else -> Icons.Filled.HelpOutline
                    }
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { selectedType = type },
                        leadingIcon = {
                            Icon(
                                imageVector = typeIcon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(type, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldGreenContainer,
                            selectedLabelColor = EmeraldGreen,
                            selectedLeadingIconColor = EmeraldGreen
                        ),
                        modifier = Modifier.testTag("post_type_chip_$type")
                    )
                }
            }

            Text(
                text = "المادة:",
                style = MaterialTheme.typography.labelLarge,
                color = SlateText
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(AlgerianData.subjects) { subject ->
                    FilterChip(
                        selected = selectedSubject == subject,
                        onClick = { selectedSubject = subject },
                        label = { Text(subject, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalBlueContainer,
                            selectedLabelColor = RoyalBlue
                        ),
                        modifier = Modifier.testTag("post_subject_chip_$subject")
                    )
                }
            }

            if (currentUser.isTeacherRole) {
                Text(
                    text = "الفئة المستهدفة (السنة والشعبة):",
                    style = MaterialTheme.typography.labelLarge,
                    color = SlateText
                )
                SelectorDropdown(
                    label = "السنة الدراسية",
                    selectedText = selectedLevel.labelAr,
                    options = AlgerianData.levels.map { it.labelAr },
                    onOptionSelected = { idx ->
                        val newLevel = AlgerianData.levels[idx]
                        selectedLevel = newLevel
                        val streams = AlgerianData.streamsForLevel(newLevel.code)
                        selectedStream = streams.firstOrNull().orEmpty()
                    },
                    testTag = "create_post_level_dropdown"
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
                        testTag = "create_post_stream_dropdown"
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 140) title = it },
                label = { Text("عنوان الدرس أو الملخص") },
                placeholder = { Text("مثال: ملخص الدوال الأسية مع تمارين محلولة") },
                leadingIcon = {
                    Icon(Icons.Filled.Title, contentDescription = null, tint = RoyalBlue)
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_post_title_input")
            )

            OutlinedTextField(
                value = content,
                onValueChange = { if (it.length <= 4000) content = it },
                label = { Text("نص الدرس، الملخص، أو السؤال") },
                placeholder = { Text("اكتب الشرح، القوانين الأساسية، أو نقاط المراجعة بالتفصيل...") },
                supportingText = {
                    Text(
                        text = "${content.length} / 4000",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlate
                    )
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 140.dp)
                    .testTag("create_post_content_input"),
                maxLines = 10
            )

            if (imageBitmap != null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            bitmap = imageBitmap!!.asImageBitmap(),
                            contentDescription = "معاينة الصورة",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Surface(
                            color = Color.Black.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    imageBase64 = ""
                                    imageBitmap = null
                                    compressionSummary = ""
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "إزالة الصورة", tint = Color.White)
                            }
                        }
                        if (compressionSummary.isNotBlank()) {
                            Surface(
                                color = EmeraldGreen.copy(alpha = 0.92f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = compressionSummary,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = compressionPreset == ImageCompressionPreset.BALANCED,
                            onClick = {
                                if (compressionPreset != ImageCompressionPreset.BALANCED) {
                                    compressionPreset = ImageCompressionPreset.BALANCED
                                }
                            },
                            label = { Text("ضغط ذكي", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("post_compress_preset_balanced")
                        )
                        FilterChip(
                            selected = compressionPreset == ImageCompressionPreset.HIGH_SAVING,
                            onClick = {
                                if (compressionPreset != ImageCompressionPreset.HIGH_SAVING) {
                                    compressionPreset = ImageCompressionPreset.HIGH_SAVING
                                    if (imageBase64.isNotBlank() && !isCompressingImage) {
                                        isCompressingImage = true
                                        scope.launch {
                                            val recompressed = recompressBase64Image(
                                                imageBase64,
                                                ImageCompressionPreset.HIGH_SAVING
                                            )
                                            isCompressingImage = false
                                            if (recompressed != null) {
                                                imageBase64 = recompressed.base64
                                                imageBitmap = recompressed.bitmap
                                                compressionSummary = recompressed.formattedSummaryAr()
                                            }
                                        }
                                    }
                                }
                            },
                            label = { Text("ضغط فائق", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("post_compress_preset_high")
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        if (!isCompressingImage) {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isCompressingImage) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = EmeraldGreen
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("جاري الضغط...", color = SlateText)
                    } else {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = EmeraldGreen)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إرفاق صورة", color = SlateText)
                    }
                }

                Button(
                    onClick = {
                        if (content.isNotBlank()) {
                            val targetCohortKey = if (currentUser.isTeacherRole) {
                                val resolvedStream = if (availableStreams.isNotEmpty()) {
                                    if (selectedStream in availableStreams) selectedStream else availableStreams.first()
                                } else ""
                                AlgerianData.cohortKeyForStudent(selectedLevel.code, resolvedStream)
                            } else {
                                currentUser.cohortKey
                            }
                            onPublish(selectedSubject, title, selectedType, content, imageBase64, targetCohortKey)
                        }
                    },
                    enabled = content.isNotBlank() && !isPublishing,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("publish_post_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    if (isPublishing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "نشر الآن",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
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
import com.example.util.CompressedImageResult
import com.example.util.ImageCompressionPreset
import com.example.util.compressMultipleImages
import com.example.util.recompressBase64Image
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostSheet(
    currentUser: UserProfile,
    isPublishing: Boolean,
    defaultGeneralAudience: Boolean = true,
    onDismiss: () -> Unit,
    onPublish: (
        subjectTag: String,
        title: String,
        postType: String,
        content: String,
        imagesBase64: List<String>,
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
    var postToGeneral by remember { mutableStateOf(defaultGeneralAudience) }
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

    var attachedImages by remember { mutableStateOf<List<CompressedImageResult>>(emptyList()) }
    var compressionPreset by remember { mutableStateOf(ImageCompressionPreset.MULTI_LIGHT) }
    var isCompressingImages by remember { mutableStateOf(false) }

    val multiPhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 4)
    ) { uris: List<Uri> ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        val remainingSlots = (4 - attachedImages.size).coerceAtLeast(0)
        if (remainingSlots == 0) {
            Toast.makeText(context, "الحد الأقصى هو 4 صور لكل منشور", Toast.LENGTH_SHORT).show()
            return@rememberLauncherForActivityResult
        }
        val effectivePreset = if (uris.size + attachedImages.size > 1 && compressionPreset == ImageCompressionPreset.BALANCED) {
            ImageCompressionPreset.MULTI_LIGHT
        } else {
            compressionPreset
        }
        compressionPreset = effectivePreset
        isCompressingImages = true
        scope.launch {
            val newlyCompressed = compressMultipleImages(
                context = context,
                uris = uris,
                preset = effectivePreset,
                maxImages = remainingSlots
            )
            isCompressingImages = false
            if (newlyCompressed.isNotEmpty()) {
                attachedImages = (attachedImages + newlyCompressed).take(4)
            } else {
                Toast.makeText(context, "تعذر ضغط الصور المختارة، جرب صوراً أخرى", Toast.LENGTH_SHORT).show()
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
                        text = "إنشاء منشور جديد",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = SlateText
                    )
                    Text(
                        text = "شارك ملخصاً، سؤالاً، أو عدة صور خفيفة مع مجتمع MIMO DZ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlate
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "إغلاق")
                }
            }

            Text(
                text = "نطاق النشر:",
                style = MaterialTheme.typography.labelLarge,
                color = SlateText
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = postToGeneral,
                    onClick = { postToGeneral = true },
                    leadingIcon = {
                        Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = {
                        Text(
                            text = "العامة (للجميع)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalBlueContainer,
                        selectedLabelColor = RoyalBlue,
                        selectedLeadingIconColor = RoyalBlue
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("post_audience_general")
                )
                FilterChip(
                    selected = !postToGeneral,
                    onClick = { postToGeneral = false },
                    leadingIcon = {
                        Icon(Icons.Filled.School, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = {
                        Text(
                            text = if (currentUser.isTeacherRole) "فئة محددة" else "شعبتي فقط",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldGreenContainer,
                        selectedLabelColor = EmeraldGreen,
                        selectedLeadingIconColor = EmeraldGreen
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("post_audience_cohort")
                )
            }

            if (currentUser.isTeacherRole && !postToGeneral) {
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

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 140) title = it },
                label = { Text("عنوان الدرس أو المنشور") },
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
                    .heightIn(min = 130.dp)
                    .testTag("create_post_content_input"),
                maxLines = 10
            )

            if (attachedImages.isNotEmpty()) {
                val totalKb = (attachedImages.sumOf { it.compressedBytes } / 1024).coerceAtLeast(1)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${attachedImages.size} / 4 صور مرفقة • الحجم الكلي ${totalKb} KB",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldGreen
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        itemsIndexed(attachedImages) { idx, item ->
                            Box(
                                modifier = Modifier
                                    .size(width = 128.dp, height = 112.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            ) {
                                Image(
                                    bitmap = item.bitmap.asImageBitmap(),
                                    contentDescription = "صورة مرفقة ${idx + 1}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Surface(
                                    color = Color.Black.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            attachedImages = attachedImages.filterIndexed { i, _ -> i != idx }
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Close,
                                            contentDescription = "إزالة الصورة",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Surface(
                                    color = EmeraldGreen.copy(alpha = 0.9f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(4.dp)
                                ) {
                                    Text(
                                        text = "${(item.compressedBytes / 1024).coerceAtLeast(1)} KB",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = compressionPreset == ImageCompressionPreset.MULTI_LIGHT,
                            onClick = { compressionPreset = ImageCompressionPreset.MULTI_LIGHT },
                            label = { Text("خفيف متعدد", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("post_compress_preset_multi_light")
                        )
                        FilterChip(
                            selected = compressionPreset == ImageCompressionPreset.HIGH_SAVING,
                            onClick = {
                                if (compressionPreset != ImageCompressionPreset.HIGH_SAVING && !isCompressingImages) {
                                    compressionPreset = ImageCompressionPreset.HIGH_SAVING
                                    isCompressingImages = true
                                    scope.launch {
                                        val recompressed = attachedImages.mapNotNull { prev ->
                                            recompressBase64Image(prev.base64, ImageCompressionPreset.HIGH_SAVING)
                                        }
                                        isCompressingImages = false
                                        if (recompressed.isNotEmpty()) {
                                            attachedImages = recompressed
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
                        if (!isCompressingImages && attachedImages.size < 4) {
                            multiPhotoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        } else if (attachedImages.size >= 4) {
                            Toast.makeText(context, "وصلت للحد الأقصى (4 صور)", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = !isCompressingImages,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("attach_multi_photos_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isCompressingImages) {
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
                        Text(
                            text = if (attachedImages.isEmpty()) "صور (حتى 4)" else "+ صور (${attachedImages.size}/4)",
                            color = SlateText
                        )
                    }
                }

                Button(
                    onClick = {
                        if (content.isNotBlank()) {
                            val targetCohortKey = when {
                                postToGeneral -> AlgerianData.GENERAL_COHORT_KEY
                                currentUser.isTeacherRole -> {
                                    val resolvedStream = if (availableStreams.isNotEmpty()) {
                                        if (selectedStream in availableStreams) selectedStream else availableStreams.first()
                                    } else ""
                                    AlgerianData.cohortKeyForStudent(selectedLevel.code, resolvedStream)
                                }
                                else -> currentUser.cohortKey
                            }
                            onPublish(
                                selectedSubject,
                                title,
                                selectedType,
                                content,
                                attachedImages.map { it.base64 },
                                targetCohortKey
                            )
                        }
                    },
                    enabled = content.isNotBlank() && !isPublishing && !isCompressingImages,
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

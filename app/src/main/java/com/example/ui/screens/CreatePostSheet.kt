package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.util.CompressedImageResult
import com.example.util.CompressedVideoResult
import com.example.util.ImageCompressionPreset
import com.example.util.VideoCompressionPreset
import com.example.util.compressMultipleImages
import com.example.util.compressVideoWithMedia3
import com.example.util.formatDurationSeconds
import com.example.util.formatFileSizeAr
import com.example.util.recompressBase64Image
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostSheet(
    currentUser: UserProfile,
    isPublishing: Boolean,
    uploadProgress: Float? = null,
    defaultGeneralAudience: Boolean = true,
    defaultIsReelMode: Boolean = false,
    onDismiss: () -> Unit,
    onPublish: (
        subjectTag: String,
        title: String,
        postType: String,
        content: String,
        imagesBase64: List<String>,
        targetCohortKey: String,
        videoResult: CompressedVideoResult?,
        publishAsReel: Boolean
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

    var selectedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var videoPreset by remember { mutableStateOf(VideoCompressionPreset.DATA_SAVER) }
    var isCompressingVideo by remember { mutableStateOf(false) }
    var videoCompressionProgress by remember { mutableFloatStateOf(0f) }
    var attachedVideo by remember { mutableStateOf<CompressedVideoResult?>(null) }
    var publishAsReel by remember { mutableStateOf(defaultIsReelMode) }
    var videoCompressionJob by remember { mutableStateOf<Job?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            videoCompressionJob?.cancel()
        }
    }

    fun startVideoCompression(uri: Uri, targetPreset: VideoCompressionPreset) {
        videoCompressionJob?.cancel()
        attachedImages = emptyList()
        selectedVideoUri = uri
        videoPreset = targetPreset
        isCompressingVideo = true
        videoCompressionProgress = 0.03f
        val prevFile = attachedVideo?.outputFile
        attachedVideo = null
        if (prevFile != null) runCatching { prevFile.delete() }

        videoCompressionJob = scope.launch {
            val res = compressVideoWithMedia3(
                context = context,
                sourceUri = uri,
                preset = targetPreset,
                onProgress = { prog -> videoCompressionProgress = prog }
            )
            isCompressingVideo = false
            res.onSuccess { compressed ->
                attachedVideo = compressed
                publishAsReel = true
            }.onFailure { err ->
                selectedVideoUri = null
                Toast.makeText(
                    context,
                    err.localizedMessage ?: "تعذر ضغط الفيديو المختار",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    val multiPhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 4)
    ) { uris: List<Uri> ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        attachedVideo?.outputFile?.let { runCatching { it.delete() } }
        attachedVideo = null
        selectedVideoUri = null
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

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            startVideoCompression(uri, videoPreset)
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            if (!isPublishing) {
                videoCompressionJob?.cancel()
                onDismiss()
            }
        },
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (defaultIsReelMode) "نشر فيديو ريلز جديد 🎬" else "إنشاء منشور جديد",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = SlateText
                    )
                    Text(
                        text = "شارك ملخصاً، صوراً، أو فيديو تعليمياً مضغوطاً بجودة ممتازة",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlate
                    )
                }
                IconButton(
                    onClick = {
                        if (!isPublishing) {
                            videoCompressionJob?.cancel()
                            onDismiss()
                        }
                    }
                ) {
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
                label = { Text("عنوان الدرس أو الفيديو") },
                placeholder = { Text("مثال: شرح المتتاليات في دقيقة واحدة") },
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
                label = {
                    Text(if (attachedVideo != null) "وصف الفيديو (اختياري)" else "نص الدرس، الملخص، أو السؤال")
                },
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
                    .heightIn(min = if (attachedVideo != null) 90.dp else 130.dp)
                    .testTag("create_post_content_input"),
                maxLines = 8
            )

            // Live video compression progress card
            if (isCompressingVideo) {
                Surface(
                    color = RoyalBlueContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "جاري ضغط الفيديو (${videoPreset.labelAr})...",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = RoyalBlue
                            )
                            Text(
                                text = "${(videoCompressionProgress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = RoyalBlue
                            )
                        }
                        LinearProgressIndicator(
                            progress = { videoCompressionProgress.coerceIn(0.02f, 1f) },
                            color = RoyalBlue,
                            trackColor = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                    }
                }
            }

            // Compressed video preview & controls
            attachedVideo?.let { video ->
                Surface(
                    color = InputBackground,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(185.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0F172A))
                        ) {
                            video.thumbnailBitmap?.let { bmp ->
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "معاينة الفيديو المضغوط",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.28f))
                            )
                            Surface(
                                color = RoyalBlue.copy(alpha = 0.9f),
                                shape = CircleShape,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                                }
                            }
                            Surface(
                                color = Color.Black.copy(alpha = 0.65f),
                                shape = CircleShape,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        runCatching { video.outputFile.delete() }
                                        attachedVideo = null
                                        selectedVideoUri = null
                                    },
                                    enabled = !isPublishing,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = "إزالة الفيديو",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Surface(
                                color = EmeraldGreen.copy(alpha = 0.94f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp)
                            ) {
                                val savedLabel = if (video.savedPercent > 0) " • توفير ${video.savedPercent}%" else ""
                                Text(
                                    text = "${formatDurationSeconds(video.durationSec)} • ${formatFileSizeAr(video.compressedBytes)}$savedLabel",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (video.originalBytes > video.compressedBytes) {
                            Text(
                                text = "الحجم الأصلي ${formatFileSizeAr(video.originalBytes)} ← المضغوط ${formatFileSizeAr(video.compressedBytes)} (${video.width}×${video.height})",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = EmeraldGreen
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            VideoCompressionPreset.entries.forEach { preset ->
                                FilterChip(
                                    selected = videoPreset == preset,
                                    onClick = {
                                        val src = selectedVideoUri
                                        if (videoPreset != preset && src != null && !isPublishing) {
                                            startVideoCompression(src, preset)
                                        }
                                    },
                                    label = { Text(preset.labelAr, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("video_preset_${preset.name}")
                                )
                            }
                        }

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
                                Icon(
                                    imageVector = Icons.Filled.Movie,
                                    contentDescription = null,
                                    tint = RoyalBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "نشر في قسم ريلز التعليمي أيضاً",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SlateText
                                )
                            }
                            Switch(
                                checked = publishAsReel,
                                onCheckedChange = { publishAsReel = it },
                                colors = SwitchDefaults.colors(checkedTrackColor = EmeraldGreen),
                                modifier = Modifier.testTag("publish_as_reel_switch")
                            )
                        }
                    }
                }
            }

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

            if (isPublishing && uploadProgress != null) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "جاري رفع الفيديو إلى السحابة... ${(uploadProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = RoyalBlue
                    )
                    LinearProgressIndicator(
                        progress = { uploadProgress.coerceIn(0.02f, 1f) },
                        color = EmeraldGreen,
                        trackColor = InputBackground,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                }
            }

            // Attachment pickers row (Photos + Video/Reels)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        if (!isCompressingImages && !isCompressingVideo && attachedImages.size < 4) {
                            multiPhotoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        } else if (attachedImages.size >= 4) {
                            Toast.makeText(context, "وصلت للحد الأقصى (4 صور)", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = !isCompressingImages && !isCompressingVideo && !isPublishing,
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
                        Text("ضغط...", color = SlateText)
                    } else {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = EmeraldGreen)
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (attachedImages.isEmpty()) "صور" else "صور (${attachedImages.size}/4)",
                            color = SlateText,
                            maxLines = 1
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        if (!isCompressingImages && !isCompressingVideo && !isPublishing) {
                            videoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        }
                    },
                    enabled = !isCompressingImages && !isCompressingVideo && !isPublishing,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("attach_video_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = RoyalBlue)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (attachedVideo == null) "فيديو / ريلز" else "تغيير الفيديو",
                        color = SlateText,
                        maxLines = 1
                    )
                }
            }

            val canPublish = (content.isNotBlank() || attachedVideo != null) &&
                !isPublishing && !isCompressingImages && !isCompressingVideo

            Button(
                onClick = {
                    if (canPublish) {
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
                            targetCohortKey,
                            attachedVideo,
                            publishAsReel && attachedVideo != null
                        )
                    }
                },
                enabled = canPublish,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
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
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (uploadProgress != null) "جاري النشر ${(uploadProgress * 100).toInt()}%..." else "جاري النشر...",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                } else {
                    Text(
                        text = if (attachedVideo != null && publishAsReel) "نشر في ريلز والعامة الآن" else "نشر الآن",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

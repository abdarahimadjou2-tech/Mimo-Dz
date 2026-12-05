package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RadioButtonUnchecked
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import com.example.ui.theme.DangerRed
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
import com.example.util.VideoMetadata
import com.example.util.compressMultipleImages
import com.example.util.extractVideoThumbnail
import com.example.util.formatDurationSeconds
import com.example.util.formatFileSizeAr
import com.example.util.inspectVideoMetadata
import com.example.util.recompressBase64Image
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
        publishAsReel: Boolean,
        pollQuestion: String,
        pollOptions: List<String>,
        pollCorrectIndex: Int
    ) -> Unit,
    onStartBackgroundVideoPublish: (
        subjectTag: String,
        title: String,
        postType: String,
        content: String,
        targetCohortKey: String,
        sourceUri: Uri,
        preset: VideoCompressionPreset,
        precompressedResult: CompressedVideoResult?,
        publishAsReel: Boolean,
        pollQuestion: String,
        pollOptions: List<String>,
        pollCorrectIndex: Int
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _, _ -> }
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
            if (currentUser.cycle == "متوسط") AlgerianData.levels[3]
            else AlgerianData.levels.last()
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
    var selectedVideoMeta by remember { mutableStateOf<VideoMetadata?>(null) }
    var selectedVideoThumb by remember { mutableStateOf<Bitmap?>(null) }
    var isInspectingVideo by remember { mutableStateOf(false) }
    var videoPreset by remember { mutableStateOf(VideoCompressionPreset.DATA_SAVER) }
    var publishAsReel by remember { mutableStateOf(true) }

    var showPollBuilder by remember { mutableStateOf(false) }
    var pollQuestion by remember { mutableStateOf("") }
    val pollOptions = remember { mutableStateListOf("", "") }
    var pollCorrectIndex by remember { mutableIntStateOf(-1) }

    val multiPhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 4)
    ) { uris: List<Uri> ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        selectedVideoUri = null
        selectedVideoMeta = null
        selectedVideoThumb = null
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
            attachedImages = emptyList()
            isInspectingVideo = true
            scope.launch {
                val meta = inspectVideoMetadata(context, uri)
                if (meta.durationMs > videoPreset.maxDurationSec * 1000L) {
                    isInspectingVideo = false
                    Toast.makeText(
                        context,
                        "الحد الأقصى لطول الفيديو هو ${videoPreset.maxDurationSec} ثانية (دقيقتان)",
                        Toast.LENGTH_LONG
                    ).show()
                    return@launch
                }
                val (_, thumbBmp) = extractVideoThumbnail(context, uri)
                selectedVideoUri = uri
                selectedVideoMeta = meta
                selectedVideoThumb = thumbBmp
                publishAsReel = true
                isInspectingVideo = false
            }
        }
    }

    val hasVideo = selectedVideoUri != null
    val cleanedPollOptions = pollOptions.map { it.trim() }.filter { it.isNotBlank() }
    val validPoll = showPollBuilder && pollQuestion.isNotBlank() && cleanedPollOptions.size >= 2

    ModalBottomSheet(
        onDismissRequest = { if (!isPublishing) onDismiss() },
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
                        text = "يتم ضغط الفيديوهات ورفعها في الخلفية تلقائياً دون تعطيل تصفحك",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlate
                    )
                }
                IconButton(onClick = { if (!isPublishing) onDismiss() }) {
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
                    Text(if (hasVideo) "وصف الفيديو (اختياري)" else "نص الدرس، الملخص، أو السؤال")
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
                    .heightIn(min = if (hasVideo) 88.dp else 124.dp)
                    .testTag("create_post_content_input"),
                maxLines = 8
            )

            // Selected Video Card (ready for instant background compression & upload)
            if (isInspectingVideo) {
                Surface(
                    color = RoyalBlueContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = RoyalBlue)
                        Text("جاري قراءة معلومات الفيديو...", color = RoyalBlue, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            if (hasVideo) {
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
                            selectedVideoThumb?.let { bmp ->
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "معاينة الفيديو المختار",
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
                                        selectedVideoUri = null
                                        selectedVideoMeta = null
                                        selectedVideoThumb = null
                                    },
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
                            selectedVideoMeta?.let { meta ->
                                Surface(
                                    color = EmeraldGreen.copy(alpha = 0.94f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = "${formatDurationSeconds(meta.durationSec)} • ${formatFileSizeAr(meta.originalBytes)} • سيُضغط في الخلفية",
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
                            VideoCompressionPreset.entries.forEach { preset ->
                                FilterChip(
                                    selected = videoPreset == preset,
                                    onClick = { videoPreset = preset },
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
                    Text(
                        text = "${attachedImages.size} / 4 صور مرفقة • الحجم الكلي ${totalKb} KB",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = EmeraldGreen
                    )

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

            // Interactive Quiz / Poll Builder Toggle + Fields
            AnimatedVisibility(visible = showPollBuilder) {
                Surface(
                    color = RoyalBlueContainer.copy(alpha = 0.55f),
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
                                text = "سؤال تفاعلي / كويز للتلاميذ (+3 نقاط للمشاركة)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = RoyalBlue
                            )
                            IconButton(
                                onClick = {
                                    showPollBuilder = false
                                    pollQuestion = ""
                                    pollCorrectIndex = -1
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "إزالة الكويز", tint = DangerRed)
                            }
                        }
                        OutlinedTextField(
                            value = pollQuestion,
                            onValueChange = { if (it.length <= 240) pollQuestion = it },
                            label = { Text("سؤال الاستطلاع أو التمرين") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("create_poll_question_input")
                        )
                        pollOptions.forEachIndexed { idx, opt ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        pollCorrectIndex = if (pollCorrectIndex == idx) -1 else idx
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = if (pollCorrectIndex == idx) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                        contentDescription = "تحديد كإجابة صحيحة",
                                        tint = if (pollCorrectIndex == idx) EmeraldGreen else MutedSlate
                                    )
                                }
                                OutlinedTextField(
                                    value = opt,
                                    onValueChange = { newVal ->
                                        if (newVal.length <= 100) pollOptions[idx] = newVal
                                    },
                                    label = { Text("الخيار ${idx + 1}") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("create_poll_option_$idx")
                                )
                                if (pollOptions.size > 2) {
                                    IconButton(
                                        onClick = {
                                            pollOptions.removeAt(idx)
                                            if (pollCorrectIndex == idx) pollCorrectIndex = -1
                                            else if (pollCorrectIndex > idx) pollCorrectIndex--
                                        },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = "حذف خيار", tint = MutedSlate)
                                    }
                                }
                            }
                        }
                        if (pollOptions.size < 4) {
                            TextButton(
                                onClick = { pollOptions.add("") },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("إضافة خيار (${pollOptions.size}/4)")
                            }
                        }
                        Text(
                            text = "اضغط على الدائرة بجانب خيار لتحديده كإجابة صحيحة (اختياري للكويز).",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlate
                        )
                    }
                }
            }

            if (isPublishing && uploadProgress != null) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "جاري الرفع... ${(uploadProgress * 100).toInt()}%",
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

            // Attachment pickers row (Photos + Video/Reels + Quiz)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        if (!isCompressingImages && !isInspectingVideo && attachedImages.size < 4) {
                            multiPhotoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        } else if (attachedImages.size >= 4) {
                            Toast.makeText(context, "وصلت للحد الأقصى (4 صور)", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = !isCompressingImages && !isInspectingVideo && !isPublishing,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("attach_multi_photos_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    if (isCompressingImages) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = EmeraldGreen)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ضغط...", color = SlateText, style = MaterialTheme.typography.labelMedium)
                    } else {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (attachedImages.isEmpty()) "صور" else "صور (${attachedImages.size})",
                            color = SlateText,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        if (!isCompressingImages && !isInspectingVideo && !isPublishing) {
                            videoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        }
                    },
                    enabled = !isCompressingImages && !isInspectingVideo && !isPublishing,
                    modifier = Modifier
                        .weight(1.1f)
                        .height(46.dp)
                        .testTag("attach_video_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (!hasVideo) "فيديو / ريلز" else "تغيير الفيديو",
                        color = SlateText,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = { showPollBuilder = !showPollBuilder },
                    enabled = !isPublishing,
                    modifier = Modifier
                        .weight(0.9f)
                        .height(46.dp)
                        .testTag("toggle_poll_builder_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        Icons.Filled.Poll,
                        contentDescription = null,
                        tint = if (showPollBuilder) EmeraldGreen else RoyalBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (showPollBuilder) "كويز ✓" else "كويز",
                        color = SlateText,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
            }

            val canPublish = (content.isNotBlank() || hasVideo) &&
                !isPublishing && !isCompressingImages && !isInspectingVideo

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
                        val finalPollQ = if (validPoll) pollQuestion.trim() else ""
                        val finalPollOpts = if (validPoll) cleanedPollOptions else emptyList()
                        val finalCorrectIdx = if (validPoll && pollCorrectIndex in finalPollOpts.indices) {
                            pollCorrectIndex
                        } else -1

                        val videoUri = selectedVideoUri
                        if (videoUri != null) {
                            onStartBackgroundVideoPublish(
                                selectedSubject,
                                title,
                                selectedType,
                                content,
                                targetCohortKey,
                                videoUri,
                                videoPreset,
                                null,
                                publishAsReel,
                                finalPollQ,
                                finalPollOpts,
                                finalCorrectIdx
                            )
                        } else {
                            onPublish(
                                selectedSubject,
                                title,
                                selectedType,
                                content,
                                attachedImages.map { it.base64 },
                                targetCohortKey,
                                null,
                                false,
                                finalPollQ,
                                finalPollOpts,
                                finalCorrectIdx
                            )
                        }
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
                    Text("جاري النشر...", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                } else {
                    Text(
                        text = when {
                            hasVideo && publishAsReel -> "رفع ونشر في الريلز (في الخلفية)"
                            hasVideo -> "رفع ونشر الفيديو (في الخلفية)"
                            else -> "نشر الآن"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

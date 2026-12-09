package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AlgerianData
import com.example.model.ChallengeDifficulty
import com.example.model.ChallengeRoomMode
import com.example.model.Post
import com.example.model.UserProfile
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.util.ImageCompressionPreset
import com.example.util.compressImageWithStats
import com.example.util.rememberAsyncBase64Bitmap
import kotlinx.coroutines.launch

@Composable
fun CreateChallengeDialog(
    currentUser: UserProfile,
    recentPostsWithImages: List<Post>,
    initialMode: ChallengeRoomMode = ChallengeRoomMode.INVITE_CODE,
    initialTitle: String = "",
    initialSubject: String = "",
    initialDifficulty: ChallengeDifficulty = ChallengeDifficulty.MEDIUM,
    isBusy: Boolean = false,
    onDismiss: () -> Unit,
    onCreateChallenge: (
        title: String,
        subject: String,
        description: String,
        topicImageBase64: String,
        mode: ChallengeRoomMode,
        allowSpectators: Boolean,
        difficulty: String,
        rewardPoints: Long
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember(initialTitle) { mutableStateOf(initialTitle) }
    var subject by remember(initialSubject) {
        mutableStateOf(initialSubject.ifBlank { currentUser.subject.ifBlank { AlgerianData.subjects.first() } })
    }
    var description by remember { mutableStateOf("") }
    var mode by remember(initialMode) { mutableStateOf(initialMode) }
    var difficulty by remember(initialDifficulty) { mutableStateOf(initialDifficulty) }
    var allowSpectators by remember { mutableStateOf(true) }
    var topicImageBase64 by remember { mutableStateOf("") }
    var compressionInfo by remember { mutableStateOf("") }
    var encodingImage by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            encodingImage = true
            scope.launch {
                val compressed = compressImageWithStats(context, uri, ImageCompressionPreset.AD_HD)
                encodingImage = false
                if (compressed != null) {
                    topicImageBase64 = compressed.base64
                    compressionInfo = compressed.formattedSummaryAr()
                } else {
                    Toast.makeText(context, "تعذر تجهيز الصورة، اختر صورة أخرى", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val previewBitmap = rememberAsyncBase64Bitmap(topicImageBase64)

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        title = {
            Text(
                text = "إنشاء تحدي / موضوع تفاعلي",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 120) title = it },
                    label = { Text("عنوان التمرين أو الموضوع") },
                    placeholder = { Text("مثال: حل تمرين الدوال الأسية باك 2024") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_challenge_title_input")
                )

                SelectorDropdown(
                    label = "المادة",
                    selectedText = subject,
                    options = listOf("مراجعة عامة") + AlgerianData.subjects,
                    onOptionSelected = { idx ->
                        val opts = listOf("مراجعة عامة") + AlgerianData.subjects
                        subject = opts[idx]
                    },
                    testTag = "create_challenge_subject_dropdown"
                )

                Text(
                    text = "مستوى التحدي ومكافأة النقاط:",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = SlateText
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ChallengeDifficulty.entries.forEach { diff ->
                        val selectedDiff = difficulty == diff
                        Surface(
                            onClick = { difficulty = diff },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selectedDiff) RoyalBlueContainer else CardWhite,
                            border = BorderStroke(1.dp, if (selectedDiff) RoyalBlue else DividerGray),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("difficulty_${diff.name}")
                        ) {
                            Text(
                                text = diff.labelAr,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selectedDiff) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selectedDiff) RoyalBlue else SlateText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "طريقة الدعوة:",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = SlateText
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isCode = mode == ChallengeRoomMode.INVITE_CODE
                    Surface(
                        onClick = { mode = ChallengeRoomMode.INVITE_CODE },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isCode) RoyalBlueContainer else CardWhite,
                        border = BorderStroke(1.5.dp, if (isCode) RoyalBlue else DividerGray),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("challenge_mode_code")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Key,
                                    contentDescription = null,
                                    tint = if (isCode) RoyalBlue else MutedSlate,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "برمز دعوة",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isCode) RoyalBlue else SlateText
                                )
                            }
                            Text(
                                text = "يتولد رمز خاص تعطيه لزميلك ليدخل معك مباشرة",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlate
                            )
                        }
                    }

                    val isPublic = mode == ChallengeRoomMode.PUBLIC_CALL
                    Surface(
                        onClick = { mode = ChallengeRoomMode.PUBLIC_CALL },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isPublic) EmeraldGreenContainer else CardWhite,
                        border = BorderStroke(1.5.dp, if (isPublic) EmeraldGreen else DividerGray),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("challenge_mode_public")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Campaign,
                                    contentDescription = null,
                                    tint = if (isPublic) EmeraldGreen else MutedSlate,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "نداء للعامة",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isPublic) EmeraldGreen else SlateText
                                )
                            }
                            Text(
                                text = "يرسل نداء مباشر للمستخدمين للمشاركة أو المشاهدة",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlate
                            )
                        }
                    }
                }

                // Topic image selector
                Text(
                    text = "صورة الموضوع أو التمرين:",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = SlateText
                )

                if (previewBitmap != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, DividerGray, RoundedCornerShape(12.dp))
                            .background(InputBackground)
                    ) {
                        Image(
                            bitmap = previewBitmap,
                            contentDescription = "صورة الموضوع المختارة",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.matchParentSize()
                        )
                        Surface(
                            color = Color.Black.copy(alpha = 0.65f),
                            shape = CircleShape,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(30.dp)
                                .clickable {
                                    topicImageBase64 = ""
                                    compressionInfo = ""
                                }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "إزالة صورة الموضوع",
                                tint = Color.White,
                                modifier = Modifier.padding(5.dp)
                            )
                        }
                    }
                    if (compressionInfo.isNotBlank()) {
                        Text(
                            text = compressionInfo,
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldGreen
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        if (!encodingImage) {
                            imagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pick_challenge_topic_image_button")
                ) {
                    if (encodingImage) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("جاري ضغط صورة الموضوع...")
                    } else {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (topicImageBase64.isBlank()) "اختيار صورة الموضوع من الهاتف" else "تغيير صورة الموضوع")
                    }
                }

                if (recentPostsWithImages.isNotEmpty()) {
                    Text(
                        text = "أو اختر موضوعاً من المنشورات الأخيرة:",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MutedSlate
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(recentPostsWithImages.take(10), key = { it.id }) { post ->
                            val imgB64 = post.allImages().firstOrNull().orEmpty()
                            if (imgB64.isNotBlank()) {
                                FeedTopicThumbItem(
                                    imageBase64 = imgB64,
                                    label = post.subjectTag.ifBlank { post.title.take(14) },
                                    selected = topicImageBase64 == imgB64,
                                    onClick = {
                                        topicImageBase64 = imgB64
                                        compressionInfo = "من منشور: ${post.authorName}"
                                        if (title.isBlank() && post.title.isNotBlank()) {
                                            title = post.title.take(100)
                                        }
                                        if (post.subjectTag.isNotBlank()) {
                                            subject = post.subjectTag
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { if (it.length <= 450) description = it },
                    label = { Text("ملاحظات أو سؤال البداية (اختياري)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "السماح بدخول مشاهدين",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = SlateText
                        )
                        Text(
                            text = "يمكن للمشاهدين متابعة النقاش وطلب الصعود",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlate
                        )
                    }
                    Switch(
                        checked = allowSpectators,
                        onCheckedChange = { allowSpectators = it }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().length >= 2 && !encodingImage && !isBusy) {
                        onCreateChallenge(
                            title,
                            subject,
                            description,
                            topicImageBase64,
                            mode,
                            allowSpectators,
                            difficulty.name,
                            difficulty.defaultPoints
                        )
                    }
                },
                enabled = title.trim().length >= 2 && !encodingImage && !isBusy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (mode == ChallengeRoomMode.PUBLIC_CALL) EmeraldGreen else RoyalBlue
                ),
                modifier = Modifier.testTag("confirm_create_challenge_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        if (mode == ChallengeRoomMode.PUBLIC_CALL) "فتح الغرفة وإرسال النداء"
                        else "إنشاء التحدي وتوليد الرمز"
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBusy) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
private fun FeedTopicThumbItem(
    imageBase64: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bmp = rememberAsyncBase64Bitmap(imageBase64)
    Column(
        modifier = Modifier
            .width(86.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) RoyalBlue else DividerGray,
                shape = RoundedCornerShape(10.dp)
            )
            .background(if (selected) RoyalBlueContainer else CardWhite)
            .clickable(onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(InputBackground),
            contentAlignment = Alignment.Center
        ) {
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            }
        }
        Text(
            text = label.ifBlank { "موضوع" },
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) RoyalBlue else SlateText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

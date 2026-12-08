package com.example.ui.components

import android.content.pm.ActivityInfo
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.util.rememberAsyncBase64Bitmap

@Composable
fun ChallengeTopicBoardCard(
    imageBase64: String,
    title: String,
    description: String,
    isLandscapeScreen: Boolean,
    onToggleLandscapeScreen: () -> Unit,
    onExpandFullscreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bitmap = rememberAsyncBase64Bitmap(imageBase64)
    var scale by remember(imageBase64) { mutableFloatStateOf(1f) }
    var offset by remember(imageBase64) { mutableStateOf(Offset.Zero) }
    var rotationQuarterTurns by remember(imageBase64) { mutableIntStateOf(0) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, DividerGray, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            if (imageBase64.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(215.dp)
                        .background(Color(0xFF0F172A))
                        .clipToBounds()
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = "صورة الموضوع: $title",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(imageBase64) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        val nextScale = (scale * zoom).coerceIn(1f, 5f)
                                        scale = nextScale
                                        if (nextScale > 1f) {
                                            offset += pan
                                        } else {
                                            offset = Offset.Zero
                                        }
                                    }
                                }
                                .pointerInput(imageBase64) {
                                    detectTapGestures(
                                        onDoubleTap = {
                                            if (scale > 1.25f) {
                                                scale = 1f
                                                offset = Offset.Zero
                                            } else {
                                                scale = 2.5f
                                            }
                                        }
                                    )
                                }
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    translationX = offset.x
                                    translationY = offset.y
                                    rotationZ = rotationQuarterTurns * 90f
                                }
                        )
                    } else {
                        CircularProgressIndicator(
                            color = RoyalBlue,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    // Top subtle hint + zoom indicator
                    Surface(
                        color = Color.Black.copy(alpha = 0.56f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = if (scale > 1.05f) "تكبير ${"%.1f".format(scale)}x" else "الموضوع • بإصبعين للتكبير",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    // Bottom-end interactive controls row (Rotate Image / Reset / Rotate Screen / Fullscreen)
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (scale > 1.05f || rotationQuarterTurns % 4 != 0) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.65f),
                                shape = CircleShape
                            ) {
                                IconButton(
                                    onClick = {
                                        scale = 1f
                                        offset = Offset.Zero
                                        rotationQuarterTurns = 0
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("topic_board_reset_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = "إعادة الضبط",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            color = Color.Black.copy(alpha = 0.65f),
                            shape = CircleShape
                        ) {
                            IconButton(
                                onClick = { rotationQuarterTurns = (rotationQuarterTurns + 1) % 4 },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("topic_board_rotate_image_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.RotateRight,
                                    contentDescription = "تدوير الصورة 90 درجة",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Surface(
                            color = if (isLandscapeScreen) EmeraldGreen else Color.Black.copy(alpha = 0.65f),
                            shape = CircleShape
                        ) {
                            IconButton(
                                onClick = onToggleLandscapeScreen,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("topic_board_rotate_screen_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ScreenRotation,
                                    contentDescription = "تدوير شاشة الهاتف أفقياً",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Surface(
                            color = RoyalBlue,
                            shape = CircleShape
                        ) {
                            IconButton(
                                onClick = onExpandFullscreen,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("topic_board_fullscreen_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Fullscreen,
                                    contentDescription = "ملء الشاشة والتكبير التفاعلي",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (description.isNotBlank() || imageBase64.isBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = SlateText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (imageBase64.isBlank()) {
                            Surface(
                                color = RoyalBlueContainer,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.clickable(onClick = onToggleLandscapeScreen)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ScreenRotation,
                                        contentDescription = "تدوير الشاشة",
                                        tint = RoyalBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isLandscapeScreen) "عمودي" else "تدوير أفقي",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = RoyalBlue
                                    )
                                }
                            }
                        }
                    }
                    if (description.isNotBlank()) {
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSlate
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FullscreenInteractiveTopicModal(
    imageBase64: String,
    title: String,
    activeSpeakerName: String,
    latestCommentPreview: String,
    canUseMic: Boolean,
    isRecordingVoice: Boolean,
    recordingSeconds: Long,
    onToggleRecordingVoice: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    var isLandscape by remember { mutableStateOf(false) }

    DisposableEffect(activity) {
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    val bitmap = rememberAsyncBase64Bitmap(imageBase64)
    var scale by remember(imageBase64) { mutableFloatStateOf(1f) }
    var offset by remember(imageBase64) { mutableStateOf(Offset.Zero) }
    var rotationQuarterTurns by remember(imageBase64) { mutableIntStateOf(0) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF070B12))
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(imageBase64) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val nextScale = (scale * zoom).coerceIn(1f, 5.5f)
                                scale = nextScale
                                if (nextScale > 1f) {
                                    offset += pan
                                } else {
                                    offset = Offset.Zero
                                }
                            }
                        }
                        .pointerInput(imageBase64) {
                            detectTapGestures(
                                onDoubleTap = {
                                    if (scale > 1.25f) {
                                        scale = 1f
                                        offset = Offset.Zero
                                    } else {
                                        scale = 2.6f
                                    }
                                }
                            )
                        }
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offset.x
                            translationY = offset.y
                            rotationZ = rotationQuarterTurns * 90f
                        }
                )
            } else {
                CircularProgressIndicator(
                    color = RoyalBlue,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Top interactive toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = {
                        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                        onDismiss()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("fullscreen_topic_close")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "إغلاق الوضع التفاعلي",
                        tint = Color.White
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "تكبير ${"%.1f".format(scale)}x • اسحب بإصبعين أو اضغط مرتين",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1
                    )
                }

                IconButton(
                    onClick = { rotationQuarterTurns = (rotationQuarterTurns + 1) % 4 },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("fullscreen_topic_rotate_image")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.RotateRight,
                        contentDescription = "تدوير الصورة",
                        tint = Color.White
                    )
                }

                IconButton(
                    onClick = {
                        isLandscape = !isLandscape
                        activity?.requestedOrientation = if (isLandscape) {
                            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                        } else {
                            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("fullscreen_topic_rotate_screen")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ScreenRotation,
                        contentDescription = if (isLandscape) "إرجاع الوضع العمودي" else "تدوير الشاشة أفقياً",
                        tint = if (isLandscape) EmeraldGreen else Color.White
                    )
                }

                IconButton(
                    onClick = {
                        scale = if (scale > 1.25f) 1f else 2.2f
                        offset = Offset.Zero
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ZoomIn,
                        contentDescription = "تبديل التكبير",
                        tint = Color.White
                    )
                }
            }

            // Bottom live collaboration bar while viewing topic fullscreen
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Color.Black.copy(alpha = 0.65f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (activeSpeakerName.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = null,
                                tint = EmeraldGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "$activeSpeakerName يتحدث الآن...",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldGreen,
                                maxLines = 1
                            )
                        }
                    }
                    if (latestCommentPreview.isNotBlank()) {
                        Text(
                            text = latestCommentPreview,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(
                            text = "يمكنك التكبير وتدوير الهاتف والتفاعل بالصوت مباشرة",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.72f),
                            maxLines = 1
                        )
                    }
                }

                if (canUseMic) {
                    Button(
                        onClick = onToggleRecordingVoice,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRecordingVoice) DangerRed else EmeraldGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(24.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("fullscreen_topic_mic_button")
                    ) {
                        Icon(
                            imageVector = if (isRecordingVoice) Icons.Filled.Stop else Icons.Filled.Mic,
                            contentDescription = if (isRecordingVoice) "إيقاف وإرسال الصوت" else "تسجيل رد صوتي",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isRecordingVoice) "إرسال (${recordingSeconds}ث)" else "مايك",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

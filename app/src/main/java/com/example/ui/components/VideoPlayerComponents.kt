package com.example.ui.components

import android.net.Uri
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.RoyalBlue
import com.example.util.MimoVideoDataSourceFactory
import com.example.util.formatDurationSeconds
import com.example.util.formatFileSizeAr
import com.example.util.rememberAsyncBase64Bitmap
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun ReelVideoPlayerSurface(
    rawVideoUrl: String,
    thumbnailBase64: String,
    db: FirebaseFirestore?,
    isActive: Boolean,
    isMuted: Boolean,
    modifier: Modifier = Modifier,
    useZoomResize: Boolean = true,
    showBottomScrubber: Boolean = true,
    playbackSpeed: Float = 1f,
    onSingleTapOverlay: (() -> Unit)? = null,
    onDoubleTap: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val cleanUrl = remember(rawVideoUrl) { rawVideoUrl.trim() }
    var playerFailed by remember(cleanUrl) { mutableStateOf(cleanUrl.isBlank()) }
    var retryNonce by remember(cleanUrl) { mutableStateOf(0) }

    var userPaused by remember(cleanUrl) { mutableStateOf(false) }
    var isLifecycleResumed by remember { mutableStateOf(true) }
    var isBuffering by remember(cleanUrl) { mutableStateOf(cleanUrl.isNotBlank()) }
    var hasRenderedFirstFrame by remember(cleanUrl) { mutableStateOf(false) }
    var currentPosMs by remember(cleanUrl) { mutableLongStateOf(0L) }
    var totalDurMs by remember(cleanUrl) { mutableLongStateOf(0L) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember { mutableStateOf(0f) }

    val thumbBmp = rememberAsyncBase64Bitmap(thumbnailBase64)

    val isFirestoreBlob = cleanUrl.startsWith("firestore://", ignoreCase = true)
    val canStreamNow = cleanUrl.isNotBlank() && (!isFirestoreBlob || db != null)

    val exoPlayer = remember(cleanUrl, db) {
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                2_500,  // minBufferMs: lightweight for weak networks
                15_000, // maxBufferMs
                350,    // bufferForPlaybackMs: start almost instantly (~0.35s)
                800     // bufferForPlaybackAfterRebufferMs
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        val dataSourceFactory = MimoVideoDataSourceFactory(context, db)
        ExoPlayer.Builder(context)
            .setLoadControl(loadControl)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .build()
            .apply {
                repeatMode = Player.REPEAT_MODE_ONE
            }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = when (playbackState) {
                    Player.STATE_READY -> false
                    Player.STATE_ENDED -> false
                    Player.STATE_IDLE -> !playerFailed && canStreamNow
                    Player.STATE_BUFFERING -> !playerFailed
                    else -> false
                }
                if (exoPlayer.duration > 0L && exoPlayer.duration != androidx.media3.common.C.TIME_UNSET) {
                    totalDurMs = exoPlayer.duration
                }
            }

            override fun onRenderedFirstFrame() {
                hasRenderedFirstFrame = true
                isBuffering = false
                playerFailed = false
            }

            override fun onPlayerError(error: PlaybackException) {
                playerFailed = true
                isBuffering = false
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    isLifecycleResumed = false
                    exoPlayer.pause()
                }
                Lifecycle.Event.ON_RESUME -> {
                    isLifecycleResumed = true
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(cleanUrl, canStreamNow, retryNonce) {
        if (!canStreamNow) {
            playerFailed = cleanUrl.isBlank() || (isFirestoreBlob && db == null)
            isBuffering = false
            return@LaunchedEffect
        }
        playerFailed = false
        isBuffering = true
        hasRenderedFirstFrame = false
        val mediaItem = MediaItem.fromUri(Uri.parse(cleanUrl))
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
    }

    LaunchedEffect(isMuted) {
        exoPlayer.volume = if (isMuted) 0f else 1f
    }

    LaunchedEffect(playbackSpeed) {
        exoPlayer.playbackParameters = PlaybackParameters(playbackSpeed.coerceIn(0.5f, 2.5f))
    }

    LaunchedEffect(isActive, isLifecycleResumed, userPaused, canStreamNow, playerFailed) {
        val shouldPlay = isActive && isLifecycleResumed && !userPaused && canStreamNow && !playerFailed
        exoPlayer.playWhenReady = shouldPlay
        if (shouldPlay) exoPlayer.play() else exoPlayer.pause()
    }

    LaunchedEffect(isActive, isLifecycleResumed, userPaused, canStreamNow, isScrubbing) {
        while (isActive && isLifecycleResumed && canStreamNow) {
            if (!isScrubbing) {
                currentPosMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                if (exoPlayer.duration > 0L && exoPlayer.duration != androidx.media3.common.C.TIME_UNSET) {
                    totalDurMs = exoPlayer.duration
                }
            }
            delay(200L)
        }
    }

    Box(
        modifier = modifier
            .background(Color.Black)
            .pointerInput(cleanUrl) {
                detectTapGestures(
                    onTap = {
                        userPaused = !userPaused
                        onSingleTapOverlay?.invoke()
                    },
                    onDoubleTap = {
                        userPaused = false
                        onDoubleTap()
                    }
                )
            }
    ) {
        if (canStreamNow) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        resizeMode = if (useZoomResize) {
                            AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        } else {
                            AspectRatioFrameLayout.RESIZE_MODE_FIT
                        }
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        player = exoPlayer
                    }
                },
                update = { pv ->
                    if (pv.player !== exoPlayer) {
                        pv.player = exoPlayer
                    }
                    pv.resizeMode = if (useZoomResize) {
                        AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    } else {
                        AspectRatioFrameLayout.RESIZE_MODE_FIT
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Thumbnail underneath until first video frame renders
        if ((!hasRenderedFirstFrame || !canStreamNow || playerFailed) && thumbBmp != null) {
            Image(
                bitmap = thumbBmp,
                contentDescription = "معاينة الفيديو",
                contentScale = if (useZoomResize) ContentScale.Crop else ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (playerFailed) {
            Surface(
                color = Color.Black.copy(alpha = 0.72f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .align(Alignment.Center)
                    .clickable { retryNonce++ }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "إعادة المحاولة", tint = Color.White)
                    Text(
                        text = "تعذر تشغيل الفيديو • اضغط لإعادة المحاولة",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        } else if (isBuffering && isActive && !userPaused) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.5.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(40.dp)
            )
        }

        AnimatedVisibility(
            visible = userPaused,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.55f),
                shape = CircleShape,
                modifier = Modifier.size(68.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "متابعة التشغيل",
                        tint = Color.White,
                        modifier = Modifier.size(42.dp)
                    )
                }
            }
        }

        if (showBottomScrubber && totalDurMs > 0L) {
            val activeFraction = if (isScrubbing) {
                scrubFraction
            } else {
                (currentPosMs.toFloat() / totalDurMs.toFloat()).coerceIn(0f, 1f)
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = formatDurationSeconds(currentPosMs / 1000L),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Slider(
                    value = activeFraction,
                    onValueChange = { next ->
                        isScrubbing = true
                        scrubFraction = next
                    },
                    onValueChangeFinished = {
                        val seekTarget = (scrubFraction * totalDurMs).toLong().coerceIn(0L, totalDurMs)
                        exoPlayer.seekTo(seekTarget)
                        currentPosMs = seekTarget
                        isScrubbing = false
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = EmeraldGreen,
                        inactiveTrackColor = Color.White.copy(alpha = 0.28f)
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = formatDurationSeconds(totalDurMs / 1000L),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
fun FeedVideoPreviewCard(
    postId: String,
    videoUrl: String,
    thumbnailBase64: String,
    durationSec: Long,
    sizeBytes: Long,
    isReel: Boolean,
    db: FirebaseFirestore?,
    onOpenFullscreen: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val thumbBmp = rememberAsyncBase64Bitmap(thumbnailBase64)
    var inlinePlaying by remember(postId) { mutableStateOf(false) }
    var isMuted by remember(postId) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0F172A))
            .aspectRatio(16f / 10f)
            .testTag("post_video_card_$postId")
    ) {
        if (inlinePlaying && db != null) {
            ReelVideoPlayerSurface(
                rawVideoUrl = videoUrl,
                thumbnailBase64 = thumbnailBase64,
                db = db,
                isActive = true,
                isMuted = isMuted,
                useZoomResize = false,
                showBottomScrubber = true,
                modifier = Modifier.fillMaxSize()
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = CircleShape
                ) {
                    IconButton(
                        onClick = { isMuted = !isMuted },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "تبديل الصوت",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (onOpenFullscreen != null) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.6f),
                        shape = CircleShape
                    ) {
                        IconButton(
                            onClick = {
                                inlinePlaying = false
                                onOpenFullscreen()
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Fullscreen,
                                contentDescription = "مشاهدة في ريلز",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Surface(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = CircleShape
                ) {
                    IconButton(
                        onClick = { inlinePlaying = false },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Pause,
                            contentDescription = "إيقاف التشغيل",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        } else {
            if (thumbBmp != null) {
                Image(
                    bitmap = thumbBmp,
                    contentDescription = "صورة مصغرة للفيديو",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.25f),
                                Color.Black.copy(alpha = 0.12f),
                                Color.Black.copy(alpha = 0.65f)
                            )
                        )
                    )
                    .clickable {
                        if (db != null) inlinePlaying = true else onOpenFullscreen?.invoke()
                    }
            )

            // Play trigger center badge
            Surface(
                color = RoyalBlue.copy(alpha = 0.92f),
                shape = CircleShape,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(58.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "تشغيل الفيديو",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            // Top Reels / Video pill
            Surface(
                color = if (isReel) EmeraldGreen.copy(alpha = 0.92f) else Color.Black.copy(alpha = 0.68f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Movie,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isReel) "ريلز • فيديو مضغوط" else "فيديو دراسي",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }

            // Bottom duration, compressed size, and optional Reels fullscreen pill
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val metaParts = buildList {
                    if (durationSec > 0L) add(formatDurationSeconds(durationSec))
                    if (sizeBytes > 0L) add(formatFileSizeAr(sizeBytes))
                }
                if (metaParts.isNotEmpty()) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = metaParts.joinToString(" • "),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                if (onOpenFullscreen != null) {
                    Surface(
                        color = Color.White.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.clickable(onClick = onOpenFullscreen)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Fullscreen,
                                contentDescription = "فتح ملء الشاشة",
                                tint = RoyalBlue,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (isReel) "مشاهدة في ريلز" else "ملء الشاشة",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = RoyalBlue
                            )
                        }
                    }
                }
            }
        }
    }
}

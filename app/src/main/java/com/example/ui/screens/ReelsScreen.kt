package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AlgerianData
import com.example.model.Post
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.ReelVideoPlayerSurface
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.UserAvatar
import com.example.ui.theme.VerifiedGold
import com.example.util.FirestoreBlobPrefetcher
import com.example.util.formatFileSizeAr
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class ReelsFilter(val labelAr: String) {
    ALL("الكل"),
    MY_COHORT("شعبتي"),
    TEACHERS("الأساتذة")
}

@Composable
fun ReelsScreen(
    currentUser: UserProfile,
    reelsState: UiState<List<Post>>,
    firestoreDb: FirebaseFirestore,
    likedPostIds: Set<String>,
    bookmarkedPostIds: Set<String>,
    followingIds: Set<String>,
    focusedPostId: String? = null,
    onConsumeFocusedPostId: () -> Unit = {},
    onOpenUploadReel: () -> Unit,
    onAuthorClick: (String) -> Unit,
    onLikeClick: (Post) -> Unit,
    onDoubleTapLike: (Post) -> Unit,
    onCommentClick: (Post) -> Unit,
    onBookmarkClick: (String) -> Unit,
    onToggleFollow: (String) -> Unit,
    onReportClick: (Post) -> Unit,
    onDeleteClick: (String) -> Unit,
    onShowLikersClick: (Post) -> Unit = {},
    onPostViewed: (Post) -> Unit = {}
) {
    val context = LocalContext.current
    var activeFilter by remember { mutableStateOf(ReelsFilter.ALL) }
    var isMuted by remember { mutableStateOf(false) }
    var playbackSpeed by remember { mutableFloatStateOf(1f) }
    val trackedViews = remember { mutableSetOf<String>() }

    val allVideos = remember(reelsState) {
        (reelsState as? UiState.Success)?.data.orEmpty().filter { it.hasVideo() }
    }

    val displayedReels = remember(allVideos, activeFilter, currentUser.cohortKey, focusedPostId) {
        val filtered = when (activeFilter) {
            ReelsFilter.ALL -> allVideos
            ReelsFilter.MY_COHORT -> allVideos.filter {
                it.cohortKey == currentUser.cohortKey || it.cohortKey == AlgerianData.GENERAL_COHORT_KEY
            }
            ReelsFilter.TEACHERS -> allVideos.filter { it.authorVerifiedTeacher }
        }
        if (focusedPostId != null && filtered.none { it.id == focusedPostId }) {
            allVideos
        } else {
            filtered
        }
    }

    val pagerState = rememberPagerState(pageCount = { displayedReels.size })

    LaunchedEffect(focusedPostId, displayedReels) {
        if (focusedPostId != null && displayedReels.isNotEmpty()) {
            val idx = displayedReels.indexOfFirst { it.id == focusedPostId }
            if (idx >= 0) {
                pagerState.scrollToPage(idx)
                onConsumeFocusedPostId()
            }
        }
    }

    LaunchedEffect(pagerState.currentPage, displayedReels) {
        val currentIdx = pagerState.currentPage
        val currentPost = displayedReels.getOrNull(currentIdx)
        if (currentPost != null && trackedViews.add(currentPost.id)) {
            onPostViewed(currentPost)
        }
        val upcoming = displayedReels.getOrNull(currentIdx + 1)
        if (upcoming != null && upcoming.videoUrl.startsWith("firestore://")) {
            launch {
                FirestoreBlobPrefetcher.prefetchReelHeadAndTail(
                    context = context,
                    db = firestoreDb,
                    rawVideoUrl = upcoming.videoUrl
                )
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        when (reelsState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = EmeraldGreen)
                        Text(
                            text = "جاري تحميل مقاطع الريلز...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = reelsState.message,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White
                    )
                }
            }

            is UiState.Success -> {
                if (displayedReels.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF0A1120), Color(0xFF0E1B34), Color.Black)
                                )
                            )
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            color = EmeraldGreen.copy(alpha = 0.18f),
                            shape = CircleShape,
                            modifier = Modifier.size(84.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Movie,
                                    contentDescription = null,
                                    tint = EmeraldGreen,
                                    modifier = Modifier.size(44.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "لا توجد فيديوهات ريلز في هذا القسم بعد",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "انشر أول ملخص فيديو قصير أو شرح سبورة مضغوط بجودة فائقة ليظهر لزملائك في كل الولايات!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = onOpenUploadReel,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("empty_reels_upload_button")
                        ) {
                            Icon(Icons.Filled.VideoCall, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "رفع أول فيديو ريلز",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                } else {
                    VerticalPager(
                        state = pagerState,
                        beyondViewportPageCount = 1,
                        key = { index -> displayedReels[index].id },
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("reels_vertical_pager")
                    ) { page ->
                        val post = displayedReels[page]
                        val isLiked = post.id in likedPostIds
                        val isBookmarked = post.id in bookmarkedPostIds
                        val isFollowing = post.authorId in followingIds
                        var showHeartBurst by remember(post.id) { mutableStateOf(false) }
                        var captionExpanded by remember(post.id) { mutableStateOf(false) }
                        var menuExpanded by remember(post.id) { mutableStateOf(false) }

                        LaunchedEffect(showHeartBurst) {
                            if (showHeartBurst) {
                                delay(650L)
                                showHeartBurst = false
                            }
                        }

                        Box(modifier = Modifier.fillMaxSize()) {
                            ReelVideoPlayerSurface(
                                rawVideoUrl = post.videoUrl,
                                thumbnailBase64 = post.videoThumbnailBase64,
                                db = firestoreDb,
                                isActive = pagerState.currentPage == page,
                                isMuted = isMuted,
                                useZoomResize = true,
                                showBottomScrubber = true,
                                playbackSpeed = playbackSpeed,
                                onDoubleTap = {
                                    showHeartBurst = true
                                    if (!isLiked) onDoubleTapLike(post)
                                },
                                modifier = Modifier.fillMaxSize()
                            )

                            // Bottom dark gradient for crisp readability
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(260.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color.Black.copy(alpha = 0.55f),
                                                Color.Black.copy(alpha = 0.88f)
                                            )
                                        )
                                    )
                            )

                            // Double-tap heart pop animation
                            AnimatedVisibility(
                                visible = showHeartBurst,
                                enter = scaleIn(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                                exit = scaleOut() + fadeOut(),
                                modifier = Modifier.align(Alignment.Center)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = null,
                                    tint = Color(0xFFFF3366),
                                    modifier = Modifier.size(104.dp)
                                )
                            }

                            // Right-edge action rail (Like, Comment, Bookmark, Share, Options)
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 10.dp, bottom = 56.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(contentAlignment = Alignment.BottomCenter) {
                                    UserAvatar(
                                        fullName = post.authorName,
                                        isTeacher = post.authorVerifiedTeacher,
                                        size = 46.dp,
                                        avatarBase64 = post.authorAvatarBase64,
                                        onClick = { onAuthorClick(post.authorId) }
                                    )
                                    if (post.authorId != currentUser.uid && !isFollowing) {
                                        Surface(
                                            color = EmeraldGreen,
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clickable { onToggleFollow(post.authorId) }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Filled.Add,
                                                    contentDescription = "متابعة",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                ReelRailButton(
                                    icon = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    label = post.likesCount.toString(),
                                    tint = if (isLiked) Color(0xFFFF3366) else Color.White,
                                    onClick = { onLikeClick(post) },
                                    testTag = "reel_like_${post.id}"
                                )
                                if (post.likesCount > 0L) {
                                    Surface(
                                        color = Color.Black.copy(alpha = 0.45f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .clickable { onShowLikersClick(post) }
                                            .testTag("reel_likers_${post.id}")
                                    ) {
                                        Text(
                                            text = "المتفاعلون",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.92f),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                ReelRailButton(
                                    icon = Icons.Outlined.ChatBubbleOutline,
                                    label = post.commentsCount.toString(),
                                    tint = Color.White,
                                    onClick = { onCommentClick(post) },
                                    testTag = "reel_comment_${post.id}"
                                )

                                ReelRailButton(
                                    icon = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                    label = if (isBookmarked) "محفوظ" else "حفظ",
                                    tint = if (isBookmarked) EmeraldGreen else Color.White,
                                    onClick = { onBookmarkClick(post.id) },
                                    testTag = "reel_bookmark_${post.id}"
                                )

                                ReelRailButton(
                                    icon = Icons.Outlined.Share,
                                    label = "مشاركة",
                                    tint = Color.White,
                                    onClick = {
                                        val shareText = buildString {
                                            append("🎬 فيديو تعليمي على MIMO DZ • ${post.subjectTag} • ${post.authorName}")
                                            if (post.title.isNotBlank()) append("\n📌 ${post.title}")
                                            if (post.content.isNotBlank()) append("\n${post.content}")
                                        }
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "مشاركة الريلز"))
                                    },
                                    testTag = "reel_share_${post.id}"
                                )

                                Box {
                                    IconButton(onClick = { menuExpanded = true }) {
                                        Icon(
                                            imageVector = Icons.Filled.MoreVert,
                                            contentDescription = "خيارات الفيديو",
                                            tint = Color.White
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = menuExpanded,
                                        onDismissRequest = { menuExpanded = false }
                                    ) {
                                        if (post.authorId == currentUser.uid) {
                                            DropdownMenuItem(
                                                text = { Text("حذف الفيديو", color = DangerRed) },
                                                leadingIcon = {
                                                    Icon(Icons.Filled.DeleteOutline, null, tint = DangerRed)
                                                },
                                                onClick = {
                                                    menuExpanded = false
                                                    onDeleteClick(post.id)
                                                }
                                            )
                                        }
                                        DropdownMenuItem(
                                            text = { Text("إبلاغ عن الفيديو") },
                                            leadingIcon = {
                                                Icon(Icons.Filled.Flag, null)
                                            },
                                            onClick = {
                                                menuExpanded = false
                                                onReportClick(post)
                                            }
                                        )
                                    }
                                }
                            }

                            // Bottom-start author & educational caption metadata
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 82.dp, bottom = 58.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = post.authorName,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        modifier = Modifier.clickable { onAuthorClick(post.authorId) }
                                    )
                                    if (post.authorVerifiedTeacher) {
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = "أستاذ موثق",
                                            tint = VerifiedGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    if (post.authorId != currentUser.uid) {
                                        Surface(
                                            color = if (isFollowing) Color.White.copy(alpha = 0.2f) else RoyalBlue,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .border(
                                                    width = 0.8.dp,
                                                    color = Color.White.copy(alpha = 0.45f),
                                                    shape = RoundedCornerShape(14.dp)
                                                )
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { onToggleFollow(post.authorId) }
                                        ) {
                                            Text(
                                                text = if (isFollowing) "متابَع" else "متابعة",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = EmeraldGreen.copy(alpha = 0.85f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(
                                            text = post.subjectTag.ifBlank { "عام" },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    if (post.videoSizeBytes > 0L) {
                                        Surface(
                                            color = Color.White.copy(alpha = 0.18f),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text(
                                                text = formatFileSizeAr(post.videoSizeBytes),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Surface(
                                        color = Color.White.copy(alpha = 0.18f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Visibility,
                                                contentDescription = "المشاهدات",
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = "${post.viewsCount}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }

                                if (post.title.isNotBlank()) {
                                    Text(
                                        text = post.title,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                if (post.content.isNotBlank()) {
                                    Text(
                                        text = post.content,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.92f),
                                        maxLines = if (captionExpanded) 6 else 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.clickable { captionExpanded = !captionExpanded }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating top bar over Reels (Filter pills + Mute + Upload button)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent)
                    )
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                items(ReelsFilter.entries) { filter ->
                    val selected = activeFilter == filter
                    Surface(
                        color = if (selected) Color.White else Color.Black.copy(alpha = 0.48f),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .border(
                                width = 0.8.dp,
                                color = Color.White.copy(alpha = if (selected) 1f else 0.35f),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { activeFilter = filter }
                            .testTag("reels_filter_${filter.name}")
                    ) {
                        Text(
                            text = filter.labelAr,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) Color.Black else Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val speedLabel = when (playbackSpeed) {
                    1.25f -> "1.25x"
                    1.5f -> "1.5x"
                    2f -> "2x"
                    else -> "1x"
                }
                Surface(
                    color = Color.Black.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            playbackSpeed = when (playbackSpeed) {
                                1f -> 1.25f
                                1.25f -> 1.5f
                                1.5f -> 2f
                                else -> 1f
                            }
                        }
                        .testTag("reels_speed_button")
                ) {
                    Text(
                        text = speedLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                    )
                }

                Surface(
                    color = Color.Black.copy(alpha = 0.5f),
                    shape = CircleShape
                ) {
                    IconButton(
                        onClick = { isMuted = !isMuted },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (isMuted) "تشغيل الصوت" else "كتم الصوت",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Surface(
                    color = EmeraldGreen,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenUploadReel)
                        .testTag("reels_top_upload_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VideoCall,
                            contentDescription = "نشر ريلز",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "نشر",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReelRailButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(4.dp)
            .testTag(testTag)
    ) {
        Surface(
            color = Color.Black.copy(alpha = 0.35f),
            shape = CircleShape,
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )
    }
}

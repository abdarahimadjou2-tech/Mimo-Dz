package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.model.Post
import com.example.ui.components.FeedVideoPreviewCard
import com.example.ui.components.FullscreenImageViewerDialog
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.UserAvatar
import com.example.ui.theme.VerifiedTeacherBadge
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.ui.theme.AcademyNavy
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.IbmPlexSansArabicFontFamily
import com.example.ui.theme.MimoInkBorder
import com.example.ui.theme.MimoShadowInk
import com.example.ui.theme.ReadexProFontFamily
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.formatTimestampAr
import com.example.util.rememberAsyncBase64Bitmap
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun PostCard(
    post: Post,
    currentUserId: String,
    isLiked: Boolean,
    isBookmarked: Boolean,
    onAuthorClick: (String) -> Unit,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onReportClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onEditClick: () -> Unit = {},
    onReportImageClick: (() -> Unit)? = null,
    firestoreDb: FirebaseFirestore? = null,
    onOpenVideoInReels: ((Post) -> Unit)? = null,
    onShowLikersClick: () -> Unit = {},
    onVotePoll: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var menuExpanded by remember { mutableStateOf(false) }
    var selectedImageIndex by remember { mutableStateOf<Int?>(null) }

    val postImages = remember(post.id, post.imageBase64, post.imageListBase64) {
        post.allImages()
    }
    val subtitleText = remember(post.id, post.createdAt, post.authorLevel, post.authorStream, post.authorWilaya) {
        buildString {
            if (post.authorLevel.isNotBlank()) {
                append(post.authorLevel)
                if (post.authorStream.isNotBlank()) append(" • ${post.authorStream}")
                append(" • ")
            }
            if (post.authorWilaya.isNotBlank()) {
                append(post.authorWilaya)
                append(" • ")
            }
            append(formatTimestampAr(post.createdAt))
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, MimoInkBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                UserAvatar(
                    fullName = post.authorName,
                    isTeacher = post.authorVerifiedTeacher,
                    size = 44.dp,
                    avatarBase64 = post.authorAvatarBase64,
                    onClick = { onAuthorClick(post.authorId) }
                )
                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onAuthorClick(post.authorId) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = post.authorName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = SlateText
                        )
                        if (post.authorVerifiedTeacher) {
                            VerifiedTeacherBadge(subject = post.authorSubject)
                        }
                    }
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlate
                    )
                }

                // Direct quick report button + menu
                IconButton(
                    onClick = onReportClick,
                    modifier = Modifier.testTag("report_post_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Flag,
                        contentDescription = "إبلاغ",
                        tint = MutedSlate,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (post.authorId == currentUserId) {
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(
                                imageVector = Icons.Filled.MoreVert,
                                contentDescription = "خيارات",
                                tint = MutedSlate
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("تعديل المنشور") },
                                leadingIcon = {
                                    Icon(Icons.Filled.Edit, null, tint = RoyalBlue)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onEditClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("حذف المنشور", color = DangerRed) },
                                leadingIcon = {
                                    Icon(Icons.Filled.DeleteOutline, null, tint = DangerRed)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onDeleteClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("إبلاغ") },
                                leadingIcon = {
                                    Icon(Icons.Filled.Flag, null, tint = MutedSlate)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onReportClick()
                                }
                            )
                        }
                    }
                }
            }

            // Refined Post Type + Subject + Target Cohort Tag Pills
            if (post.subjectTag.isNotBlank() || post.postType.isNotBlank() || post.cohortKey.isNotBlank()) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (post.postType.isNotBlank()) {
                        Surface(
                            color = EmeraldGreenContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = post.postType,
                                fontFamily = ReadexProFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldGreen,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (post.subjectTag.isNotBlank()) {
                        Surface(
                            color = RoyalBlueContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = post.subjectTag,
                                fontFamily = ReadexProFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalBlue,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (post.cohortKey.isNotBlank()) {
                        Surface(
                            color = InputBackground,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = AlgerianData.cohortLabel(post.cohortKey),
                                fontFamily = IbmPlexSansArabicFontFamily,
                                fontWeight = FontWeight.Medium,
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlate,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Optional Content Title
            if (post.title.isNotBlank()) {
                Text(
                    text = post.title,
                    fontFamily = ReadexProFontFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = AcademyNavy,
                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 2.dp)
                )
            }

            // Content body
            if (post.content.isNotBlank()) {
                Text(
                    text = post.content,
                    fontFamily = IbmPlexSansArabicFontFamily,
                    style = MaterialTheme.typography.bodyLarge,
                    color = SlateText,
                    modifier = Modifier.padding(
                        start = 14.dp,
                        end = 14.dp,
                        top = if (post.title.isNotBlank()) 4.dp else 10.dp,
                        bottom = 10.dp
                    )
                )
            }

            // Compressed Video / Reel card
            if (post.hasVideo()) {
                FeedVideoPreviewCard(
                    postId = post.id,
                    videoUrl = post.videoUrl,
                    thumbnailBase64 = post.videoThumbnailBase64,
                    durationSec = post.videoDurationSec,
                    sizeBytes = post.videoSizeBytes,
                    isReel = post.reelPost,
                    db = firestoreDb,
                    onOpenFullscreen = onOpenVideoInReels?.let { openFn -> { openFn(post) } }
                )
            }

            // Facebook-style 1 / 2 / 3 / 4 photo collage
            if (postImages.isNotEmpty()) {
                PostPhotoCollage(
                    postId = post.id,
                    imagesBase64 = postImages,
                    onImageClick = { idx -> selectedImageIndex = idx }
                )
            }

            // Interactive Poll / Educational Quiz card
            if (post.hasPoll()) {
                val totalVotes = post.totalPollVotes()
                val myVoteIdx = post.pollVotes[currentUserId]
                val revealResults = myVoteIdx != null || post.authorId == currentUserId
                Surface(
                    color = InputBackground,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DividerGray),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .testTag("post_poll_card_${post.id}")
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Poll,
                                    contentDescription = null,
                                    tint = RoyalBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = post.pollQuestion.ifBlank { "سؤال تفاعلي" },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SlateText
                                )
                            }
                            Text(
                                text = "$totalVotes صوت",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MutedSlate
                            )
                        }

                        post.pollOptions.forEachIndexed { idx, optionLabel ->
                            val idxLong = idx.toLong()
                            val count = post.pollVotes.values.count { it == idxLong }
                            val fraction = if (totalVotes > 0) count.toFloat() / totalVotes.toFloat() else 0f
                            val pct = (fraction * 100f).toInt()
                            val isSelected = myVoteIdx == idxLong
                            val isCorrect = revealResults && post.pollCorrectIndex == idxLong

                            Surface(
                                onClick = { onVotePoll(idx) },
                                shape = RoundedCornerShape(10.dp),
                                color = CardWhite,
                                border = BorderStroke(
                                    width = if (isSelected || isCorrect) 1.5.dp else 1.dp,
                                    color = when {
                                        isCorrect -> EmeraldGreen
                                        isSelected -> RoyalBlue
                                        else -> DividerGray
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("poll_option_${post.id}_$idx")
                            ) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    if (revealResults && fraction > 0f) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                                                .height(42.dp)
                                                .background(
                                                    if (isCorrect) EmeraldGreen.copy(alpha = 0.16f)
                                                    else RoyalBlue.copy(alpha = 0.12f)
                                                )
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            if (isCorrect || isSelected) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = null,
                                                    tint = if (isCorrect) EmeraldGreen else RoyalBlue,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            Text(
                                                text = optionLabel,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = if (isSelected || isCorrect) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = SlateText
                                            )
                                        }
                                        if (revealResults) {
                                            Text(
                                                text = "$pct%",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = if (isCorrect) EmeraldGreen else RoyalBlue
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Facebook-style reaction & comment count summary bar
            if (post.likesCount > 0L || post.commentsCount > 0L) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (post.likesCount > 0L) {
                        Text(
                            text = "👍❤️ ${post.likesCount} • عرض المتفاعلين",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = RoyalBlue,
                            modifier = Modifier
                                .clickable(onClick = onShowLikersClick)
                                .testTag("post_likers_trigger_${post.id}")
                        )
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }
                    if (post.commentsCount > 0L) {
                        Text(
                            text = "${post.commentsCount} تعليق",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedSlate,
                            modifier = Modifier.clickable(onClick = onCommentClick)
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                color = DividerGray
            )

            // Clean non-overlapping action bar (counts already displayed above)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PostActionButton(
                    icon = if (isLiked) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                    label = "إعجاب",
                    tint = if (isLiked) RoyalBlue else MutedSlate,
                    onClick = onLikeClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("like_post_${post.id}")
                )

                PostActionButton(
                    icon = Icons.Outlined.ChatBubbleOutline,
                    label = "تعليق",
                    tint = MutedSlate,
                    onClick = onCommentClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("comment_post_${post.id}")
                )

                PostActionButton(
                    icon = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    label = if (isBookmarked) "محفوظ" else "حفظ",
                    tint = if (isBookmarked) EmeraldGreen else MutedSlate,
                    onClick = onBookmarkClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bookmark_post_${post.id}")
                )

                PostActionButton(
                    icon = Icons.Outlined.Share,
                    label = "مشاركة",
                    tint = MutedSlate,
                    onClick = {
                        val shareText = buildString {
                            append("📚 ${post.postType.ifBlank { "مشاركة" }} • ${post.subjectTag} • ${post.authorName}")
                            if (post.authorVerifiedTeacher) append(" (أستاذ موثق)")
                            if (post.title.isNotBlank()) append("\n\n📌 ${post.title}")
                            append("\n\n${post.content}\n\n— تمت المشاركة من تطبيق MIMO DZ")
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, "مشاركة المنشور"))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_post_${post.id}")
                )
            }
        }
    }

    selectedImageIndex?.let { initialIdx ->
        if (postImages.isNotEmpty()) {
            FullscreenImageViewerDialog(
                imagesBase64 = postImages,
                initialIndex = initialIdx,
                title = post.title.ifBlank { post.authorName },
                onReportImage = onReportImageClick?.let { reportAction ->
                    { _ ->
                        selectedImageIndex = null
                        reportAction()
                    }
                },
                onDismiss = { selectedImageIndex = null }
            )
        }
    }
}

@Composable
private fun PostPhotoCollage(
    postId: String,
    imagesBase64: List<String>,
    onImageClick: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        when (imagesBase64.size) {
            1 -> {
                val bmp = rememberAsyncBase64Bitmap(imagesBase64[0], maxDecodeDim = 720)
                if (bmp != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onImageClick(0) }
                            .testTag("post_image_preview_$postId")
                    ) {
                        Image(
                            bitmap = bmp,
                            contentDescription = "صورة مرفقة بالمنشور",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 260.dp)
                        )
                        Surface(
                            color = Color.Black.copy(alpha = 0.56f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ZoomIn,
                                    contentDescription = "معاينة وتنزيل",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "معاينة / تنزيل",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            2 -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    imagesBase64.forEachIndexed { idx, img ->
                        CollageTile(
                            base64 = img,
                            contentDescription = "صورة ${idx + 1}",
                            modifier = Modifier
                                .weight(1f)
                                .height(200.dp),
                            onClick = { onImageClick(idx) }
                        )
                    }
                }
            }

            3 -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(228.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CollageTile(
                        base64 = imagesBase64[0],
                        contentDescription = "صورة 1",
                        modifier = Modifier
                            .weight(1.3f)
                            .fillMaxSize(),
                        onClick = { onImageClick(0) }
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CollageTile(
                            base64 = imagesBase64[1],
                            contentDescription = "صورة 2",
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            onClick = { onImageClick(1) }
                        )
                        CollageTile(
                            base64 = imagesBase64[2],
                            contentDescription = "صورة 3",
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            onClick = { onImageClick(2) }
                        )
                    }
                }
            }

            else -> {
                val four = imagesBase64.take(4)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CollageTile(
                            base64 = four[0],
                            contentDescription = "صورة 1",
                            modifier = Modifier
                                .weight(1f)
                                .height(132.dp),
                            onClick = { onImageClick(0) }
                        )
                        CollageTile(
                            base64 = four[1],
                            contentDescription = "صورة 2",
                            modifier = Modifier
                                .weight(1f)
                                .height(132.dp),
                            onClick = { onImageClick(1) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CollageTile(
                            base64 = four[2],
                            contentDescription = "صورة 3",
                            modifier = Modifier
                                .weight(1f)
                                .height(132.dp),
                            onClick = { onImageClick(2) }
                        )
                        CollageTile(
                            base64 = four[3],
                            contentDescription = "صورة 4",
                            modifier = Modifier
                                .weight(1f)
                                .height(132.dp),
                            onClick = { onImageClick(3) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CollageTile(
    base64: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bmp = rememberAsyncBase64Bitmap(base64, maxDecodeDim = 420)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(InputBackground)
            .clickable(onClick = onClick)
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun PostActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            fontFamily = ReadexProFontFamily,
            fontWeight = FontWeight.Medium,
            style = MaterialTheme.typography.labelMedium,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

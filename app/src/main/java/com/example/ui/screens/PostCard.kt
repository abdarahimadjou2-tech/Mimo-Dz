package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.ThumbUp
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.filled.ZoomIn
import com.example.model.Post
import com.example.ui.components.FullscreenImageViewerDialog
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.UserAvatar
import com.example.ui.theme.VerifiedTeacherBadge
import com.example.ui.theme.formatTimestampAr
import com.example.util.rememberAsyncBase64Bitmap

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
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var menuExpanded by remember { mutableStateOf(false) }
    var showFullImage by remember { mutableStateOf(false) }

    val decodedBitmap = rememberAsyncBase64Bitmap(post.imageBase64)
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
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(0.8.dp, DividerGray),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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

            // Post Type + Subject + Target Cohort Tag Pills
            if (post.subjectTag.isNotBlank() || post.postType.isNotBlank() || post.cohortKey.isNotBlank()) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (post.postType.isNotBlank()) {
                        Surface(
                            color = EmeraldGreenContainer,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = post.postType,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldGreen,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (post.subjectTag.isNotBlank()) {
                        Surface(
                            color = RoyalBlueContainer,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = post.subjectTag,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = RoyalBlue,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (post.cohortKey.isNotBlank()) {
                        Surface(
                            color = com.example.ui.theme.InputBackground,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = com.example.model.AlgerianData.cohortLabel(post.cohortKey),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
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
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SlateText,
                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 2.dp)
                )
            }

            // Content body
            Text(
                text = post.content,
                style = MaterialTheme.typography.bodyLarge,
                color = SlateText,
                modifier = Modifier.padding(
                    start = 14.dp,
                    end = 14.dp,
                    top = if (post.title.isNotBlank()) 4.dp else 10.dp,
                    bottom = 10.dp
                )
            )

            // Optional interactive image preview + fullscreen download
            if (decodedBitmap != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showFullImage = true }
                        .testTag("post_image_preview_${post.id}")
                ) {
                    Image(
                        bitmap = decodedBitmap,
                        contentDescription = "صورة مرفقة بالمنشور",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp)
                    )
                    Surface(
                        color = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.56f),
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
                                tint = androidx.compose.ui.graphics.Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "معاينة / تنزيل",
                                style = MaterialTheme.typography.labelSmall,
                                color = androidx.compose.ui.graphics.Color.White
                            )
                        }
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                color = DividerGray
            )

            // Facebook-style 3-button bottom bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PostActionButton(
                    icon = if (isLiked) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                    label = if (post.likesCount > 0) "إعجاب (${post.likesCount})" else "إعجاب",
                    tint = if (isLiked) RoyalBlue else MutedSlate,
                    onClick = onLikeClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("like_post_${post.id}")
                )

                PostActionButton(
                    icon = Icons.Outlined.ChatBubbleOutline,
                    label = if (post.commentsCount > 0) "تعليق (${post.commentsCount})" else "تعليق",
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

    if (showFullImage && post.imageBase64.isNotBlank()) {
        FullscreenImageViewerDialog(
            imageBase64 = post.imageBase64,
            title = post.title.ifBlank { post.authorName },
            onReportImage = onReportImageClick?.let { reportAction ->
                {
                    showFullImage = false
                    reportAction()
                }
            },
            onDismiss = { showFullImage = false }
        )
    }
}

@Composable
private fun PostActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 2.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

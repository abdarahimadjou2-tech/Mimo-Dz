package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.model.Comment
import com.example.model.Post
import com.example.model.UiState
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.DividerGray
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SlateText
import com.example.ui.theme.UserAvatar
import com.example.ui.theme.VerifiedTeacherBadge
import com.example.ui.theme.formatTimestampAr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    post: Post,
    commentsState: UiState<List<Comment>>,
    isSending: Boolean = false,
    feedbackMessage: String? = null,
    onClearFeedback: () -> Unit = {},
    onDismiss: () -> Unit,
    onAddComment: (String, () -> Unit) -> Unit,
    onReportComment: (Comment) -> Unit,
    onAuthorClick: (String) -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var commentText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val loadedComments = (commentsState as? UiState.Success)?.data.orEmpty()
    val effectiveCount = maxOf(post.commentsCount.toInt(), loadedComments.size)
    var previousCount by remember(post.id) { mutableIntStateOf(loadedComments.size) }

    LaunchedEffect(loadedComments.size) {
        if (loadedComments.isNotEmpty() && loadedComments.size > previousCount) {
            listState.animateScrollToItem(loadedComments.lastIndex)
        }
        previousCount = loadedComments.size
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(
                text = "التعليقات ($effectiveCount)",
                style = MaterialTheme.typography.titleLarge,
                color = SlateText
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = DividerGray)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 160.dp, max = 360.dp)
            ) {
                when (commentsState) {
                    is UiState.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = RoyalBlue
                        )
                    }

                    is UiState.Error -> {
                        Text(
                            text = commentsState.message,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(16.dp)
                        )
                    }

                    is UiState.Success -> {
                        if (loadedComments.isEmpty()) {
                            Text(
                                text = "لا توجد تعليقات بعد. أضف أول تعليق!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(24.dp)
                            )
                        } else {
                            LazyColumn(
                                state = listState,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                items(
                                    items = loadedComments,
                                    key = { it.id },
                                    contentType = { "comment_item" }
                                ) { comment ->
                                    val isPending = comment.id.startsWith("pending_")
                                    CommentItemRow(
                                        comment = comment,
                                        isPending = isPending,
                                        onAuthorClick = { onAuthorClick(comment.authorId) },
                                        onReport = { onReportComment(comment) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (!feedbackMessage.isNullOrBlank()) {
                Surface(
                    color = DangerRedContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .testTag("comment_feedback_banner")
                ) {
                    Text(
                        text = feedbackMessage,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = DangerRed,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            HorizontalDivider(color = DividerGray)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = commentText,
                    onValueChange = {
                        if (it.length <= 1500) {
                            commentText = it
                            if (!feedbackMessage.isNullOrBlank()) onClearFeedback()
                        }
                    },
                    placeholder = { Text("اكتب تعليقاً...") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("comment_input"),
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            val textToSend = commentText
                            if (textToSend.isNotBlank() && !isSending) {
                                onAddComment(textToSend) { commentText = "" }
                            }
                        }
                    ),
                    shape = RoundedCornerShape(22.dp)
                )
                IconButton(
                    onClick = {
                        val textToSend = commentText
                        if (textToSend.isNotBlank() && !isSending) {
                            onAddComment(textToSend) { commentText = "" }
                        }
                    },
                    enabled = commentText.isNotBlank() && !isSending,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("send_comment_button")
                ) {
                    if (isSending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = RoyalBlue
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "إرسال التعليق",
                            tint = if (commentText.isNotBlank()) RoyalBlue else MutedSlate
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun CommentItemRow(
    comment: Comment,
    isPending: Boolean,
    onAuthorClick: () -> Unit,
    onReport: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        UserAvatar(
            fullName = comment.authorName,
            isTeacher = comment.authorVerifiedTeacher,
            size = 34.dp,
            avatarBase64 = comment.authorAvatarBase64,
            onClick = onAuthorClick
        )
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            color = InputBackground.copy(alpha = if (isPending) 0.65f else 1f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = comment.authorName,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = SlateText,
                        modifier = Modifier
                            .clickable(onClick = onAuthorClick)
                            .testTag("comment_author_${comment.id}")
                    )
                    if (comment.authorVerifiedTeacher) {
                        VerifiedTeacherBadge(subject = comment.authorSubject)
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = comment.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateText
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isPending) "جاري النشر..." else formatTimestampAr(comment.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isPending) RoyalBlue else MutedSlate
                )
            }
        }
        if (!isPending) {
            IconButton(
                onClick = onReport,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Flag,
                    contentDescription = "إبلاغ عن تعليق",
                    tint = MutedSlate,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

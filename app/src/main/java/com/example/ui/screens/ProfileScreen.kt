package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.Post
import com.example.model.UserProfile
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.UserAvatar
import com.example.ui.theme.VerifiedTeacherBadge

@Composable
fun ProfileScreen(
    profile: UserProfile,
    currentUser: UserProfile,
    isOwnProfile: Boolean,
    isAdmin: Boolean,
    isFollowing: Boolean,
    userPosts: List<Post>,
    bookmarkedPosts: List<Post>,
    likedPostIds: Set<String>,
    bookmarkedPostIds: Set<String>,
    onCopyIdFeedback: (String) -> Unit,
    onToggleFollow: () -> Unit,
    onUpdateBioAndName: (firstName: String, lastName: String, bio: String) -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onOpenAboutPrivacy: (initialTab: Int) -> Unit,
    onSignOut: () -> Unit,
    onAuthorClick: (String) -> Unit,
    onLikeClick: (Post) -> Unit,
    onCommentClick: (Post) -> Unit,
    onBookmarkClick: (String) -> Unit,
    onReportClick: (Post) -> Unit,
    onEditClick: (Post) -> Unit = {},
    onDeleteClick: (String) -> Unit,
    onLoadBookmarks: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showEditDialog by remember { mutableStateOf(false) }

    LaunchedEffect(selectedTab, bookmarkedPostIds) {
        if (isOwnProfile && selectedTab == 1) {
            onLoadBookmarks()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBackground),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    UserAvatar(
                        fullName = profile.fullName,
                        isTeacher = profile.verifiedTeacher,
                        size = 76.dp
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = profile.fullName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = SlateText
                        )
                    }

                    if (profile.verifiedTeacher) {
                        VerifiedTeacherBadge(subject = profile.subject)
                    }

                    Text(
                        text = profile.subtitleLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate
                    )

                    if (profile.bio.isNotBlank()) {
                        Text(
                            text = profile.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateText
                        )
                    }

                    // Copyable Short ID Chip
                    Surface(
                        color = if (profile.verifiedTeacher) EmeraldGreenContainer else RoyalBlueContainer,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .clickable {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("MIMO DZ ID", profile.shortId))
                                onCopyIdFeedback("تم نسخ المعرف: #${profile.shortId}")
                            }
                            .testTag("copy_short_id_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "ID: #${profile.shortId}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (profile.verifiedTeacher) EmeraldGreen else RoyalBlue
                            )
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = "نسخ المعرف",
                                tint = if (profile.verifiedTeacher) EmeraldGreen else RoyalBlue,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Stats row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatCounter(label = "المنشورات", count = profile.postsCount)
                        StatCounter(label = "المتابِعون", count = profile.followersCount)
                        StatCounter(label = "أتابع", count = profile.followingCount)
                    }

                    // Action Buttons
                    if (isOwnProfile) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showEditDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("edit_profile_button"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تعديل الملف")
                            }

                            OutlinedButton(
                                onClick = onSignOut,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sign_out_button"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = null,
                                    tint = DangerRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("خروج", color = DangerRed)
                            }
                        }

                        if (isAdmin) {
                            Button(
                                onClick = onOpenAdminDashboard,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_admin_dashboard_button"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                            ) {
                                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("لوحة تحكم الإدارة والبلاغات")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onOpenAboutPrivacy(0) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("profile_about_button"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Info,
                                    contentDescription = null,
                                    tint = RoyalBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("حول التطبيق")
                            }

                            OutlinedButton(
                                onClick = { onOpenAboutPrivacy(1) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("profile_privacy_button"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    Icons.Filled.PrivacyTip,
                                    contentDescription = null,
                                    tint = EmeraldGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("الخصوصية")
                            }
                        }
                    } else {
                        Button(
                            onClick = onToggleFollow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("follow_toggle_button"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFollowing) MutedSlate else RoyalBlue
                            )
                        ) {
                            Icon(
                                imageVector = if (isFollowing) Icons.Filled.PersonRemove else Icons.Filled.PersonAdd,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isFollowing) "إلغاء المتابعة" else "متابعة")
                        }
                    }
                }
            }
        }

        // Tabs: منشوراتي / المحفوظات
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite)
            ) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = CardWhite,
                    contentColor = RoyalBlue
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text(if (isOwnProfile) "منشوراتي" else "المنشورات") }
                    )
                    if (isOwnProfile) {
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text("المحفوظات") }
                        )
                    }
                }
            }
        }

        val displayedPosts = if (selectedTab == 0) userPosts else bookmarkedPosts
        if (displayedPosts.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (selectedTab == 0) "لا توجد منشورات بعد" else "لا توجد منشورات محفوظة بعد",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate
                        )
                    }
                }
            }
        } else {
            items(displayedPosts, key = { it.id }) { post ->
                PostCard(
                    post = post,
                    currentUserId = currentUser.uid,
                    isLiked = post.id in likedPostIds,
                    isBookmarked = post.id in bookmarkedPostIds,
                    onAuthorClick = onAuthorClick,
                    onLikeClick = { onLikeClick(post) },
                    onCommentClick = { onCommentClick(post) },
                    onBookmarkClick = { onBookmarkClick(post.id) },
                    onReportClick = { onReportClick(post) },
                    onEditClick = { onEditClick(post) },
                    onDeleteClick = { onDeleteClick(post.id) }
                )
            }
        }
    }

    if (showEditDialog) {
        var first by remember { mutableStateOf(profile.firstName) }
        var last by remember { mutableStateOf(profile.lastName) }
        var bio by remember { mutableStateOf(profile.bio) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("تعديل الملف الشخصي") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = first,
                        onValueChange = { if (it.length <= 40) first = it },
                        label = { Text("الاسم") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = last,
                        onValueChange = { if (it.length <= 40) last = it },
                        label = { Text("اللقب") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { if (it.length <= 300) bio = it },
                        label = { Text("نبذة تعريفية") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (first.isNotBlank() && last.isNotBlank()) {
                            onUpdateBioAndName(first, last, bio)
                            showEditDialog = false
                        }
                    }
                ) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
private fun StatCounter(label: String, count: Long) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = SlateText
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MutedSlate
        )
    }
}

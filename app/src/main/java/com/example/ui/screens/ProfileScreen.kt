package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.automirrored.filled.Send
import com.example.model.AlgerianData
import com.example.model.MutualFollowStatus
import com.example.model.Post
import com.example.model.UserProfile
import com.example.model.computeMutualFollowStatus
import com.example.ui.components.FullscreenImageViewerDialog
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.SlateText
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.UserAvatar
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedGoldContainer
import com.example.ui.theme.VerifiedTeacherBadge
import com.example.util.ImageCompressionPreset
import com.example.util.compressImageWithStats
import com.example.util.rememberAsyncBase64Bitmap
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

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
    onLoadBookmarks: () -> Unit,
    onMessagePeerClick: () -> Unit = {},
    followsYou: Boolean = false,
    isBlockedByMe: Boolean = false,
    isBlockedByPeer: Boolean = false,
    onToggleBlock: () -> Unit = {},
    onReportUser: () -> Unit = {},
    onReportPostImage: (Post) -> Unit = {},
    firestoreDb: FirebaseFirestore? = null,
    onOpenVideoInReels: ((Post) -> Unit)? = null,
    onUpdateAvatar: (String) -> Unit = {},
    onOpenFollowers: () -> Unit = {},
    onOpenFollowing: () -> Unit = {},
    onShowLikersClick: (Post) -> Unit = {},
    onVotePoll: (Post, Int) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(0) }
    var isGridView by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showAvatarOptionsDialog by remember { mutableStateOf(false) }
    var isProcessingAvatar by remember { mutableStateOf(false) }
    var previewImagePost by remember { mutableStateOf<Post?>(null) }

    val avatarPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            isProcessingAvatar = true
            scope.launch {
                val compressed = compressImageWithStats(context, uri, ImageCompressionPreset.AVATAR)
                isProcessingAvatar = false
                if (compressed != null) {
                    onUpdateAvatar(compressed.base64)
                } else {
                    Toast.makeText(context, "تعذر معالجة الصورة، جرب صورة أخرى", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val totalLikesEarned = remember(userPosts) {
        userPosts.sumOf { it.likesCount }
    }
    val effectivePostsCount = maxOf(profile.postsCount, userPosts.size.toLong())

    LaunchedEffect(selectedTab, bookmarkedPostIds) {
        if (isOwnProfile && selectedTab == 1) {
            onLoadBookmarks()
        }
    }

    val displayedPosts = remember(selectedTab, userPosts, bookmarkedPosts) {
        if (selectedTab == 0) userPosts else bookmarkedPosts
    }
    val gridRows = remember(displayedPosts) { displayedPosts.chunked(2) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBackground),
        contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Instagram-style Profile Header Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Subtle signature top gradient ribbon
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .background(
                                Brush.horizontalGradient(
                                    if (profile.verifiedTeacher) {
                                        listOf(EmeraldGreen, VerifiedGold, RoyalBlue)
                                    } else {
                                        listOf(RoyalBlue, RoyalBlueDark, EmeraldGreen)
                                    }
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Top Row: Ringed Avatar + 3 Instagram-style Stat Counters
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Story-style gradient ring around avatar
                            Box(
                                modifier = Modifier
                                    .size(86.dp)
                                    .border(
                                        width = 3.dp,
                                        brush = Brush.linearGradient(
                                            if (profile.verifiedTeacher) {
                                                listOf(VerifiedGold, EmeraldGreen, RoyalBlue)
                                            } else {
                                                listOf(RoyalBlue, EmeraldGreen)
                                            }
                                        ),
                                        shape = CircleShape
                                    )
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                UserAvatar(
                                    fullName = profile.fullName,
                                    isTeacher = profile.verifiedTeacher,
                                    size = 74.dp,
                                    avatarBase64 = profile.avatarBase64,
                                    online = profile.isCurrentlyOnline(),
                                    onClick = if (isOwnProfile) {
                                        { showAvatarOptionsDialog = true }
                                    } else null
                                )
                                if (isOwnProfile) {
                                    Surface(
                                        color = RoyalBlue,
                                        shape = CircleShape,
                                        shadowElevation = 2.dp,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .size(26.dp)
                                            .border(2.dp, CardWhite, CircleShape)
                                            .clickable { showAvatarOptionsDialog = true }
                                            .testTag("change_avatar_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.CameraAlt,
                                                contentDescription = "تغيير الصورة الشخصية",
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                InstagramStatColumn(label = "منشور", count = effectivePostsCount)
                                InstagramStatColumn(
                                    label = "متابِع",
                                    count = profile.followersCount,
                                    onClick = onOpenFollowers,
                                    modifier = Modifier.testTag("profile_followers_stat")
                                )
                                InstagramStatColumn(
                                    label = "أتابع",
                                    count = profile.followingCount,
                                    onClick = onOpenFollowing,
                                    modifier = Modifier.testTag("profile_following_stat")
                                )
                            }
                        }

                        // Name, verified badge, copyable handle, academic subtitle & bio
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = profile.fullName,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = SlateText
                                )
                                if (profile.verifiedTeacher) {
                                    Icon(
                                        imageVector = Icons.Filled.Verified,
                                        contentDescription = "حساب موثق",
                                        tint = VerifiedGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = if (profile.verifiedTeacher) EmeraldGreenContainer else RoyalBlueContainer,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .clickable {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            clipboard.setPrimaryClip(ClipData.newPlainText("MIMO DZ ID", profile.shortId))
                                            onCopyIdFeedback("تم نسخ المعرف: #${profile.shortId}")
                                        }
                                        .testTag("copy_short_id_chip")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "@#${profile.shortId}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (profile.verifiedTeacher) EmeraldGreen else RoyalBlue
                                        )
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = "نسخ المعرف",
                                            tint = if (profile.verifiedTeacher) EmeraldGreen else RoyalBlue,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }

                                if (profile.verifiedTeacher) {
                                    VerifiedTeacherBadge(subject = profile.subject)
                                }
                            }

                            Text(
                                text = profile.subtitleLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate
                            )

                            if (!isOwnProfile) {
                                val mutualStatus = computeMutualFollowStatus(isFollowing, followsYou)
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    if (mutualStatus != MutualFollowStatus.NONE) {
                                        val (badgeBg, badgeFg) = when (mutualStatus) {
                                            MutualFollowStatus.MUTUAL -> EmeraldGreenContainer to EmeraldGreen
                                            MutualFollowStatus.FOLLOWING_ONLY -> RoyalBlueContainer to RoyalBlue
                                            MutualFollowStatus.FOLLOWS_YOU -> VerifiedGoldContainer to Color(0xFF92400E)
                                            MutualFollowStatus.NONE -> InputBackground to MutedSlate
                                        }
                                        Surface(
                                            color = badgeBg,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.testTag("profile_follow_status_badge")
                                        ) {
                                            Text(
                                                text = mutualStatus.labelAr,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = badgeFg,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    if (isBlockedByMe) {
                                        Surface(
                                            color = DangerRedContainer,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.testTag("profile_blocked_badge")
                                        ) {
                                            Text(
                                                text = "محظور",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = DangerRed,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            if (profile.bio.isNotBlank()) {
                                Text(
                                    text = profile.bio,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SlateText,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            } else if (isOwnProfile) {
                                Text(
                                    text = "أضف نبذة تعريفية عن مسارك الدراسي أو موادك المفضلة...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSlate,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .clickable { showEditDialog = true }
                                )
                            }
                        }

                        // Instagram-style Highlights Row
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            item {
                                ProfileHighlightCircle(
                                    icon = Icons.Filled.Favorite,
                                    label = "$totalLikesEarned إعجاب",
                                    tint = DangerRed,
                                    bg = Color(0xFFFEE2E2)
                                )
                            }
                            item {
                                ProfileHighlightCircle(
                                    icon = Icons.Filled.LocationOn,
                                    label = profile.wilayaName,
                                    tint = RoyalBlue,
                                    bg = RoyalBlueContainer
                                )
                            }
                            item {
                                ProfileHighlightCircle(
                                    icon = Icons.Filled.School,
                                    label = if (profile.isTeacherRole) {
                                        if (profile.level.isNotBlank()) "${profile.subject} • ${profile.level}"
                                        else profile.subject.ifBlank { profile.cycle }
                                    } else {
                                        AlgerianData.cohortLabel(profile.cohortKey)
                                    },
                                    tint = EmeraldGreen,
                                    bg = EmeraldGreenContainer
                                )
                            }
                            item {
                                ProfileHighlightCircle(
                                    icon = Icons.Filled.WorkspacePremium,
                                    label = if (profile.isTeacherRole) "أستاذ" else "تلميذ",
                                    tint = VerifiedGold,
                                    bg = VerifiedGoldContainer
                                )
                            }
                            item {
                                ProfileHighlightCircle(
                                    icon = Icons.Filled.Star,
                                    label = "${profile.studyPoints} نقطة",
                                    tint = VerifiedGold,
                                    bg = VerifiedGoldContainer
                                )
                            }
                        }

                        // Instagram-style Action Buttons
                        if (isOwnProfile) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { showEditDialog = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("edit_profile_button"),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = InputBackground,
                                        contentColor = SlateText
                                    )
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("تعديل الملف", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                                }

                                Button(
                                    onClick = {
                                        val shareText = "تواصل معي على منصة MIMO DZ التعليمية!\n" +
                                            "الاسم: ${profile.fullName}\n" +
                                            "المعرف: #${profile.shortId}\n" +
                                            profile.subtitleLabel
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "مشاركة الملف الشخصي"))
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("share_profile_button"),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RoyalBlueContainer,
                                        contentColor = RoyalBlue
                                    )
                                ) {
                                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("مشاركة الحساب", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                                }
                            }

                            if (isAdmin) {
                                Button(
                                    onClick = onOpenAdminDashboard,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("profile_admin_dashboard_button"),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                                ) {
                                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("لوحة الإدارة والإشراف", fontWeight = FontWeight.Bold)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onOpenAboutPrivacy(0) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("profile_about_button"),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Filled.Info, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("حول التطبيق", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { onOpenAboutPrivacy(1) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("profile_privacy_button"),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Filled.PrivacyTip, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("الخصوصية", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = onSignOut,
                                    modifier = Modifier.testTag("sign_out_button"),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "تسجيل الخروج", tint = DangerRed, modifier = Modifier.size(16.dp))
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onToggleFollow,
                                    enabled = !isBlockedByMe && !isBlockedByPeer,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("follow_toggle_button"),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isFollowing) InputBackground else RoyalBlue,
                                        contentColor = if (isFollowing) SlateText else Color.White
                                    )
                                ) {
                                    Icon(
                                        imageVector = if (isFollowing) Icons.Filled.PersonRemove else Icons.Filled.PersonAdd,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isFollowing) "إلغاء المتابعة" else "متابعة")
                                }

                                Button(
                                    onClick = onMessagePeerClick,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("message_peer_button"),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldGreen,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("مراسلة")
                                }

                                OutlinedButton(
                                    onClick = {
                                        val shareText = "حساب ${profile.fullName} (#${profile.shortId}) على MIMO DZ"
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "مشاركة الحساب"))
                                    },
                                    modifier = Modifier.height(48.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Filled.Share, contentDescription = "مشاركة الحساب")
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onToggleBlock,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("block_user_button"),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Block,
                                        contentDescription = null,
                                        tint = DangerRed,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isBlockedByMe) "إلغاء الحظر" else "حظر المستخدم",
                                        color = DangerRed,
                                        maxLines = 1
                                    )
                                }

                                OutlinedButton(
                                    onClick = onReportUser,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("report_user_button"),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Flag,
                                        contentDescription = null,
                                        tint = MutedSlate,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "إبلاغ عن الحساب",
                                        color = SlateText,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Tabs + Instagram Grid/List Switcher
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = CardWhite,
                        contentColor = RoyalBlue,
                        modifier = Modifier.weight(1f)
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
                                icon = null,
                                text = { Text("المحفوظات") }
                            )
                        }
                    }

                    IconButton(
                        onClick = { isGridView = !isGridView },
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .testTag("profile_toggle_grid_button")
                    ) {
                        Icon(
                            imageVector = if (isGridView) Icons.Filled.ViewAgenda else Icons.Filled.GridView,
                            contentDescription = if (isGridView) "عرض القائمة" else "عرض الشبكة",
                            tint = RoyalBlue
                        )
                    }
                }
            }
        }

        if (displayedPosts.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (selectedTab == 0) Icons.Filled.GridView else Icons.Filled.Bookmark,
                                contentDescription = null,
                                tint = MutedSlate,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = if (selectedTab == 0) "لا توجد منشورات بعد" else "لا توجد منشورات محفوظة بعد",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate
                            )
                        }
                    }
                }
            }
        } else if (isGridView) {
            items(gridRows, key = { pair -> pair.first().id }) { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { post ->
                        InstagramPostGridTile(
                            post = post,
                            onClick = {
                                if (post.hasVideo() && onOpenVideoInReels != null) {
                                    onOpenVideoInReels(post)
                                } else if (post.imageBase64.isNotBlank()) {
                                    previewImagePost = post
                                } else {
                                    onCommentClick(post)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            items(displayedPosts, key = { it.id }) { post ->
                Box(modifier = Modifier.padding(horizontal = 12.dp)) {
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
                        onDeleteClick = { onDeleteClick(post.id) },
                        onReportImageClick = if (post.allImages().isNotEmpty()) {
                            { onReportPostImage(post) }
                        } else null,
                        firestoreDb = firestoreDb,
                        onOpenVideoInReels = onOpenVideoInReels,
                        onShowLikersClick = { onShowLikersClick(post) },
                        onVotePoll = { idx -> onVotePoll(post, idx) }
                    )
                }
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

    if (showAvatarOptionsDialog && isOwnProfile) {
        AlertDialog(
            onDismissRequest = { if (!isProcessingAvatar) showAvatarOptionsDialog = false },
            title = { Text("صورة الملف الشخصي") },
            text = {
                Text(
                    text = "اختر صورة مناسبة ولائقة بالمنصة التعليمية. يتم فحص الصور آلياً لحماية التلاميذ والأساتذة.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate
                )
            },
            confirmButton = {
                Button(
                    enabled = !isProcessingAvatar,
                    onClick = {
                        showAvatarOptionsDialog = false
                        avatarPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                ) {
                    Text(if (isProcessingAvatar) "جاري الفحص..." else "اختيار صورة")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (profile.avatarBase64.isNotBlank()) {
                        TextButton(
                            onClick = {
                                showAvatarOptionsDialog = false
                                onUpdateAvatar("")
                            }
                        ) {
                            Text("حذف الصورة", color = DangerRed)
                        }
                    }
                    TextButton(onClick = { showAvatarOptionsDialog = false }) {
                        Text("إلغاء")
                    }
                }
            }
        )
    }

    previewImagePost?.let { post ->
        if (post.imageBase64.isNotBlank()) {
            FullscreenImageViewerDialog(
                imageBase64 = post.imageBase64,
                title = post.title.ifBlank { post.authorName },
                onReportImage = {
                    previewImagePost = null
                    onReportPostImage(post)
                },
                onDismiss = { previewImagePost = null }
            )
        }
    }
}

@Composable
private fun InstagramStatColumn(
    label: String,
    count: Long,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = SlateText
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MutedSlate
        )
    }
}

@Composable
private fun ProfileHighlightCircle(
    icon: ImageVector,
    label: String,
    tint: Color,
    bg: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.width(68.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .border(1.5.dp, tint.copy(alpha = 0.45f), CircleShape)
                .padding(3.dp)
                .clip(CircleShape)
                .background(bg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SlateText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun InstagramPostGridTile(
    post: Post,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewBase64 = remember(post.id, post.imageBase64, post.videoThumbnailBase64) {
        post.imageBase64.ifBlank { post.videoThumbnailBase64 }
    }
    val bitmap = rememberAsyncBase64Bitmap(previewBase64)
    Card(
        modifier = modifier
            .aspectRatio(1f)
            .clickable(onClick = onClick)
            .testTag("profile_grid_post_${post.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = post.title.ifBlank { post.subjectTag },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                            )
                        )
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(RoyalBlueContainer, EmeraldGreenContainer)
                            )
                        )
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = post.title.ifBlank { post.content },
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = SlateText,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Subject badge top start
            Surface(
                color = CardWhite.copy(alpha = 0.92f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = post.subjectTag,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = RoyalBlue,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            if (post.hasVideo()) {
                Surface(
                    color = Color.Black.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(99.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "فيديو",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        if (post.videoDurationSec > 0L) {
                            Text(
                                text = com.example.util.formatDurationSeconds(post.videoDurationSec),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Likes & comments overlay bottom
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "❤ ${post.likesCount}  💬 ${post.commentsCount}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (bitmap != null) Color.White else SlateText
                )
                Text(
                    text = if (post.isReelVideo()) "ريلز" else post.postType.ifBlank { "منشور" },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (bitmap != null) Color.White.copy(alpha = 0.9f) else MutedSlate
                )
            }
        }
    }
}

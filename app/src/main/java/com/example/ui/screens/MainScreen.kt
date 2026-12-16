package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import com.example.ui.theme.DividerGray
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AdSettings
import com.example.model.Announcement
import com.example.model.AppNotification
import com.example.model.ChallengeRoom
import com.example.model.ChallengeRoomMode
import com.example.model.Post
import com.example.model.PrivateRoom
import com.example.model.SponsoredAd
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.service.BackgroundUploadState
import com.example.ui.components.AdMobBannerStrip
import com.example.ui.components.SponsoredBannerAdStrip
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.MimoDzLogo
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.SurfaceBackground
import com.example.viewmodel.FeedTab
import com.google.firebase.firestore.FirebaseFirestore

enum class MainBottomTab(
    val labelAr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("الرئيسية", Icons.Filled.Home, Icons.Outlined.Home),
    REELS("ريلز", Icons.Filled.PlayCircle, Icons.Outlined.PlayCircle),
    ROOMS("غرف الأساتذة", Icons.Filled.Groups, Icons.Outlined.Groups),
    NOTIFICATIONS("الإشعارات", Icons.Filled.Notifications, Icons.Outlined.Notifications),
    PROFILE("حسابي", Icons.Filled.Person, Icons.Outlined.Person)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    currentUser: UserProfile,
    isAdmin: Boolean,
    selectedBottomTab: MainBottomTab,
    onSelectBottomTab: (MainBottomTab) -> Unit,
    snackbarHostState: SnackbarHostState,
    // Feed props
    selectedFeedTab: FeedTab,
    searchQuery: String,
    selectedSubjectFilter: String?,
    activeCohortFilter: String,
    feedState: UiState<List<Post>>,
    likedPostIds: Set<String>,
    bookmarkedPostIds: Set<String>,
    onSelectFeedTab: (FeedTab) -> Unit,
    onSearchQueryChange: (String) -> Unit = {},
    onOpenGlobalSearch: () -> Unit = {},
    onSelectSubjectFilter: (String?) -> Unit,
    onSelectTeacherCohortFilter: (String) -> Unit,
    onLookupShortId: (String) -> Unit,
    onOpenCreatePost: () -> Unit,
    onOpenGeneralChat: () -> Unit,
    onOpenTeacherGroup: () -> Unit = {},
    onOpenChatInbox: () -> Unit = onOpenGeneralChat,
    unreadMessagesCount: Int = 0,
    onOpenAdminDashboard: () -> Unit,
    onOpenAboutPrivacy: (initialTab: Int) -> Unit,
    onAuthorClick: (String) -> Unit,
    onLikeClick: (Post) -> Unit,
    onCommentClick: (Post) -> Unit,
    onBookmarkClick: (String) -> Unit,
    onReportPost: (Post) -> Unit,
    onReportPostImage: (Post) -> Unit = {},
    onEditPost: (Post) -> Unit,
    onDeletePost: (String) -> Unit,
    onLoadMorePosts: () -> Unit = {},
    isRefreshingFeed: Boolean = false,
    isLoadingMoreFeed: Boolean = false,
    hasMoreFeedPosts: Boolean = false,
    onRefreshFeed: () -> Unit = {},
    // Rooms props
    roomsState: UiState<List<PrivateRoom>>,
    publicRoomsState: UiState<List<PrivateRoom>> = UiState.Success(emptyList()),
    onOpenRoom: (String) -> Unit,
    onCreateRoom: (String, String, String, Boolean, Boolean) -> Unit,
    onJoinPublicRoom: (PrivateRoom) -> Unit = {},
    // Notifications props
    notificationsState: UiState<List<AppNotification>>,
    onMarkAllNotificationsRead: (List<AppNotification>) -> Unit,
    onNotificationClick: (AppNotification) -> Unit = {},
    // Profile props
    ownPosts: List<Post>,
    bookmarkedPosts: List<Post>,
    onLoadBookmarks: () -> Unit,
    onCopyIdFeedback: (String) -> Unit,
    onUpdateBioAndName: (String, String, String) -> Unit,
    onUpdateAvatar: (String) -> Unit = {},
    onOpenFollowers: () -> Unit = {},
    onOpenFollowing: () -> Unit = {},
    onSignOut: () -> Unit,
    // Announcements & Ads props
    announcements: List<Announcement> = emptyList(),
    nativeAds: List<SponsoredAd> = emptyList(),
    bannerAds: List<SponsoredAd> = emptyList(),
    bannerRotateSeconds: Long = 8L,
    feedAdInterval: Int = 3,
    onAdClick: (SponsoredAd) -> Unit = {},
    admobBannerEnabled: Boolean = false,
    admobBannerUnitId: String = AdSettings.DEFAULT_ADMOB_BANNER_UNIT_ID,
    admobNativeEnabled: Boolean = false,
    admobNativeUnitId: String = AdSettings.DEFAULT_ADMOB_NATIVE_UNIT_ID,
    // Video & Reels props
    firestoreDb: FirebaseFirestore? = null,
    reelsState: UiState<List<Post>> = UiState.Success(emptyList()),
    followingIds: Set<String> = emptySet(),
    focusedReelPostId: String? = null,
    onConsumeFocusedReelPostId: () -> Unit = {},
    onOpenUploadReel: () -> Unit = onOpenCreatePost,
    onOpenVideoInReels: (Post) -> Unit = {},
    onDoubleTapLikeReel: (Post) -> Unit = onLikeClick,
    onToggleFollow: (String) -> Unit = {},
    onShowLikersClick: (Post) -> Unit = {},
    onVotePoll: (Post, Int) -> Unit = { _, _ -> },
    onPostViewed: (Post) -> Unit = {},
    uploadState: BackgroundUploadState? = null,
    onDismissUploadStatus: () -> Unit = {},
    // Study Challenges props
    roomsSectionIndex: Int = 0,
    onSelectRoomsSectionIndex: (Int) -> Unit = {},
    onOpenChallengesHub: () -> Unit = {},
    myChallengesState: UiState<List<ChallengeRoom>> = UiState.Success(emptyList()),
    publicChallengesState: UiState<List<ChallengeRoom>> = UiState.Success(emptyList()),
    challengeBusy: Boolean = false,
    onCreateChallenge: (String, String, String, String, ChallengeRoomMode, Boolean, String, Long) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onJoinChallengeByCode: (String) -> Unit = {},
    onOpenChallengeRoom: (String) -> Unit = {},
    onJoinPublicChallenge: (ChallengeRoom, Boolean) -> Unit = { _, _ -> },
    onOpenStudyFocus: () -> Unit = {},
    isStudyFocusActive: Boolean = false
) {
    var bannerIndex by remember(bannerAds.size) { mutableIntStateOf(0) }

    BackHandler(enabled = selectedBottomTab == MainBottomTab.REELS) {
        onSelectBottomTab(MainBottomTab.HOME)
    }

    LaunchedEffect(bannerAds, bannerRotateSeconds) {
        if (bannerAds.size > 1) {
            val delayMs = bannerRotateSeconds.coerceIn(3L, 120L) * 1000L
            while (true) {
                delay(delayMs)
                bannerIndex = (bannerIndex + 1) % bannerAds.size
            }
        }
    }

    val unreadCount = remember(notificationsState) {
        (notificationsState as? UiState.Success)?.data?.count { !it.read } ?: 0
    }

    val isReelsTab = selectedBottomTab == MainBottomTab.REELS

    Scaffold(
        containerColor = if (isReelsTab) Color.Black else SurfaceBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            if (!isReelsTab) {
                Column {
                TopAppBar(
                    title = {
                        MimoDzLogo(iconSize = 32.dp, compact = true)
                    },
                    actions = {
                        if (isAdmin) {
                            IconButton(
                                onClick = onOpenAdminDashboard,
                                modifier = Modifier.testTag("topbar_admin_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = "الإدارة",
                                    tint = EmeraldGreen
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenStudyFocus,
                            modifier = Modifier.testTag("topbar_study_focus_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (isStudyFocusActive) {
                                        Badge(containerColor = EmeraldGreen)
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Timer,
                                    contentDescription = "وقت الدراسة",
                                    tint = if (isStudyFocusActive) EmeraldGreen else RoyalBlue
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenChatInbox,
                            modifier = Modifier.testTag("topbar_chat_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadMessagesCount > 0) {
                                        Badge(containerColor = DangerRed) {
                                            Text(
                                                text = if (unreadMessagesCount > 9) "9+" else unreadMessagesCount.toString(),
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Forum,
                                    contentDescription = "الرسائل والمحادثات",
                                    tint = RoyalBlue
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                if (searchQuery.isNotEmpty()) onSearchQueryChange("")
                                onOpenGlobalSearch()
                            },
                            modifier = Modifier.testTag("topbar_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "بحث في التطبيق",
                                tint = RoyalBlue
                            )
                        }
                        IconButton(
                            onClick = { onSelectBottomTab(MainBottomTab.NOTIFICATIONS) },
                            modifier = Modifier.testTag("topbar_notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadCount > 0) {
                                        Badge(containerColor = DangerRed) {
                                            Text(
                                                text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = "الإشعارات",
                                    tint = MutedSlate
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = CardWhite)
                )

                HorizontalDivider(color = DividerGray, thickness = 0.8.dp)
                }
            }
        },
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (!isReelsTab && bannerAds.isNotEmpty()) {
                    val activeBanner = bannerAds[bannerIndex % bannerAds.size]
                    Crossfade(targetState = activeBanner, label = "bottom_banner_ad_rotation") { ad ->
                        SponsoredBannerAdStrip(
                            ad = ad,
                            onAdClick = onAdClick
                        )
                    }
                }
                if (!isReelsTab && admobBannerEnabled) {
                    AdMobBannerStrip(adUnitId = admobBannerUnitId)
                }
                HorizontalDivider(
                    color = if (isReelsTab) Color.White.copy(alpha = 0.14f) else DividerGray,
                    thickness = 0.8.dp
                )
                NavigationBar(
                    containerColor = if (isReelsTab) Color(0xFF0B0F17) else CardWhite,
                    tonalElevation = 2.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                MainBottomTab.entries.forEach { tab ->
                    val selected = tab == selectedBottomTab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onSelectBottomTab(tab) },
                        modifier = Modifier.testTag("bottom_tab_${tab.name}"),
                        icon = {
                            if (tab == MainBottomTab.NOTIFICATIONS && unreadCount > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge(containerColor = DangerRed) {
                                            Text(
                                                text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                                                color = Color.White
                                            )
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.labelAr
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.labelAr
                                )
                            }
                        },
                        label = {
                            Text(
                                text = tab.labelAr,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = if (isReelsTab) Color.White else RoyalBlue,
                            selectedTextColor = if (isReelsTab) Color.White else RoyalBlue,
                            indicatorColor = if (isReelsTab) EmeraldGreen.copy(alpha = 0.28f) else RoyalBlueContainer,
                            unselectedIconColor = if (isReelsTab) Color.White.copy(alpha = 0.65f) else MutedSlate,
                            unselectedTextColor = if (isReelsTab) Color.White.copy(alpha = 0.65f) else MutedSlate
                        )
                    )
                }
            }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedBottomTab) {
                MainBottomTab.HOME -> {
                    FeedScreen(
                        currentUser = currentUser,
                        selectedTab = selectedFeedTab,
                        searchQuery = searchQuery,
                        selectedSubjectFilter = selectedSubjectFilter,
                        activeCohortFilter = activeCohortFilter,
                        feedState = feedState,
                        likedPostIds = likedPostIds,
                        bookmarkedPostIds = bookmarkedPostIds,
                        onSelectTab = onSelectFeedTab,
                        onSelectSubjectFilter = onSelectSubjectFilter,
                        onSelectTeacherCohortFilter = onSelectTeacherCohortFilter,
                        onLookupShortId = onLookupShortId,
                        onOpenGlobalSearch = onOpenGlobalSearch,
                        onOpenCreatePost = onOpenCreatePost,
                        onOpenGeneralChat = onOpenGeneralChat,
                        onAuthorClick = onAuthorClick,
                        onLikeClick = onLikeClick,
                        onCommentClick = onCommentClick,
                        onBookmarkClick = onBookmarkClick,
                        onReportClick = onReportPost,
                        onEditClick = onEditPost,
                        onDeleteClick = onDeletePost,
                        latestAnnouncement = announcements.firstOrNull(),
                        nativeAds = nativeAds,
                        feedAdInterval = feedAdInterval,
                        onAdClick = onAdClick,
                        onReportPostImage = onReportPostImage,
                        onLoadMorePosts = onLoadMorePosts,
                        isRefreshing = isRefreshingFeed,
                        isLoadingMore = isLoadingMoreFeed,
                        hasMorePosts = hasMoreFeedPosts,
                        onRefresh = onRefreshFeed,
                        admobNativeEnabled = admobNativeEnabled,
                        admobNativeUnitId = admobNativeUnitId,
                        firestoreDb = firestoreDb,
                        onOpenVideoInReels = onOpenVideoInReels,
                        onOpenCreateReel = onOpenUploadReel,
                        onShowLikersClick = onShowLikersClick,
                        onVotePoll = onVotePoll,
                        onOpenChallengesHub = onOpenChallengesHub,
                        onOpenStudyFocus = onOpenStudyFocus,
                        isStudyFocusActive = isStudyFocusActive
                    )
                }

                MainBottomTab.REELS -> {
                    val safeDb = firestoreDb
                    if (safeDb != null) {
                        ReelsScreen(
                            currentUser = currentUser,
                            reelsState = reelsState,
                            firestoreDb = safeDb,
                            likedPostIds = likedPostIds,
                            bookmarkedPostIds = bookmarkedPostIds,
                            followingIds = followingIds,
                            focusedPostId = focusedReelPostId,
                            onConsumeFocusedPostId = onConsumeFocusedReelPostId,
                            onOpenUploadReel = onOpenUploadReel,
                            onAuthorClick = onAuthorClick,
                            onLikeClick = onLikeClick,
                            onDoubleTapLike = onDoubleTapLikeReel,
                            onCommentClick = onCommentClick,
                            onBookmarkClick = onBookmarkClick,
                            onToggleFollow = onToggleFollow,
                            onReportClick = onReportPost,
                            onDeleteClick = onDeletePost,
                            onShowLikersClick = onShowLikersClick,
                            onPostViewed = onPostViewed
                        )
                    }
                }

                MainBottomTab.ROOMS -> {
                    val recentImagePosts = remember(feedState) {
                        (feedState as? UiState.Success)?.data
                            ?.filter { it.allImages().isNotEmpty() }
                            .orEmpty()
                    }
                    RoomsScreen(
                        currentUser = currentUser,
                        roomsState = roomsState,
                        publicRoomsState = publicRoomsState,
                        onOpenRoom = onOpenRoom,
                        onOpenGeneralChat = onOpenGeneralChat,
                        onCreateRoom = onCreateRoom,
                        onJoinPublicRoom = onJoinPublicRoom,
                        onOpenTeacherGroup = onOpenTeacherGroup,
                        selectedSectionIndex = roomsSectionIndex,
                        onSelectSectionIndex = onSelectRoomsSectionIndex,
                        myChallengesState = myChallengesState,
                        publicChallengesState = publicChallengesState,
                        recentPostsWithImages = recentImagePosts,
                        challengeBusy = challengeBusy,
                        onCreateChallenge = onCreateChallenge,
                        onJoinChallengeByCode = onJoinChallengeByCode,
                        onOpenChallengeRoom = onOpenChallengeRoom,
                        onJoinPublicChallenge = onJoinPublicChallenge
                    )
                }

                MainBottomTab.NOTIFICATIONS -> {
                    NotificationsScreen(
                        notificationsState = notificationsState,
                        announcements = announcements,
                        onMarkAllRead = onMarkAllNotificationsRead,
                        onNotificationClick = onNotificationClick
                    )
                }

                MainBottomTab.PROFILE -> {
                    ProfileScreen(
                        profile = currentUser,
                        currentUser = currentUser,
                        isOwnProfile = true,
                        isAdmin = isAdmin,
                        isFollowing = false,
                        userPosts = ownPosts,
                        bookmarkedPosts = bookmarkedPosts,
                        likedPostIds = likedPostIds,
                        bookmarkedPostIds = bookmarkedPostIds,
                        onCopyIdFeedback = onCopyIdFeedback,
                        onToggleFollow = {},
                        onUpdateBioAndName = onUpdateBioAndName,
                        onOpenAdminDashboard = onOpenAdminDashboard,
                        onOpenAboutPrivacy = onOpenAboutPrivacy,
                        onSignOut = onSignOut,
                        onAuthorClick = onAuthorClick,
                        onLikeClick = onLikeClick,
                        onCommentClick = onCommentClick,
                        onBookmarkClick = onBookmarkClick,
                        onReportClick = onReportPost,
                        onEditClick = onEditPost,
                        onDeleteClick = onDeletePost,
                        onLoadBookmarks = onLoadBookmarks,
                        onReportPostImage = onReportPostImage,
                        firestoreDb = firestoreDb,
                        onOpenVideoInReels = onOpenVideoInReels,
                        onUpdateAvatar = onUpdateAvatar,
                        onOpenFollowers = onOpenFollowers,
                        onOpenFollowing = onOpenFollowing,
                        onShowLikersClick = onShowLikersClick,
                        onVotePoll = onVotePoll
                    )
                }
            }

            AnimatedVisibility(
                visible = uploadState != null,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                uploadState?.let { state ->
                    val bannerBg = when {
                        state.errorMessage != null -> Color(0xFFFEF2F2)
                        state.completedSuccess -> EmeraldGreenContainer
                        else -> CardWhite
                    }
                    val accent = when {
                        state.errorMessage != null -> DangerRed
                        state.completedSuccess -> EmeraldGreen
                        else -> RoyalBlue
                    }
                    Surface(
                        color = bannerBg,
                        shape = RoundedCornerShape(14.dp),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("background_upload_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = state.phaseLabelAr,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = accent
                                    )
                                    Text(
                                        text = state.errorMessage ?: state.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SlateText,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (state.isRunning) {
                                    Text(
                                        text = "${(state.progress * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = accent
                                    )
                                } else {
                                    IconButton(
                                        onClick = onDismissUploadStatus,
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "إغلاق التنبيه",
                                            tint = MutedSlate,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            if (state.isRunning) {
                                LinearProgressIndicator(
                                    progress = { state.progress.coerceIn(0.02f, 1f) },
                                    color = accent,
                                    trackColor = RoyalBlueContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

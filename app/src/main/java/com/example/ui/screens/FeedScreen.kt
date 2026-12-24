package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material.icons.outlined.PostAdd
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.foundation.border
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AlgerianData
import com.example.model.AdSettings
import com.example.model.Announcement
import com.example.model.AnnouncementPriority
import com.example.model.Post
import com.example.model.SponsoredAd
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.teacher.BacMathCurriculum
import com.example.teacher.MathMascotMood
import com.example.ui.components.AdMobNativeAdCard
import com.example.ui.components.SponsoredNativeAdCard
import com.example.ui.screens.mimo_teacher.MimoTeacherMascot
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.SlateText
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.UserAvatar
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.WarningAmberBorder
import com.example.ui.theme.WarningAmberContainer
import com.example.viewmodel.FeedTab
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    currentUser: UserProfile,
    selectedTab: FeedTab,
    searchQuery: String,
    selectedSubjectFilter: String?,
    activeCohortFilter: String,
    feedState: UiState<List<Post>>,
    likedPostIds: Set<String>,
    bookmarkedPostIds: Set<String>,
    onSelectTab: (FeedTab) -> Unit,
    onSelectSubjectFilter: (String?) -> Unit,
    onSelectTeacherCohortFilter: (String) -> Unit,
    onLookupShortId: (String) -> Unit,
    onOpenGlobalSearch: () -> Unit = {},
    onOpenCreatePost: () -> Unit,
    onOpenGeneralChat: () -> Unit,
    onAuthorClick: (String) -> Unit,
    onLikeClick: (Post) -> Unit,
    onCommentClick: (Post) -> Unit,
    onBookmarkClick: (String) -> Unit,
    onReportClick: (Post) -> Unit,
    onEditClick: (Post) -> Unit,
    onDeleteClick: (String) -> Unit,
    latestAnnouncement: Announcement? = null,
    nativeAds: List<SponsoredAd> = emptyList(),
    feedAdInterval: Int = 3,
    onAdClick: (SponsoredAd) -> Unit = {},
    onReportPostImage: (Post) -> Unit = {},
    onLoadMorePosts: () -> Unit = {},
    isRefreshing: Boolean = false,
    isLoadingMore: Boolean = false,
    hasMorePosts: Boolean = false,
    onRefresh: () -> Unit = {},
    admobNativeEnabled: Boolean = false,
    admobNativeUnitId: String = AdSettings.DEFAULT_ADMOB_NATIVE_UNIT_ID,
    firestoreDb: FirebaseFirestore? = null,
    onOpenVideoInReels: (Post) -> Unit = {},
    onOpenCreateReel: () -> Unit = onOpenCreatePost,
    onShowLikersClick: (Post) -> Unit = {},
    onVotePoll: (Post, Int) -> Unit = { _, _ -> },
    onOpenChallengesHub: () -> Unit = {},
    onOpenStudyFocus: () -> Unit = {},
    isStudyFocusActive: Boolean = false,
    onOpenMimoTeacher: () -> Unit = {}
) {
    var dismissedAnnouncementId by remember { mutableStateOf<String?>(null) }
    var adRotationStep by remember(nativeAds.size) { mutableIntStateOf(0) }
    var uiVisibleLimit by remember(selectedTab, activeCohortFilter, selectedSubjectFilter, searchQuery) {
        mutableIntStateOf(12)
    }

    LaunchedEffect(nativeAds) {
        if (nativeAds.size > 1) {
            while (true) {
                delay(12_000L)
                adRotationStep = (adRotationStep + 1) % nativeAds.size
            }
        }
    }

    val filteredPosts = remember(feedState, selectedSubjectFilter, searchQuery) {
        val list = (feedState as? UiState.Success)?.data ?: emptyList()
        val subjectFiltered = if (selectedSubjectFilter == null) {
            list
        } else {
            list.filter { it.subjectTag == selectedSubjectFilter }
        }
        if (searchQuery.isBlank()) {
            subjectFiltered
        } else {
            val q = searchQuery.trim()
            subjectFiltered.filter {
                it.title.contains(q, ignoreCase = true) ||
                    it.content.contains(q, ignoreCase = true) ||
                    it.subjectTag.contains(q, ignoreCase = true) ||
                    it.postType.contains(q, ignoreCase = true) ||
                    it.authorName.contains(q, ignoreCase = true) ||
                    it.authorShortId.contains(q.removePrefix("#"), ignoreCase = true)
            }
        }
    }

    val listState = rememberLazyListState()
    var lastTopPostId by remember(selectedTab, activeCohortFilter) { mutableStateOf<String?>(null) }

    LaunchedEffect(selectedTab, activeCohortFilter, selectedSubjectFilter) {
        listState.scrollToItem(0)
    }

    val topPost = filteredPosts.firstOrNull()
    LaunchedEffect(topPost?.id) {
        val newTopId = topPost?.id
        if (lastTopPostId != null && newTopId != null && newTopId != lastTopPostId && topPost.authorId == currentUser.uid) {
            listState.animateScrollToItem(0)
        }
        lastTopPostId = newTopId
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBackground)
    ) {
        // 3-Tab Selector
        val tabs = FeedTab.entries
        val selectedIndex = tabs.indexOf(selectedTab)
        TabRow(
            selectedTabIndex = selectedIndex,
            containerColor = CardWhite,
            contentColor = RoyalBlue,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                    color = RoyalBlue,
                    height = 3.dp
                )
            }
        ) {
            tabs.forEach { tab ->
                Tab(
                    selected = tab == selectedTab,
                    onClick = { onSelectTab(tab) },
                    modifier = Modifier.testTag("feed_tab_${tab.name}"),
                    text = {
                        Text(
                            text = tab.labelAr,
                            maxLines = 1,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (tab == selectedTab) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (tab == selectedTab) RoyalBlue else MutedSlate
                        )
                    }
                )
            }
        }

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
            // Facebook-style Universal Search Entry Pill
            item(key = "feed_global_search_entry", contentType = "search_entry") {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CardWhite,
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, com.example.ui.theme.DividerGray, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(onClick = onOpenGlobalSearch)
                        .testTag("feed_open_global_search")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "بحث شامل",
                            tint = RoyalBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "ابحث عن تلاميذ، أساتذة، منشورات، أو غرف...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate
                        )
                    }
                }
            }

            // Featured "المعلم MIMO" Interactive BAC Math Banner
            item(key = "mimo_teacher_banner", contentType = "banner") {
                val mimoStats = remember { BacMathCurriculum.totalGlobalStats() }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenMimoTeacher)
                        .testTag("open_mimo_teacher_banner"),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(RoyalBlueDark, RoyalBlue, Color(0xFF7C3AED))
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MimoTeacherMascot(mood = MathMascotMood.CELEBRATING, size = 54.dp)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "المعلم MIMO • رياضيات + تاريخ وجغرافيا",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Color.White
                                    )
                                    Surface(
                                        color = Color(0xFFFBBF24),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "جديد",
                                            color = Color(0xFF0F172A),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${mimoStats.unitCount} وحدة • ${mimoStats.exerciseCount} تمريناً • ${mimoStats.quizCount} كويز + مختبر تفاعلي",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    text = "ابدأ",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = RoyalBlue,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // General Cohort Chat Featured Card
            item(key = "general_chat_banner", contentType = "banner") {
                val bannerCohortKey = if (currentUser.isTeacherRole) activeCohortFilter else currentUser.cohortKey
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenGeneralChat)
                        .testTag("open_general_chat_banner"),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(RoyalBlue, RoyalBlueDark, EmeraldGreen)
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Forum,
                                        contentDescription = "الدردشة العامة",
                                        tint = Color.White,
                                        modifier = Modifier
                                            .padding(8.dp)
                                            .size(22.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "الدردشة العامة • ${AlgerianData.cohortLabel(bannerCohortKey)}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Text(
                                        text = "تواصل مباشر مع تلاميذ وأساتذة نفس الشعبة والسنة",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    text = "دخول",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = RoyalBlue,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Live Study Challenges Entry Banner
            item(key = "study_challenges_banner", contentType = "banner") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenChallengesHub)
                        .testTag("open_challenges_hub_banner"),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = EmeraldGreen.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = "تحديات الدراسة المباشرة",
                                tint = EmeraldGreen,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تحدي الأصدقاء • حل المواضيع بالصوت",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "أنشئ رمز دعوة أو افتح نداءً عاماً لمناقشة تمرين مع التكبير والمايك",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                        Surface(
                            color = EmeraldGreen,
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Text(
                                text = "تحدي",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Study Focus Mode Entry Card
            item(key = "study_focus_banner", contentType = "banner") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenStudyFocus)
                        .testTag("open_study_focus_banner"),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isStudyFocusActive) Color(0xFF064E3B) else CardWhite
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (isStudyFocusActive) EmeraldGreen else com.example.ui.theme.DividerGray,
                                RoundedCornerShape(14.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = if (isStudyFocusActive) Color.White.copy(alpha = 0.18f) else RoyalBlueContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = "وقت الدراسة",
                                tint = if (isStudyFocusActive) Color.White else RoyalBlue,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isStudyFocusActive) "وضع وقت الدراسة نشط الآن" else "وقت الدراسة • تركيز بدون تشتيت",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isStudyFocusActive) Color.White else SlateText
                            )
                            Text(
                                text = if (isStudyFocusActive) {
                                    "التطبيقات المشتتة محظورة حالياً — اضغط لعرض المؤقت"
                                } else {
                                    "اختر تطبيقات الدراسة فقط واحظر باقي تطبيقات الهاتف مؤقتاً"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isStudyFocusActive) Color.White.copy(alpha = 0.85f) else MutedSlate
                            )
                        }
                        Surface(
                            color = if (isStudyFocusActive) Color.White else EmeraldGreen,
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Text(
                                text = if (isStudyFocusActive) "نشط" else "ابدأ",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isStudyFocusActive) EmeraldGreen else Color.White,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Official Admin Announcement Banner (if active & not dismissed)
            if (latestAnnouncement != null && latestAnnouncement.id != dismissedAnnouncementId) {
                item(key = "feed_announcement_${latestAnnouncement.id}", contentType = "announcement") {
                    val isImportant = latestAnnouncement.priority == AnnouncementPriority.IMPORTANT.name
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (isImportant) WarningAmberBorder else RoyalBlue.copy(alpha = 0.35f),
                                RoundedCornerShape(14.dp)
                            )
                            .testTag("feed_announcement_banner"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isImportant) WarningAmberContainer else RoyalBlueContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Campaign,
                                contentDescription = null,
                                tint = if (isImportant) VerifiedGold else RoyalBlue,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = latestAnnouncement.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SlateText
                                )
                                Text(
                                    text = latestAnnouncement.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateText
                                )
                            }
                            IconButton(
                                onClick = { dismissedAnnouncementId = latestAnnouncement.id },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "إخفاء الإشعار",
                                    tint = MutedSlate,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (currentUser.isTeacherRole && selectedTab == FeedTab.COHORT) {
                item(key = "teacher_cohort_selector_card", contentType = "teacher_filter") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Box(modifier = Modifier.padding(12.dp)) {
                            SelectorDropdown(
                                label = "تصفح منشورات السنة والشعبة",
                                selectedText = AlgerianData.cohortLabel(activeCohortFilter),
                                options = AlgerianData.allChatCohorts.map { it.labelAr },
                                onOptionSelected = { idx ->
                                    onSelectTeacherCohortFilter(AlgerianData.allChatCohorts[idx].id)
                                },
                                testTag = "feed_teacher_cohort_selector"
                            )
                        }
                    }
                }
            }

            // Facebook-style quick-post bar
            item(key = "quick_post_card", contentType = "quick_post") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        UserAvatar(
                            fullName = currentUser.fullName,
                            isTeacher = currentUser.verifiedTeacher,
                            size = 40.dp,
                            avatarBase64 = currentUser.avatarBase64,
                            online = true,
                            onClick = { onAuthorClick(currentUser.uid) }
                        )
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(24.dp))
                                .clickable(onClick = onOpenCreatePost)
                                .testTag("quick_post_bar"),
                            color = InputBackground,
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (selectedTab == FeedTab.PUBLIC) {
                                        "بماذا تفكر يا ${currentUser.firstName.ifBlank { "زميلنا" }}؟ شارك مع الجميع..."
                                    } else {
                                        "اكتب سؤالاً أو شارك ملخصاً..."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSlate,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = Icons.Filled.EditNote,
                                    contentDescription = null,
                                    tint = RoyalBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Filled.PhotoLibrary,
                            contentDescription = "إرفاق صور",
                            tint = EmeraldGreen,
                            modifier = Modifier
                                .size(26.dp)
                                .clickable(onClick = onOpenCreatePost)
                        )
                    }
                }
            }

            // Subject Filter Chips
            item(key = "subject_chips_row", contentType = "chips") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    item(key = "subject_filter_all") {
                        FilterChip(
                            selected = selectedSubjectFilter == null,
                            onClick = { onSelectSubjectFilter(null) },
                            label = { Text("الكل") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalBlue,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("subject_filter_all")
                        )
                    }
                    items(AlgerianData.subjects, key = { it }) { subject ->
                        val isSelected = selectedSubjectFilter == subject
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectSubjectFilter(subject) },
                            label = { Text(subject) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalBlue,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("subject_filter_$subject")
                        )
                    }
                }
            }

            // Quick #DZ-XXXX User Profile Lookup Card when searching by ID
            val normalizedIdSearch = searchQuery.trim().removePrefix("#").uppercase()
            if (normalizedIdSearch.startsWith("DZ-") && normalizedIdSearch.length >= 5) {
                item(key = "short_id_lookup_card", contentType = "short_id_lookup") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PersonSearch,
                                    contentDescription = null,
                                    tint = RoyalBlue
                                )
                                Text(
                                    text = "البحث عن الحساب #$normalizedIdSearch",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = SlateText
                                )
                            }
                            Button(
                                onClick = { onLookupShortId(normalizedIdSearch) },
                                modifier = Modifier.testTag("lookup_short_id_button")
                            ) {
                                Text("عرض الحساب")
                            }
                        }
                    }
                }
            }

            // Feed items state
            when (feedState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = RoyalBlue)
                        }
                    }
                }

                is UiState.Error -> {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = CardWhite)
                        ) {
                            Text(
                                text = feedState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                }

                is UiState.Success -> {
                    val filtered = filteredPosts

                    if (filtered.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = CardWhite)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.PostAdd,
                                        contentDescription = null,
                                        tint = RoyalBlue,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Text(
                                        text = if (selectedTab == FeedTab.FOLLOWING) {
                                            "لا توجد منشورات من المتابَعين بعد"
                                        } else {
                                            "لا توجد منشورات مطابقة في هذا القسم"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SlateText
                                    )
                                    Text(
                                        text = "كن أول من يطرح سؤالاً أو يشارك ملخصاً مفيداً!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedSlate
                                    )
                                }
                            }
                        }
                        if (nativeAds.isNotEmpty()) {
                            item(key = "native_ad_empty_slot") {
                                val rotatingAd = nativeAds[adRotationStep % nativeAds.size]
                                SponsoredNativeAdCard(
                                    ad = rotatingAd,
                                    onAdClick = onAdClick
                                )
                            }
                        } else if (admobNativeEnabled) {
                            item(key = "admob_native_empty_slot") {
                                AdMobNativeAdCard(adUnitId = admobNativeUnitId)
                            }
                        }
                    } else {
                        val visiblePosts = filtered.take(uiVisibleLimit)
                        val safeInterval = feedAdInterval.coerceIn(1, 15)
                        val firstAdIndex = if (visiblePosts.size >= 2) 1 else 0
                        var slotCounter = 0
                        val hasAnyNativeAds = nativeAds.isNotEmpty() || admobNativeEnabled

                        visiblePosts.forEachIndexed { index, post ->
                            item(key = post.id, contentType = "post") {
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

                            val shouldPlaceAd = hasAnyNativeAds && (
                                index == firstAdIndex ||
                                    (index > firstAdIndex && (index - firstAdIndex) % safeInterval == 0)
                            )
                            if (shouldPlaceAd) {
                                val currentSlot = slotCounter++
                                item(key = "native_ad_slot_$currentSlot", contentType = "ad") {
                                    when {
                                        admobNativeEnabled && (nativeAds.isEmpty() || currentSlot % 2 == 0) -> {
                                            AdMobNativeAdCard(adUnitId = admobNativeUnitId)
                                        }
                                        nativeAds.isNotEmpty() -> {
                                            val adToShow = nativeAds[(currentSlot + adRotationStep) % nativeAds.size]
                                            SponsoredNativeAdCard(
                                                ad = adToShow,
                                                onAdClick = onAdClick
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (filtered.size > uiVisibleLimit || (hasMorePosts && selectedTab != FeedTab.FOLLOWING)) {
                            item(key = "feed_load_more_item", contentType = "load_more") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Button(
                                        onClick = {
                                            uiVisibleLimit += 12
                                            onLoadMorePosts()
                                        },
                                        enabled = !isLoadingMore,
                                        shape = RoundedCornerShape(22.dp),
                                        modifier = Modifier.testTag("feed_load_more_button")
                                    ) {
                                        if (isLoadingMore) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp,
                                                color = Color.White
                                            )
                                        } else {
                                            Text(
                                                text = "عرض المزيد من المنشورات",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
        }
    }
}

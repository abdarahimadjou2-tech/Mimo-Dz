package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AdSettings
import com.example.model.AlgerianData
import com.example.model.Announcement
import com.example.model.AnnouncementPriority
import com.example.model.Post
import com.example.model.SponsoredAd
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.AdMobNativeAdCard
import com.example.ui.components.MimoMascot
import com.example.ui.components.MimoMascotMood
import com.example.ui.components.MimoStickyNote
import com.example.ui.components.SponsoredNativeAdCard
import com.example.ui.theme.AcademyNavy
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.EmeraldGreenDark
import com.example.ui.theme.IbmPlexSansArabicFontFamily
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MimoInkBorder
import com.example.ui.theme.MimoTintLavender
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ReadexProFontFamily
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueBright
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.SlateText
import com.example.ui.theme.StickyNoteTape
import com.example.ui.theme.StickyNoteYellow
import com.example.ui.theme.UserAvatar
import com.example.viewmodel.FeedTab
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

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
    onOpenCourses: () -> Unit = {}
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
            .background(Color.Transparent)
    ) {
        // Sleek 3-Tab Selector with refined Readex Pro typography
        val tabs = FeedTab.entries
        val selectedIndex = tabs.indexOf(selectedTab)
        TabRow(
            selectedTabIndex = selectedIndex,
            containerColor = CardWhite,
            contentColor = RoyalBlue,
            divider = {
                HorizontalDivider(color = MimoInkBorder, thickness = 1.dp)
            },
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier
                        .tabIndicatorOffset(tabPositions[selectedIndex])
                        .padding(horizontal = 24.dp)
                        .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)),
                    color = RoyalBlue,
                    height = 3.dp
                )
            }
        ) {
            tabs.forEach { tab ->
                val isActive = tab == selectedTab
                Tab(
                    selected = isActive,
                    onClick = { onSelectTab(tab) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("feed_tab_${tab.name}"),
                    text = {
                        Text(
                            text = tab.labelAr,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontFamily = ReadexProFontFamily,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isActive) RoyalBlue else MutedSlate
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
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1) Flagship Midnight Obsidian Welcome Hero Card
                item(key = "flagship_home_hero", contentType = "hero") {
                    val bannerCohortKey = if (currentUser.isTeacherRole) activeCohortFilter else currentUser.cohortKey
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 12.dp,
                                shape = RoundedCornerShape(26.dp),
                                ambientColor = ObsidianNavy.copy(alpha = 0.25f),
                                spotColor = RoyalBlue.copy(alpha = 0.22f)
                            ),
                        shape = RoundedCornerShape(26.dp),
                        color = Color.Transparent
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(ObsidianNavy, ObsidianSurface, Color(0xFF173068))
                                    )
                                )
                        ) {
                            androidx.compose.foundation.Canvas(modifier = Modifier.matchParentSize()) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(RoyalBlueBright.copy(alpha = 0.30f), Color.Transparent),
                                        center = Offset(size.width * 0.10f, size.height * 0.18f),
                                        radius = size.width * 0.48f
                                    ),
                                    center = Offset(size.width * 0.10f, size.height * 0.18f),
                                    radius = size.width * 0.48f
                                )
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(EmeraldGreen.copy(alpha = 0.22f), Color.Transparent),
                                        center = Offset(size.width * 0.92f, size.height * 0.85f),
                                        radius = size.width * 0.42f
                                    ),
                                    center = Offset(size.width * 0.92f, size.height * 0.85f),
                                    radius = size.width * 0.42f
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color.White.copy(alpha = 0.12f),
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                                        ) {
                                            Text(
                                                text = AlgerianData.cohortLabel(bannerCohortKey),
                                                fontFamily = ReadexProFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.sp,
                                                color = AmberGold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        Text(
                                            text = "مرحباً، ${currentUser.firstName.ifBlank { "بطل MIMO" }}",
                                            fontFamily = ReadexProFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 20.sp,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "شارك ملخصاتك، تصفّح الدورات المفتوحة، وتواصل مع زملائك.",
                                            fontFamily = IbmPlexSansArabicFontFamily,
                                            fontSize = 12.sp,
                                            color = Color.White.copy(alpha = 0.78f),
                                            maxLines = 2
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    UserAvatar(
                                        fullName = currentUser.fullName,
                                        isTeacher = currentUser.verifiedTeacher,
                                        size = 54.dp,
                                        avatarBase64 = currentUser.avatarBase64,
                                        online = true,
                                        onClick = { onAuthorClick(currentUser.uid) }
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        onClick = onOpenCourses,
                                        shape = RoundedCornerShape(14.dp),
                                        color = RoyalBlueBright,
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("hero_open_courses_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Filled.School, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "تصفّح الدورات",
                                                fontFamily = ReadexProFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color.White,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    Surface(
                                        onClick = onOpenCreatePost,
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color.White.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("quick_post_bar")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "منشور جديد",
                                                fontFamily = ReadexProFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color.White,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2) Crisp 2x2 Flagship Feature Shortcut Grid
                item(key = "feed_quick_actions_grid", contentType = "quick_actions") {
                    val bannerCohortKey = if (currentUser.isTeacherRole) activeCohortFilter else currentUser.cohortKey
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FeedQuickActionTile(
                                icon = Icons.Filled.School,
                                label = "الدورات",
                                subtitle = "حسب السنة والشعبة",
                                iconTint = Color.White,
                                badgeGradient = listOf(RoyalBlue, RoyalBlueBright),
                                onClick = onOpenCourses,
                                testTag = "open_courses_grid_tile",
                                modifier = Modifier.weight(1f)
                            )
                            FeedQuickActionTile(
                                icon = Icons.Filled.Forum,
                                label = "الدردشة العامة",
                                subtitle = AlgerianData.cohortLabel(bannerCohortKey),
                                iconTint = Color.White,
                                badgeGradient = listOf(IndigoAccent, Color(0xFF7C3AED)),
                                onClick = onOpenGeneralChat,
                                testTag = "open_general_chat_banner",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FeedQuickActionTile(
                                icon = Icons.Filled.GraphicEq,
                                label = "تحديات مباشرة",
                                subtitle = "مناقشة وصوت",
                                iconTint = Color.White,
                                badgeGradient = listOf(Color(0xFFD97706), AmberGold),
                                onClick = onOpenChallengesHub,
                                testTag = "open_challenges_hub_banner",
                                modifier = Modifier.weight(1f)
                            )
                            FeedQuickActionTile(
                                icon = Icons.Filled.Timer,
                                label = if (isStudyFocusActive) "التركيز نشط" else "وقت الدراسة",
                                subtitle = if (isStudyFocusActive) "اضغط للمؤقت" else "حظر التشتيت",
                                iconTint = Color.White,
                                badgeGradient = listOf(EmeraldGreenDark, EmeraldGreen),
                                containerColor = if (isStudyFocusActive) EmeraldGreenContainer else CardWhite,
                                borderColor = if (isStudyFocusActive) EmeraldGreen.copy(alpha = 0.6f) else MimoInkBorder,
                                showLiveDot = isStudyFocusActive,
                                onClick = onOpenStudyFocus,
                                testTag = "open_study_focus_banner",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 3) Optional Official Admin Announcement Note (compact & dismissible)
                if (latestAnnouncement != null && latestAnnouncement.id != dismissedAnnouncementId) {
                    item(key = "feed_announcement_${latestAnnouncement.id}", contentType = "announcement") {
                        val isImportant = latestAnnouncement.priority == AnnouncementPriority.IMPORTANT.name
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("feed_announcement_banner")
                        ) {
                            MimoStickyNote(
                                title = latestAnnouncement.title,
                                text = latestAnnouncement.message,
                                noteColor = if (isImportant) StickyNoteYellow else RoyalBlueContainer,
                                tapeColor = if (isImportant) StickyNoteTape else RoyalBlue.copy(alpha = 0.35f),
                                tiltDegrees = 0f
                            )
                            IconButton(
                                onClick = { dismissedAnnouncementId = latestAnnouncement.id },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "إخفاء الإعلان",
                                    tint = AcademyNavy.copy(alpha = 0.7f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // 4) Optional Teacher Cohort Filter Dropdown
                if (currentUser.isTeacherRole && selectedTab == FeedTab.COHORT) {
                    item(key = "teacher_cohort_selector_card", contentType = "teacher_filter") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = CardWhite,
                            border = BorderStroke(1.dp, MimoInkBorder)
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

                // 5) Clean Subject Filter Chips (borderless soft pills when unselected!)
                item(key = "subject_chips_row", contentType = "chips") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 1.dp)
                    ) {
                        item(key = "subject_filter_all") {
                            val allSelected = selectedSubjectFilter == null
                            FilterChip(
                                selected = allSelected,
                                onClick = { onSelectSubjectFilter(null) },
                                label = {
                                    Text(
                                        text = "الكل",
                                        fontFamily = ReadexProFontFamily,
                                        fontWeight = if (allSelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                },
                                shape = RoundedCornerShape(20.dp),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = allSelected,
                                    borderColor = MimoInkBorder,
                                    selectedBorderColor = RoyalBlue,
                                    borderWidth = 1.dp
                                ),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = CardWhite,
                                    labelColor = MutedSlate,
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
                                label = {
                                    Text(
                                        text = subject,
                                        fontFamily = ReadexProFontFamily,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                },
                                shape = RoundedCornerShape(20.dp),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = MimoInkBorder,
                                    selectedBorderColor = RoyalBlue,
                                    borderWidth = 1.dp
                                ),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = CardWhite,
                                    labelColor = SlateText,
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
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                color = CardWhite,
                                border = BorderStroke(1.dp, MimoInkBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    MimoMascot(mood = MimoMascotMood.THINKING, size = 72.dp, animate = false)
                                    Text(
                                        text = if (selectedTab == FeedTab.FOLLOWING) {
                                            "لا توجد منشورات من المتابَعين بعد"
                                        } else {
                                            "لا توجد منشورات مطابقة هنا"
                                        },
                                        fontFamily = ReadexProFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = AcademyNavy
                                    )
                                    Text(
                                        text = "كن أول من يطرح سؤالاً أو يشارك ملخصاً مفيداً!",
                                        fontFamily = IbmPlexSansArabicFontFamily,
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

@Composable
private fun FeedQuickActionTile(
    icon: ImageVector,
    label: String,
    subtitle: String,
    iconTint: Color,
    badgeGradient: List<Color>,
    containerColor: Color = CardWhite,
    borderColor: Color = MimoInkBorder,
    showLiveDot: Boolean = false,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 4.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(Brush.linearGradient(badgeGradient)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (showLiveDot) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(EmeraldGreen)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontFamily = ReadexProFontFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge,
                    color = AcademyNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontFamily = IbmPlexSansArabicFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

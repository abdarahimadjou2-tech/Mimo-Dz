package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CohortOption
import com.example.model.Post
import com.example.model.PrivateRoom
import com.example.model.UserProfile
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.UserAvatar
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedGoldContainer
import com.example.viewmodel.GlobalSearchUiState
import com.example.viewmodel.SearchCategory
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun GlobalSearchScreen(
    currentUser: UserProfile,
    uiState: GlobalSearchUiState,
    followingIds: Set<String>,
    followerIds: Set<String>,
    likedPostIds: Set<String>,
    bookmarkedPostIds: Set<String>,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSubmitQuery: (String?) -> Unit,
    onSelectCategory: (SearchCategory) -> Unit,
    onRemoveRecent: (String) -> Unit,
    onClearRecent: () -> Unit,
    onRefreshDirectory: () -> Unit,
    onUserClick: (String) -> Unit,
    onToggleFollow: (String) -> Unit,
    onDirectMessageUser: (UserProfile) -> Unit,
    onOpenRoom: (String) -> Unit,
    onJoinPublicRoom: (PrivateRoom) -> Unit = {},
    onOpenCohortChat: (String) -> Unit,
    onLikePost: (Post) -> Unit,
    onCommentPost: (Post) -> Unit,
    onBookmarkPost: (String) -> Unit,
    onReportPost: (Post) -> Unit,
    onEditPost: (Post) -> Unit,
    onDeletePost: (String) -> Unit,
    onReportPostImage: (Post) -> Unit,
    firestoreDb: FirebaseFirestore? = null,
    onOpenVideoInReels: ((Post) -> Unit)? = null,
    onShowLikersClick: (Post) -> Unit = {},
    onVotePoll: (Post, Int) -> Unit = { _, _ -> }
) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) {
        if (uiState.query.isBlank()) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    val quickChips = remember(currentUser.wilayaName, currentUser.level) {
        val wilayaShort = currentUser.wilayaName.substringAfter(" ").trim()
        listOf(
            "رياضيات",
            "فيزياء",
            "علوم طبيعية",
            "ملخص",
            "تمرين",
            wilayaShort,
            currentUser.level.ifBlank { "3AS" }
        ).filter { it.isNotBlank() }.distinct()
    }

    Scaffold(
        containerColor = SurfaceBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(color = CardWhite, shadowElevation = 2.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("global_search_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "رجوع",
                                tint = SlateText
                            )
                        }

                        OutlinedTextField(
                            value = uiState.query,
                            onValueChange = onQueryChange,
                            placeholder = {
                                Text(
                                    text = "ابحث عن تلاميذ، أساتذة، منشورات، مواد...",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = RoyalBlue
                                )
                            },
                            trailingIcon = {
                                if (uiState.query.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onQueryChange("") },
                                        modifier = Modifier.testTag("global_search_clear_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "مسح البحث",
                                            tint = MutedSlate
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(26.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    onSubmitQuery(null)
                                    focusManager.clearFocus()
                                }
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = InputBackground,
                                unfocusedContainerColor = InputBackground,
                                focusedBorderColor = RoyalBlue,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(focusRequester)
                                .testTag("global_search_input")
                        )
                    }

                    if (uiState.query.isNotBlank() ||
                        uiState.category == SearchCategory.LEADERBOARD ||
                        uiState.topScholars.isNotEmpty()
                    ) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(SearchCategory.entries, key = { it.name }) { category ->
                                val count = when (category) {
                                    SearchCategory.ALL ->
                                        uiState.totalPeopleCount + uiState.matchedPosts.size + uiState.totalSpacesCount
                                    SearchCategory.TEACHERS -> uiState.matchedTeachers.size
                                    SearchCategory.STUDENTS -> uiState.matchedStudents.size
                                    SearchCategory.POSTS -> uiState.matchedPosts.size
                                    SearchCategory.ROOMS -> uiState.totalSpacesCount
                                    SearchCategory.LEADERBOARD -> uiState.topScholars.size
                                }
                                val selected = uiState.category == category
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectCategory(category) },
                                    modifier = Modifier.testTag("search_category_${category.name}"),
                                    label = {
                                        Text(
                                            text = if (count > 0 && (uiState.query.isNotBlank() || category == SearchCategory.LEADERBOARD)) {
                                                "${category.labelAr} ($count)"
                                            } else {
                                                category.labelAr
                                            },
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = if (category == SearchCategory.LEADERBOARD) VerifiedGold else RoyalBlue,
                                        selectedLabelColor = Color.White,
                                        containerColor = InputBackground,
                                        labelColor = SlateText
                                    ),
                                    border = null
                                )
                            }
                        }
                    }

                    if (uiState.isInitialLoading || uiState.isRemoteSearching) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.5.dp),
                            color = RoyalBlue,
                            trackColor = RoyalBlueContainer
                        )
                    } else {
                        HorizontalDivider(color = DividerGray, thickness = 0.8.dp)
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .imePadding(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!uiState.errorMessage.isNullOrBlank()) {
                item(key = "search_error_banner") {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = uiState.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onRefreshDirectory) {
                                Text("إعادة المحاولة")
                            }
                        }
                    }
                }
            }

            if (uiState.category == SearchCategory.LEADERBOARD) {
                val cleanQuery = uiState.query.trim()
                val displayedScholars = if (cleanQuery.isBlank()) {
                    uiState.topScholars
                } else {
                    uiState.topScholars.filter {
                        it.fullName.contains(cleanQuery, ignoreCase = true) ||
                            it.subject.contains(cleanQuery, ignoreCase = true) ||
                            it.wilayaName.contains(cleanQuery, ignoreCase = true) ||
                            it.level.contains(cleanQuery, ignoreCase = true)
                    }
                }
                item(key = "leaderboard_header") {
                    Surface(
                        color = VerifiedGoldContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = VerifiedGold,
                                modifier = Modifier.size(28.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "لوحة شرف المتفوقين — MIMO DZ",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SlateText
                                )
                                Text(
                                    text = "اجمع النقاط عبر نشر الدروس والتلخيصات والتصويت في الاختبارات السريعة.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSlate
                                )
                            }
                        }
                    }
                }
                if (displayedScholars.isEmpty()) {
                    item(key = "leaderboard_empty") {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "لا توجد نتائج مطابقة في لوحة المتفوقين حالياً.",
                                modifier = Modifier.padding(18.dp),
                                color = MutedSlate
                            )
                        }
                    }
                } else {
                    items(
                        count = displayedScholars.size,
                        key = { idx -> "leader_${displayedScholars[idx].uid}" }
                    ) { idx ->
                        val person = displayedScholars[idx]
                        LeaderboardUserCard(
                            rank = idx + 1,
                            user = person,
                            isCurrentUser = person.uid == currentUser.uid,
                            onClick = { onUserClick(person.uid) }
                        )
                    }
                }
            } else if (uiState.query.isBlank()) {
                // Discovery view (Recent Searches + Quick Chips + Suggested People)
                if (uiState.recentSearches.isNotEmpty()) {
                    item(key = "recent_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "عمليات البحث الأخيرة",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SlateText
                            )
                            TextButton(onClick = onClearRecent) {
                                Text("مسح الكل", color = RoyalBlue)
                            }
                        }
                    }
                    item(key = "recent_card") {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                uiState.recentSearches.forEachIndexed { index, term ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onQueryChange(term)
                                                onSubmitQuery(term)
                                                focusManager.clearFocus()
                                            }
                                            .padding(horizontal = 14.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(InputBackground),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.History,
                                                    contentDescription = null,
                                                    tint = MutedSlate,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Text(
                                                text = term,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = SlateText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        IconButton(onClick = { onRemoveRecent(term) }) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = "إزالة من السجل",
                                                tint = MutedSlate,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    if (index < uiState.recentSearches.lastIndex) {
                                        HorizontalDivider(color = DividerGray, thickness = 0.6.dp)
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "quick_chips_header") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TrendingUp,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "اقتراحات البحث السريع",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = SlateText
                        )
                    }
                }

                item(key = "quick_chips_row") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickChips, key = { it }) { chip ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = CardWhite,
                                border = BorderStroke(1.dp, DividerGray),
                                modifier = Modifier.clickable {
                                    onQueryChange(chip)
                                    onSubmitQuery(chip)
                                    focusManager.clearFocus()
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = null,
                                        tint = RoyalBlue,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = chip,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SlateText
                                    )
                                }
                            }
                        }
                    }
                }

                if (uiState.suggestedPublicRooms.isNotEmpty()) {
                    item(key = "suggested_public_rooms_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Public,
                                contentDescription = null,
                                tint = RoyalBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "مجموعات الأساتذة العامة",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SlateText
                            )
                        }
                    }

                    items(uiState.suggestedPublicRooms, key = { "suggested_room_${it.id}" }) { room ->
                        SearchRoomCard(
                            room = room,
                            isMember = currentUser.uid in room.memberIds,
                            onClick = {
                                onSubmitQuery(null)
                                onOpenRoom(room.id)
                            },
                            onJoinClick = { onJoinPublicRoom(room) }
                        )
                    }
                }

                if (uiState.suggestedUsers.isNotEmpty()) {
                    item(key = "suggested_people_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "أشخاص قد تعرفهم أو تتابعهم",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SlateText
                            )
                            IconButton(onClick = onRefreshDirectory) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "تحديث المقترحات",
                                    tint = MutedSlate,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    items(uiState.suggestedUsers, key = { "suggested_${it.uid}" }) { person ->
                        SearchUserCard(
                            user = person,
                            isFollowing = person.uid in followingIds,
                            isMutual = person.uid in followingIds && person.uid in followerIds,
                            onOpenProfile = {
                                onSubmitQuery(null)
                                onUserClick(person.uid)
                            },
                            onToggleFollow = { onToggleFollow(person.uid) },
                            onDirectMessage = { onDirectMessageUser(person) }
                        )
                    }
                }
            } else {
                // Active query results
                val showUsersBlock = when (uiState.category) {
                    SearchCategory.ALL -> uiState.matchedTeachers + uiState.matchedStudents
                    SearchCategory.TEACHERS -> uiState.matchedTeachers
                    SearchCategory.STUDENTS -> uiState.matchedStudents
                    else -> emptyList()
                }
                val showRoomsBlock = uiState.category == SearchCategory.ALL || uiState.category == SearchCategory.ROOMS
                val showPostsBlock = uiState.category == SearchCategory.ALL || uiState.category == SearchCategory.POSTS

                val hasVisibleResultsInCategory = when (uiState.category) {
                    SearchCategory.ALL -> uiState.hasAnyResult
                    SearchCategory.TEACHERS -> uiState.matchedTeachers.isNotEmpty()
                    SearchCategory.STUDENTS -> uiState.matchedStudents.isNotEmpty()
                    SearchCategory.POSTS -> uiState.matchedPosts.isNotEmpty()
                    SearchCategory.ROOMS -> uiState.totalSpacesCount > 0
                    SearchCategory.LEADERBOARD -> uiState.topScholars.isNotEmpty()
                }

                if (!hasVisibleResultsInCategory && !uiState.isInitialLoading && !uiState.isRemoteSearching) {
                    item(key = "empty_search_results") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SearchOff,
                                    contentDescription = null,
                                    tint = MutedSlate,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = "لم يتم العثور على نتائج لـ \"${uiState.query.trim()}\"",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SlateText
                                )
                                Text(
                                    text = "جرّب البحث بالاسم، رقم #DZ، المادة، الولاية، أو اختر تبويب \"الكل\".",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSlate
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (uiState.category != SearchCategory.ALL) {
                                        OutlinedButton(onClick = { onSelectCategory(SearchCategory.ALL) }) {
                                            Text("بحث في الكل")
                                        }
                                    }
                                    Button(onClick = { onQueryChange("") }) {
                                        Text("بحث جديد")
                                    }
                                }
                            }
                        }
                    }
                }

                // 1. People (Teachers & Students)
                if (showUsersBlock.isNotEmpty()) {
                    val displayedUsers = if (uiState.category == SearchCategory.ALL) {
                        showUsersBlock.take(5)
                    } else {
                        showUsersBlock
                    }
                    item(key = "people_section_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val title = when (uiState.category) {
                                SearchCategory.TEACHERS -> "الأساتذة (${showUsersBlock.size})"
                                SearchCategory.STUDENTS -> "التلاميذ (${showUsersBlock.size})"
                                else -> "الأشخاص — أساتذة وتلاميذ (${showUsersBlock.size})"
                            }
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SlateText
                            )
                            if (uiState.category == SearchCategory.ALL && showUsersBlock.size > 5) {
                                TextButton(
                                    onClick = {
                                        onSelectCategory(
                                            if (uiState.matchedTeachers.isNotEmpty()) SearchCategory.TEACHERS
                                            else SearchCategory.STUDENTS
                                        )
                                    }
                                ) {
                                    Text("عرض الكل (${showUsersBlock.size})", color = RoyalBlue)
                                }
                            }
                        }
                    }

                    items(displayedUsers, key = { "person_${it.uid}" }) { person ->
                        SearchUserCard(
                            user = person,
                            isFollowing = person.uid in followingIds,
                            isMutual = person.uid in followingIds && person.uid in followerIds,
                            onOpenProfile = {
                                onSubmitQuery(null)
                                onUserClick(person.uid)
                            },
                            onToggleFollow = { onToggleFollow(person.uid) },
                            onDirectMessage = { onDirectMessageUser(person) }
                        )
                    }
                }

                // 2. Rooms & Study Cohort Chats
                if (showRoomsBlock && uiState.totalSpacesCount > 0) {
                    val roomsList = if (uiState.category == SearchCategory.ALL) {
                        uiState.matchedRooms.take(3)
                    } else {
                        uiState.matchedRooms
                    }
                    val cohortsList = if (uiState.category == SearchCategory.ALL) {
                        uiState.matchedCohorts.take(3)
                    } else {
                        uiState.matchedCohorts
                    }

                    item(key = "spaces_section_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "الغرف والدردشات التعليمية (${uiState.totalSpacesCount})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SlateText
                            )
                            if (uiState.category == SearchCategory.ALL && uiState.totalSpacesCount > 4) {
                                TextButton(onClick = { onSelectCategory(SearchCategory.ROOMS) }) {
                                    Text("عرض الكل", color = RoyalBlue)
                                }
                            }
                        }
                    }

                    items(roomsList, key = { "room_${it.id}" }) { room ->
                        SearchRoomCard(
                            room = room,
                            isMember = currentUser.uid in room.memberIds,
                            onClick = {
                                onSubmitQuery(null)
                                onOpenRoom(room.id)
                            },
                            onJoinClick = { onJoinPublicRoom(room) }
                        )
                    }

                    items(cohortsList, key = { "cohort_${it.id}" }) { cohort ->
                        SearchCohortCard(
                            cohort = cohort,
                            onClick = {
                                onSubmitQuery(null)
                                onOpenCohortChat(cohort.id)
                            }
                        )
                    }
                }

                // 3. Posts
                if (showPostsBlock && uiState.matchedPosts.isNotEmpty()) {
                    val displayedPosts = if (uiState.category == SearchCategory.ALL) {
                        uiState.matchedPosts.take(25)
                    } else {
                        uiState.matchedPosts
                    }

                    item(key = "posts_section_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "المنشورات (${uiState.matchedPosts.size})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SlateText
                            )
                            if (uiState.category == SearchCategory.ALL && uiState.matchedPosts.size > 25) {
                                TextButton(onClick = { onSelectCategory(SearchCategory.POSTS) }) {
                                    Text("عرض الكل (${uiState.matchedPosts.size})", color = RoyalBlue)
                                }
                            }
                        }
                    }

                    items(displayedPosts, key = { "post_${it.id}" }) { post ->
                        PostCard(
                            post = post,
                            currentUserId = currentUser.uid,
                            isLiked = post.id in likedPostIds,
                            isBookmarked = post.id in bookmarkedPostIds,
                            onAuthorClick = { uid ->
                                onSubmitQuery(null)
                                onUserClick(uid)
                            },
                            onLikeClick = { onLikePost(post) },
                            onCommentClick = { onCommentPost(post) },
                            onBookmarkClick = { onBookmarkPost(post.id) },
                            onReportClick = { onReportPost(post) },
                            onDeleteClick = { onDeletePost(post.id) },
                            onEditClick = { onEditPost(post) },
                            onReportImageClick = { onReportPostImage(post) },
                            firestoreDb = firestoreDb,
                            onOpenVideoInReels = onOpenVideoInReels,
                            onShowLikersClick = { onShowLikersClick(post) },
                            onVotePoll = { idx -> onVotePoll(post, idx) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchUserCard(
    user: UserProfile,
    isFollowing: Boolean,
    isMutual: Boolean,
    onOpenProfile: () -> Unit,
    onToggleFollow: () -> Unit,
    onDirectMessage: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenProfile)
            .testTag("search_user_card_${user.uid}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            UserAvatar(
                fullName = user.fullName,
                isTeacher = user.isTeacherRole,
                size = 46.dp,
                avatarBase64 = user.avatarBase64,
                online = user.isCurrentlyOnline()
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = user.fullName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = SlateText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (user.verifiedTeacher) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "أستاذ موثق",
                            tint = VerifiedGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Text(
                    text = user.subtitleLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (user.isTeacherRole) EmeraldGreenContainer else RoyalBlueContainer
                    ) {
                        Text(
                            text = if (user.isTeacherRole) "أستاذ" else "تلميذ",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (user.isTeacherRole) EmeraldGreen else RoyalBlue,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "#${user.shortId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlate
                    )
                    if (user.followersCount > 0) {
                        Text(
                            text = "• ${user.followersCount} متابع",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlate
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isMutual) {
                    IconButton(
                        onClick = onDirectMessage,
                        modifier = Modifier.testTag("search_dm_${user.uid}")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "مراسلة",
                            tint = EmeraldGreen
                        )
                    }
                }

                if (isFollowing) {
                    OutlinedButton(
                        onClick = onToggleFollow,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("search_follow_${user.uid}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("متابَع", style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    Button(
                        onClick = onToggleFollow,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        modifier = Modifier.testTag("search_follow_${user.uid}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PersonAdd,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("متابعة", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchRoomCard(
    room: PrivateRoom,
    isMember: Boolean,
    onClick: () -> Unit,
    onJoinClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("search_room_${room.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (room.publicRoom) RoyalBlueContainer else EmeraldGreenContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (room.publicRoom) Icons.Filled.Public else Icons.Filled.Lock,
                    contentDescription = null,
                    tint = if (room.publicRoom) RoyalBlue else EmeraldGreen
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = room.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = SlateText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (room.publicRoom) RoyalBlueContainer else EmeraldGreenContainer
                    ) {
                        Text(
                            text = if (room.publicRoom) "عامة" else "خاصة",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (room.publicRoom) RoyalBlue else EmeraldGreen,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (room.broadcastOnly) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = VerifiedGoldContainer
                        ) {
                            Text(
                                text = "قناة بث",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF92400E),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${room.subject} • الأستاذ ${room.teacherName} • ${room.memberIds.size} عضو",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isMember) {
                OutlinedButton(
                    onClick = onClick,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("search_room_open_${room.id}")
                ) {
                    Text("فتح", style = MaterialTheme.typography.labelMedium, color = EmeraldGreen)
                }
            } else if (room.publicRoom) {
                Button(
                    onClick = onJoinClick,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                    modifier = Modifier.testTag("search_room_join_${room.id}")
                ) {
                    Text("انضمام", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun SearchCohortCard(
    cohort: CohortOption,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("search_cohort_${cohort.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(RoyalBlueContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = null,
                    tint = RoyalBlue
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "دردشة ${cohort.labelAr}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SlateText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Forum,
                        contentDescription = null,
                        tint = MutedSlate,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "انضم إلى النقاش الجماعي لهذا القسم",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate
                    )
                }
            }
        }
    }
}

@Composable
private fun LeaderboardUserCard(
    rank: Int,
    user: UserProfile,
    isCurrentUser: Boolean,
    onClick: () -> Unit
) {
    val rankColor = when (rank) {
        1 -> VerifiedGold
        2 -> Color(0xFF94A3B8)
        3 -> Color(0xFFB45309)
        else -> RoyalBlue
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("leaderboard_user_${user.uid}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentUser) RoyalBlueContainer.copy(alpha = 0.45f) else CardWhite
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = rankColor.copy(alpha = 0.16f),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "#$rank",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = rankColor
                    )
                }
            }
            UserAvatar(
                fullName = user.fullName,
                isTeacher = user.isTeacherRole,
                size = 44.dp,
                avatarBase64 = user.avatarBase64,
                online = user.isCurrentlyOnline()
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = user.fullName.ifBlank { "عضو MIMO DZ" },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = SlateText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (user.verifiedTeacher) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "أستاذ موثق",
                            tint = VerifiedGold,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Text(
                    text = user.subtitleLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = EmeraldGreenContainer
            ) {
                Text(
                    text = "${user.studyPoints} نقطة",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = EmeraldGreen,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

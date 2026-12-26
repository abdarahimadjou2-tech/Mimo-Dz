package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AdPlacement
import com.example.model.AdSettings
import com.example.model.AdminRoleRecord
import com.example.model.Announcement
import com.example.model.AnnouncementPriority
import com.example.model.ChallengeRoom
import com.example.model.Course
import com.example.model.CourseEnrollment
import com.example.model.CourseEnrollmentStatus
import com.example.model.DailyVisitRecord
import com.example.model.ModerationConfig
import com.example.model.ModerationContentType
import com.example.model.ModerationLogEntry
import com.example.model.ModerationQueueItem
import com.example.model.ModerationQueueStatus
import com.example.model.Post
import com.example.model.PrivateRoom
import com.example.model.Report
import com.example.model.ReportStatus
import com.example.model.ReportTargetType
import com.example.model.SponsoredAd
import com.example.model.SupervisorActivityLog
import com.example.model.TargetAudience
import com.example.model.UiState
import com.example.model.UploadedImageRecord
import com.example.model.UserProfile
import com.example.model.UserWarningStatus
import com.example.ui.components.FullscreenImageViewerDialog
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SlateText
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedGoldContainer
import com.example.ui.theme.formatTimestampAr
import com.example.util.rememberAsyncBase64Bitmap

private enum class AdminTabKind {
    REPORTS,
    COURSES,
    CONTROL,
    DAILY_VISITS,
    SUPERVISORS,
    ANNOUNCEMENTS,
    ADS,
    MODERATION,
    IMAGES
}

private data class AdminTabItem(
    val kind: AdminTabKind,
    val label: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    isAdmin: Boolean,
    isSuperAdmin: Boolean = false,
    currentUid: String,
    adminDisplayName: String = "إدارة MIMO DZ",
    reportsState: UiState<List<Report>>,
    usersState: UiState<List<UserProfile>> = UiState.Loading,
    postsState: UiState<List<Post>> = UiState.Loading,
    roomsState: UiState<List<PrivateRoom>> = UiState.Loading,
    announcementsState: UiState<List<Announcement>> = UiState.Loading,
    adsState: UiState<List<SponsoredAd>> = UiState.Loading,
    adSettings: AdSettings = AdSettings(),
    isSubmitting: Boolean = false,
    adminMessage: String? = null,
    onClearMessage: () -> Unit = {},
    onBack: () -> Unit,
    onResolveAndDelete: (Report) -> Unit,
    onDismissReport: (String) -> Unit,
    onSuspendUser: (String, Boolean) -> Unit,
    onVerifyTeacher: (String, Boolean) -> Unit = { _, _ -> },
    onDeleteUser: (UserProfile) -> Unit = {},
    onDeletePost: (String) -> Unit = {},
    onDeleteRoom: (String) -> Unit = {},
    onSendAnnouncement: (
        senderName: String,
        title: String,
        message: String,
        priority: AnnouncementPriority,
        targetAudience: TargetAudience,
        targetWilayaCode: Int,
        targetCohortKey: String,
        onSuccess: () -> Unit
    ) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onDeleteAnnouncement: (String) -> Unit = {},
    onCreateAd: (
        title: String,
        description: String,
        advertiserName: String,
        ctaText: String,
        targetUrl: String,
        imageBase64: String,
        placement: AdPlacement,
        targetAudience: TargetAudience,
        targetWilayaCode: Int,
        targetCohortKey: String,
        onSuccess: () -> Unit
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _ -> },
    onToggleAdActive: (String, Boolean) -> Unit = { _, _ -> },
    onDeleteAd: (String) -> Unit = {},
    onSaveAdSettings: (AdSettings) -> Unit = {},
    moderationLogsState: UiState<List<ModerationLogEntry>> = UiState.Success(emptyList()),
    moderationQueueState: UiState<List<ModerationQueueItem>> = UiState.Success(emptyList()),
    userWarningsState: UiState<List<UserWarningStatus>> = UiState.Success(emptyList()),
    moderationConfig: ModerationConfig = ModerationConfig(),
    onApproveQueueItem: (ModerationQueueItem) -> Unit = {},
    onRejectAndDeleteQueueItem: (String) -> Unit = {},
    onLiftPenaltyAndApproveAppeal: (uid: String, resetStrikes: Boolean) -> Unit = { _, _ -> },
    onRejectAppeal: (uid: String) -> Unit = {},
    onSaveModerationConfig: (ModerationConfig) -> Unit = {},
    uploadedImagesState: UiState<List<UploadedImageRecord>> = UiState.Success(emptyList()),
    onDeleteUploadedImage: (UploadedImageRecord) -> Unit = {},
    supervisorsState: UiState<List<AdminRoleRecord>> = UiState.Success(emptyList()),
    supervisorLogsState: UiState<List<SupervisorActivityLog>> = UiState.Success(emptyList()),
    onToggleSupervisor: (UserProfile, Boolean) -> Unit = { _, _ -> },
    onSeedCommunity: () -> Unit = {},
    aiTestState: UiState<String>? = null,
    onRunAiModerationTest: (String) -> Unit = {},
    onClearAiTestResult: () -> Unit = {},
    challengeRoomsState: UiState<List<ChallengeRoom>> = UiState.Success(emptyList()),
    dailyVisitsState: UiState<List<DailyVisitRecord>> = UiState.Loading,
    selectedVisitDateKey: String = "",
    onSelectVisitDateKey: (String) -> Unit = {},
    onDeleteChallengeRoom: (ChallengeRoom) -> Unit = {},
    onOpenCohortChat: (String) -> Unit = {},
    onOpenTeacherGroup: (String, String) -> Unit = { _, _ -> },
    onOpenRoom: (String) -> Unit = {},
    onOpenChallengeRoom: (String) -> Unit = {},
    onActiveTabChanged: (String) -> Unit = {},
    // Courses management props
    coursesState: UiState<List<Course>> = UiState.Success(emptyList()),
    courseEnrollmentsState: UiState<List<CourseEnrollment>> = UiState.Success(emptyList()),
    coursesBusy: Boolean = false,
    onCreateCourse: (Course, onDone: () -> Unit) -> Unit = { _, _ -> },
    onUpdateCourse: (Course, onDone: () -> Unit) -> Unit = { _, _ -> },
    onToggleCourseOpen: (Course) -> Unit = {},
    onDeleteCourse: (String) -> Unit = {},
    onWatchCourseEnrollments: (String) -> Unit = {},
    onStopWatchingCourseEnrollments: () -> Unit = {},
    onUpdateCourseEnrollmentStatus: (String, String, CourseEnrollmentStatus) -> Unit = { _, _, _ -> }
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableIntStateOf(0) }

    val activeSupervisors = remember(supervisorsState) {
        (supervisorsState as? UiState.Success)?.data.orEmpty().filter { it.active }
    }
    val supervisorUids = remember(activeSupervisors) {
        activeSupervisors.map { it.uid }.toSet()
    }

    val pendingReportsCount = (reportsState as? UiState.Success)?.data?.count {
        it.status == ReportStatus.PENDING.name
    } ?: 0
    val pendingImageReportsCount = (reportsState as? UiState.Success)?.data?.count {
        it.status == ReportStatus.PENDING.name &&
            (it.targetType == ReportTargetType.IMAGE.name || it.imageBase64.isNotBlank())
    } ?: 0
    val pendingQueueImagesCount = (moderationQueueState as? UiState.Success)?.data?.count {
        it.status == ModerationQueueStatus.PENDING.name &&
            (it.contentType == ModerationContentType.IMAGE.name || it.imageBase64.isNotBlank())
    } ?: 0
    val pendingImagesCount = pendingImageReportsCount + pendingQueueImagesCount
    val todayVisitsCount = (dailyVisitsState as? UiState.Success)?.data?.size ?: 0

    val coursesCount = (coursesState as? UiState.Success)?.data?.size ?: 0

    val adminTabs = remember(isSuperAdmin, pendingReportsCount, pendingImagesCount, activeSupervisors.size, todayVisitsCount, coursesCount) {
        buildList {
            add(
                AdminTabItem(
                    AdminTabKind.REPORTS,
                    if (pendingReportsCount > 0) "البلاغات ($pendingReportsCount)" else "البلاغات",
                    Icons.Filled.Flag
                )
            )
            add(
                AdminTabItem(
                    AdminTabKind.COURSES,
                    if (coursesCount > 0) "الدورات ($coursesCount)" else "الدورات",
                    Icons.Filled.School
                )
            )
            add(AdminTabItem(AdminTabKind.CONTROL, "التحكم الشامل", Icons.Filled.ManageAccounts))
            add(
                AdminTabItem(
                    AdminTabKind.DAILY_VISITS,
                    if (todayVisitsCount > 0) "تلاميذ اليوم ($todayVisitsCount)" else "تلاميذ اليوم",
                    Icons.Filled.Today
                )
            )
            if (isSuperAdmin) {
                add(
                    AdminTabItem(
                        AdminTabKind.SUPERVISORS,
                        if (activeSupervisors.isNotEmpty()) "المشرفون (${activeSupervisors.size})" else "المشرفون",
                        Icons.Filled.SupervisorAccount
                    )
                )
                add(AdminTabItem(AdminTabKind.ANNOUNCEMENTS, "الإشعارات", Icons.Filled.NotificationsActive))
                add(AdminTabItem(AdminTabKind.ADS, "الإعلانات", Icons.Filled.Campaign))
            }
            add(AdminTabItem(AdminTabKind.MODERATION, "لوحة الرقابة", Icons.Filled.Security))
            add(
                AdminTabItem(
                    AdminTabKind.IMAGES,
                    if (pendingImagesCount > 0) "الصور ($pendingImagesCount)" else "الصور",
                    Icons.Filled.PhotoLibrary
                )
            )
        }
    }
    val safeSelectedTab = selectedTab.coerceIn(0, (adminTabs.size - 1).coerceAtLeast(0))
    val activeTabKind = adminTabs.getOrNull(safeSelectedTab)?.kind

    LaunchedEffect(activeTabKind) {
        if (activeTabKind != null) {
            onActiveTabChanged(activeTabKind.name)
        }
    }

    LaunchedEffect(adminMessage) {
        if (!adminMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(adminMessage)
            onClearMessage()
        }
    }

    Scaffold(
        containerColor = SurfaceBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = null,
                                tint = EmeraldGreen
                            )
                            Text(
                                text = if (isSuperAdmin) "مركز تحكم الإدارة" else "لوحة إشراف MIMO DZ",
                                style = MaterialTheme.typography.titleLarge,
                                color = SlateText
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = CardWhite)
                )

                if (isAdmin) {
                    ScrollableTabRow(
                        selectedTabIndex = safeSelectedTab,
                        containerColor = CardWhite,
                        contentColor = RoyalBlue,
                        edgePadding = 8.dp
                    ) {
                        adminTabs.forEachIndexed { index, item ->
                            Tab(
                                selected = safeSelectedTab == index,
                                onClick = { selectedTab = index },
                                modifier = Modifier.testTag("admin_tab_$index"),
                                icon = { Icon(item.icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                text = {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (safeSelectedTab == index) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        if (!isAdmin) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Block,
                            contentDescription = null,
                            tint = DangerRed,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "صلاحيات الإدارة مطلوبة",
                            style = MaterialTheme.typography.titleLarge,
                            color = SlateText
                        )
                        Text(
                            text = "هذا الحساب غير مخوّل للدخول إلى لوحة الإدارة. المعرف الخاص بك: $currentUid",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate
                        )
                    }
                }
            }
            return@Scaffold
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (adminTabs[safeSelectedTab].kind) {
                AdminTabKind.REPORTS -> AdminReportsTab(
                    reportsState = reportsState,
                    isSuperAdmin = isSuperAdmin,
                    isSubmitting = isSubmitting,
                    usersCount = (usersState as? UiState.Success)?.data?.size ?: 0,
                    postsCount = (postsState as? UiState.Success)?.data?.size ?: 0,
                    adsCount = (adsState as? UiState.Success)?.data?.count { it.active } ?: 0,
                    onResolveAndDelete = onResolveAndDelete,
                    onDismissReport = onDismissReport,
                    onSuspendUser = { uid -> onSuspendUser(uid, true) },
                    onSeedCommunity = onSeedCommunity
                )

                AdminTabKind.COURSES -> AdminCoursesTab(
                    coursesState = coursesState,
                    enrollmentsState = courseEnrollmentsState,
                    isSubmitting = coursesBusy || isSubmitting,
                    onCreateCourse = onCreateCourse,
                    onUpdateCourse = onUpdateCourse,
                    onToggleCourseOpen = onToggleCourseOpen,
                    onDeleteCourse = onDeleteCourse,
                    onWatchEnrollments = onWatchCourseEnrollments,
                    onStopWatchingEnrollments = onStopWatchingCourseEnrollments,
                    onUpdateEnrollmentStatus = onUpdateCourseEnrollmentStatus
                )

                AdminTabKind.CONTROL -> AdminControlUsersPostsRoomsTab(
                    currentUid = currentUid,
                    isSuperAdmin = isSuperAdmin,
                    supervisorUids = supervisorUids,
                    usersState = usersState,
                    postsState = postsState,
                    roomsState = roomsState,
                    challengeRoomsState = challengeRoomsState,
                    onSuspendUser = onSuspendUser,
                    onVerifyTeacher = onVerifyTeacher,
                    onDeleteUser = onDeleteUser,
                    onDeletePost = onDeletePost,
                    onDeleteRoom = onDeleteRoom,
                    onDeleteChallengeRoom = onDeleteChallengeRoom,
                    onOpenCohortChat = onOpenCohortChat,
                    onOpenTeacherGroup = onOpenTeacherGroup,
                    onOpenRoom = onOpenRoom,
                    onOpenChallengeRoom = onOpenChallengeRoom,
                    onToggleSupervisor = onToggleSupervisor
                )

                AdminTabKind.DAILY_VISITS -> AdminDailyVisitsTab(
                    visitsState = dailyVisitsState,
                    selectedDateKey = selectedVisitDateKey,
                    onSelectDateKey = onSelectVisitDateKey
                )

                AdminTabKind.SUPERVISORS -> AdminSupervisorsTab(
                    currentUid = currentUid,
                    supervisorsState = supervisorsState,
                    allUsersState = usersState,
                    logsState = supervisorLogsState,
                    isSubmitting = isSubmitting,
                    onToggleSupervisor = onToggleSupervisor
                )

                AdminTabKind.ANNOUNCEMENTS -> AdminAnnouncementsTab(
                    senderName = adminDisplayName,
                    announcementsState = announcementsState,
                    isSubmitting = isSubmitting,
                    onSendAnnouncement = onSendAnnouncement,
                    onDeleteAnnouncement = onDeleteAnnouncement
                )

                AdminTabKind.ADS -> AdminSponsoredAdsTab(
                    adsState = adsState,
                    adSettings = adSettings,
                    isSubmitting = isSubmitting,
                    onCreateAd = onCreateAd,
                    onToggleAdActive = onToggleAdActive,
                    onDeleteAd = onDeleteAd,
                    onSaveAdSettings = onSaveAdSettings
                )

                AdminTabKind.MODERATION -> AdminModerationTab(
                    logsState = moderationLogsState,
                    queueState = moderationQueueState,
                    warningsState = userWarningsState,
                    moderationConfig = moderationConfig,
                    isSubmitting = isSubmitting,
                    onApproveQueueItem = onApproveQueueItem,
                    onRejectAndDeleteQueueItem = onRejectAndDeleteQueueItem,
                    onLiftPenaltyAndApproveAppeal = onLiftPenaltyAndApproveAppeal,
                    onRejectAppeal = onRejectAppeal,
                    onSuspendUser = onSuspendUser,
                    onSaveModerationConfig = onSaveModerationConfig,
                    aiTestState = aiTestState,
                    onRunAiModerationTest = onRunAiModerationTest,
                    onClearAiTestResult = onClearAiTestResult
                )

                AdminTabKind.IMAGES -> AdminImagesTab(
                    uploadedImagesState = uploadedImagesState,
                    reportsState = reportsState,
                    queueState = moderationQueueState,
                    onDeleteUploadedImage = onDeleteUploadedImage,
                    onResolveAndDeleteReport = onResolveAndDelete,
                    onDismissReport = onDismissReport,
                    onApproveQueueItem = onApproveQueueItem,
                    onRejectAndDeleteQueueItem = onRejectAndDeleteQueueItem,
                    onSuspendUser = { uid -> onSuspendUser(uid, true) }
                )
            }
        }
    }
}

@Composable
private fun AdminReportsTab(
    reportsState: UiState<List<Report>>,
    isSuperAdmin: Boolean,
    isSubmitting: Boolean,
    usersCount: Int,
    postsCount: Int,
    adsCount: Int,
    onResolveAndDelete: (Report) -> Unit,
    onDismissReport: (String) -> Unit,
    onSuspendUser: (String) -> Unit,
    onSeedCommunity: () -> Unit
) {
    when (reportsState) {
        is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RoyalBlue)
            }
        }

        is UiState.Error -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(reportsState.message, color = DangerRed, modifier = Modifier.padding(16.dp))
            }
        }

        is UiState.Success -> {
            val reports = reportsState.data
            val pendingCount = reports.count { it.status == ReportStatus.PENDING.name }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AdminStatCard(
                            title = "بلاغات معلّقة",
                            value = pendingCount.toString(),
                            color = DangerRed,
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatCard(
                            title = "المستخدمون",
                            value = usersCount.toString(),
                            color = RoyalBlue,
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatCard(
                            title = "المنشورات",
                            value = postsCount.toString(),
                            color = EmeraldGreen,
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatCard(
                            title = "إعلانات نشطة",
                            value = adsCount.toString(),
                            color = VerifiedGold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (isSuperAdmin) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = CardWhite)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = RoyalBlue
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "المحتوى والمحادثات الجزائرية التفاعلية",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = SlateText
                                    )
                                    Text(
                                        text = "تغطي 18 شعبة ومستوى + 22 مجموعة أساتذة + 58 ولاية بالدارجة",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSlate
                                    )
                                }
                                OutlinedButton(
                                    onClick = onSeedCommunity,
                                    enabled = !isSubmitting,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.testTag("admin_seed_community_button")
                                ) {
                                    Text(
                                        text = if (isSubmitting) "جاري..." else "تحديث المحتوى",
                                        color = RoyalBlue,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                if (reports.isEmpty()) {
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
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldGreen,
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = "لا توجد بلاغات حالياً",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SlateText
                                )
                                Text(
                                    text = "المنصة نظيفة ومراقبة بالكامل.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSlate
                                )
                            }
                        }
                    }
                } else {
                    items(reports, key = { it.id }) { report ->
                        ReportAdminCard(
                            report = report,
                            onResolveAndDelete = { onResolveAndDelete(report) },
                            onDismiss = { onDismissReport(report.id) },
                            onSuspendUser = { onSuspendUser(report.targetAuthorId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStatCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = color
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MutedSlate
            )
        }
    }
}

@Composable
private fun ReportAdminCard(
    report: Report,
    onResolveAndDelete: () -> Unit,
    onDismiss: () -> Unit,
    onSuspendUser: () -> Unit
) {
    val (statusLabel, statusBg, statusFg) = when (report.status) {
        ReportStatus.RESOLVED.name -> Triple("تم الحذف والإغلاق", EmeraldGreenContainer, EmeraldGreen)
        ReportStatus.DISMISSED.name -> Triple("تم التجاهل", InputBackground, MutedSlate)
        else -> Triple("قيد المراجعة", VerifiedGoldContainer, VerifiedGold)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = DangerRedContainer, shape = RoundedCornerShape(16.dp)) {
                    Text(
                        text = report.reason,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = DangerRed,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Surface(color = statusBg, shape = RoundedCornerShape(16.dp)) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "المُبلّغ: ${report.reporterName} • صاحب المحتوى: ${report.targetAuthorName} • ${formatTimestampAr(report.createdAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = MutedSlate
            )

            val reportBmp = rememberAsyncBase64Bitmap(report.imageBase64)
            var showImagePreview by remember { mutableStateOf(false) }

            Surface(
                color = InputBackground,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = report.targetContentPreview,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateText,
                    modifier = Modifier.padding(10.dp)
                )
            }

            if (reportBmp != null) {
                Image(
                    bitmap = reportBmp,
                    contentDescription = "صورة البلاغ من ${report.targetAuthorName}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp, max = 210.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showImagePreview = true }
                        .testTag("report_card_image_${report.id}")
                )
            }

            if (showImagePreview && report.imageBase64.isNotBlank()) {
                FullscreenImageViewerDialog(
                    imageBase64 = report.imageBase64,
                    title = "صورة مُبلغ عنها — ${report.targetAuthorName}",
                    onDismiss = { showImagePreview = false }
                )
            }

            if (report.details.isNotBlank()) {
                Text(
                    text = "ملاحظات: ${report.details}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate
                )
            }

            if (report.status == ReportStatus.PENDING.name) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onResolveAndDelete,
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_delete_reported_${report.id}"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("حذف المحتوى", style = MaterialTheme.typography.labelMedium)
                    }

                    OutlinedButton(
                        onClick = onSuspendUser,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("تعليق الحساب", style = MaterialTheme.typography.labelMedium, color = DangerRed)
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("تجاهل", style = MaterialTheme.typography.labelMedium, color = MutedSlate)
                    }
                }
            }
        }
    }
}

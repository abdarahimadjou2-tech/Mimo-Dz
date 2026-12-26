package com.example.navigation

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.AuthRepository
import com.example.data.ChallengeRepository
import com.example.data.FirestoreRepository
import com.example.data.ModerationRepository
import com.example.data.formatFirestoreUserMessage
import com.example.model.AdPlacement
import com.example.model.AdSettings
import com.example.model.AdminRoleRecord
import com.example.model.Announcement
import com.example.model.AppealStatus
import com.example.model.ChallengeRoom
import com.example.model.DailyVisitRecord
import com.example.model.ModerationConfig
import com.example.model.ModerationLogEntry
import com.example.model.ModerationQueueItem
import com.example.model.Post
import com.example.model.PrivateRoom
import com.example.model.Report
import com.example.model.ReportTargetType
import com.example.model.SponsoredAd
import com.example.model.SupervisorActivityLog
import com.example.model.UiState
import com.example.model.UploadedImageRecord
import com.example.model.UserProfile
import com.example.model.UserWarningStatus
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.data.CourseRepository
import com.example.data.MimoFirestoreProvider
import com.example.data.ModerationNoticeBus
import com.example.model.AlgerianData
import com.example.model.Course
import com.example.model.CourseEnrollment
import com.example.model.NotificationType
import com.example.service.BackgroundNotificationScheduler
import com.example.service.FcmTopicManager
import com.example.service.MediaUploadCoordinator
import com.example.service.VideoPublishRequest
import com.example.ui.components.IncomingChallengeCallOverlay
import com.example.ui.components.SponsoredInterstitialAdDialog
import com.example.ui.components.UserListBottomSheet
import com.example.ui.components.findActivity
import com.example.ui.components.rememberAdMobInterstitialController
import com.example.focus.StudyFocusManager
import com.example.ui.screens.AboutAndPrivacyScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.ChallengeRoomDetailScreen
import com.example.ui.screens.ChatInboxScreen
import com.example.ui.screens.CommentsBottomSheet
import com.example.ui.screens.CreatePostSheet
import com.example.ui.screens.DirectChatScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.GeneralChatScreen
import com.example.ui.screens.GlobalSearchScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MainBottomTab
import com.example.ui.screens.MainScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RoomDetailScreen
import com.example.ui.screens.StudyFocusScreen
import com.example.ui.components.MimoNotebookLoadingScreen
import com.example.ui.screens.TeacherGroupChatScreen
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MimoDzLogo
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ReportModalDialog
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SlateText
import com.example.ui.theme.SurfaceBackground
import com.example.util.AppNotificationHelper
import com.example.util.DeviceIdentityHelper
import com.example.util.NotificationLaunchTarget
import com.example.viewmodel.AdminViewModel
import com.example.viewmodel.ChallengeViewModel
import com.example.viewmodel.CoursesViewModel
import com.example.viewmodel.FeedTab
import com.example.viewmodel.FeedViewModel
import com.example.viewmodel.RoomsChatViewModel
import com.example.viewmodel.SearchViewModel
import com.example.viewmodel.SessionViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

const val ROUTE_MAIN = "main"
const val ROUTE_SEARCH = "global_search"
const val ROUTE_ROOM_DETAIL = "room_detail/{roomId}"
const val ROUTE_CHALLENGE_DETAIL = "challenge_detail/{roomId}"
const val ROUTE_GENERAL_CHAT = "general_chat"
const val ROUTE_TEACHER_GROUP = "teacher_group"
const val ROUTE_CHAT_INBOX = "chat_inbox"
const val ROUTE_DIRECT_CHAT = "direct_chat/{conversationId}"
const val ROUTE_PEER_PROFILE = "peer_profile/{userId}"
const val ROUTE_ADMIN = "admin_dashboard"
const val ROUTE_ABOUT_PRIVACY = "about_privacy/{tab}"
const val ROUTE_STUDY_FOCUS = "study_focus"

private data class PendingReportTarget(
    val targetType: ReportTargetType,
    val targetId: String,
    val parentId: String,
    val targetAuthorId: String,
    val targetAuthorName: String,
    val preview: String,
    val imageBase64: String = ""
)

private sealed interface UserListSheetMode {
    data class Likers(val post: Post) : UserListSheetMode
    data class Followers(val uid: String, val name: String) : UserListSheetMode
    data class Following(val uid: String, val name: String) : UserListSheetMode
}

private sealed interface AdminNavTarget {
    data class Cohort(val cohortId: String) : AdminNavTarget
    data class TeacherGroup(val subject: String, val cycle: String) : AdminNavTarget
    data class Room(val roomId: String) : AdminNavTarget
    data class Challenge(val roomId: String) : AdminNavTarget
}

@Composable
fun AppNavigation(
    pendingNotificationTarget: NotificationLaunchTarget? = null,
    onConsumeNotificationTarget: () -> Unit = {}
) {
    val context = LocalContext.current
    val credentialManagerProvider = remember(context) {
        lazy { CredentialManager.create(context) }
    }
    val scope = rememberCoroutineScope()

    var currentUser by remember {
        mutableStateOf(
            if (AuthRepository.isFirebaseConfigured(context)) Firebase.auth.currentUser else null
        )
    }
    var preferAdminPortal by remember { mutableStateOf(false) }
    var loginAboutTab by remember { mutableStateOf<Int?>(null) }

    DisposableEffect(context) {
        if (!AuthRepository.isFirebaseConfigured(context)) {
            onDispose { }
        } else {
            val listener = FirebaseAuth.AuthStateListener { auth ->
                currentUser = auth.currentUser
                if (auth.currentUser == null) {
                    preferAdminPortal = false
                }
            }
            Firebase.auth.addAuthStateListener(listener)
            onDispose { Firebase.auth.removeAuthStateListener(listener) }
        }
    }

    val user = currentUser
    if (user == null) {
        val aboutTab = loginAboutTab
        if (aboutTab != null) {
            AboutAndPrivacyScreen(
                initialTab = aboutTab,
                isSignedIn = false,
                onBack = { loginAboutTab = null }
            )
        } else {
            LoginScreen(
                onAuthSuccess = { isAdminFlow ->
                    preferAdminPortal = isAdminFlow
                    currentUser = Firebase.auth.currentUser
                },
                onOpenAboutPrivacy = { tab -> loginAboutTab = tab }
            )
        }
    } else {
        key(user.uid) {
            AuthenticatedAppRoot(
                currentUserId = user.uid,
                initialAdminPortal = preferAdminPortal,
                pendingNotificationTarget = pendingNotificationTarget,
                onConsumeNotificationTarget = onConsumeNotificationTarget,
                onSignOut = {
                    BackgroundNotificationScheduler.cancelAll(context.applicationContext)
                    FcmTopicManager.clearSubscriptions(context.applicationContext)
                    scope.launch {
                        AuthRepository.signOut(credentialManagerProvider.value)
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedAppRoot(
    currentUserId: String,
    initialAdminPortal: Boolean,
    pendingNotificationTarget: NotificationLaunchTarget? = null,
    onConsumeNotificationTarget: () -> Unit = {},
    onSignOut: () -> Unit
) {
    val appContext = LocalContext.current.applicationContext
    val resolvedDeviceHash by produceState<String?>(initialValue = null, appContext) {
        value = withContext(Dispatchers.IO) {
            DeviceIdentityHelper.getDeviceHash(appContext)
        }
    }
    val deviceHash = resolvedDeviceHash
    if (deviceHash == null) {
        MimoNotebookLoadingScreen()
        return
    }

    val sessionVm: SessionViewModel = viewModel(
        key = "session_${currentUserId}_$deviceHash",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = MimoFirestoreProvider.get(app)
                val appPrefs = app.getSharedPreferences("mimo_dz_app_prefs", Context.MODE_PRIVATE)
                SessionViewModel(FirestoreRepository(db), db, currentUserId, deviceHash, appPrefs)
            }
        }
    )

    val profileState by sessionVm.userProfileState.collectAsStateWithLifecycle()
    val isAdmin by sessionVm.isAdmin.collectAsStateWithLifecycle()
    val isSuperAdmin by sessionVm.isSuperAdmin.collectAsStateWithLifecycle()
    val onboardingBusy by sessionVm.onboardingBusy.collectAsStateWithLifecycle()
    val sessionMessage by sessionVm.actionMessage.collectAsStateWithLifecycle()
    val myWarningStatus by sessionVm.myWarningStatus.collectAsStateWithLifecycle()
    val deviceLockBlocked by sessionVm.deviceLockBlocked.collectAsStateWithLifecycle()

    var showDirectAdminPortal by remember(initialAdminPortal) { mutableStateOf(initialAdminPortal) }
    var pendingAdminNavTarget by remember { mutableStateOf<AdminNavTarget?>(null) }

    if (showDirectAdminPortal && isAdmin) {
        val adminVm: AdminViewModel = viewModel(
            key = "admin_direct_${currentUserId}_$isSuperAdmin",
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY])
                    val db = MimoFirestoreProvider.get(app)
                    AdminViewModel(FirestoreRepository(db), isSuperAdmin)
                }
            }
        )
        val directCoursesVm: CoursesViewModel = viewModel(
            key = "courses_direct_${currentUserId}_$isSuperAdmin",
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY])
                    val db = MimoFirestoreProvider.get(app)
                    CoursesViewModel(CourseRepository(db))
                }
            }
        )
        val directProfileObj = (profileState as? UiState.Success)?.data ?: UserProfile(uid = currentUserId, role = "TEACHER")
        LaunchedEffect(currentUserId, isAdmin) {
            directCoursesVm.start(directProfileObj, isAdmin = true)
        }
        val directCoursesState by directCoursesVm.coursesState.collectAsStateWithLifecycle()
        val directEnrollmentsState by directCoursesVm.enrollmentsState.collectAsStateWithLifecycle()
        val directCoursesBusy by directCoursesVm.busy.collectAsStateWithLifecycle()
        val directCoursesMsg by directCoursesVm.message.collectAsStateWithLifecycle()
        LaunchedEffect(directCoursesMsg) {
            if (!directCoursesMsg.isNullOrBlank()) {
                android.widget.Toast.makeText(appContext, directCoursesMsg, android.widget.Toast.LENGTH_SHORT).show()
                directCoursesVm.clearMessage()
            }
        }
        val directDisplayName = (profileState as? UiState.Success)?.data?.fullName?.takeIf { it.isNotBlank() }
            ?: if (isSuperAdmin) "إدارة MIMO DZ" else "مشرف MIMO DZ"
        LaunchedEffect(directDisplayName) {
            adminVm.updateActorDisplayName(directDisplayName)
        }
        var activeDirectAdminTab by remember { mutableStateOf("REPORTS") }
        val reportsState by if (activeDirectAdminTab == "REPORTS" || activeDirectAdminTab == "IMAGES") {
            adminVm.reportsState.collectAsStateWithLifecycle()
        } else {
            remember { mutableStateOf<UiState<List<Report>>>(UiState.Success(emptyList())) }
        }
        val usersState by if (activeDirectAdminTab == "CONTROL" || activeDirectAdminTab == "SUPERVISORS") {
            adminVm.allUsersState.collectAsStateWithLifecycle()
        } else {
            remember { mutableStateOf<UiState<List<UserProfile>>>(UiState.Success(emptyList())) }
        }
        val postsState by if (activeDirectAdminTab == "CONTROL") {
            adminVm.allPostsState.collectAsStateWithLifecycle()
        } else {
            remember { mutableStateOf<UiState<List<Post>>>(UiState.Success(emptyList())) }
        }
        val roomsState by if (activeDirectAdminTab == "CONTROL") {
            adminVm.allRoomsState.collectAsStateWithLifecycle()
        } else {
            remember { mutableStateOf<UiState<List<PrivateRoom>>>(UiState.Success(emptyList())) }
        }
        val challengeRoomsState by if (activeDirectAdminTab == "CONTROL") {
            adminVm.allChallengeRoomsState.collectAsStateWithLifecycle()
        } else {
            remember { mutableStateOf<UiState<List<ChallengeRoom>>>(UiState.Success(emptyList())) }
        }
        val dailyVisitsState by if (activeDirectAdminTab == "DAILY_VISITS") {
            adminVm.dailyVisitsState.collectAsStateWithLifecycle()
        } else {
            remember { mutableStateOf<UiState<List<DailyVisitRecord>>>(UiState.Success(emptyList())) }
        }
        val selectedVisitDateKey by adminVm.selectedVisitDateKey.collectAsStateWithLifecycle()
        val announcementsState by if (activeDirectAdminTab == "ANNOUNCEMENTS") {
            adminVm.announcementsState.collectAsStateWithLifecycle()
        } else {
            remember { mutableStateOf<UiState<List<Announcement>>>(UiState.Success(emptyList())) }
        }
        val adsState by if (activeDirectAdminTab == "ADS") {
            adminVm.adsState.collectAsStateWithLifecycle()
        } else {
            remember { mutableStateOf<UiState<List<SponsoredAd>>>(UiState.Success(emptyList())) }
        }
        val adSettings by if (activeDirectAdminTab == "ADS") {
            adminVm.adSettingsState.collectAsStateWithLifecycle()
        } else {
            remember { mutableStateOf(AdSettings()) }
        }
        val moderationLogsState by if (activeDirectAdminTab == "MODERATION") {
            adminVm.moderationLogsState.collectAsStateWithLifecycle()
        } else {
            remember { mutableStateOf<UiState<List<ModerationLogEntry>>>(UiState.Success(emptyList())) }
        }
        val moderationQueueState by if (activeDirectAdminTab == "MODERATION" || activeDirectAdminTab == "IMAGES") {
            adminVm.moderationQueueState.collectAsStateWithLifecycle()
        } else {
            remember { mutableStateOf<UiState<List<ModerationQueueItem>>>(UiState.Success(emptyList())) }
        }
        val userWarningsState by if (activeDirectAdminTab == "MODERATION") {
            adminVm.userWarningsState.collectAsStateWithLifecycle()
        } else {
            remember { mutableStateOf<UiState<List<UserWarningStatus>>>(UiState.Success(emptyList())) }
        }
        val moderationConfig by if (activeDirectAdminTab == "MODERATION") {
            adminVm.moderationConfigState.collectAsStateWithLifecycle()
        } else {
            remember { mutableStateOf(ModerationConfig()) }
        }
        val uploadedImagesState by if (activeDirectAdminTab == "IMAGES") {
            adminVm.uploadedImagesState.collectAsStateWithLifecycle()
        } else {
            remember { mutableStateOf<UiState<List<UploadedImageRecord>>>(UiState.Success(emptyList())) }
        }
        val supervisorsState by if (activeDirectAdminTab == "SUPERVISORS" || activeDirectAdminTab == "CONTROL") {
            adminVm.supervisorsState.collectAsStateWithLifecycle()
        } else {
            remember { mutableStateOf<UiState<List<AdminRoleRecord>>>(UiState.Success(emptyList())) }
        }
        val supervisorLogsState by if (activeDirectAdminTab == "SUPERVISORS") {
            adminVm.supervisorLogsState.collectAsStateWithLifecycle()
        } else {
            remember { mutableStateOf<UiState<List<SupervisorActivityLog>>>(UiState.Success(emptyList())) }
        }
        val isSubmitting by adminVm.isSubmitting.collectAsStateWithLifecycle()
        val adminMsg by adminVm.adminMessage.collectAsStateWithLifecycle()
        val aiTestState by adminVm.aiTestState.collectAsStateWithLifecycle()
        val navigateFromDirectAdmin: (AdminNavTarget) -> Unit = { target ->
            val loadedProfile = (profileState as? UiState.Success)?.data
            if (loadedProfile != null && !loadedProfile.suspended) {
                pendingAdminNavTarget = target
                showDirectAdminPortal = false
            } else {
                android.widget.Toast.makeText(
                    appContext,
                    "يرجى إكمال بيانات الحساب للدخول إلى شاشات المراقبة التفاعلية",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }
        BackHandler { showDirectAdminPortal = false }
        AdminDashboardScreen(
            isAdmin = isAdmin,
            isSuperAdmin = isSuperAdmin,
            currentUid = currentUserId,
            adminDisplayName = directDisplayName,
            reportsState = reportsState,
            usersState = usersState,
            postsState = postsState,
            roomsState = roomsState,
            announcementsState = announcementsState,
            adsState = adsState,
            adSettings = adSettings,
            isSubmitting = isSubmitting,
            adminMessage = adminMsg,
            onClearMessage = { adminVm.clearMessage() },
            onBack = { showDirectAdminPortal = false },
            onResolveAndDelete = { adminVm.resolveAndDelete(it) },
            onDismissReport = { adminVm.dismissReport(it) },
            onSuspendUser = { uid, suspend -> adminVm.suspendUser(uid, suspend) },
            onVerifyTeacher = { uid, verified -> adminVm.verifyTeacher(uid, verified) },
            onDeleteUser = { adminVm.deleteUser(it) },
            onDeletePost = { adminVm.deletePost(it) },
            onDeleteRoom = { adminVm.deleteRoom(it) },
            onSendAnnouncement = { sender, title, msg, prio, aud, wilaya, cohort, onDone ->
                adminVm.sendAnnouncement(sender, title, msg, prio, aud, wilaya, cohort, onDone)
            },
            onDeleteAnnouncement = { adminVm.deleteAnnouncement(it) },
            onCreateAd = { title, desc, adv, cta, url, img, place, aud, wilaya, cohort, onDone ->
                adminVm.createSponsoredAd(title, desc, adv, cta, url, img, place, aud, wilaya, cohort, onDone)
            },
            onToggleAdActive = { id, active -> adminVm.toggleAdActive(id, active) },
            onDeleteAd = { adminVm.deleteAd(it) },
            onSaveAdSettings = { adminVm.saveAdSettings(it) },
            moderationLogsState = moderationLogsState,
            moderationQueueState = moderationQueueState,
            userWarningsState = userWarningsState,
            moderationConfig = moderationConfig,
            onApproveQueueItem = { adminVm.approveModerationQueueItem(it) },
            onRejectAndDeleteQueueItem = { adminVm.rejectAndDeleteQueueItem(it) },
            onLiftPenaltyAndApproveAppeal = { uid, reset -> adminVm.liftUserPenaltyAndApproveAppeal(uid, reset) },
            onRejectAppeal = { adminVm.rejectUserAppeal(it) },
            onSaveModerationConfig = { adminVm.saveModerationConfig(it) },
            uploadedImagesState = uploadedImagesState,
            onDeleteUploadedImage = { adminVm.deleteUploadedImage(it) },
            supervisorsState = supervisorsState,
            supervisorLogsState = supervisorLogsState,
            onToggleSupervisor = { targetUser, enable -> adminVm.setSupervisorStatus(targetUser, enable) },
            onSeedCommunity = { adminVm.seedCommunityContent() },
            aiTestState = aiTestState,
            onRunAiModerationTest = { adminVm.runAiModerationTest(it) },
            onClearAiTestResult = { adminVm.clearAiTestResult() },
            challengeRoomsState = challengeRoomsState,
            dailyVisitsState = dailyVisitsState,
            selectedVisitDateKey = selectedVisitDateKey,
            onSelectVisitDateKey = { adminVm.selectVisitDateKey(it) },
            onDeleteChallengeRoom = { adminVm.deleteChallengeRoom(it) },
            onOpenCohortChat = { cohortId -> navigateFromDirectAdmin(AdminNavTarget.Cohort(cohortId)) },
            onOpenTeacherGroup = { subject, cycle -> navigateFromDirectAdmin(AdminNavTarget.TeacherGroup(subject, cycle)) },
            onOpenRoom = { roomId -> navigateFromDirectAdmin(AdminNavTarget.Room(roomId)) },
            onOpenChallengeRoom = { roomId -> navigateFromDirectAdmin(AdminNavTarget.Challenge(roomId)) },
            onActiveTabChanged = { activeDirectAdminTab = it },
            coursesState = directCoursesState,
            courseEnrollmentsState = directEnrollmentsState,
            coursesBusy = directCoursesBusy,
            onCreateCourse = { course, onDone -> directCoursesVm.createCourse(course, currentUserId, onDone) },
            onUpdateCourse = { course, onDone -> directCoursesVm.updateCourse(course, onDone) },
            onToggleCourseOpen = { course -> directCoursesVm.toggleCourseOpen(course) },
            onDeleteCourse = { id -> directCoursesVm.deleteCourse(id) },
            onWatchCourseEnrollments = { id -> directCoursesVm.watchCourseEnrollments(id) },
            onStopWatchingCourseEnrollments = { directCoursesVm.stopWatchingEnrollments() },
            onUpdateCourseEnrollmentStatus = { cid, uid, status -> directCoursesVm.updateEnrollmentStatus(cid, uid, status) }
        )
        return
    }

    when (val state = profileState) {
        is UiState.Loading -> {
            MimoNotebookLoadingScreen(headline = "نجيبو حسابك...")
        }

        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SurfaceBackground)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = state.message,
                            color = DangerRed,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                        Button(onClick = { sessionVm.refreshSessionData(force = true) }) {
                            Text("إعادة المحاولة")
                        }
                        TextButton(onClick = onSignOut) {
                            Text("العودة لتسجيل الدخول")
                        }
                    }
                }
            }
        }

        is UiState.Success -> {
            val userProfile = state.data
            if (userProfile == null) {
                if (initialAdminPortal && !isAdmin) {
                    AdminAccessDeniedNotice(currentUserId = currentUserId, onBackToOnboarding = { showDirectAdminPortal = false }, onSignOut = onSignOut)
                } else {
                    OnboardingScreen(
                        isBusy = onboardingBusy,
                        errorMessage = sessionMessage,
                        isDeviceBlockedByAnotherAccount = deviceLockBlocked,
                        onComplete = { first, last, role, wilayaCode, wilayaName, level, stream, cycle, subject, cohortKey ->
                            sessionVm.completeOnboarding(
                                first, last, role, wilayaCode, wilayaName,
                                level, stream, cycle, subject, cohortKey
                            )
                        },
                        onSignOut = onSignOut
                    )
                }
            } else if (userProfile.suspended) {
                var appealInput by remember { mutableStateOf("") }
                var appealSentLocally by remember { mutableStateOf(false) }
                val currentAppealStatus = myWarningStatus?.appealStatus ?: AppealStatus.NONE.name
                val lastReason = myWarningStatus?.lastViolationReason.orEmpty()
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SurfaceBackground)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(24.dp)
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Filled.Block, contentDescription = null, tint = DangerRed)
                            Text("تم تعليق هذا الحساب", style = MaterialTheme.typography.titleLarge, color = DangerRed)
                            Text(
                                "تم تعليق حسابك بسبب مخالفات متكررة أو خطيرة لقواعد المجتمع. يمكنك تقديم اعتراض ليراجعه المشرف.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate
                            )
                            if (lastReason.isNotBlank()) {
                                Text(
                                    "سبب آخر مخالفة: $lastReason",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DangerRed
                                )
                            }
                            if (currentAppealStatus == AppealStatus.PENDING.name || appealSentLocally) {
                                Text(
                                    "اعتراضك قيد المراجعة من طرف الإدارة حالياً.",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RoyalBlue
                                )
                            } else {
                                if (currentAppealStatus == AppealStatus.REJECTED.name) {
                                    Text(
                                        "تم رفض الاعتراض السابق. يمكنك إرسال توضيح إضافي.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DangerRed
                                    )
                                }
                                OutlinedTextField(
                                    value = appealInput,
                                    onValueChange = { if (it.length <= 600) appealInput = it },
                                    label = { Text("سبب الاعتراض / التوضيح") },
                                    minLines = 3,
                                    maxLines = 5,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("appeal_input")
                                )
                                Button(
                                    onClick = {
                                        if (appealInput.isNotBlank()) {
                                            sessionVm.submitModerationAppeal(appealInput) {
                                                appealSentLocally = true
                                                appealInput = ""
                                            }
                                        }
                                    },
                                    enabled = appealInput.isNotBlank(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("submit_appeal_button")
                                ) {
                                    Text("إرسال اعتراض للإدارة")
                                }
                            }
                            if (!sessionMessage.isNullOrBlank()) {
                                Text(
                                    sessionMessage!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RoyalBlue
                                )
                            }
                            TextButton(onClick = onSignOut) { Text("تسجيل الخروج") }
                        }
                    }
                }
            } else {
                MainNavHost(
                    currentUser = userProfile,
                    isAdmin = isAdmin,
                    isSuperAdmin = isSuperAdmin,
                    sessionVm = sessionVm,
                    pendingAdminNavTarget = pendingAdminNavTarget,
                    onConsumeAdminNavTarget = { pendingAdminNavTarget = null },
                    pendingNotificationTarget = pendingNotificationTarget,
                    onConsumeNotificationTarget = onConsumeNotificationTarget,
                    onSignOut = onSignOut
                )
            }
        }
    }
}

@Composable
private fun AdminAccessDeniedNotice(
    currentUserId: String,
    onBackToOnboarding: () -> Unit,
    onSignOut: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Filled.Block, contentDescription = null, tint = DangerRed)
                Text("حساب غير مخوّل للإدارة", style = MaterialTheme.typography.titleLarge, color = SlateText)
                Text(
                    "هذا الحساب ليس ضمن قائمة الإدارة المعتمدة. المعرف: $currentUserId",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate
                )
                Button(onClick = onSignOut) { Text("تجربة حساب آخر") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainNavHost(
    currentUser: UserProfile,
    isAdmin: Boolean,
    isSuperAdmin: Boolean = false,
    sessionVm: SessionViewModel,
    pendingAdminNavTarget: AdminNavTarget? = null,
    onConsumeAdminNavTarget: () -> Unit = {},
    pendingNotificationTarget: NotificationLaunchTarget? = null,
    onConsumeNotificationTarget: () -> Unit = {},
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val appPrefs = remember(context) {
        context.applicationContext.getSharedPreferences("mimo_dz_app_prefs", Context.MODE_PRIVATE)
    }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val activeRoute = navBackStackEntry?.destination?.route
    val activeDirectConvId = navBackStackEntry?.arguments?.getString("conversationId").orEmpty()
    val credentialManagerProvider = remember(context) {
        lazy { CredentialManager.create(context) }
    }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val feedVm: FeedViewModel = viewModel(
        key = "feed_${currentUser.uid}",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = MimoFirestoreProvider.get(app)
                FeedViewModel(FirestoreRepository(db), currentUser.uid)
            }
        }
    )

    val roomsChatVm: RoomsChatViewModel = viewModel(
        key = "rooms_${currentUser.uid}",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = MimoFirestoreProvider.get(app)
                RoomsChatViewModel(FirestoreRepository(db), currentUser.uid)
            }
        }
    )

    val searchVm: SearchViewModel = viewModel(
        key = "search_${currentUser.uid}",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = MimoFirestoreProvider.get(app)
                val prefs = app.getSharedPreferences(
                    "mimo_dz_search_prefs_${currentUser.uid}",
                    Context.MODE_PRIVATE
                )
                SearchViewModel(FirestoreRepository(db), currentUser.uid, prefs)
            }
        }
    )

    val challengeVm: ChallengeViewModel = viewModel(
        key = "challenge_${currentUser.uid}",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = MimoFirestoreProvider.get(app)
                ChallengeViewModel(
                    repository = ChallengeRepository(db, ModerationRepository(db)),
                    currentUserId = currentUser.uid
                )
            }
        }
    )

    val coursesVm: CoursesViewModel = viewModel(
        key = "courses_${currentUser.uid}",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = MimoFirestoreProvider.get(app)
                CoursesViewModel(CourseRepository(db))
            }
        }
    )
    LaunchedEffect(currentUser.uid, currentUser.cohortKey, isAdmin) {
        coursesVm.start(currentUser, isAdmin)
    }
    val coursesState by coursesVm.coursesState.collectAsStateWithLifecycle()
    val enrolledCourseIds by coursesVm.enrolledCourseIds.collectAsStateWithLifecycle()
    val courseEnrollmentsState by coursesVm.enrollmentsState.collectAsStateWithLifecycle()
    val selectedCourseCohortFilter by coursesVm.selectedCohortFilter.collectAsStateWithLifecycle()
    val selectedCourseSubjectFilter by coursesVm.selectedSubjectFilter.collectAsStateWithLifecycle()
    val coursesBusy by coursesVm.busy.collectAsStateWithLifecycle()
    val coursesMsg by coursesVm.message.collectAsStateWithLifecycle()

    var adminTeacherSubject by remember { mutableStateOf("") }
    var adminTeacherCycle by remember { mutableStateOf("") }

    LaunchedEffect(currentUser.uid) {
        BackgroundNotificationScheduler.schedulePeriodic(context.applicationContext)
        FirestoreRepository(feedVm.firestoreDb()).recordDailyAppEntry(currentUser, appPrefs)
    }

    LaunchedEffect(pendingAdminNavTarget, currentUser.uid) {
        val target = pendingAdminNavTarget ?: return@LaunchedEffect
        when (target) {
            is AdminNavTarget.Cohort -> {
                roomsChatVm.setCohortId(target.cohortId, currentUser, bypassStudentLock = true)
                navController.navigate(ROUTE_GENERAL_CHAT)
            }
            is AdminNavTarget.TeacherGroup -> {
                adminTeacherSubject = target.subject
                adminTeacherCycle = target.cycle
                roomsChatVm.setTeacherGroup(target.subject, target.cycle, bypassSubjectLock = true)
                navController.navigate(ROUTE_TEACHER_GROUP)
            }
            is AdminNavTarget.Room -> {
                roomsChatVm.openRoom(target.roomId)
                navController.navigate("room_detail/${target.roomId}")
            }
            is AdminNavTarget.Challenge -> {
                challengeVm.openChallenge(target.roomId)
                navController.navigate("challenge_detail/${target.roomId}")
            }
        }
        onConsumeAdminNavTarget()
    }

    LaunchedEffect(
        currentUser.uid,
        currentUser.role,
        currentUser.cohortKey,
        currentUser.wilayaCode,
        currentUser.subject,
        currentUser.cycle,
        currentUser.level
    ) {
        feedVm.syncProfileFilters(currentUser)
        roomsChatVm.setCohortId(currentUser.cohortKey, currentUser, bypassStudentLock = isAdmin)
        roomsChatVm.syncTeacherGroupFromProfile(currentUser)
        withContext(Dispatchers.IO) {
            FcmTopicManager.syncSubscriptions(context.applicationContext, currentUser)
        }
    }

    var selectedBottomTab by remember { mutableStateOf(MainBottomTab.HOME) }
    var communitySubTabIndex by remember { mutableIntStateOf(0) }
    var showNotificationsSheetExternal by remember { mutableStateOf(false) }
    val studyFocusState by StudyFocusManager.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        StudyFocusManager.refreshFromPrefs(context)
    }
    LaunchedEffect(pendingNotificationTarget, currentUser.uid) {
        val target = pendingNotificationTarget ?: return@LaunchedEffect
        when (target.type) {
            "MESSAGE" -> {
                if (target.referenceId.isNotBlank()) {
                    roomsChatVm.openDirectConversation(target.referenceId)
                    navController.navigate("direct_chat/${target.referenceId}")
                } else {
                    navController.navigate(ROUTE_CHAT_INBOX)
                }
            }
            "COHORT_CHAT" -> {
                val cohortId = target.referenceId.ifBlank { currentUser.cohortKey }
                roomsChatVm.setCohortId(cohortId, currentUser, bypassStudentLock = isAdmin)
                navController.navigate(ROUTE_GENERAL_CHAT)
            }
            "TEACHER_CHAT" -> {
                if (currentUser.isTeacherRole || isAdmin) {
                    navController.navigate(ROUTE_TEACHER_GROUP)
                }
            }
            "ROOM_MESSAGE", "ROOM_INVITE" -> {
                if (target.referenceId.isNotBlank()) {
                    roomsChatVm.openRoom(target.referenceId)
                    navController.navigate("room_detail/${target.referenceId}")
                } else {
                    communitySubTabIndex = 1
                    selectedBottomTab = MainBottomTab.COMMUNITY
                }
            }
            "CHALLENGE_INVITE" -> {
                if (target.referenceId.isNotBlank()) {
                    challengeVm.openChallenge(target.referenceId)
                    navController.navigate("challenge_detail/${target.referenceId}")
                } else {
                    communitySubTabIndex = 1
                    selectedBottomTab = MainBottomTab.COMMUNITY
                }
            }
            "FOLLOW" -> {
                if (target.actorId.isNotBlank() && target.actorId != currentUser.uid) {
                    navController.navigate("peer_profile/${target.actorId}")
                } else {
                    showNotificationsSheetExternal = true
                }
            }
            "ANNOUNCEMENT" -> {
                showNotificationsSheetExternal = true
            }
            "STUDY_FOCUS_DONE" -> {
                navController.navigate(ROUTE_STUDY_FOCUS)
            }
            else -> {
                selectedBottomTab = MainBottomTab.HOME
                feedVm.refreshFeed()
            }
        }
        onConsumeNotificationTarget()
    }
    var selectedRoomsSectionIndex by remember { mutableIntStateOf(0) }
    var showCreatePostSheet by remember { mutableStateOf(false) }
    var createPostAsReelMode by remember { mutableStateOf(false) }
    var editingPost by remember { mutableStateOf<Post?>(null) }
    var pendingReport by remember { mutableStateOf<PendingReportTarget?>(null) }
    var showAppealDialog by remember { mutableStateOf(false) }
    var bookmarkedPosts by remember { mutableStateOf<List<Post>>(emptyList()) }
    val uploadState by MediaUploadCoordinator.state.collectAsStateWithLifecycle()
    var userListMode by remember { mutableStateOf<UserListSheetMode?>(null) }
    var userListUsers by remember { mutableStateOf<List<UserProfile>>(emptyList()) }
    var userListLoading by remember { mutableStateOf(false) }
    var peerProfilesMap by remember { mutableStateOf<Map<String, UserProfile>>(emptyMap()) }

    LaunchedEffect(userListMode) {
        val mode = userListMode
        if (mode == null) {
            userListUsers = emptyList()
            userListLoading = false
        } else {
            userListLoading = true
            userListUsers = when (mode) {
                is UserListSheetMode.Likers -> feedVm.loadPostLikers(mode.post.id)
                is UserListSheetMode.Followers -> feedVm.loadFollowersProfiles(mode.uid)
                is UserListSheetMode.Following -> feedVm.loadFollowingProfiles(mode.uid)
            }
            userListLoading = false
        }
    }

    val selectedFeedTab by feedVm.selectedTab.collectAsStateWithLifecycle()
    val searchQuery by feedVm.searchQuery.collectAsStateWithLifecycle()
    val selectedSubjectFilter by feedVm.selectedSubjectFilter.collectAsStateWithLifecycle()
    val activeCohortFilter by feedVm.activeCohortFilter.collectAsStateWithLifecycle()
    val feedState by feedVm.feedPostsState.collectAsStateWithLifecycle()
    val isRefreshingFeed by feedVm.isRefreshingFeed.collectAsStateWithLifecycle()
    val isLoadingMoreFeed by feedVm.isLoadingMoreFeed.collectAsStateWithLifecycle()
    val hasMoreFeedPosts by feedVm.hasMoreFeedPosts.collectAsStateWithLifecycle()

    LaunchedEffect(selectedBottomTab) {
        when (selectedBottomTab) {
            MainBottomTab.PROFILE -> {
                feedVm.ensureOwnPostsLoaded()
                feedVm.ensureFollowersLoaded()
            }
            else -> Unit
        }
    }
    val likedPostIds by feedVm.likedPostIds.collectAsStateWithLifecycle()
    val bookmarkedPostIds by feedVm.bookmarkedPostIds.collectAsStateWithLifecycle()
    val followingIds by feedVm.followingIds.collectAsStateWithLifecycle()
    val followerIds by feedVm.followerIds.collectAsStateWithLifecycle()
    val blockedByMeIds by feedVm.blockedByMeIds.collectAsStateWithLifecycle()
    val blockedMeIds by feedVm.blockedMeIds.collectAsStateWithLifecycle()
    val isPublishing by feedVm.isPublishing.collectAsStateWithLifecycle()
    val uploadProgress by feedVm.uploadProgress.collectAsStateWithLifecycle()
    val selectedPostForComments by feedVm.selectedPostForComments.collectAsStateWithLifecycle()
    val commentsState by feedVm.commentsState.collectAsStateWithLifecycle()
    val isSendingComment by feedVm.isSendingComment.collectAsStateWithLifecycle()
    val commentFeedbackMessage by feedVm.commentFeedbackMessage.collectAsStateWithLifecycle()
    val ownPosts by if (selectedBottomTab == MainBottomTab.PROFILE) {
        feedVm.ownPostsState.collectAsStateWithLifecycle()
    } else {
        remember { mutableStateOf(emptyList()) }
    }
    val isDeletingAccount by sessionVm.isDeletingAccount.collectAsStateWithLifecycle()
    val myWarningStatus by sessionVm.myWarningStatus.collectAsStateWithLifecycle()

    val isMessagingRestricted = myWarningStatus?.isCurrentlyRestricted() == true
    val restrictionBannerText = remember(myWarningStatus) {
        val status = myWarningStatus
        if (status == null || !status.isCurrentlyRestricted()) ""
        else {
            val mins = status.remainingRestrictionMinutes()
            val reasonPart = status.lastViolationReason.takeIf { it.isNotBlank() }?.let { " — السبب: $it" }.orEmpty()
            "تم تقييد الإرسال مؤقتاً ($mins دقيقة متبقية)$reasonPart"
        }
    }

    val shouldLoadMyRooms = selectedBottomTab == MainBottomTab.COMMUNITY ||
        activeRoute == ROUTE_SEARCH ||
        activeRoute == ROUTE_CHAT_INBOX ||
        activeRoute?.startsWith("room_detail") == true
    val roomsState by if (shouldLoadMyRooms) {
        roomsChatVm.roomsState.collectAsStateWithLifecycle()
    } else {
        remember { mutableStateOf<UiState<List<PrivateRoom>>>(UiState.Success(emptyList())) }
    }
    val shouldLoadPublicRooms = selectedBottomTab == MainBottomTab.COMMUNITY || activeRoute == ROUTE_SEARCH
    val publicRoomsState by if (shouldLoadPublicRooms) {
        roomsChatVm.publicRoomsState.collectAsStateWithLifecycle()
    } else {
        remember { mutableStateOf<UiState<List<PrivateRoom>>>(UiState.Success(emptyList())) }
    }
    val conversationsState by roomsChatVm.conversationsState.collectAsStateWithLifecycle()
    val myChallengesState by if (selectedBottomTab == MainBottomTab.COMMUNITY) {
        challengeVm.myChallengesState.collectAsStateWithLifecycle()
    } else {
        remember { mutableStateOf<UiState<List<ChallengeRoom>>>(UiState.Success(emptyList())) }
    }
    val publicChallengesState by if (selectedBottomTab == MainBottomTab.COMMUNITY) {
        challengeVm.publicChallengesState.collectAsStateWithLifecycle()
    } else {
        remember { mutableStateOf<UiState<List<ChallengeRoom>>>(UiState.Success(emptyList())) }
    }
    val challengeBusy by challengeVm.busyAction.collectAsStateWithLifecycle()
    val incomingCallRoom by challengeVm.incomingCallRoom.collectAsStateWithLifecycle()

    LaunchedEffect(
        currentUser,
        feedState,
        roomsState,
        publicRoomsState,
        blockedByMeIds,
        blockedMeIds
    ) {
        searchVm.syncContextData(
            profile = currentUser,
            feedPosts = (feedState as? UiState.Success)?.data.orEmpty(),
            rooms = (roomsState as? UiState.Success)?.data.orEmpty(),
            publicRooms = (publicRoomsState as? UiState.Success)?.data.orEmpty(),
            blockedIds = blockedByMeIds + blockedMeIds
        )
    }
    val unreadMessagesCount = remember(conversationsState, currentUser.uid) {
        (conversationsState as? UiState.Success)?.data?.count { currentUser.uid in it.unreadBy } ?: 0
    }
    var attemptedPeerUids by remember(currentUser.uid) { mutableStateOf<Set<String>>(emptySet()) }
    LaunchedEffect(conversationsState, currentUser.uid, activeRoute) {
        val isChatRoute = activeRoute == ROUTE_CHAT_INBOX || activeRoute?.startsWith("direct_chat") == true
        if (!isChatRoute) return@LaunchedEffect
        val convs = (conversationsState as? UiState.Success)?.data.orEmpty()
        val peerUids = convs.mapNotNull { c ->
            c.participantIds.firstOrNull { it != currentUser.uid }
        }.distinct()
        val pendingUids = peerUids.filter { it !in peerProfilesMap && it !in attemptedPeerUids }
        if (pendingUids.isEmpty()) return@LaunchedEffect
        attemptedPeerUids = attemptedPeerUids + pendingUids
        val fetchedMap = feedVm.loadUserProfilesBatched(pendingUids)
        if (fetchedMap.isNotEmpty()) {
            peerProfilesMap = peerProfilesMap + fetchedMap
        }
    }
    val notificationsState by sessionVm.notificationsState.collectAsStateWithLifecycle()
    val allAnnouncements by sessionVm.announcementsState.collectAsStateWithLifecycle()
    val allSponsoredAds by sessionVm.sponsoredAdsState.collectAsStateWithLifecycle()
    val adSettings by sessionVm.adSettingsState.collectAsStateWithLifecycle()

    val matchingAnnouncements = remember(
        allAnnouncements,
        currentUser.role,
        currentUser.wilayaCode,
        currentUser.cohortKey
    ) {
        allAnnouncements.filter { it.matchesUser(currentUser) }
    }
    val matchingAds = remember(
        allSponsoredAds,
        currentUser.role,
        currentUser.wilayaCode,
        currentUser.cohortKey
    ) {
        allSponsoredAds.filter { it.matchesUser(currentUser) }
    }
    val nativeAds = remember(matchingAds) {
        matchingAds.filter { it.supportsPlacement(AdPlacement.FEED_NATIVE) }
    }
    val bannerAds = remember(matchingAds) {
        matchingAds.filter { it.supportsPlacement(AdPlacement.BOTTOM_BANNER) }
    }
    val interstitialAds = remember(matchingAds) {
        matchingAds.filter { it.supportsPlacement(AdPlacement.INTERSTITIAL) }
    }

    // Google AdMob Interstitial Controller + Sponsored Ad Rotation & Cooldown Engine
    val admobInterstitialActive = adSettings.admobEnabled && adSettings.admobInterstitialEnabled
    val admobInterstitialController = rememberAdMobInterstitialController(
        enabled = admobInterstitialActive && adSettings.interstitialEnabled,
        adUnitId = adSettings.effectiveInterstitialUnitId()
    )
    var activeInterstitialAd by remember { mutableStateOf<SponsoredAd?>(null) }
    var interstitialRotationIndex by remember { mutableIntStateOf(0) }
    var lastInterstitialShownAtMs by remember { mutableLongStateOf(0L) }
    var navActionCount by remember { mutableIntStateOf(0) }
    var shownInitialInterstitial by remember { mutableStateOf(false) }

    fun displayInterstitialNow(now: Long): Boolean {
        if (admobInterstitialActive) {
            val activity = context.findActivity()
            if (activity != null && admobInterstitialController.showIfReady(activity)) {
                lastInterstitialShownAtMs = now
                return true
            }
        }
        if (interstitialAds.isNotEmpty()) {
            val ad = interstitialAds[interstitialRotationIndex % interstitialAds.size]
            interstitialRotationIndex++
            lastInterstitialShownAtMs = now
            activeInterstitialAd = ad
            return true
        }
        return false
    }

    fun maybeTriggerInterstitial(forceOnOpen: Boolean = false) {
        if (!adSettings.interstitialEnabled || activeInterstitialAd != null) return
        if (!admobInterstitialActive && interstitialAds.isEmpty()) return
        val currentRoute = navController.currentDestination?.route
        if (currentRoute == ROUTE_ADMIN || currentRoute == ROUTE_ABOUT_PRIVACY) return

        val now = System.currentTimeMillis()
        val cooldownMs = adSettings.interstitialCooldownSeconds.coerceIn(5L, 3600L) * 1000L
        if (forceOnOpen) {
            if (!adSettings.showOnAppOpen || shownInitialInterstitial) return
            if (displayInterstitialNow(now)) {
                shownInitialInterstitial = true
            }
            return
        }

        navActionCount++
        val everyN = adSettings.interstitialEveryActions.coerceIn(1L, 20L).toInt()
        if (navActionCount % everyN == 0 && (now - lastInterstitialShownAtMs) >= cooldownMs) {
            displayInterstitialNow(now)
        }
    }

    LaunchedEffect(
        interstitialAds.size,
        adSettings.interstitialEnabled,
        adSettings.showOnAppOpen,
        admobInterstitialActive
    ) {
        if (adSettings.interstitialEnabled && adSettings.showOnAppOpen &&
            (admobInterstitialActive || interstitialAds.isNotEmpty()) && !shownInitialInterstitial
        ) {
            // Allow initial AdMob interstitial preload to finish briefly before showing on open
            if (admobInterstitialActive) {
                delay(1800L)
                if (!shownInitialInterstitial) maybeTriggerInterstitial(forceOnOpen = true)
                if (!shownInitialInterstitial) {
                    delay(2000L)
                    maybeTriggerInterstitial(forceOnOpen = true)
                }
            } else {
                delay(900L)
                maybeTriggerInterstitial(forceOnOpen = true)
            }
        }
    }

    // Request POST_NOTIFICATIONS runtime permission politely once on Android 13+
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) AppNotificationHelper.ensureChannels(context)
    }
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            AppNotificationHelper.ensureChannels(context)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !AppNotificationHelper.hasNotificationPermission(context)
        ) {
            delay(950L)
            val shouldAsk = withContext(Dispatchers.IO) {
                val prefs = context.getSharedPreferences("mimo_dz_notif_prefs", Context.MODE_PRIVATE)
                val asked = prefs.getBoolean("asked_once", false)
                if (!asked) prefs.edit().putBoolean("asked_once", true).apply()
                !asked
            }
            if (shouldAsk) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // Deliver local Android notifications for new matching announcements and unread activity on IO
    LaunchedEffect(matchingAnnouncements) {
        withContext(Dispatchers.IO) {
            matchingAnnouncements.take(3).forEach { ann ->
                AppNotificationHelper.showNotificationOnce(
                    context = context,
                    uniqueKey = "ann_${ann.id}",
                    title = ann.title,
                    body = ann.message,
                    isAnnouncement = true,
                    notifType = "ANNOUNCEMENT",
                    referenceId = ann.id
                )
            }
        }
    }
    // Active route & direct conversation tracked near navController above

    LaunchedEffect(notificationsState, activeRoute, activeDirectConvId) {
        val unread = (notificationsState as? UiState.Success)?.data?.filter { !it.read }.orEmpty()
        withContext(Dispatchers.IO) {
            unread.take(5).forEach { notif ->
                val isMessage = notif.type == NotificationType.MESSAGE.name
                val inSameDm = isMessage &&
                    activeRoute == ROUTE_DIRECT_CHAT &&
                    activeDirectConvId == notif.referenceId
                if (!inSameDm) {
                    val title = when (notif.type) {
                        NotificationType.MESSAGE.name -> "رسالة جديدة • ${notif.actorName.ifBlank { "MIMO DZ" }}"
                        NotificationType.FOLLOW.name -> "متابع جديد"
                        NotificationType.NEW_POST.name -> "منشور جديد"
                        NotificationType.COMMENT.name -> "تعليق جديد"
                        NotificationType.LIKE.name -> "تفاعل جديد"
                        else -> "MIMO DZ"
                    }
                    AppNotificationHelper.showNotificationOnce(
                        context = context,
                        uniqueKey = "notif_${notif.id}",
                        title = title,
                        body = notif.message,
                        isAnnouncement = false,
                        channelOverride = if (isMessage) AppNotificationHelper.CHANNEL_MESSAGES else null,
                        notifType = notif.type,
                        referenceId = notif.referenceId,
                        actorId = notif.actorId
                    )
                }
            }
        }
    }

    LaunchedEffect(conversationsState, currentUser.uid, activeRoute, activeDirectConvId) {
        val convs = (conversationsState as? UiState.Success)?.data.orEmpty()
        val unreadConvs = convs.filter { conv ->
            currentUser.uid in conv.unreadBy &&
                conv.lastSenderId != currentUser.uid &&
                conv.lastMessageText.isNotBlank() &&
                !(activeRoute == ROUTE_DIRECT_CHAT && activeDirectConvId == conv.id)
        }
        withContext(Dispatchers.IO) {
            unreadConvs.take(3).forEach { conv ->
                val peerId = conv.participantIds.firstOrNull { it != currentUser.uid }.orEmpty()
                val senderName = conv.participantNames[peerId].orEmpty().ifBlank { "مستخدم MIMO DZ" }
                val tsKey = conv.lastMessageAt?.seconds ?: 0L
                AppNotificationHelper.showNotificationOnce(
                    context = context,
                    uniqueKey = "dm_${conv.id}_$tsKey",
                    title = "رسالة جديدة من $senderName",
                    body = conv.lastMessageText,
                    isAnnouncement = false,
                    channelOverride = AppNotificationHelper.CHANNEL_MESSAGES,
                    notifType = "MESSAGE",
                    referenceId = conv.id,
                    actorId = conv.lastSenderId
                )
            }
        }
    }

    val feedMsg by feedVm.actionMessage.collectAsStateWithLifecycle()
    val roomsMsg by roomsChatVm.statusMessage.collectAsStateWithLifecycle()
    val sessionMsg by sessionVm.actionMessage.collectAsStateWithLifecycle()
    val quotaWarningMsg by sessionVm.quotaWarningMessage.collectAsStateWithLifecycle()
    val challengeMsg by challengeVm.statusMessage.collectAsStateWithLifecycle()

    LaunchedEffect(feedMsg) {
        if (!feedMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(feedMsg!!)
            feedVm.clearMessage()
        }
    }
    LaunchedEffect(roomsMsg) {
        if (!roomsMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(roomsMsg!!)
            roomsChatVm.clearMessage()
        }
    }
    LaunchedEffect(sessionMsg) {
        if (!sessionMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(sessionMsg!!)
            sessionVm.clearMessage()
        }
    }
    LaunchedEffect(quotaWarningMsg) {
        if (!quotaWarningMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(quotaWarningMsg!!)
            sessionVm.clearQuotaWarning()
        }
    }
    LaunchedEffect(challengeMsg) {
        if (!challengeMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(challengeMsg!!)
            challengeVm.clearMessage()
        }
    }
    LaunchedEffect(coursesMsg) {
        if (!coursesMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(coursesMsg!!)
            coursesVm.clearMessage()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(navController = navController, startDestination = ROUTE_MAIN) {
        composable(ROUTE_MAIN) {
            MainScreen(
                currentUser = currentUser,
                isAdmin = isAdmin,
                selectedBottomTab = selectedBottomTab,
                onSelectBottomTab = { tab ->
                    if (tab != selectedBottomTab) {
                        selectedBottomTab = tab
                        maybeTriggerInterstitial()
                    }
                },
                snackbarHostState = snackbarHostState,
                selectedFeedTab = selectedFeedTab,
                searchQuery = searchQuery,
                selectedSubjectFilter = selectedSubjectFilter,
                activeCohortFilter = activeCohortFilter,
                feedState = feedState,
                likedPostIds = likedPostIds,
                bookmarkedPostIds = bookmarkedPostIds,
                onSelectFeedTab = { tab ->
                    feedVm.selectTab(tab)
                    maybeTriggerInterstitial()
                },
                onSearchQueryChange = { feedVm.updateSearchQuery(it) },
                onOpenGlobalSearch = { navController.navigate(ROUTE_SEARCH) },
                onSelectSubjectFilter = { feedVm.selectSubjectFilter(it) },
                onSelectTeacherCohortFilter = { feedVm.selectTeacherCohortFilter(it) },
                onLookupShortId = { rawId ->
                    scope.launch {
                        val found = feedVm.lookupUserByShortId(rawId)
                        if (found == null) {
                            snackbarHostState.showSnackbar("لم يتم العثور على حساب بالمعرف #$rawId")
                        } else if (found.uid == currentUser.uid) {
                            selectedBottomTab = MainBottomTab.PROFILE
                        } else {
                            navController.navigate("peer_profile/${found.uid}")
                        }
                    }
                },
                onOpenCreatePost = {
                    createPostAsReelMode = false
                    showCreatePostSheet = true
                },
                onOpenGeneralChat = {
                    navController.navigate(ROUTE_GENERAL_CHAT)
                    maybeTriggerInterstitial()
                },
                onOpenTeacherGroup = {
                    navController.navigate(ROUTE_TEACHER_GROUP)
                    maybeTriggerInterstitial()
                },
                onOpenChatInbox = {
                    navController.navigate(ROUTE_CHAT_INBOX)
                    maybeTriggerInterstitial()
                },
                unreadMessagesCount = unreadMessagesCount,
                onOpenAdminDashboard = { navController.navigate(ROUTE_ADMIN) },
                onOpenAboutPrivacy = { tab -> navController.navigate("about_privacy/$tab") },
                onAuthorClick = { uid ->
                    if (uid == currentUser.uid) {
                        selectedBottomTab = MainBottomTab.PROFILE
                    } else {
                        navController.navigate("peer_profile/${uid}")
                        maybeTriggerInterstitial()
                    }
                },
                onLikeClick = { post -> feedVm.toggleLike(post, currentUser) },
                onCommentClick = { post -> feedVm.openComments(post) },
                onBookmarkClick = { postId -> feedVm.toggleBookmark(postId) },
                onReportPost = { post ->
                    pendingReport = PendingReportTarget(
                        targetType = ReportTargetType.POST,
                        targetId = post.id,
                        parentId = "",
                        targetAuthorId = post.authorId,
                        targetAuthorName = post.authorName,
                        preview = post.content,
                        imageBase64 = post.imageBase64
                    )
                },
                onReportPostImage = { post ->
                    pendingReport = PendingReportTarget(
                        targetType = ReportTargetType.IMAGE,
                        targetId = post.id,
                        parentId = "post:${post.id}",
                        targetAuthorId = post.authorId,
                        targetAuthorName = post.authorName,
                        preview = "صورة في منشور: ${post.title.ifBlank { post.content.take(80) }}",
                        imageBase64 = post.imageBase64
                    )
                },
                onEditPost = { post -> editingPost = post },
                onDeletePost = { postId -> feedVm.deletePost(postId) },
                onLoadMorePosts = { feedVm.loadMorePosts() },
                isRefreshingFeed = isRefreshingFeed,
                isLoadingMoreFeed = isLoadingMoreFeed,
                hasMoreFeedPosts = hasMoreFeedPosts,
                onRefreshFeed = { feedVm.refreshFeed() },
                roomsState = roomsState,
                publicRoomsState = publicRoomsState,
                onOpenRoom = { roomId ->
                    roomsChatVm.openRoom(roomId)
                    navController.navigate("room_detail/$roomId")
                    maybeTriggerInterstitial()
                },
                onCreateRoom = { title, subject, desc, publicRoom, broadcastOnly ->
                    roomsChatVm.createRoom(currentUser, title, subject, desc, publicRoom, broadcastOnly) { newRoomId ->
                        roomsChatVm.openRoom(newRoomId)
                        navController.navigate("room_detail/$newRoomId")
                    }
                },
                onJoinPublicRoom = { room ->
                    roomsChatVm.joinPublicRoom(room.id) {
                        roomsChatVm.openRoom(room.id)
                        navController.navigate("room_detail/${room.id}")
                        maybeTriggerInterstitial()
                    }
                },
                notificationsState = notificationsState,
                onMarkAllNotificationsRead = { sessionVm.markAllNotificationsRead(it) },
                onNotificationClick = { notif ->
                    if (!notif.read) {
                        sessionVm.markAllNotificationsRead(listOf(notif))
                    }
                    when (notif.type) {
                        NotificationType.ROOM_INVITE.name -> {
                            val roomId = notif.referenceId
                            if (roomId.isNotBlank()) {
                                roomsChatVm.openRoom(roomId)
                                navController.navigate("room_detail/$roomId")
                            }
                        }
                        NotificationType.CHALLENGE_INVITE.name -> {
                            val roomId = notif.referenceId
                            if (roomId.isNotBlank()) {
                                challengeVm.joinPublicChallenge(roomId, currentUser, asSpeaker = true) { joined ->
                                    navController.navigate("challenge_detail/${joined.id}")
                                }
                            }
                        }
                        NotificationType.MESSAGE.name -> {
                            val convId = notif.referenceId
                            if (convId.isNotBlank()) {
                                roomsChatVm.openDirectConversation(convId)
                                navController.navigate("direct_chat/$convId")
                            } else {
                                navController.navigate(ROUTE_CHAT_INBOX)
                            }
                        }
                        NotificationType.LIKE.name, NotificationType.COMMENT.name, NotificationType.NEW_POST.name -> {
                            val postId = notif.referenceId
                            val allLoadedPosts = (feedState as? UiState.Success)?.data.orEmpty() + ownPosts
                            val matchedPost = allLoadedPosts.firstOrNull { it.id == postId }
                            if (matchedPost != null) {
                                feedVm.openComments(matchedPost)
                            } else if (notif.actorId.isNotBlank() && notif.actorId != currentUser.uid) {
                                navController.navigate("peer_profile/${notif.actorId}")
                            }
                        }
                        NotificationType.FOLLOW.name -> {
                            if (notif.actorId == currentUser.uid) {
                                selectedBottomTab = MainBottomTab.PROFILE
                            } else if (notif.actorId.isNotBlank()) {
                                navController.navigate("peer_profile/${notif.actorId}")
                            }
                        }
                        else -> {
                            if (notif.actorId.isNotBlank() && notif.actorId != currentUser.uid) {
                                navController.navigate("peer_profile/${notif.actorId}")
                            }
                        }
                    }
                },
                ownPosts = ownPosts,
                bookmarkedPosts = bookmarkedPosts,
                onLoadBookmarks = {
                    scope.launch {
                        bookmarkedPosts = feedVm.loadBookmarkedPosts(bookmarkedPostIds)
                    }
                },
                onCopyIdFeedback = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                onUpdateBioAndName = { first, last, bio ->
                    sessionVm.updateProfile(
                        firstName = first,
                        lastName = last,
                        wilayaCode = currentUser.wilayaCode.toInt(),
                        wilayaName = currentUser.wilayaName,
                        level = currentUser.level,
                        stream = currentUser.stream,
                        cycle = currentUser.cycle,
                        subject = currentUser.subject,
                        cohortKey = currentUser.cohortKey,
                        bio = bio
                    )
                },
                onUpdateAvatar = { avatarB64 -> sessionVm.updateProfileAvatar(avatarB64) },
                onOpenFollowers = {
                    feedVm.ensureFollowersLoaded()
                    userListMode = UserListSheetMode.Followers(currentUser.uid, currentUser.fullName)
                },
                onOpenFollowing = {
                    userListMode = UserListSheetMode.Following(currentUser.uid, currentUser.fullName)
                },
                onSignOut = onSignOut,
                announcements = matchingAnnouncements,
                nativeAds = nativeAds,
                bannerAds = bannerAds,
                bannerRotateSeconds = adSettings.bannerRotateSeconds,
                feedAdInterval = adSettings.feedAdInterval.toInt(),
                onAdClick = { ad -> sessionVm.recordAdClick(ad.id) },
                admobBannerEnabled = adSettings.admobEnabled && adSettings.admobBannerEnabled,
                admobBannerUnitId = adSettings.effectiveBannerUnitId(),
                admobNativeEnabled = adSettings.admobEnabled && adSettings.admobNativeEnabled,
                admobNativeUnitId = adSettings.effectiveNativeUnitId(),
                firestoreDb = feedVm.firestoreDb(),
                followingIds = followingIds,
                onToggleFollow = { targetUid -> feedVm.toggleFollow(currentUser, targetUid) },
                onShowLikersClick = { post -> userListMode = UserListSheetMode.Likers(post) },
                onVotePoll = { post, idx -> feedVm.voteOnPoll(post, idx) },
                onPostViewed = { post -> feedVm.recordPostView(post.id, appPrefs) },
                uploadState = uploadState,
                onDismissUploadStatus = { MediaUploadCoordinator.dismissStatus() },
                roomsSectionIndex = selectedRoomsSectionIndex,
                onSelectRoomsSectionIndex = { selectedRoomsSectionIndex = it },
                communitySubTabIndex = communitySubTabIndex,
                onSelectCommunitySubTabIndex = { communitySubTabIndex = it },
                onOpenChallengesHub = {
                    selectedRoomsSectionIndex = 0
                    communitySubTabIndex = 1
                    selectedBottomTab = MainBottomTab.COMMUNITY
                },
                showNotificationsSheetExternal = showNotificationsSheetExternal,
                onDismissNotificationsSheetExternal = { showNotificationsSheetExternal = false },
                myChallengesState = myChallengesState,
                publicChallengesState = publicChallengesState,
                challengeBusy = challengeBusy,
                onCreateChallenge = { title, subject, desc, img, mode, allowSpec, diff, pts ->
                    challengeVm.createChallengeRoom(
                        host = currentUser,
                        title = title,
                        subject = subject,
                        description = desc,
                        topicImageBase64 = img,
                        mode = mode,
                        allowSpectators = allowSpec,
                        difficulty = diff,
                        rewardPoints = pts
                    ) { created ->
                        navController.navigate("challenge_detail/${created.id}")
                    }
                },
                onJoinChallengeByCode = { code ->
                    challengeVm.joinByCode(code, currentUser) { joined ->
                        navController.navigate("challenge_detail/${joined.id}")
                    }
                },
                onOpenChallengeRoom = { cRoomId ->
                    challengeVm.openChallenge(cRoomId)
                    navController.navigate("challenge_detail/$cRoomId")
                },
                onJoinPublicChallenge = { cRoom, asSpeaker ->
                    challengeVm.joinPublicChallenge(cRoom.id, currentUser, asSpeaker) { joined ->
                        navController.navigate("challenge_detail/${joined.id}")
                    }
                },
                onOpenStudyFocus = { navController.navigate(ROUTE_STUDY_FOCUS) },
                isStudyFocusActive = studyFocusState.isCurrentlyRunning(),
                coursesState = coursesState,
                enrolledCourseIds = enrolledCourseIds,
                selectedCourseCohortFilter = selectedCourseCohortFilter,
                selectedCourseSubjectFilter = selectedCourseSubjectFilter,
                coursesBusy = coursesBusy,
                onSelectCourseCohortFilter = { coursesVm.selectCohortFilter(it) },
                onSelectCourseSubjectFilter = { coursesVm.selectSubjectFilter(it) },
                onEnrollInCourse = { course, phone, note, onDone ->
                    coursesVm.enrollInCourse(course, currentUser, phone, note, onDone)
                },
                onCancelCourseEnrollment = { course, onDone ->
                    coursesVm.cancelEnrollment(course, currentUser.uid, onDone)
                }
            )
        }

        composable(ROUTE_SEARCH) {
            val searchUiState by searchVm.uiState.collectAsStateWithLifecycle()
            val loadedConversations = (conversationsState as? UiState.Success)?.data.orEmpty()
            LaunchedEffect(currentUser.uid) {
                feedVm.ensureFollowersLoaded()
                searchVm.ensureDirectoryLoaded(currentUser)
            }
            GlobalSearchScreen(
                currentUser = currentUser,
                uiState = searchUiState,
                followingIds = followingIds,
                followerIds = followerIds,
                likedPostIds = likedPostIds,
                bookmarkedPostIds = bookmarkedPostIds,
                onBack = { navController.popBackStack() },
                onQueryChange = { searchVm.updateQuery(it) },
                onSubmitQuery = { overrideTerm -> searchVm.submitCurrentQueryToHistory(overrideTerm) },
                onSelectCategory = { cat -> searchVm.selectCategory(cat) },
                onRemoveRecent = { term -> searchVm.removeRecentSearch(term) },
                onClearRecent = { searchVm.clearRecentSearches() },
                onRefreshDirectory = { searchVm.ensureDirectoryLoaded(currentUser, forceRefresh = true) },
                onUserClick = { uid ->
                    if (uid == currentUser.uid) {
                        selectedBottomTab = MainBottomTab.PROFILE
                        navController.popBackStack(ROUTE_MAIN, inclusive = false)
                    } else {
                        navController.navigate("peer_profile/$uid")
                    }
                },
                onToggleFollow = { targetUid ->
                    feedVm.toggleFollow(currentUser, targetUid)
                },
                onDirectMessageUser = { peer ->
                    val existing = loadedConversations.firstOrNull {
                        peer.uid in it.participantIds && currentUser.uid in it.participantIds
                    }
                    if (existing != null) {
                        roomsChatVm.openDirectConversation(existing.id)
                        navController.navigate("direct_chat/${existing.id}")
                    } else {
                        roomsChatVm.startDirectChatWithUser(currentUser, peer) { convId ->
                            navController.navigate("direct_chat/$convId")
                        }
                    }
                },
                onOpenRoom = { roomId ->
                    roomsChatVm.openRoom(roomId)
                    navController.navigate("room_detail/$roomId")
                },
                onJoinPublicRoom = { room ->
                    roomsChatVm.joinPublicRoom(room.id) {
                        roomsChatVm.openRoom(room.id)
                        navController.navigate("room_detail/${room.id}")
                    }
                },
                onOpenCohortChat = { cohortId ->
                    if (!currentUser.isTeacherRole && !isAdmin && cohortId != currentUser.cohortKey) {
                        scope.launch {
                            snackbarHostState.showSnackbar("لا يمكنك الدخول إلى دردشة مستوى أو شعبة أخرى")
                        }
                    } else {
                        roomsChatVm.setCohortId(cohortId, currentUser, bypassStudentLock = isAdmin)
                        navController.navigate(ROUTE_GENERAL_CHAT)
                    }
                },
                onLikePost = { post -> feedVm.toggleLike(post, currentUser) },
                onCommentPost = { post -> feedVm.openComments(post) },
                onBookmarkPost = { postId -> feedVm.toggleBookmark(postId) },
                onReportPost = { post ->
                    pendingReport = PendingReportTarget(
                        targetType = ReportTargetType.POST,
                        targetId = post.id,
                        parentId = "",
                        targetAuthorId = post.authorId,
                        targetAuthorName = post.authorName,
                        preview = post.content,
                        imageBase64 = post.imageBase64
                    )
                },
                onEditPost = { post -> editingPost = post },
                onDeletePost = { postId -> feedVm.deletePost(postId) },
                onReportPostImage = { post ->
                    pendingReport = PendingReportTarget(
                        targetType = ReportTargetType.IMAGE,
                        targetId = post.id,
                        parentId = "post:${post.id}",
                        targetAuthorId = post.authorId,
                        targetAuthorName = post.authorName,
                        preview = "صورة في منشور: ${post.title.ifBlank { post.content.take(80) }}",
                        imageBase64 = post.imageBase64
                    )
                },
                firestoreDb = feedVm.firestoreDb(),
                onOpenVideoInReels = {},
                onShowLikersClick = { post -> userListMode = UserListSheetMode.Likers(post) },
                onVotePoll = { post, idx -> feedVm.voteOnPoll(post, idx) }
            )
        }

        composable(
            route = ROUTE_ROOM_DETAIL,
            arguments = listOf(navArgument("roomId") { type = NavType.StringType })
        ) { backStackEntry ->
            val roomId = backStackEntry.arguments?.getString("roomId").orEmpty()
            LaunchedEffect(roomId) {
                if (roomId.isNotBlank()) roomsChatVm.openRoom(roomId)
            }
            val roomState by roomsChatVm.activeRoomState.collectAsStateWithLifecycle()
            val roomMsgsState by roomsChatVm.roomMessagesState.collectAsStateWithLifecycle()
            val hasMoreOlderRoom by roomsChatVm.hasMoreOlderRoom.collectAsStateWithLifecycle()
            val isLoadingOlderRoom by roomsChatVm.isLoadingOlderRoom.collectAsStateWithLifecycle()

            RoomDetailScreen(
                currentUser = currentUser,
                roomState = roomState,
                messagesState = roomMsgsState,
                onBack = { navController.popBackStack() },
                onAddStudentById = { room, shortId, onDone ->
                    roomsChatVm.addStudentByShortId(room, currentUser, shortId, onDone)
                },
                onLeaveRoom = { room ->
                    roomsChatVm.leaveRoom(room.id) {
                        navController.popBackStack()
                    }
                },
                onSendMessage = { room, content, imageBase64, reply, onSent ->
                    roomsChatVm.sendRoomMessage(
                        room = room,
                        author = currentUser,
                        content = content,
                        imageBase64 = imageBase64,
                        replyToId = reply?.messageId.orEmpty(),
                        replyToAuthorName = reply?.authorName.orEmpty(),
                        replyToPreview = reply?.preview.orEmpty(),
                        onSent = onSent
                    )
                },
                onReactMessage = { rId, msg, emoji ->
                    roomsChatVm.toggleRoomReaction(rId, msg, emoji)
                },
                onDeleteMessage = { rId, msgId ->
                    roomsChatVm.deleteRoomMessage(rId, msgId)
                },
                onAuthorClick = { uid ->
                    if (uid == currentUser.uid) {
                        selectedBottomTab = MainBottomTab.PROFILE
                        navController.popBackStack(ROUTE_MAIN, inclusive = false)
                    } else {
                        navController.navigate("peer_profile/$uid")
                    }
                },
                onReportMessage = { msg ->
                    pendingReport = PendingReportTarget(
                        targetType = ReportTargetType.ROOM_MESSAGE,
                        targetId = msg.id,
                        parentId = msg.roomId,
                        targetAuthorId = msg.authorId,
                        targetAuthorName = msg.authorName,
                        preview = msg.content.ifBlank { if (msg.hasVoiceNote()) "رسالة صوتية" else "صورة مرفقة" },
                        imageBase64 = msg.imageBase64
                    )
                },
                isRestricted = isMessagingRestricted,
                restrictionBannerText = restrictionBannerText,
                onOpenAppealClick = if (isMessagingRestricted) { { showAppealDialog = true } } else null,
                onReportImage = { msg ->
                    pendingReport = PendingReportTarget(
                        targetType = ReportTargetType.IMAGE,
                        targetId = msg.id,
                        parentId = "room:${msg.roomId}",
                        targetAuthorId = msg.authorId,
                        targetAuthorName = msg.authorName,
                        preview = "صورة في الغرفة الخاصة",
                        imageBase64 = msg.imageBase64
                    )
                },
                hasMoreOlder = hasMoreOlderRoom,
                isLoadingOlder = isLoadingOlderRoom,
                onLoadOlder = { roomsChatVm.loadOlderRoomMessages(roomId) },
                onJoinPublicRoom = { room ->
                    roomsChatVm.joinPublicRoom(room.id)
                },
                onToggleRoomVisibility = { room, makePublic ->
                    roomsChatVm.toggleRoomVisibility(room.id, makePublic)
                },
                onToggleBroadcastMode = { room, broadcastOnly ->
                    roomsChatVm.toggleRoomBroadcastMode(room.id, broadcastOnly)
                },
                onSendVoice = { room, audioB64, durSec, reply, onSent ->
                    roomsChatVm.sendRoomMessage(
                        room = room,
                        author = currentUser,
                        content = "",
                        audioBase64 = audioB64,
                        audioDurationSec = durSec,
                        replyToId = reply?.messageId.orEmpty(),
                        replyToAuthorName = reply?.authorName.orEmpty(),
                        replyToPreview = reply?.preview.orEmpty(),
                        onSent = onSent
                    )
                },
                isAdmin = isAdmin
            )
        }

        composable(
            route = ROUTE_CHALLENGE_DETAIL,
            arguments = listOf(navArgument("roomId") { type = NavType.StringType })
        ) { backStackEntry ->
            val challengeRoomId = backStackEntry.arguments?.getString("roomId").orEmpty()
            LaunchedEffect(challengeRoomId) {
                if (challengeRoomId.isNotBlank()) challengeVm.openChallenge(challengeRoomId)
            }
            DisposableEffect(challengeRoomId) {
                onDispose {
                    challengeVm.setSpeakingState(challengeRoomId, false, "")
                    challengeVm.closeChallenge()
                }
            }
            val cRoomState by challengeVm.activeChallengeState.collectAsStateWithLifecycle()
            val cMessagesState by challengeVm.challengeMessagesState.collectAsStateWithLifecycle()

            ChallengeRoomDetailScreen(
                currentUser = currentUser,
                roomState = cRoomState,
                messagesState = cMessagesState,
                isRestricted = isMessagingRestricted,
                restrictionBannerText = restrictionBannerText,
                onBack = { navController.popBackStack() },
                onLeaveRoom = { room ->
                    challengeVm.leaveChallengeRoom(room) {
                        navController.popBackStack()
                    }
                },
                onRequestSpeak = { room -> challengeVm.requestToSpeak(room, currentUser) },
                onCancelSpeakRequest = { room -> challengeVm.cancelSpeakRequest(room) },
                onApproveSpeakRequest = { room, targetUid -> challengeVm.approveSpeakerRequest(room, targetUid) },
                onRejectSpeakRequest = { room, targetUid -> challengeVm.rejectSpeakRequest(room, targetUid) },
                onToggleGlobalMicLock = { room, lock -> challengeVm.toggleGlobalMicLock(room, lock) },
                onToggleSpeakerMicMute = { room, targetUid, mute -> challengeVm.toggleSpeakerMicMute(room, targetUid, mute) },
                onDemoteSpeakerToViewer = { room, targetUid -> challengeVm.demoteSpeakerToViewer(room, targetUid) },
                onKickParticipant = { room, targetUid -> challengeVm.kickParticipant(room, targetUid) },
                onToggleRoomStatus = { room, active -> challengeVm.setRoomStatus(room, active) },
                onBroadcastPublicCall = { room -> challengeVm.broadcastPublicCall(room, currentUser) },
                onUpdateTopicImage = { room, img -> challengeVm.updateTopicImage(room, currentUser, img) },
                onDeleteRoom = { room ->
                    challengeVm.deleteChallengeRoom(room) {
                        navController.popBackStack()
                    }
                },
                onSpeakingStateChange = { rId, speaking, name ->
                    challengeVm.setSpeakingState(rId, speaking, name)
                },
                onSendMessage = { room, content, img, audio, duration, reply, onSent ->
                    challengeVm.sendMessage(
                        room = room,
                        author = currentUser,
                        content = content,
                        imageBase64 = img,
                        audioBase64 = audio,
                        audioDurationSec = duration,
                        replyToId = reply?.messageId.orEmpty(),
                        replyToAuthorName = reply?.authorName.orEmpty(),
                        replyToPreview = reply?.preview.orEmpty(),
                        onSent = onSent
                    )
                },
                onReactMessage = { rId, msg, emoji -> challengeVm.toggleMessageReaction(rId, msg, emoji) },
                onDeleteMessage = { rId, msgId -> challengeVm.deleteMessage(rId, msgId) },
                onReportRoom = { room ->
                    pendingReport = PendingReportTarget(
                        targetType = ReportTargetType.CHALLENGE_ROOM,
                        targetId = room.id,
                        parentId = room.inviteCode,
                        targetAuthorId = room.hostId,
                        targetAuthorName = room.hostName,
                        preview = room.title,
                        imageBase64 = room.topicImageBase64
                    )
                },
                onLaunchQuizRound = { room, q, opts, correctIdx, dur ->
                    challengeVm.launchQuizRound(room, currentUser, q, opts, correctIdx, dur)
                },
                onSubmitQuizAnswer = { room, optIdx ->
                    challengeVm.submitQuizAnswer(room, optIdx, currentUser)
                },
                onAwardPoints = { room, targetUid, delta ->
                    challengeVm.awardParticipantPoints(room, targetUid, delta)
                },
                onReportMessage = { msg ->
                    pendingReport = PendingReportTarget(
                        targetType = ReportTargetType.CHALLENGE_MESSAGE,
                        targetId = msg.id,
                        parentId = msg.roomId,
                        targetAuthorId = msg.authorId,
                        targetAuthorName = msg.authorName,
                        preview = msg.content.ifBlank { if (msg.hasVoiceNote()) "مشاركة صوتية" else "صورة" },
                        imageBase64 = msg.imageBase64
                    )
                },
                onAuthorClick = { uid ->
                    if (uid == currentUser.uid) {
                        selectedBottomTab = MainBottomTab.PROFILE
                        navController.popBackStack(ROUTE_MAIN, inclusive = false)
                    } else {
                        navController.navigate("peer_profile/$uid")
                    }
                },
                isAdmin = isAdmin
            )
        }

        composable(ROUTE_GENERAL_CHAT) {
            val activeCohortId by roomsChatVm.activeCohortId.collectAsStateWithLifecycle()
            val cohortMessagesState by roomsChatVm.cohortMessagesState.collectAsStateWithLifecycle()
            val hasMoreOlderCohort by roomsChatVm.hasMoreOlderCohort.collectAsStateWithLifecycle()
            val isLoadingOlderCohort by roomsChatVm.isLoadingOlderCohort.collectAsStateWithLifecycle()

            LaunchedEffect(currentUser.role, currentUser.cohortKey, activeCohortId, isAdmin) {
                if (!currentUser.isTeacherRole && !isAdmin && currentUser.cohortKey.isNotBlank() && activeCohortId != currentUser.cohortKey) {
                    roomsChatVm.setCohortId(currentUser.cohortKey, currentUser)
                }
            }

            GeneralChatScreen(
                currentUser = currentUser,
                activeCohortId = activeCohortId,
                messagesState = cohortMessagesState,
                onBack = { navController.popBackStack() },
                onSelectCohort = { roomsChatVm.setCohortId(it, currentUser, bypassStudentLock = isAdmin) },
                onSendMessage = { content, imageBase64, reply, onSent ->
                    roomsChatVm.sendCohortMessage(
                        author = currentUser,
                        content = content,
                        imageBase64 = imageBase64,
                        replyToId = reply?.messageId.orEmpty(),
                        replyToAuthorName = reply?.authorName.orEmpty(),
                        replyToPreview = reply?.preview.orEmpty(),
                        bypassStudentLock = isAdmin,
                        onSent = onSent
                    )
                },
                onReactMessage = { msg, emoji ->
                    roomsChatVm.toggleCohortReaction(msg, emoji)
                },
                onDeleteMessage = { msgId ->
                    roomsChatVm.deleteCohortMessage(msgId)
                },
                onAuthorClick = { uid ->
                    if (uid == currentUser.uid) {
                        selectedBottomTab = MainBottomTab.PROFILE
                        navController.popBackStack(ROUTE_MAIN, inclusive = false)
                    } else {
                        navController.navigate("peer_profile/$uid")
                    }
                },
                onReportMessage = { msg ->
                    pendingReport = PendingReportTarget(
                        targetType = ReportTargetType.CHAT_MESSAGE,
                        targetId = msg.id,
                        parentId = msg.cohortId,
                        targetAuthorId = msg.authorId,
                        targetAuthorName = msg.authorName,
                        preview = msg.content.ifBlank { if (msg.hasVoiceNote()) "رسالة صوتية" else "صورة مرفقة" },
                        imageBase64 = msg.imageBase64
                    )
                },
                isRestricted = isMessagingRestricted,
                restrictionBannerText = restrictionBannerText,
                onOpenAppealClick = if (isMessagingRestricted) { { showAppealDialog = true } } else null,
                onReportImage = { msg ->
                    pendingReport = PendingReportTarget(
                        targetType = ReportTargetType.IMAGE,
                        targetId = msg.id,
                        parentId = "cohort:${msg.cohortId}",
                        targetAuthorId = msg.authorId,
                        targetAuthorName = msg.authorName,
                        preview = "صورة في دردشة الشعبة",
                        imageBase64 = msg.imageBase64
                    )
                },
                hasMoreOlder = hasMoreOlderCohort,
                isLoadingOlder = isLoadingOlderCohort,
                onLoadOlder = { roomsChatVm.loadOlderCohortMessages() },
                onSendVoice = { audioB64, durSec, reply, onSent ->
                    roomsChatVm.sendCohortMessage(
                        author = currentUser,
                        content = "",
                        audioBase64 = audioB64,
                        audioDurationSec = durSec,
                        replyToId = reply?.messageId.orEmpty(),
                        replyToAuthorName = reply?.authorName.orEmpty(),
                        replyToPreview = reply?.preview.orEmpty(),
                        bypassStudentLock = isAdmin,
                        onSent = onSent
                    )
                },
                isAdmin = isAdmin
            )
        }

        composable(ROUTE_TEACHER_GROUP) {
            val teacherMsgsState by roomsChatVm.teacherGroupMessagesState.collectAsStateWithLifecycle()
            val hasMoreOlderTeacher by roomsChatVm.hasMoreOlderTeacherGroup.collectAsStateWithLifecycle()
            val isLoadingOlderTeacher by roomsChatVm.isLoadingOlderTeacherGroup.collectAsStateWithLifecycle()
            if (!currentUser.isTeacherRole && !isAdmin) {
                Scaffold(
                    containerColor = SurfaceBackground,
                    topBar = {
                        TopAppBar(
                            title = { Text("مجموعة الأساتذة") },
                            navigationIcon = {
                                IconButton(onClick = { navController.popBackStack() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = CardWhite)
                        )
                    }
                ) { inner ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(inner)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(colors = CardDefaults.cardColors(containerColor = CardWhite)) {
                            Text(
                                text = "مجموعة أساتذة المادة والمستوى مخصصة لحسابات الأساتذة فقط.",
                                modifier = Modifier.padding(20.dp),
                                color = SlateText
                            )
                        }
                    }
                }
            } else {
                TeacherGroupChatScreen(
                    currentUser = currentUser,
                    messagesState = teacherMsgsState,
                    onBack = { navController.popBackStack() },
                    onSelectGroup = { subject, levelCode ->
                        adminTeacherSubject = subject
                        adminTeacherCycle = levelCode
                        roomsChatVm.setTeacherGroup(subject, levelCode, bypassSubjectLock = isAdmin)
                    },
                    onSendMessage = { content, imageBase64, reply, onSent ->
                        roomsChatVm.sendTeacherGroupMessage(
                            author = currentUser,
                            content = content,
                            imageBase64 = imageBase64,
                            replyToId = reply?.messageId.orEmpty(),
                            replyToAuthorName = reply?.authorName.orEmpty(),
                            replyToPreview = reply?.preview.orEmpty(),
                            onSent = onSent
                        )
                    },
                    onReactMessage = { msg, emoji ->
                        roomsChatVm.toggleTeacherGroupReaction(msg, emoji)
                    },
                    onDeleteMessage = { msgId ->
                        roomsChatVm.deleteTeacherGroupMessage(msgId)
                    },
                    onAuthorClick = { uid ->
                        if (uid == currentUser.uid) {
                            selectedBottomTab = MainBottomTab.PROFILE
                            navController.popBackStack(ROUTE_MAIN, inclusive = false)
                        } else {
                            navController.navigate("peer_profile/$uid")
                        }
                    },
                    onReportMessage = { msg ->
                        pendingReport = PendingReportTarget(
                            targetType = ReportTargetType.CHAT_MESSAGE,
                            targetId = msg.id,
                            parentId = msg.cohortId,
                            targetAuthorId = msg.authorId,
                            targetAuthorName = msg.authorName,
                            preview = msg.content.ifBlank { if (msg.hasVoiceNote()) "رسالة صوتية" else "صورة مرفقة" },
                            imageBase64 = msg.imageBase64
                        )
                    },
                    onReportImage = { msg ->
                        pendingReport = PendingReportTarget(
                            targetType = ReportTargetType.IMAGE,
                            targetId = msg.id,
                            parentId = "cohort:${msg.cohortId}",
                            targetAuthorId = msg.authorId,
                            targetAuthorName = msg.authorName,
                            preview = "صورة في مجموعة الأساتذة",
                            imageBase64 = msg.imageBase64
                        )
                    },
                    isRestricted = isMessagingRestricted,
                    restrictionBannerText = restrictionBannerText,
                    onOpenAppealClick = if (isMessagingRestricted) { { showAppealDialog = true } } else null,
                    hasMoreOlder = hasMoreOlderTeacher,
                    isLoadingOlder = isLoadingOlderTeacher,
                    onLoadOlder = { roomsChatVm.loadOlderTeacherGroupMessages() },
                    onSendVoice = { audioB64, durSec, reply, onSent ->
                        roomsChatVm.sendTeacherGroupMessage(
                            author = currentUser,
                            content = "",
                            audioBase64 = audioB64,
                            audioDurationSec = durSec,
                            replyToId = reply?.messageId.orEmpty(),
                            replyToAuthorName = reply?.authorName.orEmpty(),
                            replyToPreview = reply?.preview.orEmpty(),
                            onSent = onSent
                        )
                    },
                    isAdmin = isAdmin,
                    initialSubject = adminTeacherSubject,
                    initialCycle = adminTeacherCycle
                )
            }
        }

        composable(ROUTE_CHAT_INBOX) {
            var followedPeers by remember { mutableStateOf<List<UserProfile>>(emptyList()) }
            LaunchedEffect(currentUser.uid) {
                feedVm.ensureFollowersLoaded()
            }
            LaunchedEffect(followingIds) {
                followedPeers = feedVm.loadFollowedUsersProfiles(followingIds)
            }
            val loadedRooms = (roomsState as? UiState.Success)?.data.orEmpty()
            val loadedConversations = (conversationsState as? UiState.Success)?.data.orEmpty()

            ChatInboxScreen(
                currentUser = currentUser,
                conversationsState = conversationsState,
                rooms = loadedRooms,
                followedPeers = followedPeers.filter { it.uid !in blockedByMeIds && it.uid !in blockedMeIds },
                onBack = { navController.popBackStack() },
                onOpenGeneralChat = { navController.navigate(ROUTE_GENERAL_CHAT) },
                onOpenRoom = { roomId ->
                    roomsChatVm.openRoom(roomId)
                    navController.navigate("room_detail/$roomId")
                },
                onOpenDirectConversation = { convId ->
                    roomsChatVm.openDirectConversation(convId)
                    navController.navigate("direct_chat/$convId")
                },
                onStartChatWithUser = { peer ->
                    val existing = loadedConversations.firstOrNull {
                        peer.uid in it.participantIds && currentUser.uid in it.participantIds
                    }
                    if (existing != null) {
                        roomsChatVm.openDirectConversation(existing.id)
                        navController.navigate("direct_chat/${existing.id}")
                    } else {
                        roomsChatVm.startDirectChatWithUser(currentUser, peer) { convId ->
                            navController.navigate("direct_chat/$convId")
                        }
                    }
                },
                onStartChatByShortId = { rawShortId ->
                    roomsChatVm.startDirectChatByShortId(currentUser, rawShortId) { convId ->
                        navController.navigate("direct_chat/$convId")
                    }
                },
                onOpenTeacherGroup = { navController.navigate(ROUTE_TEACHER_GROUP) },
                mutualFollowerIds = followingIds.intersect(followerIds),
                peerProfiles = peerProfilesMap
            )
        }

        composable(
            route = ROUTE_DIRECT_CHAT,
            arguments = listOf(navArgument("conversationId") { type = NavType.StringType })
        ) { backStackEntry ->
            val convId = backStackEntry.arguments?.getString("conversationId").orEmpty()
            LaunchedEffect(convId) {
                feedVm.ensureFollowersLoaded()
                if (convId.isNotBlank()) {
                    roomsChatVm.openDirectConversation(convId)
                    roomsChatVm.markDirectChatRead(convId)
                }
            }
            val convState by roomsChatVm.activeDirectConversationState.collectAsStateWithLifecycle()
            val dmMessagesState by roomsChatVm.directMessagesState.collectAsStateWithLifecycle()
            val hasMoreOlderDirect by roomsChatVm.hasMoreOlderDirect.collectAsStateWithLifecycle()
            val isLoadingOlderDirect by roomsChatVm.isLoadingOlderDirect.collectAsStateWithLifecycle()

            val conv = (convState as? UiState.Success)?.data
            val fallbackPeerUid = remember(convId, currentUser.uid) {
                when {
                    convId.startsWith("${currentUser.uid}_") -> convId.removePrefix("${currentUser.uid}_")
                    convId.endsWith("_${currentUser.uid}") -> convId.removeSuffix("_${currentUser.uid}")
                    else -> convId.split("_").firstOrNull { it.isNotBlank() && it != currentUser.uid }.orEmpty()
                }
            }
            val peerUid = conv?.participantIds?.firstOrNull { it != currentUser.uid }
                ?.takeIf { it.isNotBlank() } ?: fallbackPeerUid
            val peerName = conv?.participantNames?.get(peerUid).orEmpty().ifBlank { "المستخدم" }

            val youFollowPeer = peerUid.isNotBlank() && peerUid in followingIds
            val peerFollowsYou = peerUid.isNotBlank() && peerUid in followerIds
            val isMutual = youFollowPeer && peerFollowsYou
            val blockedByMe = peerUid.isNotBlank() && peerUid in blockedByMeIds
            val blockedByPeer = peerUid.isNotBlank() && peerUid in blockedMeIds
            val canSend = (peerUid.isBlank() || isMutual) && !blockedByMe && !blockedByPeer && !isMessagingRestricted && !currentUser.suspended
            val disabledReason = when {
                blockedByMe -> "لقد قمت بحظر هذا المستخدم. قم بإلغاء الحظر أولاً لاستئناف المراسلة."
                blockedByPeer -> "لا يمكنك إرسال رسائل لهذا المستخدم حالياً."
                isMessagingRestricted -> restrictionBannerText
                peerUid.isNotBlank() && !isMutual -> "لا يمكنك إرسال رسالة لهذا المستخدم حتى يقوم بمتابعتك أيضاً."
                else -> ""
            }

            DirectChatScreen(
                currentUser = currentUser,
                conversationState = convState,
                messagesState = dmMessagesState,
                onBack = { navController.popBackStack() },
                onPeerProfileClick = { uid ->
                    navController.navigate("peer_profile/$uid")
                },
                onSendMessage = { pUid, content, imageBase64, reply, onSent ->
                    roomsChatVm.sendDirectMessage(
                        convId = convId,
                        sender = currentUser,
                        peerUid = pUid,
                        content = content,
                        imageBase64 = imageBase64,
                        replyToId = reply?.messageId.orEmpty(),
                        replyToAuthorName = reply?.authorName.orEmpty(),
                        replyToPreview = reply?.preview.orEmpty(),
                        onSent = onSent
                    )
                },
                onReactMessage = { msg, emoji ->
                    roomsChatVm.toggleDirectReaction(convId, msg, emoji)
                },
                onDeleteMessage = { msgId ->
                    roomsChatVm.deleteDirectMessage(convId, msgId)
                },
                onReportMessage = { msg ->
                    pendingReport = PendingReportTarget(
                        targetType = ReportTargetType.DIRECT_MESSAGE,
                        targetId = msg.id,
                        parentId = msg.conversationId,
                        targetAuthorId = msg.senderId,
                        targetAuthorName = msg.senderName,
                        preview = msg.content.ifBlank { if (msg.hasVoiceNote()) "رسالة صوتية" else "صورة مرفقة" },
                        imageBase64 = msg.imageBase64
                    )
                },
                canSendMessage = canSend,
                disabledReasonMessage = disabledReason,
                isBlockedByMe = blockedByMe,
                showFollowBackButton = peerUid.isNotBlank() && !youFollowPeer && !blockedByMe && !blockedByPeer,
                onFollowBackClick = {
                    if (peerUid.isNotBlank()) {
                        feedVm.toggleFollow(currentUser, peerUid)
                    }
                },
                onToggleBlockUser = {
                    if (peerUid.isNotBlank()) {
                        feedVm.toggleBlockUser(peerUid, peerName)
                    }
                },
                onReportUser = {
                    if (peerUid.isNotBlank()) {
                        pendingReport = PendingReportTarget(
                            targetType = ReportTargetType.USER,
                            targetId = peerUid,
                            parentId = "",
                            targetAuthorId = peerUid,
                            targetAuthorName = peerName,
                            preview = "إبلاغ عن حساب المستخدم"
                        )
                    }
                },
                onReportImage = { msg ->
                    pendingReport = PendingReportTarget(
                        targetType = ReportTargetType.IMAGE,
                        targetId = msg.id,
                        parentId = "dm:${msg.conversationId}",
                        targetAuthorId = msg.senderId,
                        targetAuthorName = msg.senderName,
                        preview = "صورة في محادثة خاصة",
                        imageBase64 = msg.imageBase64
                    )
                },
                onOpenAppealClick = if (isMessagingRestricted) { { showAppealDialog = true } } else null,
                hasMoreOlder = hasMoreOlderDirect,
                isLoadingOlder = isLoadingOlderDirect,
                onLoadOlder = { roomsChatVm.loadOlderDirectMessages(convId) },
                fallbackPeerUid = peerUid,
                peerProfile = peerProfilesMap[peerUid],
                onSendVoice = { pUid, audioB64, durSec, reply, onSent ->
                    roomsChatVm.sendDirectMessage(
                        convId = convId,
                        sender = currentUser,
                        peerUid = pUid,
                        content = "",
                        audioBase64 = audioB64,
                        audioDurationSec = durSec,
                        replyToId = reply?.messageId.orEmpty(),
                        replyToAuthorName = reply?.authorName.orEmpty(),
                        replyToPreview = reply?.preview.orEmpty(),
                        onSent = onSent
                    )
                }
            )
        }

        composable(
            route = ROUTE_PEER_PROFILE,
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) { backStackEntry ->
            val targetUid = backStackEntry.arguments?.getString("userId").orEmpty()
            var profileState by remember(targetUid) { mutableStateOf<UiState<UserProfile?>>(UiState.Loading) }
            var retryNonce by remember(targetUid) { mutableIntStateOf(0) }
            val peerPostsFlow = remember(targetUid) { feedVm.observeUserPosts(targetUid) }
            val peerPosts by peerPostsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
            val loadedConversations = (conversationsState as? UiState.Success)?.data.orEmpty()

            LaunchedEffect(targetUid, retryNonce) {
                val cached = peerProfilesMap[targetUid]
                if (cached != null && retryNonce == 0) {
                    profileState = UiState.Success(cached)
                    return@LaunchedEffect
                }
                profileState = UiState.Loading
                val res = feedVm.loadUserProfileResult(targetUid)
                res.onSuccess { fetched ->
                    if (fetched != null) {
                        peerProfilesMap = peerProfilesMap + (targetUid to fetched)
                    }
                    profileState = UiState.Success(fetched)
                }.onFailure { err ->
                    if (cached != null) {
                        profileState = UiState.Success(cached)
                    } else {
                        profileState = UiState.Error(
                            formatFirestoreUserMessage(err, "تعذر تحميل الملف الشخصي")
                        )
                    }
                }
            }

            val loaded = (profileState as? UiState.Success)?.data

            Scaffold(
                containerColor = SurfaceBackground,
                topBar = {
                    TopAppBar(
                        title = { Text(loaded?.fullName ?: "الملف الشخصي") },
                        navigationIcon = {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = CardWhite)
                    )
                }
            ) { inner ->
                Box(modifier = Modifier.padding(inner)) {
                    when (val state = profileState) {
                        is UiState.Loading -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = RoyalBlue)
                            }
                        }

                        is UiState.Error -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = "تعذر فتح الملف الشخصي",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = DangerRed
                                        )
                                        Text(
                                            text = state.message,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = SlateText,
                                            textAlign = TextAlign.Center
                                        )
                                        Button(
                                            onClick = { retryNonce++ },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("إعادة المحاولة")
                                        }
                                        OutlinedButton(
                                            onClick = { navController.popBackStack() },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("رجوع")
                                        }
                                    }
                                }
                            }
                        }

                        is UiState.Success -> {
                            val peer = state.data
                            if (peer == null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Card(
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = CardWhite)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(20.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Text(
                                                text = "لم يتم العثور على هذا الملف الشخصي",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center
                                            )
                                            OutlinedButton(
                                                onClick = { navController.popBackStack() },
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("رجوع")
                                            }
                                        }
                                    }
                                }
                            } else {
                                ProfileScreen(
                                    profile = peer,
                                    currentUser = currentUser,
                                    isOwnProfile = false,
                                    isAdmin = isAdmin,
                                    isFollowing = targetUid in followingIds,
                                    userPosts = peerPosts,
                                    bookmarkedPosts = emptyList(),
                                    likedPostIds = likedPostIds,
                                    bookmarkedPostIds = bookmarkedPostIds,
                                    onCopyIdFeedback = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                    onToggleFollow = {
                                        feedVm.toggleFollow(currentUser, targetUid) {
                                            scope.launch {
                                                feedVm.loadUserProfileResult(targetUid).onSuccess { refreshed ->
                                                    if (refreshed != null) {
                                                        profileState = UiState.Success(refreshed)
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    onMessagePeerClick = {
                                        val existing = loadedConversations.firstOrNull {
                                            targetUid in it.participantIds && currentUser.uid in it.participantIds
                                        }
                                        if (existing != null) {
                                            roomsChatVm.openDirectConversation(existing.id)
                                            navController.navigate("direct_chat/${existing.id}")
                                        } else {
                                            roomsChatVm.startDirectChatWithUser(currentUser, peer) { convId ->
                                                navController.navigate("direct_chat/$convId")
                                            }
                                        }
                                    },
                                    onUpdateBioAndName = { _, _, _ -> },
                                    onOpenAdminDashboard = {},
                                    onOpenAboutPrivacy = { tab -> navController.navigate("about_privacy/$tab") },
                                    onSignOut = {},
                                    onAuthorClick = {},
                                    onLikeClick = { post -> feedVm.toggleLike(post, currentUser) },
                                    onCommentClick = { post -> feedVm.openComments(post) },
                                    onBookmarkClick = { postId -> feedVm.toggleBookmark(postId) },
                                    onReportClick = { post ->
                                        pendingReport = PendingReportTarget(
                                            targetType = ReportTargetType.POST,
                                            targetId = post.id,
                                            parentId = "",
                                            targetAuthorId = post.authorId,
                                            targetAuthorName = post.authorName,
                                            preview = post.content,
                                            imageBase64 = post.imageBase64
                                        )
                                    },
                                    onDeleteClick = {},
                                    onLoadBookmarks = {},
                                    followsYou = targetUid in followerIds,
                                    isBlockedByMe = targetUid in blockedByMeIds,
                                    isBlockedByPeer = targetUid in blockedMeIds,
                                    onToggleBlock = {
                                        feedVm.toggleBlockUser(targetUid, peer.fullName)
                                    },
                                    onReportUser = {
                                        pendingReport = PendingReportTarget(
                                            targetType = ReportTargetType.USER,
                                            targetId = targetUid,
                                            parentId = "",
                                            targetAuthorId = targetUid,
                                            targetAuthorName = peer.fullName,
                                            preview = "إبلاغ عن الملف الشخصي"
                                        )
                                    },
                                    onReportPostImage = { post ->
                                        pendingReport = PendingReportTarget(
                                            targetType = ReportTargetType.IMAGE,
                                            targetId = post.id,
                                            parentId = "post:${post.id}",
                                            targetAuthorId = post.authorId,
                                            targetAuthorName = post.authorName,
                                            preview = "صورة في منشور: ${post.title.ifBlank { post.content.take(80) }}",
                                            imageBase64 = post.imageBase64
                                        )
                                    },
                                    firestoreDb = feedVm.firestoreDb(),
                                    onOpenVideoInReels = {},
                                    onOpenFollowers = {
                                        userListMode = UserListSheetMode.Followers(peer.uid, peer.fullName)
                                    },
                                    onOpenFollowing = {
                                        userListMode = UserListSheetMode.Following(peer.uid, peer.fullName)
                                    },
                                    onShowLikersClick = { post -> userListMode = UserListSheetMode.Likers(post) },
                                    onVotePoll = { post, idx -> feedVm.voteOnPoll(post, idx) }
                                )
                            }
                        }
                    }
                }
            }
        }

        composable(ROUTE_ADMIN) {
            val adminVm: AdminViewModel = viewModel(
                key = "admin_${currentUser.uid}_$isSuperAdmin",
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val db = MimoFirestoreProvider.get(app)
                        AdminViewModel(FirestoreRepository(db), isSuperAdmin)
                    }
                }
            )
            LaunchedEffect(currentUser.fullName) {
                adminVm.updateActorDisplayName(currentUser.fullName)
            }
            var activeRouteAdminTab by remember { mutableStateOf("REPORTS") }
            val reportsState by if (activeRouteAdminTab == "REPORTS" || activeRouteAdminTab == "IMAGES") {
                adminVm.reportsState.collectAsStateWithLifecycle()
            } else {
                remember { mutableStateOf<UiState<List<Report>>>(UiState.Success(emptyList())) }
            }
            val usersState by if (activeRouteAdminTab == "CONTROL" || activeRouteAdminTab == "SUPERVISORS") {
                adminVm.allUsersState.collectAsStateWithLifecycle()
            } else {
                remember { mutableStateOf<UiState<List<UserProfile>>>(UiState.Success(emptyList())) }
            }
            val postsState by if (activeRouteAdminTab == "CONTROL") {
                adminVm.allPostsState.collectAsStateWithLifecycle()
            } else {
                remember { mutableStateOf<UiState<List<Post>>>(UiState.Success(emptyList())) }
            }
            val roomsState by if (activeRouteAdminTab == "CONTROL") {
                adminVm.allRoomsState.collectAsStateWithLifecycle()
            } else {
                remember { mutableStateOf<UiState<List<PrivateRoom>>>(UiState.Success(emptyList())) }
            }
            val challengeRoomsState by if (activeRouteAdminTab == "CONTROL") {
                adminVm.allChallengeRoomsState.collectAsStateWithLifecycle()
            } else {
                remember { mutableStateOf<UiState<List<ChallengeRoom>>>(UiState.Success(emptyList())) }
            }
            val dailyVisitsState by if (activeRouteAdminTab == "DAILY_VISITS") {
                adminVm.dailyVisitsState.collectAsStateWithLifecycle()
            } else {
                remember { mutableStateOf<UiState<List<DailyVisitRecord>>>(UiState.Success(emptyList())) }
            }
            val selectedVisitDateKey by adminVm.selectedVisitDateKey.collectAsStateWithLifecycle()
            val announcementsState by if (activeRouteAdminTab == "ANNOUNCEMENTS") {
                adminVm.announcementsState.collectAsStateWithLifecycle()
            } else {
                remember { mutableStateOf<UiState<List<Announcement>>>(UiState.Success(emptyList())) }
            }
            val adsState by if (activeRouteAdminTab == "ADS") {
                adminVm.adsState.collectAsStateWithLifecycle()
            } else {
                remember { mutableStateOf<UiState<List<SponsoredAd>>>(UiState.Success(emptyList())) }
            }
            val adminAdSettings by if (activeRouteAdminTab == "ADS") {
                adminVm.adSettingsState.collectAsStateWithLifecycle()
            } else {
                remember { mutableStateOf(AdSettings()) }
            }
            val moderationLogsState by if (activeRouteAdminTab == "MODERATION") {
                adminVm.moderationLogsState.collectAsStateWithLifecycle()
            } else {
                remember { mutableStateOf<UiState<List<ModerationLogEntry>>>(UiState.Success(emptyList())) }
            }
            val moderationQueueState by if (activeRouteAdminTab == "MODERATION" || activeRouteAdminTab == "IMAGES") {
                adminVm.moderationQueueState.collectAsStateWithLifecycle()
            } else {
                remember { mutableStateOf<UiState<List<ModerationQueueItem>>>(UiState.Success(emptyList())) }
            }
            val userWarningsState by if (activeRouteAdminTab == "MODERATION") {
                adminVm.userWarningsState.collectAsStateWithLifecycle()
            } else {
                remember { mutableStateOf<UiState<List<UserWarningStatus>>>(UiState.Success(emptyList())) }
            }
            val moderationConfig by if (activeRouteAdminTab == "MODERATION") {
                adminVm.moderationConfigState.collectAsStateWithLifecycle()
            } else {
                remember { mutableStateOf(ModerationConfig()) }
            }
            val uploadedImagesState by if (activeRouteAdminTab == "IMAGES") {
                adminVm.uploadedImagesState.collectAsStateWithLifecycle()
            } else {
                remember { mutableStateOf<UiState<List<UploadedImageRecord>>>(UiState.Success(emptyList())) }
            }
            val supervisorsState by if (activeRouteAdminTab == "SUPERVISORS" || activeRouteAdminTab == "CONTROL") {
                adminVm.supervisorsState.collectAsStateWithLifecycle()
            } else {
                remember { mutableStateOf<UiState<List<AdminRoleRecord>>>(UiState.Success(emptyList())) }
            }
            val supervisorLogsState by if (activeRouteAdminTab == "SUPERVISORS") {
                adminVm.supervisorLogsState.collectAsStateWithLifecycle()
            } else {
                remember { mutableStateOf<UiState<List<SupervisorActivityLog>>>(UiState.Success(emptyList())) }
            }
            val isSubmitting by adminVm.isSubmitting.collectAsStateWithLifecycle()
            val adminMsg by adminVm.adminMessage.collectAsStateWithLifecycle()
            val aiTestState by adminVm.aiTestState.collectAsStateWithLifecycle()
            AdminDashboardScreen(
                isAdmin = isAdmin,
                isSuperAdmin = isSuperAdmin,
                currentUid = currentUser.uid,
                adminDisplayName = currentUser.fullName,
                reportsState = reportsState,
                usersState = usersState,
                postsState = postsState,
                roomsState = roomsState,
                announcementsState = announcementsState,
                adsState = adsState,
                adSettings = adminAdSettings,
                isSubmitting = isSubmitting,
                adminMessage = adminMsg,
                onClearMessage = { adminVm.clearMessage() },
                onBack = { navController.popBackStack() },
                onResolveAndDelete = { adminVm.resolveAndDelete(it) },
                onDismissReport = { adminVm.dismissReport(it) },
                onSuspendUser = { uid, suspend -> adminVm.suspendUser(uid, suspend) },
                onVerifyTeacher = { uid, verified -> adminVm.verifyTeacher(uid, verified) },
                onDeleteUser = { adminVm.deleteUser(it) },
                onDeletePost = { adminVm.deletePost(it) },
                onDeleteRoom = { adminVm.deleteRoom(it) },
                onSendAnnouncement = { sender, title, msg, prio, aud, wilaya, cohort, onDone ->
                    adminVm.sendAnnouncement(sender, title, msg, prio, aud, wilaya, cohort, onDone)
                },
                onDeleteAnnouncement = { adminVm.deleteAnnouncement(it) },
                onCreateAd = { title, desc, adv, cta, url, img, place, aud, wilaya, cohort, onDone ->
                    adminVm.createSponsoredAd(title, desc, adv, cta, url, img, place, aud, wilaya, cohort, onDone)
                },
                onToggleAdActive = { id, active -> adminVm.toggleAdActive(id, active) },
                onDeleteAd = { adminVm.deleteAd(it) },
                onSaveAdSettings = { adminVm.saveAdSettings(it) },
                moderationLogsState = moderationLogsState,
                moderationQueueState = moderationQueueState,
                userWarningsState = userWarningsState,
                moderationConfig = moderationConfig,
                onApproveQueueItem = { adminVm.approveModerationQueueItem(it) },
                onRejectAndDeleteQueueItem = { adminVm.rejectAndDeleteQueueItem(it) },
                onLiftPenaltyAndApproveAppeal = { uid, reset -> adminVm.liftUserPenaltyAndApproveAppeal(uid, reset) },
                onRejectAppeal = { adminVm.rejectUserAppeal(it) },
                onSaveModerationConfig = { adminVm.saveModerationConfig(it) },
                uploadedImagesState = uploadedImagesState,
                onDeleteUploadedImage = { adminVm.deleteUploadedImage(it) },
                supervisorsState = supervisorsState,
                supervisorLogsState = supervisorLogsState,
                onToggleSupervisor = { targetUser, enable -> adminVm.setSupervisorStatus(targetUser, enable) },
                onSeedCommunity = { adminVm.seedCommunityContent() },
                aiTestState = aiTestState,
                onRunAiModerationTest = { adminVm.runAiModerationTest(it) },
                onClearAiTestResult = { adminVm.clearAiTestResult() },
                challengeRoomsState = challengeRoomsState,
                dailyVisitsState = dailyVisitsState,
                selectedVisitDateKey = selectedVisitDateKey,
                onSelectVisitDateKey = { adminVm.selectVisitDateKey(it) },
                onDeleteChallengeRoom = { adminVm.deleteChallengeRoom(it) },
                onOpenCohortChat = { cohortId ->
                    roomsChatVm.setCohortId(cohortId, currentUser, bypassStudentLock = true)
                    navController.navigate(ROUTE_GENERAL_CHAT)
                },
                onOpenTeacherGroup = { subject, cycle ->
                    adminTeacherSubject = subject
                    adminTeacherCycle = cycle
                    roomsChatVm.setTeacherGroup(subject, cycle, bypassSubjectLock = true)
                    navController.navigate(ROUTE_TEACHER_GROUP)
                },
                onOpenRoom = { roomId ->
                    roomsChatVm.openRoom(roomId)
                    navController.navigate("room_detail/$roomId")
                },
                onOpenChallengeRoom = { roomId ->
                    challengeVm.openChallenge(roomId)
                    navController.navigate("challenge_detail/$roomId")
                },
                onActiveTabChanged = { activeRouteAdminTab = it },
                coursesState = coursesState,
                courseEnrollmentsState = courseEnrollmentsState,
                coursesBusy = coursesBusy,
                onCreateCourse = { course, onDone -> coursesVm.createCourse(course, currentUser.uid, onDone) },
                onUpdateCourse = { course, onDone -> coursesVm.updateCourse(course, onDone) },
                onToggleCourseOpen = { course -> coursesVm.toggleCourseOpen(course) },
                onDeleteCourse = { id -> coursesVm.deleteCourse(id) },
                onWatchCourseEnrollments = { id -> coursesVm.watchCourseEnrollments(id) },
                onStopWatchingCourseEnrollments = { coursesVm.stopWatchingEnrollments() },
                onUpdateCourseEnrollmentStatus = { cid, uid, status -> coursesVm.updateEnrollmentStatus(cid, uid, status) }
            )
        }

        composable(
            route = ROUTE_ABOUT_PRIVACY,
            arguments = listOf(navArgument("tab") { type = NavType.IntType })
        ) { backStackEntry ->
            val initialTab = backStackEntry.arguments?.getInt("tab") ?: 0
            AboutAndPrivacyScreen(
                initialTab = initialTab,
                isSignedIn = true,
                isDeletingAccount = isDeletingAccount,
                onDeleteAccount = {
                    sessionVm.deleteAccount(
                        activityContext = context,
                        credentialManager = credentialManagerProvider.value,
                        shortId = currentUser.shortId
                    )
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(ROUTE_STUDY_FOCUS) {
            StudyFocusScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
        if (activeRoute != null && activeRoute != ROUTE_MAIN) {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            )
        }

        if (activeRoute != ROUTE_ADMIN && activeRoute != ROUTE_ABOUT_PRIVACY) {
            IncomingChallengeCallOverlay(
                room = incomingCallRoom,
                onAcceptSpeak = { room ->
                    challengeVm.joinPublicChallenge(room.id, currentUser, asSpeaker = true) { joined ->
                        navController.navigate("challenge_detail/${joined.id}")
                    }
                },
                onWatchSpectator = { room ->
                    challengeVm.joinPublicChallenge(room.id, currentUser, asSpeaker = false) { joined ->
                        navController.navigate("challenge_detail/${joined.id}")
                    }
                },
                onDismiss = { room ->
                    challengeVm.dismissIncomingCall(room.id)
                },
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }

    if (showCreatePostSheet) {
        CreatePostSheet(
            currentUser = currentUser,
            isPublishing = isPublishing,
            uploadProgress = uploadProgress,
            defaultGeneralAudience = selectedFeedTab == FeedTab.PUBLIC,
            defaultIsReelMode = createPostAsReelMode,
            onDismiss = {
                showCreatePostSheet = false
                createPostAsReelMode = false
            },
            onPublish = { subjectTag, title, postType, content, imgs, targetCohortKey, videoResult, publishAsReel, pollQuestion, pollOptions, pollCorrectIndex ->
                feedVm.createPost(
                    author = currentUser,
                    subjectTag = subjectTag,
                    title = title,
                    postType = postType,
                    content = content,
                    imagesBase64 = imgs,
                    targetCohortKey = targetCohortKey,
                    videoFile = videoResult?.outputFile,
                    videoThumbnailBase64 = videoResult?.thumbnailBase64.orEmpty(),
                    videoDurationSec = videoResult?.durationSec ?: 0L,
                    videoSizeBytes = videoResult?.compressedBytes ?: 0L,
                    reelPost = publishAsReel,
                    pollQuestion = pollQuestion,
                    pollOptions = pollOptions,
                    pollCorrectIndex = pollCorrectIndex
                ) {
                    showCreatePostSheet = false
                    createPostAsReelMode = false
                }
            },
            onStartBackgroundVideoPublish = { subjectTag, title, postType, content, targetCohortKey, sourceUri, preset, precompressedResult, publishAsReel, pollQuestion, pollOptions, pollCorrectIndex ->
                MediaUploadCoordinator.enqueueVideoPost(
                    context = context,
                    request = VideoPublishRequest(
                        jobId = UUID.randomUUID().toString(),
                        author = currentUser,
                        subjectTag = subjectTag,
                        title = title,
                        postType = postType,
                        content = content,
                        targetCohortKey = targetCohortKey,
                        sourceUri = sourceUri,
                        preset = preset,
                        precompressedResult = precompressedResult,
                        publishAsReel = publishAsReel,
                        pollQuestion = pollQuestion,
                        pollOptions = pollOptions,
                        pollCorrectIndex = pollCorrectIndex
                    )
                )
                showCreatePostSheet = false
                createPostAsReelMode = false
            }
        )
    }

    selectedPostForComments?.let { post ->
        CommentsBottomSheet(
            post = post,
            commentsState = commentsState,
            isSending = isSendingComment,
            feedbackMessage = commentFeedbackMessage,
            onClearFeedback = { feedVm.clearCommentFeedback() },
            onDismiss = { feedVm.closeComments() },
            onAddComment = { text, onDone ->
                feedVm.addComment(post, currentUser, text, onDone)
            },
            onReportComment = { comment ->
                pendingReport = PendingReportTarget(
                    targetType = ReportTargetType.COMMENT,
                    targetId = comment.id,
                    parentId = comment.postId,
                    targetAuthorId = comment.authorId,
                    targetAuthorName = comment.authorName,
                    preview = comment.content
                )
            },
            onAuthorClick = { uid ->
                feedVm.closeComments()
                if (uid == currentUser.uid) {
                    selectedBottomTab = MainBottomTab.PROFILE
                    if (activeRoute != ROUTE_MAIN) {
                        navController.popBackStack(ROUTE_MAIN, inclusive = false)
                    }
                } else {
                    navController.navigate("peer_profile/$uid")
                }
            }
        )
    }

    userListMode?.let { mode ->
        val (sheetTitle, emptyMsg) = when (mode) {
            is UserListSheetMode.Likers -> "المتفاعلون مع المنشور" to "لا يوجد متفاعلون بعد"
            is UserListSheetMode.Followers -> "متابعو ${mode.name}" to "لا يوجد متابعون حتى الآن"
            is UserListSheetMode.Following -> "يتابعهم ${mode.name}" to "لا يتابع أحداً حتى الآن"
        }
        UserListBottomSheet(
            title = sheetTitle,
            users = userListUsers,
            isLoading = userListLoading,
            currentUserId = currentUser.uid,
            followingIds = followingIds,
            emptyMessage = emptyMsg,
            onDismiss = { userListMode = null },
            onUserClick = { uid ->
                userListMode = null
                if (uid == currentUser.uid) {
                    selectedBottomTab = MainBottomTab.PROFILE
                    if (activeRoute != ROUTE_MAIN) {
                        navController.popBackStack(ROUTE_MAIN, inclusive = false)
                    }
                } else {
                    navController.navigate("peer_profile/$uid")
                }
            },
            onToggleFollow = { uid -> feedVm.toggleFollow(currentUser, uid) }
        )
    }

    pendingReport?.let { target ->
        ReportModalDialog(
            targetPreview = target.preview,
            onDismiss = { pendingReport = null },
            onSubmit = { reason, details ->
                feedVm.submitReport(
                    reporter = currentUser,
                    targetType = target.targetType,
                    targetId = target.targetId,
                    parentId = target.parentId,
                    targetAuthorId = target.targetAuthorId,
                    targetAuthorName = target.targetAuthorName,
                    preview = target.preview,
                    reason = reason,
                    details = details,
                    imageBase64 = target.imageBase64
                )
                pendingReport = null
            }
        )
    }

    editingPost?.let { postToEdit ->
        EditPostDialog(
            post = postToEdit,
            isTeacherRole = currentUser.isTeacherRole,
            onDismiss = { editingPost = null },
            onSave = { subjectTag, title, postType, content, cohortKey ->
                feedVm.updatePost(postToEdit.id, subjectTag, title, postType, content, cohortKey) {
                    editingPost = null
                }
            }
        )
    }

    activeInterstitialAd?.let { interstitialAd ->
        SponsoredInterstitialAdDialog(
            ad = interstitialAd,
            onAdClick = { sessionVm.recordAdClick(it.id) },
            onDismiss = { activeInterstitialAd = null }
        )
    }

    if (showAppealDialog) {
        var modalAppealText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAppealDialog = false },
            title = { Text("تقديم اعتراض على التقييد") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "إذا كنت ترى أن التقييد أو التحذير كان بالخطأ، يمكنك إرسال توضيح ليراجعه المشرف.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate
                    )
                    OutlinedTextField(
                        value = modalAppealText,
                        onValueChange = { if (it.length <= 600) modalAppealText = it },
                        label = { Text("نص الاعتراض") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("modal_appeal_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (modalAppealText.isNotBlank()) {
                            sessionVm.submitModerationAppeal(modalAppealText) {
                                showAppealDialog = false
                            }
                        }
                    },
                    enabled = modalAppealText.isNotBlank(),
                    modifier = Modifier.testTag("modal_submit_appeal_button")
                ) {
                    Text("إرسال الاعتراض")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAppealDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    val modNotice by ModerationNoticeBus.currentNotice.collectAsStateWithLifecycle()
    modNotice?.let { notice ->
        AlertDialog(
            onDismissRequest = { ModerationNoticeBus.dismiss() },
            title = {
                Text(
                    notice.title,
                    color = DangerRed,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "المكان: ${notice.locationLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedSlate
                    )
                    if (notice.itemPreview.isNotBlank()) {
                        Surface(
                            color = InputBackground,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                notice.itemPreview,
                                modifier = Modifier.padding(10.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateText
                            )
                        }
                    }
                    Surface(
                        color = DangerRedContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "سبب الحذف / المنع: ${notice.reason}",
                            modifier = Modifier.padding(10.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = DangerRed,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        "ملاحظة: يتم حذف المحتوى المخالف فقط وإبلاغك بالسبب دون تعليق حسابك تلقائياً.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlate
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { ModerationNoticeBus.dismiss() },
                    modifier = Modifier.testTag("moderation_notice_dismiss_button")
                ) {
                    Text("فهمت")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditPostDialog(
    post: Post,
    isTeacherRole: Boolean,
    onDismiss: () -> Unit,
    onSave: (subjectTag: String, title: String, postType: String, content: String, cohortKey: String) -> Unit
) {
    var selectedType by remember(post.id) {
        mutableStateOf(post.postType.ifBlank { AlgerianData.postTypes.first() })
    }
    var selectedSubject by remember(post.id) { mutableStateOf(post.subjectTag.ifBlank { "عام" }) }
    var selectedCohortKey by remember(post.id) { mutableStateOf(post.cohortKey) }
    var title by remember(post.id) { mutableStateOf(post.title) }
    var content by remember(post.id) { mutableStateOf(post.content) }
    var typeExpanded by remember { mutableStateOf(false) }
    var subjectExpanded by remember { mutableStateOf(false) }
    var cohortExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تعديل الدرس أو الملخص") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExposedDropdownMenuBox(
                    expanded = typeExpanded,
                    onExpandedChange = { typeExpanded = !typeExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("نوع المحتوى") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = typeExpanded,
                        onDismissRequest = { typeExpanded = false }
                    ) {
                        AlgerianData.postTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type) },
                                onClick = {
                                    selectedType = type
                                    typeExpanded = false
                                }
                            )
                        }
                    }
                }
                ExposedDropdownMenuBox(
                    expanded = subjectExpanded,
                    onExpandedChange = { subjectExpanded = !subjectExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedSubject,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("المادة") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subjectExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = subjectExpanded,
                        onDismissRequest = { subjectExpanded = false }
                    ) {
                        (listOf("عام") + AlgerianData.subjects).distinct().forEach { subject ->
                            DropdownMenuItem(
                                text = { Text(subject) },
                                onClick = {
                                    selectedSubject = subject
                                    subjectExpanded = false
                                }
                            )
                        }
                    }
                }
                if (isTeacherRole) {
                    ExposedDropdownMenuBox(
                        expanded = cohortExpanded,
                        onExpandedChange = { cohortExpanded = !cohortExpanded }
                    ) {
                        OutlinedTextField(
                            value = AlgerianData.cohortLabel(selectedCohortKey),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("السنة والشعبة المستهدفة") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = cohortExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = cohortExpanded,
                            onDismissRequest = { cohortExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("المنشورات العامة • للجميع") },
                                onClick = {
                                    selectedCohortKey = AlgerianData.GENERAL_COHORT_KEY
                                    cohortExpanded = false
                                }
                            )
                            AlgerianData.allChatCohorts.forEach { cohort ->
                                DropdownMenuItem(
                                    text = { Text(cohort.labelAr) },
                                    onClick = {
                                        selectedCohortKey = cohort.id
                                        cohortExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 140) title = it },
                    label = { Text("عنوان الدرس أو الملخص") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { if (it.length <= 4000) content = it },
                    label = { Text("نص المحتوى") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (content.isNotBlank()) {
                        onSave(
                            selectedSubject,
                            title,
                            selectedType,
                            content,
                            if (isTeacherRole) selectedCohortKey else ""
                        )
                    }
                },
                enabled = content.isNotBlank()
            ) {
                Text("حفظ التعديل")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

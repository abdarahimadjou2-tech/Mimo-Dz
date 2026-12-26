package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import com.example.model.DirectConversation
import com.example.model.DirectMessage
import com.example.model.Report
import com.example.model.ReportStatus
import com.example.model.ReportTargetType
import com.example.model.UiState
import com.example.model.UploadedImageRecord
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.DirectChatScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RoomsScreen
import com.example.ui.screens.TeacherGroupChatScreen
import com.example.ui.theme.MimoDzTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class ModerationComposeUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `direct chat screen preserves message history and displays mutual follow rejection notice when locked`() {
        val me = UserProfile(uid = "u1", firstName = "أمين", lastName = "بن علي")
        val conv = DirectConversation(
            id = "u1_u2",
            participantIds = listOf("u1", "u2"),
            participantNames = mapOf("u1" to "أمين بن علي", "u2" to "ياسمين")
        )
        val oldMessages = listOf(
            DirectMessage(
                id = "m1",
                conversationId = "u1_u2",
                senderId = "u2",
                senderName = "ياسمين",
                content = "مرحباً أمين، هذا ملخص التاريخ القديم."
            )
        )

        composeRule.setContent {
            MimoDzTheme {
                DirectChatScreen(
                    currentUser = me,
                    conversationState = UiState.Success(conv),
                    messagesState = UiState.Success(oldMessages),
                    onBack = {},
                    onPeerProfileClick = {},
                    onSendMessage = { _, _, _, _, _ -> },
                    onReactMessage = { _, _ -> },
                    onDeleteMessage = {},
                    onReportMessage = {},
                    canSendMessage = false,
                    disabledReasonMessage = "لا يمكنك إرسال رسالة لهذا المستخدم حتى يقوم بمتابعتك أيضاً.",
                    showFollowBackButton = false
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("مرحباً أمين، هذا ملخص التاريخ القديم.").assertIsDisplayed()
        composeRule.onNodeWithTag("dm_locked_banner").assertIsDisplayed()
        composeRule.onNodeWithText("لا يمكنك إرسال رسالة لهذا المستخدم حتى يقوم بمتابعتك أيضاً.").assertIsDisplayed()
    }

    @Test
    fun `profile screen renders mutual follow badge and block report controls`() {
        val me = UserProfile(uid = "u1", firstName = "كريم", lastName = "سالم")
        val peer = UserProfile(
            uid = "u2",
            firstName = "سارة",
            lastName = "مراد",
            wilayaName = "16 - الجزائر",
            cohortKey = "3AS_SCI"
        )

        composeRule.setContent {
            MimoDzTheme {
                ProfileScreen(
                    profile = peer,
                    currentUser = me,
                    isOwnProfile = false,
                    isAdmin = false,
                    isFollowing = true,
                    userPosts = emptyList(),
                    bookmarkedPosts = emptyList(),
                    likedPostIds = emptySet(),
                    bookmarkedPostIds = emptySet(),
                    onCopyIdFeedback = {},
                    onToggleFollow = {},
                    onUpdateBioAndName = { _, _, _ -> },
                    onOpenAdminDashboard = {},
                    onOpenAboutPrivacy = {},
                    onSignOut = {},
                    onAuthorClick = {},
                    onLikeClick = {},
                    onCommentClick = {},
                    onBookmarkClick = {},
                    onReportClick = {},
                    onDeleteClick = {},
                    onLoadBookmarks = {},
                    followsYou = true
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("profile_follow_status_badge").assertIsDisplayed()
        composeRule.onNodeWithText("متابعة متبادلة").assertIsDisplayed()
        composeRule.onNodeWithTag("block_user_button").assertIsDisplayed()
        composeRule.onNodeWithTag("report_user_button").assertIsDisplayed()
    }

    @Test
    fun `rooms screen shows teacher subject and level group card for teachers only`() {
        val teacher = UserProfile(
            uid = "t1",
            firstName = "أحمد",
            lastName = "بن عمر",
            role = UserRole.TEACHER.name,
            subject = "رياضيات",
            level = "3AS",
            cycle = "ثانوي"
        )

        composeRule.setContent {
            MimoDzTheme {
                var selectedSection by remember { mutableIntStateOf(0) }
                RoomsScreen(
                    currentUser = teacher,
                    roomsState = UiState.Success(emptyList()),
                    selectedSectionIndex = selectedSection,
                    onSelectSectionIndex = { selectedSection = it },
                    onOpenRoom = {},
                    onOpenGeneralChat = {},
                    onCreateRoom = { _, _, _, _, _ -> },
                    onOpenTeacherGroup = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("rooms_section_tab_1").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("rooms_open_teacher_group").assertIsDisplayed()
        composeRule.onNodeWithText("مجموعة أساتذة المادة والمستوى").assertIsDisplayed()
    }

    @Test
    fun `teacher group screen locks teacher to own subject and shows only middle and secondary cycles`() {
        val teacher = UserProfile(
            uid = "t_math",
            firstName = "سعيد",
            lastName = "أستاذ",
            role = UserRole.TEACHER.name,
            subject = "رياضيات",
            cycle = "ثانوي"
        )

        composeRule.setContent {
            MimoDzTheme {
                TeacherGroupChatScreen(
                    currentUser = teacher,
                    messagesState = UiState.Success(emptyList()),
                    onBack = {},
                    onSelectGroup = { _, _ -> },
                    onSendMessage = { _, _, _, _ -> },
                    onReactMessage = { _, _ -> },
                    onDeleteMessage = {},
                    onAuthorClick = {},
                    onReportMessage = {},
                    onReportImage = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("teacher_locked_subject_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("teacher_cycle_متوسط").assertIsDisplayed()
        composeRule.onNodeWithTag("teacher_cycle_ثانوي").assertIsDisplayed()
        composeRule.onNodeWithTag("teacher_group_subject_dropdown").assertDoesNotExist()
        composeRule.onNodeWithTag("teacher_group_level_dropdown").assertDoesNotExist()
    }

    @Test
    fun `admin dashboard images tab displays uploaded images and reported images`() {
        val sampleImg = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg=="
        val uploaded = listOf(
            UploadedImageRecord(
                id = "post_1",
                uploaderId = "u1",
                uploaderName = "أمين التلميذ",
                sourceType = "POST",
                sourceId = "1",
                parentId = "3AS_SCI",
                caption = "صورة تمرين الفيزياء",
                imageBase64 = sampleImg
            )
        )
        val reports = listOf(
            Report(
                id = "r1",
                reporterId = "u2",
                reporterName = "سارة",
                targetType = ReportTargetType.IMAGE.name,
                targetId = "1",
                parentId = "post:1",
                targetAuthorId = "u1",
                targetAuthorName = "أمين التلميذ",
                targetContentPreview = "صورة في منشور",
                reason = "محتوى غير لائق",
                imageBase64 = sampleImg,
                status = ReportStatus.PENDING.name
            )
        )

        composeRule.setContent {
            MimoDzTheme {
                AdminDashboardScreen(
                    isAdmin = true,
                    currentUid = "admin1",
                    reportsState = UiState.Success(reports),
                    uploadedImagesState = UiState.Success(uploaded),
                    onBack = {},
                    onResolveAndDelete = {},
                    onDismissReport = {},
                    onSuspendUser = { _, _ -> }
                )
            }
        }
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("report_card_image_r1").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("report_card_image_r1").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_tab_5").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("admin_images_tab_list").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("admin_images_tab_list").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_images_tab_list")
            .performScrollToNode(hasTestTag("admin_uploaded_image_post_1"))
        composeRule.onNodeWithTag("admin_uploaded_image_post_1").assertIsDisplayed()
    }
}

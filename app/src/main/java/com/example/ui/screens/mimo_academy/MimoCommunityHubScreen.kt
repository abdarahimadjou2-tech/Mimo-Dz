package com.example.ui.screens.mimo_academy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.teacher.BacStream
import com.example.teacher.MathMascotMood
import com.example.ui.screens.mimo_teacher.MimoTeacherMascot
import com.example.ui.theme.AcademyNavy
import com.example.ui.theme.AcademyTeal
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.MimoInkBorder
import com.example.ui.theme.MimoTintAmber
import com.example.ui.theme.MimoTintLavender
import com.example.ui.theme.MimoTintMint
import com.example.ui.theme.MimoTintSky
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.TajawalFontFamily
import com.example.ui.theme.VerifiedGold

/**
 * Organized Community Hub Header with colorful tactile category strip (ZERO Reels!):
 * 0 = المحادثات
 * 1 = فرقتي والمجموعات / التحديات
 * 2 = المنشورات الدراسية
 */
@Composable
fun MimoCommunityHubHeader(
    selectedTabIndex: Int,
    onSelectTabIndex: (Int) -> Unit,
    unreadMessagesCount: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(CardWhite)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CommunityHeaderTile(
                label = if (unreadMessagesCount > 0) "المحادثات ($unreadMessagesCount)" else "المحادثات",
                icon = Icons.Rounded.Forum,
                accent = RoyalBlue,
                bg = MimoTintSky,
                selected = selectedTabIndex == 0,
                onClick = { onSelectTabIndex(0) },
                modifier = Modifier.weight(1f),
                testTag = "community_hub_tab_0"
            )
            CommunityHeaderTile(
                label = "المجموعات",
                icon = Icons.Rounded.Groups,
                accent = AcademyTeal,
                bg = MimoTintMint,
                selected = selectedTabIndex == 1,
                onClick = { onSelectTabIndex(1) },
                modifier = Modifier.weight(1f),
                testTag = "community_hub_tab_1"
            )
            CommunityHeaderTile(
                label = "التحديات",
                icon = Icons.Rounded.EmojiEvents,
                accent = VerifiedGold,
                bg = MimoTintAmber,
                selected = false,
                onClick = { onSelectTabIndex(1) },
                modifier = Modifier.weight(1f),
                testTag = "community_hub_tab_challenges"
            )
            CommunityHeaderTile(
                label = "المنشورات",
                icon = Icons.Rounded.DynamicFeed,
                accent = Color(0xFF7C3AED),
                bg = MimoTintLavender,
                selected = selectedTabIndex == 2,
                onClick = { onSelectTabIndex(2) },
                modifier = Modifier.weight(1f),
                testTag = "community_hub_tab_2"
            )
        }
    }
}

@Composable
private fun CommunityHeaderTile(
    label: String,
    icon: ImageVector,
    accent: Color,
    bg: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent else bg,
        border = BorderStroke(
            width = if (selected) 1.8.dp else 1.2.dp,
            color = if (selected) MimoInkBorder else accent.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) Color.White else accent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                color = if (selected) Color.White else AcademyNavy,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun MimoCommunityChatsPane(
    stream: BacStream,
    unreadMessagesCount: Int,
    onOpenGeneralChat: () -> Unit,
    onOpenTeacherGroup: () -> Unit,
    onOpenChatInbox: () -> Unit,
    onOpenGroupsTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    MimoTactileBackground(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("community_chats_list"),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                MimoTactileCard(
                    containerColor = MimoTintSky,
                    borderColor = RoyalBlue,
                    cornerRadius = 22.dp,
                    shadowOffset = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MimoTeacherMascot(mood = MathMascotMood.HAPPY, size = 58.dp)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "محادثات ومجموعات ${stream.labelAr}",
                                color = AcademyNavy,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.5.sp
                            )
                            Text(
                                text = "ناقش التمارين والأسئلة مع طلبة شعبتك في مساحة منظمة وخالية من المشتتات.",
                                color = MutedSlate,
                                fontFamily = TajawalFontFamily,
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            item {
                ChatChannelCard(
                    title = "المحادثة العامة لشعبة ${stream.labelAr}",
                    subtitle = "ناقش التمارين والأسئلة مباشرة مع طلبة شعبتك عبر 58 ولاية",
                    icon = Icons.Rounded.Groups,
                    accent = RoyalBlue,
                    bg = CardWhite,
                    badgeCount = 0,
                    onClick = onOpenGeneralChat,
                    testTag = "community_open_general_chat"
                )
            }

            item {
                ChatChannelCard(
                    title = "مجموعة الأساتذة الموثقين",
                    subtitle = "توجيهات وتوضيحات وحلول مباشرة من الأساتذة",
                    icon = Icons.Rounded.School,
                    accent = AcademyTeal,
                    bg = MimoTintMint,
                    badgeCount = 0,
                    onClick = onOpenTeacherGroup,
                    testTag = "community_open_teacher_group"
                )
            }

            item {
                ChatChannelCard(
                    title = "صندوق الرسائل الخاصة",
                    subtitle = "محادثاتك الفردية مع زملائك وأصدقائك في المراجعة",
                    icon = Icons.Rounded.Forum,
                    accent = VerifiedGold,
                    bg = MimoTintAmber,
                    badgeCount = unreadMessagesCount,
                    onClick = onOpenChatInbox,
                    testTag = "community_open_direct_inbox"
                )
            }

            item {
                MimoStickyNoteCard(
                    title = "تبحث عن فرقة مراجعة أو تحدّي؟",
                    text = "اضغط على «المجموعات» أو «التحديات» في الأعلى للانضمام لغرف الدراسة أو منافسة زملائك!"
                )
            }

            item {
                MimoTactileButton(
                    text = "استكشاف المجموعات والتحديات ◀",
                    onClick = onOpenGroupsTab,
                    containerColor = AcademyTeal,
                    ledgeColor = AcademyNavy
                )
            }
        }
    }
}

@Composable
private fun ChatChannelCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    bg: Color,
    badgeCount: Int,
    onClick: () -> Unit,
    testTag: String
) {
    MimoTactileCard(
        containerColor = bg,
        borderColor = MimoInkBorder,
        cornerRadius = 18.dp,
        shadowOffset = 3.5.dp,
        onClick = onClick,
        testTag = testTag
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BadgedBox(
                badge = {
                    if (badgeCount > 0) {
                        Badge(containerColor = DangerRed) {
                            Text("$badgeCount", color = Color.White, fontSize = 10.sp)
                        }
                    }
                }
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.14f))
                        .border(1.4.dp, accent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(24.dp))
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    color = AcademyNavy,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
                Text(
                    text = subtitle,
                    color = MutedSlate,
                    fontFamily = TajawalFontFamily,
                    fontSize = 11.5.sp,
                    lineHeight = 17.sp
                )
            }
            Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = accent)
        }
    }
}

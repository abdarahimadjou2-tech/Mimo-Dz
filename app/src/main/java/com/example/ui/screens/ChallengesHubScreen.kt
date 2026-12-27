package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AlgerianData
import com.example.model.ChallengeDifficulty
import com.example.model.ChallengeRoom
import com.example.model.ChallengeRoomMode
import com.example.model.Post
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.MimoInkBorder
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ReadexProFontFamily
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.SlateText
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.UserAvatar
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedGoldContainer
import com.example.util.rememberAsyncBase64Bitmap

private data class QuickArenaTemplate(
    val id: String,
    val title: String,
    val subject: String,
    val badge: String,
    val difficulty: ChallengeDifficulty
)

private val QUICK_ARENA_TEMPLATES = listOf(
    QuickArenaTemplate(
        id = "math_rush",
        title = "سباق الدوال والمتتاليات السريع",
        subject = "رياضيات",
        badge = "+30 XP • نخبة",
        difficulty = ChallengeDifficulty.HARD
    ),
    QuickArenaTemplate(
        id = "phys_olympiad",
        title = "أولمبياد الميكانيك والكهرباء",
        subject = "فيزياء",
        badge = "+20 XP • متوسط",
        difficulty = ChallengeDifficulty.MEDIUM
    ),
    QuickArenaTemplate(
        id = "sci_quiz",
        title = "تحدي الإنزيمات والاتصال العصبي",
        subject = "علوم طبيعية",
        badge = "+20 XP • متوسط",
        difficulty = ChallengeDifficulty.MEDIUM
    ),
    QuickArenaTemplate(
        id = "lang_debate",
        title = "مراجعة سريعة للغات والأدب",
        subject = "لغة عربية",
        badge = "+10 XP • مبتدئ",
        difficulty = ChallengeDifficulty.EASY
    )
)

private fun arenaRankForPoints(points: Long): Triple<String, Long, Float> {
    return when {
        points >= 500L -> Triple("نخبة البكالوريا 🏆", 500L, 1f)
        points >= 200L -> Triple("متفوق الساحة ⭐", 500L, ((points - 200L) / 300f).coerceIn(0f, 1f))
        points >= 50L -> Triple("منافس نشط 🔥", 200L, ((points - 50L) / 150f).coerceIn(0f, 1f))
        else -> Triple("مبتدئ الساحة 🚀", 50L, (points / 50f).coerceIn(0f, 1f))
    }
}

@Composable
fun ChallengesHubScreen(
    currentUser: UserProfile,
    myChallengesState: UiState<List<ChallengeRoom>>,
    publicChallengesState: UiState<List<ChallengeRoom>>,
    recentPostsWithImages: List<Post>,
    isBusy: Boolean,
    onCreateChallenge: (
        title: String,
        subject: String,
        description: String,
        topicImageBase64: String,
        mode: ChallengeRoomMode,
        allowSpectators: Boolean,
        difficulty: String,
        rewardPoints: Long
    ) -> Unit,
    onJoinByCode: (String) -> Unit,
    onOpenChallengeRoom: (String) -> Unit,
    onJoinPublicChallenge: (room: ChallengeRoom, asSpeaker: Boolean) -> Unit
) {
    val context = LocalContext.current
    var inviteCodeInput by remember { mutableStateOf("") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var createInitialMode by remember { mutableStateOf(ChallengeRoomMode.INVITE_CODE) }
    var presetTitle by remember { mutableStateOf("") }
    var presetSubject by remember { mutableStateOf("") }
    var presetDifficulty by remember { mutableStateOf(ChallengeDifficulty.MEDIUM) }
    var selectedSubjectFilter by remember { mutableStateOf("الكل") }

    val allMyRooms = (myChallengesState as? UiState.Success)?.data.orEmpty()
    val allDiscoverPublicRooms = remember(publicChallengesState, currentUser.uid) {
        (publicChallengesState as? UiState.Success)?.data
            ?.filter { it.publicInvite && !it.isStopped() && currentUser.uid !in it.speakerIds }
            .orEmpty()
    }

    val discoverPublicRooms = remember(allDiscoverPublicRooms, selectedSubjectFilter) {
        if (selectedSubjectFilter == "الكل") allDiscoverPublicRooms
        else allDiscoverPublicRooms.filter { it.subject == selectedSubjectFilter }
    }

    val myRooms = remember(allMyRooms, selectedSubjectFilter) {
        if (selectedSubjectFilter == "الكل") allMyRooms
        else allMyRooms.filter { it.subject == selectedSubjectFilter }
    }

    val topArenaLeaders = remember(allMyRooms, allDiscoverPublicRooms) {
        val mergedScores = linkedMapOf<String, Pair<String, Long>>()
        (allMyRooms + allDiscoverPublicRooms).forEach { room ->
            room.scoreboard.forEach { (uid, pts) ->
                if (pts > 0L) {
                    val name = room.participantNames[uid].orEmpty().ifBlank {
                        if (uid == room.hostId) room.hostName else "متنافس"
                    }
                    val prev = mergedScores[uid]?.second ?: 0L
                    mergedScores[uid] = name to (prev + pts)
                }
            }
        }
        mergedScores.entries
            .map { Triple(it.key, it.value.first, it.value.second) }
            .sortedByDescending { it.third }
            .take(3)
    }

    val subjectFilterOptions = remember {
        listOf("الكل") + AlgerianData.subjects.take(8)
    }

    val (rankTitle, nextRankGoal, rankProgress) = remember(currentUser.studyPoints) {
        arenaRankForPoints(currentUser.studyPoints)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("competition_arena_hub"),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Championship Obsidian Arena Hero Banner
        item(key = "arena_rank_banner") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("arena_player_rank_card"),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.28f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianNavy)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(ObsidianNavy, ObsidianSurface, RoyalBlueDark)
                            )
                        )
                        .drawWithCache {
                            val goldCenter = Offset(size.width * 0.14f, size.height * 0.18f)
                            val goldRadius = (size.width * 0.56f).coerceAtLeast(1f)
                            val goldGlow = Brush.radialGradient(
                                listOf(AmberGold.copy(alpha = 0.22f), Color.Transparent),
                                center = goldCenter,
                                radius = goldRadius
                            )
                            val emeraldCenter = Offset(size.width * 0.88f, size.height * 0.85f)
                            val emeraldRadius = (size.width * 0.52f).coerceAtLeast(1f)
                            val emeraldGlow = Brush.radialGradient(
                                listOf(EmeraldGreen.copy(alpha = 0.18f), Color.Transparent),
                                center = emeraldCenter,
                                radius = emeraldRadius
                            )
                            onDrawBehind {
                                drawCircle(goldGlow, radius = goldRadius, center = goldCenter)
                                drawCircle(emeraldGlow, radius = emeraldRadius, center = emeraldCenter)
                            }
                        }
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(listOf(AmberGold, VerifiedGold))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = ObsidianNavy,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "حلبة MIMO للمنافسة",
                                fontFamily = ReadexProFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = Color.White
                            )
                            Text(
                                text = rankTitle,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFFDE68A)
                            )
                        }
                        Surface(
                            color = EmeraldGreen.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF34D399))
                                )
                                Text(
                                    text = "${allDiscoverPublicRooms.size} مباشر",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFFD1FAE5)
                                )
                            }
                        }
                    }

                    // 3 Compact Arena Stat Pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ArenaStatPill(
                            label = "نقاطك",
                            value = "${currentUser.studyPoints} XP",
                            accentColor = AmberGold,
                            modifier = Modifier.weight(1f)
                        )
                        ArenaStatPill(
                            label = "غرفي",
                            value = "${allMyRooms.size}",
                            accentColor = Color(0xFF60A5FA),
                            modifier = Modifier.weight(1f)
                        )
                        ArenaStatPill(
                            label = "مباشرة الآن",
                            value = "${allDiscoverPublicRooms.size}",
                            accentColor = Color(0xFF34D399),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        LinearProgressIndicator(
                            progress = { rankProgress },
                            color = AmberGold,
                            trackColor = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Text(
                            text = if (currentUser.studyPoints >= 500L) {
                                "بلغت أعلى رتبة في الحلبة! حافظ على الصدارة مع زملائك."
                            } else {
                                "الهدف القادم: $nextRankGoal XP — شارك في التحديات الموقوتة لصعود المنصة"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                presetTitle = ""
                                presetSubject = ""
                                presetDifficulty = ChallengeDifficulty.MEDIUM
                                createInitialMode = ChallengeRoomMode.INVITE_CODE
                                showCreateDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberGold,
                                contentColor = ObsidianNavy
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("create_code_challenge_button")
                        ) {
                            Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "تحدي برمز",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = {
                                presetTitle = ""
                                presetSubject = ""
                                presetDifficulty = ChallengeDifficulty.MEDIUM
                                createInitialMode = ChallengeRoomMode.PUBLIC_CALL
                                showCreateDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalBlue,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("create_public_challenge_button")
                        ) {
                            Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "نداء للعامة",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Quick Start Competition Templates
        item(key = "quick_templates_section") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = VerifiedGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "قوالب منافسة سريعة (بنقرة واحدة)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = SlateText
                    )
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(QUICK_ARENA_TEMPLATES, key = { it.id }) { tpl ->
                        Surface(
                            onClick = {
                                presetTitle = tpl.title
                                presetSubject = tpl.subject
                                presetDifficulty = tpl.difficulty
                                createInitialMode = ChallengeRoomMode.PUBLIC_CALL
                                showCreateDialog = true
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = CardWhite,
                            border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .width(200.dp)
                                .testTag("arena_template_${tpl.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Surface(
                                    color = VerifiedGoldContainer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "${tpl.subject} • ${tpl.badge}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF92400E),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        maxLines = 1
                                    )
                                }
                                Text(
                                    text = tpl.title,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = SlateText,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3-Column Championship Podium Showcase
        if (topArenaLeaders.isNotEmpty()) {
            item(key = "arena_podium_card") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("arena_podium_card"),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.35f)),
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = null,
                                    tint = AmberGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "منصة أبطال التحديات",
                                    fontFamily = ReadexProFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White
                                )
                            }
                            Text(
                                text = "مباشر الآن",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFFDE68A)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            val second = topArenaLeaders.getOrNull(1)
                            val first = topArenaLeaders.getOrNull(0)
                            val third = topArenaLeaders.getOrNull(2)

                            ArenaPodiumColumn(
                                rankLabel = "2",
                                medal = "🥈",
                                name = second?.second ?: "—",
                                score = second?.third,
                                pedestalHeight = 56.dp,
                                accentColor = Color(0xFFCBD5E1),
                                modifier = Modifier.weight(1f)
                            )
                            ArenaPodiumColumn(
                                rankLabel = "1",
                                medal = "🥇",
                                name = first?.second ?: "—",
                                score = first?.third,
                                pedestalHeight = 80.dp,
                                accentColor = AmberGold,
                                modifier = Modifier.weight(1.15f)
                            )
                            ArenaPodiumColumn(
                                rankLabel = "3",
                                medal = "🥉",
                                name = third?.second ?: "—",
                                score = third?.third,
                                pedestalHeight = 44.dp,
                                accentColor = Color(0xFFD97706),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Join by Invite Code Card
        item(key = "join_by_code_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, DividerGray, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "الانضمام عبر رمز الدعوة",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = SlateText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = inviteCodeInput,
                            onValueChange = { raw ->
                                val cleaned = raw.uppercase().filter { it.isLetterOrDigit() }.take(12)
                                inviteCodeInput = cleaned
                            },
                            placeholder = { Text("أدخل الرمز (مثال: K8M4P2)") },
                            singleLine = true,
                            leadingIcon = {
                                Icon(Icons.Filled.Key, contentDescription = null, tint = RoyalBlue)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("challenge_invite_code_input")
                        )
                        Button(
                            onClick = {
                                if (inviteCodeInput.length >= 4 && !isBusy) {
                                    onJoinByCode(inviteCodeInput)
                                }
                            },
                            enabled = inviteCodeInput.length >= 4 && !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("join_challenge_code_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("دخول", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }

        // Subject Filter Chips
        item(key = "arena_subject_filters") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(subjectFilterOptions, key = { "subj_$it" }) { subj ->
                    val selected = selectedSubjectFilter == subj
                    FilterChip(
                        selected = selected,
                        onClick = { selectedSubjectFilter = subj },
                        label = {
                            Text(
                                text = subj,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalBlueContainer,
                            selectedLabelColor = RoyalBlue
                        )
                    )
                }
            }
        }

        // Live Public Challenges section
        item(key = "public_challenges_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "غرف التحدي العامة المباشرة (${discoverPublicRooms.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SlateText
                )
            }
        }

        when (publicChallengesState) {
            is UiState.Loading -> {
                item(key = "public_challenges_loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = RoyalBlue)
                    }
                }
            }

            is UiState.Error -> {
                item(key = "public_challenges_error") {
                    Card(colors = CardDefaults.cardColors(containerColor = CardWhite)) {
                        Text(
                            text = publicChallengesState.message,
                            color = DangerRed,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            is UiState.Success -> {
                if (discoverPublicRooms.isEmpty()) {
                    item(key = "public_challenges_empty") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = CardWhite)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Campaign,
                                    contentDescription = null,
                                    tint = EmeraldGreen,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = "لا توجد دعوات تحدي عامة نشطة حالياً",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SlateText
                                )
                                Text(
                                    text = "اختر قالباً سريعاً من الأعلى أو أنشئ غرفة جديدة وأطلق سؤالاً مباشراً!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSlate
                                )
                            }
                        }
                    }
                } else {
                    items(discoverPublicRooms, key = { "pub_${it.id}" }) { room ->
                        PublicChallengeCard(
                            room = room,
                            onJoinSpeak = { onJoinPublicChallenge(room, true) },
                            onWatchSpectator = { onJoinPublicChallenge(room, false) }
                        )
                    }
                }
            }
        }

        // My Active / Joined Challenge Rooms
        item(key = "my_challenges_header") {
            Text(
                text = "تحدياتي وغرفي (${myRooms.size})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = SlateText,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (myRooms.isEmpty()) {
            item(key = "my_challenges_empty") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            tint = RoyalBlue
                        )
                        Text(
                            text = "لم تنضم أو تنشئ تحدياً بعد. ابدأ تحدياً وادعُ زملاءك بالرمز أو النداء العام!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSlate
                        )
                    }
                }
            }
        } else {
            items(myRooms, key = { "my_${it.id}" }) { room ->
                MyChallengeRoomCard(
                    room = room,
                    isHost = room.hostId == currentUser.uid,
                    onCopyCode = { code ->
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("MIMO Challenge Code", code))
                        Toast.makeText(context, "تم نسخ رمز الدعوة: $code", Toast.LENGTH_SHORT).show()
                    },
                    onClick = { onOpenChallengeRoom(room.id) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showCreateDialog) {
        CreateChallengeDialog(
            currentUser = currentUser,
            recentPostsWithImages = recentPostsWithImages,
            initialMode = createInitialMode,
            initialTitle = presetTitle,
            initialSubject = presetSubject,
            initialDifficulty = presetDifficulty,
            isBusy = isBusy,
            onDismiss = { showCreateDialog = false },
            onCreateChallenge = { title, subject, desc, img, mode, allowSpec, diff, pts ->
                onCreateChallenge(title, subject, desc, img, mode, allowSpec, diff, pts)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun PublicChallengeCard(
    room: ChallengeRoom,
    onJoinSpeak: () -> Unit,
    onWatchSpectator: () -> Unit
) {
    val thumbBitmap = rememberAsyncBase64Bitmap(room.topicImageBase64, maxDecodeDim = 480)
    val diff = room.difficultyEnum()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, EmeraldGreen.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .testTag("public_challenge_card_${room.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                UserAvatar(
                    fullName = room.hostName,
                    isTeacher = room.hostVerifiedTeacher,
                    size = 42.dp,
                    avatarBase64 = room.hostAvatarBase64
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = room.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = SlateText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${room.hostName} • ${room.subject}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate
                    )
                }
                Surface(
                    color = EmeraldGreenContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "مباشر • ${room.totalOnlineParticipants()}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = EmeraldGreen,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = VerifiedGoldContainer,
                    shape = RoundedCornerShape(7.dp)
                ) {
                    Text(
                        text = "${diff.labelAr}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF92400E),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
                if (room.hasActiveQuiz()) {
                    Surface(
                        color = RoyalBlueContainer,
                        shape = RoundedCornerShape(7.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.Quiz, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(13.dp))
                            Text(
                                text = "جولة سؤال #${room.roundNumber.coerceAtLeast(1L)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = RoyalBlue
                            )
                        }
                    }
                }
            }

            if (thumbBitmap != null) {
                Image(
                    bitmap = thumbBitmap,
                    contentDescription = room.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(125.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }

            if (room.activeSpeakerName.isNotBlank()) {
                Surface(
                    color = RoyalBlueContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${room.activeSpeakerName} يتحدث الآن",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = RoyalBlue
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onJoinSpeak,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .heightIn(min = 48.dp)
                        .testTag("join_public_challenge_speak_${room.id}")
                ) {
                    Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("انضمام ومشاركة", maxLines = 1)
                }

                if (room.allowSpectators) {
                    OutlinedButton(
                        onClick = onWatchSpectator,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("watch_public_challenge_${room.id}")
                    ) {
                        Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("مشاهدة", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun MyChallengeRoomCard(
    room: ChallengeRoom,
    isHost: Boolean,
    onCopyCode: (String) -> Unit,
    onClick: () -> Unit
) {
    val stopped = room.isStopped()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("my_challenge_card_${room.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            UserAvatar(
                fullName = room.hostName,
                isTeacher = room.hostVerifiedTeacher,
                size = 42.dp,
                avatarBase64 = room.hostAvatarBase64
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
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
                        color = if (stopped) DangerRedContainer else EmeraldGreenContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (stopped) "متوقفة" else "نشطة",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (stopped) DangerRed else EmeraldGreen,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "${room.subject} • ${room.rewardPoints} XP • ${room.speakerIds.size} متحدث • ${room.viewerIds.size} مشاهد",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                onClick = { onCopyCode(room.inviteCode) },
                color = RoyalBlueContainer,
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = room.inviteCode,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = RoyalBlue
                    )
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = "نسخ الرمز",
                        tint = RoyalBlue,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ArenaStatPill(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                fontFamily = ReadexProFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = accentColor,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.72f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ArenaPodiumColumn(
    rankLabel: String,
    medal: String,
    name: String,
    score: Long?,
    pedestalHeight: androidx.compose.ui.unit.Dp,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(text = medal, fontSize = if (rankLabel == "1") 24.sp else 18.sp)
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (score != null) Color.White else Color.White.copy(alpha = 0.4f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(pedestalHeight)
                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            accentColor.copy(alpha = if (score != null) 0.34f else 0.10f),
                            ObsidianElevated
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = accentColor.copy(alpha = if (score != null) 0.55f else 0.16f),
                    shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "#$rankLabel",
                    fontFamily = ReadexProFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (rankLabel == "1") 18.sp else 14.sp,
                    color = accentColor
                )
                if (score != null) {
                    Text(
                        text = "$score XP",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}



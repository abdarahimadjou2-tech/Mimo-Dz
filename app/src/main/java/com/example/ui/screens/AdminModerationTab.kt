package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppealStatus
import com.example.model.ModerationConfig
import com.example.model.ModerationContentType
import com.example.model.ModerationDecision
import com.example.model.ModerationLogEntry
import com.example.model.ModerationQueueItem
import com.example.model.ModerationQueueStatus
import com.example.model.ModerationSourceLocation
import com.example.model.UiState
import com.example.model.UserWarningStatus
import com.example.moderation.ImageModerationResult
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedGoldContainer
import com.example.ui.theme.WarningAmberContainer
import com.example.ui.theme.formatTimestampAr
import com.example.util.rememberAsyncBase64Bitmap
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminModerationTab(
    logsState: UiState<List<ModerationLogEntry>>,
    queueState: UiState<List<ModerationQueueItem>>,
    warningsState: UiState<List<UserWarningStatus>>,
    moderationConfig: ModerationConfig,
    isSubmitting: Boolean,
    onApproveQueueItem: (ModerationQueueItem) -> Unit,
    onRejectAndDeleteQueueItem: (String) -> Unit,
    onLiftPenaltyAndApproveAppeal: (uid: String, resetStrikes: Boolean) -> Unit,
    onRejectAppeal: (uid: String) -> Unit,
    onSuspendUser: (uid: String, suspend: Boolean) -> Unit,
    onSaveModerationConfig: (ModerationConfig) -> Unit,
    aiTestState: UiState<String>? = null,
    onRunAiModerationTest: (String) -> Unit = {},
    onClearAiTestResult: () -> Unit = {}
) {
    val logs = (logsState as? UiState.Success)?.data.orEmpty()
    val queueItems = (queueState as? UiState.Success)?.data.orEmpty()
    val pendingQueue = remember(queueItems) {
        queueItems.filter { it.status == ModerationQueueStatus.PENDING.name }
    }
    val warnings = (warningsState as? UiState.Success)?.data.orEmpty()
    val bannedAccounts = remember(warnings) {
        warnings.filter { it.suspended }
    }
    var aiSampleInput by remember { mutableStateOf("") }
    var logsSearch by remember { mutableStateOf("") }
    var selectedLogType by remember { mutableStateOf("ALL") }

    val rejectedTextCount = remember(logs) {
        logs.count {
            it.contentType == ModerationContentType.TEXT.name &&
                (it.decision == ModerationDecision.REJECTED.name || it.decision == ModerationDecision.SEVERE_THREAT.name)
        }
    }
    val rejectedImageCount = remember(logs) {
        logs.count { it.contentType == ModerationContentType.IMAGE.name }
    }

    var editableWords by remember(moderationConfig.bannedWords) {
        mutableStateOf(moderationConfig.bannedWords)
    }
    var newBannedWord by remember { mutableStateOf("") }
    var restrictStrikesInput by remember(moderationConfig.autoRestrictStrikes) {
        mutableStateOf(moderationConfig.autoRestrictStrikes.toString())
    }
    var suspendStrikesInput by remember(moderationConfig.autoSuspendStrikes) {
        mutableStateOf(moderationConfig.autoSuspendStrikes.toString())
    }
    var restrictionMinsInput by remember(moderationConfig.restrictionMinutes) {
        mutableStateOf(moderationConfig.restrictionMinutes.toString())
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Summary Stats Row
        item(key = "mod_stats") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModerationMiniStatCard(
                    title = "نصوص مرفوضة",
                    value = rejectedTextCount.toString(),
                    color = DangerRed,
                    modifier = Modifier.weight(1f)
                )
                ModerationMiniStatCard(
                    title = "صور مرفوضة",
                    value = rejectedImageCount.toString(),
                    color = DangerRed,
                    modifier = Modifier.weight(1f)
                )
                ModerationMiniStatCard(
                    title = "قيد المراجعة",
                    value = pendingQueue.size.toString(),
                    color = VerifiedGold,
                    modifier = Modifier.weight(1f)
                )
                ModerationMiniStatCard(
                    title = "حسابات محظورة",
                    value = bannedAccounts.size.toString(),
                    color = DangerRed,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Gemini AI Content Moderator Live Tester (Firebase AI Logic + App Check)
        item(key = "ai_moderator_test_card") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Security, contentDescription = null, tint = EmeraldGreen)
                            Text(
                                text = "لوحة الرقابة الذكية (Gemini AI)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = SlateText
                            )
                        }
                        Surface(color = EmeraldGreenContainer, shape = RoundedCornerShape(12.dp)) {
                            Text(
                                text = "متصل عبر Firebase AI",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = "يفحص التعليقات والرسائل والصور وفيديوهات الريلز والصوتيات بالدارجة والعربية والفرنسية، ويحذف المخالفات فوراً مع إظهار السبب للمستخدم وللإدارة (بدون حظر تلقائي للحساب).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate
                    )

                    OutlinedTextField(
                        value = aiSampleInput,
                        onValueChange = {
                            if (it.length <= 500) {
                                aiSampleInput = it
                                if (aiTestState != null) onClearAiTestResult()
                            }
                        },
                        label = { Text("جرّب نصاً أو رسالة لاختبار الرقابة الذكية") },
                        placeholder = { Text("مثال: درس رياضيات ممتاز أو نص بالدارجة للاختبار...") },
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_ai_test_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { aiSampleInput = "شرح رائع لدرس الدوال للسنة الثالثة ثانوي بارك الله فيك" },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("مثال آمن", style = MaterialTheme.typography.labelSmall)
                        }
                        Button(
                            onClick = { onRunAiModerationTest(aiSampleInput) },
                            enabled = aiSampleInput.isNotBlank() && aiTestState !is UiState.Loading,
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                            modifier = Modifier
                                .weight(1.4f)
                                .heightIn(min = 48.dp)
                                .testTag("admin_ai_test_button")
                        ) {
                            Text("فحص بالذكاء الاصطناعي", fontWeight = FontWeight.Bold)
                        }
                    }

                    when (aiTestState) {
                        is UiState.Loading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Text("جاري التحليل عبر Gemini AI...", style = MaterialTheme.typography.bodySmall, color = RoyalBlue)
                            }
                        }
                        is UiState.Success -> {
                            val isSafe = aiTestState.data.contains("\"safe\": true")
                            Surface(
                                color = if (isSafe) EmeraldGreenContainer else DangerRedContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_ai_test_result")
                            ) {
                                Text(
                                    text = aiTestState.data,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isSafe) EmeraldGreen else DangerRed,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        is UiState.Error -> {
                            Surface(
                                color = DangerRedContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_ai_test_result")
                            ) {
                                Text(
                                    text = aiTestState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DangerRed,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        null -> Unit
                    }
                }
            }
        }

        // Banned Accounts Section with manual Unban button
        item(key = "banned_accounts_header") {
            Text(
                text = "الحسابات المحظورة (${bannedAccounts.size})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = DangerRed,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (bannedAccounts.isEmpty()) {
            item(key = "banned_accounts_empty") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                ) {
                    Text(
                        text = "لا توجد حسابات محظورة حالياً.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(bannedAccounts, key = { "banned_${it.uid}" }) { banned ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("banned_account_card_${banned.uid}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = DangerRedContainer.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = banned.userName.ifBlank { banned.uid },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SlateText
                            )
                            Text(
                                text = "المخالفات: ${banned.warningsCount} • السبب: ${banned.lastViolationReason.ifBlank { "تجاوز الحد المسموح للمخالفات" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = DangerRed
                            )
                        }
                        Button(
                            onClick = { onLiftPenaltyAndApproveAppeal(banned.uid, true) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("manual_unban_${banned.uid}")
                        ) {
                            Text("إلغاء الحظر يدوياً", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }

        // Config Editor: Banned Words + Graduated Penalty Thresholds
        item(key = "mod_config_editor") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Security, contentDescription = null, tint = RoyalBlue)
                        Text(
                            text = "إعدادات الفلترة التلقائية وقائمة الكلمات المحظورة",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = SlateText
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newBannedWord,
                            onValueChange = { if (it.length <= 40) newBannedWord = it },
                            label = { Text("إضافة كلمة أو عبارة محظورة") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("banned_word_input")
                        )
                        Button(
                            onClick = {
                                val cleaned = newBannedWord.trim()
                                if (cleaned.length >= 2 && cleaned !in editableWords) {
                                    editableWords = editableWords + cleaned
                                    newBannedWord = ""
                                }
                            },
                            enabled = newBannedWord.trim().length >= 2,
                            modifier = Modifier.testTag("add_banned_word_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "إضافة")
                        }
                    }

                    if (editableWords.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            editableWords.forEach { word ->
                                InputChip(
                                    selected = true,
                                    onClick = { editableWords = editableWords - word },
                                    label = { Text(word) },
                                    trailingIcon = {
                                        Icon(
                                            Icons.Filled.Close,
                                            contentDescription = "حذف $word",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "تُطبّق القاموس الافتراضي (عربية، دارجة جزائرية، أرقام، وفرنسية) + أي كلمات مخصصة تضيفها هنا.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSlate
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = restrictStrikesInput,
                            onValueChange = { if (it.length <= 2) restrictStrikesInput = it.filter(Char::isDigit) },
                            label = { Text("حد التقييد") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = suspendStrikesInput,
                            onValueChange = { if (it.length <= 2) suspendStrikesInput = it.filter(Char::isDigit) },
                            label = { Text("حد التعليق") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = restrictionMinsInput,
                            onValueChange = { if (it.length <= 4) restrictionMinsInput = it.filter(Char::isDigit) },
                            label = { Text("مدة التقييد (د)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Button(
                        onClick = {
                            val rStrikes = (restrictStrikesInput.toLongOrNull() ?: 2L).coerceIn(1L, 10L)
                            val sStrikes = (suspendStrikesInput.toLongOrNull() ?: 3L).coerceIn(2L, 20L)
                            val rMins = (restrictionMinsInput.toLongOrNull() ?: 15L).coerceIn(1L, 10080L)
                            onSaveModerationConfig(
                                ModerationConfig(
                                    bannedWords = editableWords,
                                    autoRestrictStrikes = rStrikes,
                                    autoSuspendStrikes = sStrikes,
                                    restrictionMinutes = rMins
                                )
                            )
                        },
                        enabled = !isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_moderation_config_button")
                    ) {
                        Text("حفظ إعدادات الحماية والفلترة", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Pending Moderation Queue (Suspected Messages / Uncertain Images)
        item(key = "queue_header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "طابور المراجعة (الرسائل والصور غير المؤكدة)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SlateText
                )
                Text(
                    text = ImageModerationResult.DEFAULT_DISCLAIMER,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSlate
                )
            }
        }

        when (queueState) {
            is UiState.Loading -> {
                item { Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
            }
            is UiState.Error -> {
                item { Text(queueState.message, color = DangerRed) }
            }
            is UiState.Success -> {
                if (pendingQueue.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = CardWhite)
                        ) {
                            Text(
                                text = "لا توجد عناصر معلّقة للمراجعة حالياً.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(pendingQueue, key = { it.id }) { item ->
                        ModerationQueueCard(
                            item = item,
                            onApprove = { onApproveQueueItem(item) },
                            onRejectAndPurge = { onRejectAndDeleteQueueItem(item.id) }
                        )
                    }
                }
            }
        }

        // Violators & Appeals Section
        item(key = "violators_header") {
            Text(
                text = "المستخدمون ذوو المخالفات والاعتراضات",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = SlateText,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        if (warnings.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                ) {
                    Text(
                        text = "لا توجد مخالفات أو اعتراضات مسجلة.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(warnings, key = { it.uid }) { warning ->
                UserWarningAdminCard(
                    warning = warning,
                    onApproveAppealAndLift = { onLiftPenaltyAndApproveAppeal(warning.uid, false) },
                    onRejectAppeal = { onRejectAppeal(warning.uid) },
                    onToggleSuspend = { suspend -> onSuspendUser(warning.uid, suspend) }
                )
            }
        }

        // Full Moderation Logs with Search & Type Filter
        item(key = "logs_header") {
            val typeOptions = remember {
                listOf(
                    "ALL" to "الكل",
                    ModerationContentType.TEXT.name to "نصوص",
                    ModerationContentType.IMAGE.name to "صور",
                    ModerationContentType.VOICE.name to "صوتيات",
                    ModerationContentType.VIDEO.name to "فيديو"
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "سجل المخالفات والمحذوفات الكامل (${logs.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SlateText,
                    modifier = Modifier.padding(top = 6.dp)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    typeOptions.forEach { (key, label) ->
                        FilterChip(
                            selected = selectedLogType == key,
                            onClick = { selectedLogType = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = logsSearch,
                    onValueChange = { logsSearch = it },
                    placeholder = { Text("ابحث بالاسم، المعرف #DZ-، الولاية، السبب أو نص المخالفة...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_logs_search_input")
                )
            }
        }

        val qLog = logsSearch.trim().removePrefix("#")
        val filteredLogs = logs.filter { entry ->
            val typeOk = selectedLogType == "ALL" || entry.contentType == selectedLogType
            val qOk = qLog.isBlank() ||
                entry.userName.contains(qLog, true) ||
                entry.userShortId.contains(qLog, true) ||
                entry.userId.contains(qLog, true) ||
                entry.userWilaya.contains(qLog, true) ||
                entry.reason.contains(qLog, true) ||
                entry.contentPreview.contains(qLog, true) ||
                entry.sourceLocation.contains(qLog, true)
            typeOk && qOk
        }

        if (filteredLogs.isEmpty()) {
            item(key = "logs_empty") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                ) {
                    Text(
                        text = "لا توجد سجلات مطابقة للبحث حالياً.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(filteredLogs, key = { it.id }) { entry ->
                val locLabel = ModerationSourceLocation.entries
                    .firstOrNull { it.name == entry.sourceLocation }?.labelAr
                    ?: entry.sourceLocation
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val shortPart = entry.userShortId.takeIf { it.isNotBlank() }?.let { " (#$it)" }.orEmpty()
                            Text(
                                text = "${entry.userName.ifBlank { entry.userId }}$shortPart",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SlateText,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                color = if (entry.decision == ModerationDecision.SUSPICIOUS.name) VerifiedGoldContainer else DangerRedContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "${entry.decision} • ${entry.actionTaken.ifBlank { "DELETED" }}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (entry.decision == ModerationDecision.SUSPICIOUS.name) Color(0xFF92400E) else DangerRed,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        val meta = buildList {
                            add("النوع: ${entry.contentType}")
                            add("المكان: $locLabel")
                            if (entry.userWilaya.isNotBlank()) add("الولاية: ${entry.userWilaya}")
                            if (entry.targetParentId.isNotBlank()) add("المعرف: ${entry.targetParentId}")
                        }.joinToString(" • ")
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalBlue
                        )

                        Text(
                            text = "السبب: ${entry.reason}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = DangerRed
                        )

                        if (entry.contentPreview.isNotBlank()) {
                            Surface(
                                color = InputBackground,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = entry.contentPreview,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateText,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }

                        Text(
                            text = "UID: ${entry.userId} • ${formatTimestampAr(entry.createdAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlate
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModerationMiniStatCard(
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
private fun ModerationQueueCard(
    item: ModerationQueueItem,
    onApprove: () -> Unit,
    onRejectAndPurge: () -> Unit
) {
    val imgBitmap = rememberAsyncBase64Bitmap(item.imageBase64)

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
                Text(
                    text = "${item.senderName} • ${item.targetType} • ${item.contentType}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SlateText
                )
                Surface(color = WarningAmberContainer, shape = RoundedCornerShape(12.dp)) {
                    Text(
                        text = item.category.ifBlank { "REVIEW" },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF92400E),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = "السبب: ${item.reason} • ${formatTimestampAr(item.createdAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = MutedSlate
            )

            if (item.content.isNotBlank()) {
                Surface(
                    color = InputBackground,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateText,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (imgBitmap != null) {
                Image(
                    bitmap = imgBitmap,
                    contentDescription = "صورة قيد المراجعة",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 110.dp, max = 210.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onApprove,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("queue_approve_${item.id}")
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("موافقة ونشر")
                }

                Button(
                    onClick = onRejectAndPurge,
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("queue_reject_${item.id}")
                ) {
                    Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("رفض وحذف")
                }
            }
        }
    }
}

@Composable
private fun UserWarningAdminCard(
    warning: UserWarningStatus,
    onApproveAppealAndLift: () -> Unit,
    onRejectAppeal: () -> Unit,
    onToggleSuspend: (Boolean) -> Unit
) {
    val hasPendingAppeal = warning.appealStatus == AppealStatus.PENDING.name
    val isRestricted = warning.isCurrentlyRestricted()

    val formattedTime = remember(warning.lastViolationAtMs) {
        if (warning.lastViolationAtMs <= 0L) "" else {
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(warning.lastViolationAtMs))
        }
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
                Text(
                    text = warning.userName.ifBlank { warning.uid },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SlateText
                )
                Surface(
                    color = when {
                        warning.suspended -> DangerRedContainer
                        isRestricted -> WarningAmberContainer
                        else -> RoyalBlueContainer
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = when {
                            warning.suspended -> "معلق • ${warning.warningsCount} مخالفات"
                            isRestricted -> "مقيّد (${warning.remainingRestrictionMinutes()}د) • ${warning.warningsCount} مخالفات"
                            else -> "${warning.warningsCount} تحذيرات"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = when {
                            warning.suspended -> DangerRed
                            isRestricted -> Color(0xFF92400E)
                            else -> RoyalBlue
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            if (warning.lastViolationReason.isNotBlank()) {
                Text(
                    text = "آخر مخالفة ($formattedTime): ${warning.lastViolationReason}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate
                )
            }

            if (warning.appealText.isNotBlank()) {
                Surface(
                    color = EmeraldGreenContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Gavel, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(16.dp))
                            Text(
                                text = "اعتراض المستخدم (${warning.appealStatus}):",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = SlateText
                            )
                        }
                        Text(
                            text = warning.appealText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateText
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (hasPendingAppeal || isRestricted) {
                    Button(
                        onClick = onApproveAppealAndLift,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("approve_appeal_${warning.uid}")
                    ) {
                        Text("رفع العقوبة", style = MaterialTheme.typography.labelMedium)
                    }
                }
                if (hasPendingAppeal) {
                    OutlinedButton(
                        onClick = onRejectAppeal,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reject_appeal_${warning.uid}")
                    ) {
                        Text("رفض الاعتراض", color = DangerRed, style = MaterialTheme.typography.labelMedium)
                    }
                }
                OutlinedButton(
                    onClick = { onToggleSuspend(!warning.suspended) },
                    modifier = Modifier.testTag("warning_suspend_${warning.uid}")
                ) {
                    Text(
                        text = if (warning.suspended) "تفعيل" else "تعليق",
                        color = if (warning.suspended) EmeraldGreen else DangerRed,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

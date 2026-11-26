package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ModerationContentType
import com.example.model.ModerationQueueItem
import com.example.model.ModerationQueueStatus
import com.example.model.Report
import com.example.model.ReportStatus
import com.example.model.ReportTargetType
import com.example.model.UiState
import com.example.model.UploadedImageRecord
import com.example.ui.components.FullscreenImageViewerDialog
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.WarningAmberContainer
import com.example.ui.theme.formatTimestampAr
import com.example.util.rememberAsyncBase64Bitmap

@Composable
fun AdminImagesTab(
    uploadedImagesState: UiState<List<UploadedImageRecord>>,
    reportsState: UiState<List<Report>>,
    queueState: UiState<List<ModerationQueueItem>>,
    onDeleteUploadedImage: (UploadedImageRecord) -> Unit,
    onResolveAndDeleteReport: (Report) -> Unit,
    onDismissReport: (String) -> Unit,
    onApproveQueueItem: (ModerationQueueItem) -> Unit,
    onRejectAndDeleteQueueItem: (String) -> Unit,
    onSuspendUser: (String) -> Unit
) {
    var previewImage by remember { mutableStateOf<Pair<String, String>?>(null) }

    val uploadedImages = (uploadedImagesState as? UiState.Success)?.data.orEmpty()
    val reports = (reportsState as? UiState.Success)?.data.orEmpty()
    val pendingImageReports = remember(reports) {
        reports.filter {
            it.status == ReportStatus.PENDING.name &&
                (it.targetType == ReportTargetType.IMAGE.name || it.imageBase64.isNotBlank())
        }
    }
    val queueItems = (queueState as? UiState.Success)?.data.orEmpty()
    val pendingQueueImages = remember(queueItems) {
        queueItems.filter {
            it.status == ModerationQueueStatus.PENDING.name &&
                (it.contentType == ModerationContentType.IMAGE.name || it.imageBase64.isNotBlank())
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_images_tab_list"),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "images_stats") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ImagesMiniStatCard(
                    title = "صور مرفوعة",
                    value = uploadedImages.size.toString(),
                    color = RoyalBlue,
                    modifier = Modifier.weight(1f)
                )
                ImagesMiniStatCard(
                    title = "بلاغات صور",
                    value = pendingImageReports.size.toString(),
                    color = DangerRed,
                    modifier = Modifier.weight(1f)
                )
                ImagesMiniStatCard(
                    title = "قيد المراجعة",
                    value = pendingQueueImages.size.toString(),
                    color = VerifiedGold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (pendingQueueImages.isNotEmpty()) {
            item(key = "pending_queue_images_header") {
                Text(
                    text = "صور غير مؤكدة بانتظار قرار الإدارة (${pendingQueueImages.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SlateText
                )
            }
            items(pendingQueueImages, key = { "q_${it.id}" }) { item ->
                val bmp = rememberAsyncBase64Bitmap(item.imageBase64)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${item.senderName} • ${item.targetType}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SlateText
                            )
                            Surface(color = WarningAmberContainer, shape = RoundedCornerShape(12.dp)) {
                                Text(
                                    text = "فحص إداري",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF92400E),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = "${item.reason} • ${formatTimestampAr(item.createdAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlate
                        )
                        if (bmp != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { previewImage = item.imageBase64 to item.senderName }
                            ) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = "صورة بانتظار المراجعة",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 120.dp, max = 220.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onApproveQueueItem(item) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("موافقة ونشر")
                            }
                            Button(
                                onClick = { onRejectAndDeleteQueueItem(item.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("رفض وحذف")
                            }
                        }
                    }
                }
            }
        }

        if (pendingImageReports.isNotEmpty()) {
            item(key = "pending_image_reports_header") {
                Text(
                    text = "بلاغات الصور المعلقة (${pendingImageReports.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = DangerRed
                )
            }
            items(pendingImageReports, key = { "rep_${it.id}" }) { report ->
                val bmp = rememberAsyncBase64Bitmap(report.imageBase64)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.ReportProblem, contentDescription = null, tint = DangerRed, modifier = Modifier.size(18.dp))
                            Text(
                                text = "${report.reason} — ضد ${report.targetAuthorName}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SlateText
                            )
                        }
                        Text(
                            text = "المُبلّغ: ${report.reporterName} • ${formatTimestampAr(report.createdAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlate
                        )
                        if (bmp != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { previewImage = report.imageBase64 to report.targetAuthorName }
                            ) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = "صورة مُبلغ عنها",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 120.dp, max = 220.dp)
                                )
                            }
                        } else {
                            Surface(
                                color = InputBackground,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = report.targetContentPreview,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateText,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onResolveAndDeleteReport(report) },
                                colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("حذف المحتوى", style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = { onSuspendUser(report.targetAuthorId) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("تعليق الحساب", color = DangerRed, style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(onClick = { onDismissReport(report.id) }) {
                                Text("تجاهل", color = MutedSlate, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        item(key = "all_uploaded_images_header") {
            Text(
                text = "سجل جميع الصور المرفوعة في المنصة (${uploadedImages.size})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = SlateText
            )
        }

        when (uploadedImagesState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = RoyalBlue)
                    }
                }
            }

            is UiState.Error -> {
                item {
                    Text(
                        text = uploadedImagesState.message,
                        color = DangerRed,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            is UiState.Success -> {
                if (uploadedImages.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = CardWhite)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PhotoLibrary,
                                    contentDescription = null,
                                    tint = RoyalBlue,
                                    modifier = Modifier.size(40.dp)
                                )
                                Text(
                                    text = "لا توجد صور مرفوعة بعد",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SlateText
                                )
                                Text(
                                    text = "ستظهر هنا كل الصور التي ينشرها المستخدمون في المنشورات أو المحادثات فوراً.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSlate
                                )
                            }
                        }
                    }
                } else {
                    items(uploadedImages, key = { it.id }) { record ->
                        val bmp = rememberAsyncBase64Bitmap(record.imageBase64)
                        val sourceLabel = when (record.sourceType) {
                            "POST" -> "منشور"
                            "COHORT" -> if (record.parentId.startsWith("TG_")) "مجموعة الأساتذة" else "الدردشة العامة"
                            "ROOM" -> "غرفة خاصة"
                            "DM" -> "رسالة خاصة"
                            else -> record.sourceType
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_uploaded_image_${record.id}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = CardWhite)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = record.uploaderName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = SlateText,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Surface(color = RoyalBlueContainer, shape = RoundedCornerShape(12.dp)) {
                                        Text(
                                            text = sourceLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = RoyalBlue,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = formatTimestampAr(record.createdAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSlate
                                )

                                if (record.caption.isNotBlank()) {
                                    Text(
                                        text = record.caption,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateText,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                if (bmp != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { previewImage = record.imageBase64 to record.uploaderName }
                                    ) {
                                        Image(
                                            bitmap = bmp,
                                            contentDescription = "صورة مرفوعة من ${record.uploaderName}",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 130.dp, max = 230.dp)
                                        )
                                        Surface(
                                            color = Color.Black.copy(alpha = 0.55f),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.ZoomIn,
                                                    contentDescription = "تكبير",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "تكبير",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onDeleteUploadedImage(record) },
                                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("delete_uploaded_image_${record.id}"),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("حذف الصورة ومحتواها", style = MaterialTheme.typography.labelMedium)
                                    }
                                    OutlinedButton(
                                        onClick = { onSuspendUser(record.uploaderId) },
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("تعليق الناشر", style = MaterialTheme.typography.labelMedium, color = DangerRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    previewImage?.let { (base64, title) ->
        FullscreenImageViewerDialog(
            imageBase64 = base64,
            title = title,
            onDismiss = { previewImage = null }
        )
    }
}

@Composable
private fun ImagesMiniStatCard(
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

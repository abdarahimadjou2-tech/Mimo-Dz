package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.FirestoreRepository
import com.example.model.AlgerianData
import com.example.model.DailyVisitRecord
import com.example.model.UiState
import com.example.model.UserRole
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.VerifiedGold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminDailyVisitsTab(
    visitsState: UiState<List<DailyVisitRecord>>,
    selectedDateKey: String,
    onSelectDateKey: (String) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var roleFilter by remember { mutableIntStateOf(0) } // 0: All, 1: Students, 2: Teachers

    val dateOptions = remember {
        listOf(
            "اليوم" to FirestoreRepository.todayAlgeriaDateKey(0),
            "أمس" to FirestoreRepository.todayAlgeriaDateKey(-1),
            "قبل يومين" to FirestoreRepository.todayAlgeriaDateKey(-2),
            "قبل 3 أيام" to FirestoreRepository.todayAlgeriaDateKey(-3),
            "قبل 4 أيام" to FirestoreRepository.todayAlgeriaDateKey(-4),
            "قبل 5 أيام" to FirestoreRepository.todayAlgeriaDateKey(-5)
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "سجل التلاميذ والأساتذة النشطين يومياً ($selectedDateKey)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SlateText
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(dateOptions, key = { it.second }) { (label, key) ->
                        val selected = selectedDateKey == key
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectDateKey(key) },
                            label = { Text("$label ($key)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalBlue,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("daily_visit_date_$key")
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val roles = listOf("الجميع", "التلاميذ فقط", "الأساتذة فقط")
                    items(roles.size) { idx ->
                        FilterChip(
                            selected = roleFilter == idx,
                            onClick = { roleFilter = idx },
                            label = { Text(roles[idx]) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldGreen,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("daily_visit_role_$idx")
                        )
                    }
                }

                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("بحث بالاسم، المعرف #DZ-، الولاية أو الشعبة...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        when (visitsState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator(color = RoyalBlue)
            }
            is UiState.Error -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                Text(visitsState.message, color = DangerRed, modifier = Modifier.padding(16.dp))
            }
            is UiState.Success -> {
                val all = visitsState.data
                val studentsCount = all.count { it.role != UserRole.TEACHER.name }
                val teachersCount = all.count { it.role == UserRole.TEACHER.name }
                val totalOpens = all.sumOf { it.visitCount.coerceAtLeast(1L) }

                val q = search.trim().removePrefix("#")
                val filtered = all.filter { v ->
                    val roleMatch = when (roleFilter) {
                        1 -> v.role != UserRole.TEACHER.name
                        2 -> v.role == UserRole.TEACHER.name
                        else -> true
                    }
                    val searchMatch = q.isBlank() ||
                        v.fullName.contains(q, true) ||
                        v.shortId.contains(q, true) ||
                        v.wilayaName.contains(q, true) ||
                        AlgerianData.cohortLabel(v.cohortKey).contains(q, true)
                    roleMatch && searchMatch
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "daily_visits_summary") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DailyVisitStatCard("دخول اليوم", all.size.toString(), RoyalBlue, Modifier.weight(1f))
                            DailyVisitStatCard("التلاميذ", studentsCount.toString(), EmeraldGreen, Modifier.weight(1f))
                            DailyVisitStatCard("الأساتذة", teachersCount.toString(), VerifiedGold, Modifier.weight(1f))
                            DailyVisitStatCard("مرات الفتح", totalOpens.toString(), SlateText, Modifier.weight(1f))
                        }
                    }

                    if (filtered.isEmpty()) {
                        item(key = "daily_visits_empty") {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = CardWhite)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Filled.Groups, null, tint = MutedSlate, modifier = Modifier.size(36.dp))
                                    Text(
                                        text = "لا توجد زيارات مسجلة في هذا اليوم",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SlateText
                                    )
                                    Text(
                                        text = "عند فتح أي تلميذ أو أستاذ للتطبيق سيظهر اسمه ووقته هنا تلقائياً.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSlate
                                    )
                                }
                            }
                        }
                    } else {
                        items(filtered, key = { it.id.ifBlank { "${it.dateKey}_${it.uid}" } }) { visit ->
                            DailyVisitItemCard(visit)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyVisitStatCard(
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
private fun DailyVisitItemCard(visit: DailyVisitRecord) {
    val isTeacher = visit.role == UserRole.TEACHER.name
    val timeLabel = remember(visit.lastSeenAtMs) {
        if (visit.lastSeenAtMs <= 0L) ""
        else SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(visit.lastSeenAtMs))
    }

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
            Surface(
                color = if (isTeacher) RoyalBlueContainer else EmeraldGreenContainer,
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = if (isTeacher) Icons.Filled.School else Icons.Filled.Person,
                    contentDescription = null,
                    tint = if (isTeacher) RoyalBlue else EmeraldGreen,
                    modifier = Modifier.padding(8.dp).size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${visit.fullName.ifBlank { visit.uid }} (#${visit.shortId})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SlateText
                )
                val cohortText = if (visit.cohortKey.isNotBlank()) AlgerianData.cohortLabel(visit.cohortKey) else ""
                val meta = listOfNotNull(
                    if (isTeacher) "أستاذ" else "تلميذ",
                    visit.wilayaName.takeIf { it.isNotBlank() },
                    cohortText.takeIf { it.isNotBlank() }
                ).joinToString(" • ")
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSlate
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(color = RoyalBlueContainer, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = "${visit.visitCount.coerceAtLeast(1L)} دخول",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = RoyalBlue,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (timeLabel.isNotBlank()) {
                    Text(
                        text = "آخر ظهور $timeLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlate
                    )
                }
            }
        }
    }
}

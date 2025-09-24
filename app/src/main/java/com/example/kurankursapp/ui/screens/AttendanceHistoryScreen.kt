package com.example.kurankursapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.kurankursapp.data.entity.Student
import com.example.kurankursapp.ui.viewmodel.TrackerViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AttendanceHistoryScreen(
    trackerVm: TrackerViewModel,
    students: List<Student>,
    onBack: () -> Unit
) {
    val allAttendance by trackerVm.allAttendance().collectAsState(initial = emptyList())
    val nameMap by remember(students) { mutableStateOf(students.associateBy { it.id }) }

    // Not: Bu gruplama işleminin ViewModel'de yapılması daha performanslıdır.
    val groupedByDay = remember(allAttendance) {
        val fmt = SimpleDateFormat("d MMMM yyyy, EEEE", Locale("tr"))
        allAttendance.groupBy { fmt.format(Date(it.date)) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Geçmiş Yoklamalar") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { padding ->
        if (groupedByDay.isEmpty()) {
            EmptyStateHistory()
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                groupedByDay.toSortedMap(compareByDescending { it }).forEach { (day, records) ->

                    // YENİ: Yapışkan Tarih Başlığı
                    stickyHeader {
                        Text(
                            text = day,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(vertical = 8.dp)
                        )
                    }

                    item {
                        val presentNames = records.filter { it.present }.mapNotNull { nameMap[it.studentId]?.name }.sorted()
                        val absentNames = records.filter { !it.present }.mapNotNull { nameMap[it.studentId]?.name }.sorted()

                        // YENİ: Her gün için modernize edilmiş kart
                        AttendanceDayCard(presentNames = presentNames, absentNames = absentNames)
                    }
                }
            }
        }
    }
}

// YENİ: Her bir günün yoklamasını gösteren kart
@Composable
private fun AttendanceDayCard(
    presentNames: List<String>,
    absentNames: List<String>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            CollapsibleStudentList(title = "Var Olanlar", names = presentNames)
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            CollapsibleStudentList(title = "Yok Olanlar", names = absentNames)
        }
    }
}

// YENİ: Açılır/kapanır öğrenci listesi
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CollapsibleStudentList(title: String, names: List<String>) {
    var isExpanded by remember { mutableStateOf(false) }
    val rotationAngle by animateFloatAsState(targetValue = if (isExpanded) 180f else 0f)

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isExpanded = !isExpanded }
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$title (${names.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Default.ExpandMore,
                contentDescription = if (isExpanded) "Gizle" else "Göster",
                modifier = Modifier.rotate(rotationAngle)
            )
        }

        AnimatedVisibility(visible = isExpanded) {
            if (names.isEmpty()) {
                Text(
                    text = "—",
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                // YENİ: Chip'lerin otomatik olarak sığdığı FlowRow
                FlowRow(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    names.forEach { name ->
                        SuggestionChip(onClick = {}, label = { Text(name) })
                    }
                }
            }
        }
    }
}

// YENİ: Boş geçmiş ekranı için Composable
@Composable
private fun EmptyStateHistory() {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.HistoryEdu,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Henüz yoklama kaydı bulunmuyor.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
package com.example.kurankursapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kurankursapp.ui.viewmodel.TrackerViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AttendanceHistoryScreen(
    trackerVm: TrackerViewModel,
    onBack: () -> Unit
) {
    val all = trackerVm.allAttendance().collectAsState().value

    // Gün bazlı gruplama (yyyy-MM-dd)
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val grouped = all.groupBy { fmt.format(Date(it.date)) }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) { Text("Geri") }
            Spacer(Modifier.width(8.dp))
            Text(text = "Geçmiş Yoklamalar", style = MaterialTheme.typography.titleLarge)
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            grouped.toSortedMap(compareByDescending { it }).forEach { (day, list) ->
                val present = list.count { it.present }
                val total = list.size
                val absent = total - present
                item(key = day + "-header") {
                    Text(
                        text = "$day — Var: $present, Yok: $absent, Toplam: $total",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                items(list, key = { it.id }) { item ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text("Öğrenci #${item.studentId}")
                            Text(if (item.present) "Var" else "Yok")
                        }
                    }
                }
                item(key = day + "-spacer") { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

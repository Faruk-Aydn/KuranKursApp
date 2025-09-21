package com.example.kurankursapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Arrangement

@Composable
fun DashboardScreen(
    displayName: String?,
    onAddStudentClick: () -> Unit,
    onStudentsClick: () -> Unit,
    onAttendanceClick: () -> Unit,
    onStatsClick: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Başlık
        Text(
            text = "Hoş geldin, ${displayName?.ifBlank { "Öğretmen" } ?: "Öğretmen"}",
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(16.dp))

        // 2x2 grid (kutucuklar)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DashboardTile(title = "Öğrenci Ekle", onClick = onAddStudentClick, modifier = Modifier.weight(1f))
            DashboardTile(title = "Öğrenciler", onClick = onStudentsClick, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DashboardTile(title = "Yoklama", onClick = onAttendanceClick, modifier = Modifier.weight(1f))
            DashboardTile(title = "İstatistik", onClick = onStatsClick, modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(24.dp))
        Button(onClick = onLogout, modifier = Modifier.align(Alignment.End)) {
            Text("Çıkış Yap")
        }
    }
}

@Composable
private fun DashboardTile(title: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .aspectRatio(1f),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Button(onClick = onClick) {
                Text(title)
            }
        }
    }
}

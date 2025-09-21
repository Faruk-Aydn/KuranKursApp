package com.example.kurankursapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kurankursapp.data.entity.Student
import androidx.compose.foundation.clickable

@Composable
fun StudentListScreen(
    students: List<Student>,
    onClick: (Long) -> Unit
) {
    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {
        Text("Öğrenci Listesi")
        Spacer(Modifier.height(8.dp))
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(students) { s ->
                Card {
                    Column(modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onClick(s.id) }
                        .padding(12.dp)) {
                        Text(s.name)
                        Text("Sınıf: ${s.clazz}")
                        Text("Veli: ${s.parentPhone}")
                    }
                }
            }
        }
    }
}

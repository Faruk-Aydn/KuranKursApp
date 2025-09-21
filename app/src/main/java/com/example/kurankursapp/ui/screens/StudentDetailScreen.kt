package com.example.kurankursapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kurankursapp.data.entity.DuaProgress
import com.example.kurankursapp.data.entity.JuzProgress
import com.example.kurankursapp.data.entity.ReadingProgress
import com.example.kurankursapp.ui.viewmodel.TrackerViewModel
import com.example.kurankursapp.ui.common.DuaCatalog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDetailScreen(
    studentId: Long,
    trackerVm: TrackerViewModel,
    onBack: () -> Unit
) {
    var tabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Dua", "Cüz", "Okuma")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Öğrenci Takip #$studentId") },
                navigationIcon = { BackButton(onBack) }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            TabRow(selectedTabIndex = tabIndex) {
                tabs.forEachIndexed { i, title ->
                    Tab(selected = tabIndex == i, onClick = { tabIndex = i }, text = { Text(title) })
                }
            }
            when (tabIndex) {
                0 -> DuaTab(studentId, trackerVm)
                1 -> JuzTab(studentId, trackerVm)
                2 -> ReadingTab(studentId, trackerVm)
            }
        }
    }
}

@Composable
private fun BackButton(onBack: () -> Unit) {
    TextButton(onClick = onBack) { Text("Geri") }
}

@Composable
private fun DuaTab(studentId: Long, vm: TrackerViewModel) {
    val currentItems by vm.duaList(studentId).collectAsState(initial = emptyList())

    // Tek kaynaklı katalog
    val masterDuaList = DuaCatalog.DUAS

    // Onay diyaloğu için durum
    var pendingName by remember { mutableStateOf<String?>(null) }
    var pendingNewValue by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Dua Takibi")
        Spacer(Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(masterDuaList) { name ->
                val existing = currentItems.find { it.duaName == name }
                val learned = existing?.learned == true
                Card {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column { Text(name); Text(if (learned) "Öğrenildi" else "Öğrenilmedi") }
                        Button(onClick = {
                            pendingName = name
                            pendingNewValue = !learned
                        }) { Text("Durum Değiştir") }
                    }
                }
            }
        }
    }

    // Onay penceresi
    val nameToChange = pendingName
    if (nameToChange != null) {
        AlertDialog(
            onDismissRequest = { pendingName = null },
            confirmButton = {
                TextButton(onClick = {
                    val existing = currentItems.find { it.duaName == nameToChange }
                    val desired = pendingNewValue
                    if (existing != null) {
                        vm.setDuaLearned(existing, desired)
                    } else if (desired) {
                        vm.addDuaWithStatus(studentId, nameToChange, true)
                    }
                    pendingName = null
                }) { Text("Evet") }
            },
            dismissButton = { TextButton(onClick = { pendingName = null }) { Text("Hayır") } },
            title = { Text("Durum değiştirilsin mi?") },
            text = { Text("\"$nameToChange\" için durumu değiştirmek istediğinize emin misiniz?") }
        )
    }
}

@Composable
private fun JuzTab(studentId: Long, vm: TrackerViewModel) {
    val items by vm.juzList(studentId).collectAsState(initial = emptyList())

    // 1..30 ders listesi
    val lessonNumbers = remember { (1..30).toList() }

    // Onay diyaloğu için durum
    var pendingNumber by remember { mutableStateOf<Int?>(null) }
    var pendingNewValue by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Cüz Takibi")
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(lessonNumbers) { n ->
                val existing = items.find { it.juzNumber == n }
                val completed = existing?.completed == true
                Card {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column { Text("Ders $n"); Text(if (completed) "Ders verildi" else "Ders verilmedi") }
                        Button(onClick = {
                            pendingNumber = n
                            pendingNewValue = !completed
                        }) { Text("Durum Değiştir") }
                    }
                }
            }
        }
    }

    // Onay penceresi
    val numToChange = pendingNumber
    if (numToChange != null) {
        AlertDialog(
            onDismissRequest = { pendingNumber = null },
            confirmButton = {
                TextButton(onClick = {
                    val existing = items.find { it.juzNumber == numToChange }
                    val desired = pendingNewValue
                    if (existing != null) {
                        vm.setJuzCompleted(existing, desired)
                    } else if (desired) {
                        vm.addJuzWithStatus(studentId, numToChange, true)
                    }
                    pendingNumber = null
                }) { Text("Evet") }
            },
            dismissButton = { TextButton(onClick = { pendingNumber = null }) { Text("Hayır") } },
            title = { Text("Durum değiştirilsin mi?") },
            text = { Text("Ders $numToChange için durumu değiştirmek istediğinize emin misiniz?") }
        )
    }
}

@Composable
private fun ReadingTab(studentId: Long, vm: TrackerViewModel) {
    var lastPage by remember { mutableStateOf("") }
    val items by vm.readingList(studentId).collectAsState(initial = emptyList())

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Kuran Okuma (Son Okunan Sayfa)")
        Spacer(Modifier.height(8.dp))
        val lastRecorded = items.maxOfOrNull { it.targetPages } ?: 0
        Text("Son Okunan Sayfa: $lastRecorded")
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = lastPage,
                onValueChange = { lastPage = it },
                label = { Text("Son Sayfa (1-604)") },
                modifier = Modifier.weight(1f)
            )
            Button(onClick = {
                val p = lastPage.toIntOrNull()
                if (p != null && p in 1..604) {
                    vm.addReading(studentId, "page", p)
                    lastPage = ""
                }
            }) { Text("Ekle") }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items) { item: ReadingProgress ->
                Card { Column(Modifier.fillMaxWidth().padding(12.dp)) { Text("Son Sayfa Kaydı: ${item.targetPages}") } }
            }
        }
    }
}

 

package com.example.kurankursapp.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.example.kurankursapp.data.entity.Student
import com.example.kurankursapp.ui.viewmodel.TrackerViewModel
import com.example.kurankursapp.util.ImageUtils
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    trackerVm: TrackerViewModel,
    students: List<Student>,
    onBack: () -> Unit,
    onHistoryClick: () -> Unit
) {
    val selection = remember { mutableStateMapOf<Long, Boolean>() }

    LaunchedEffect(students) {
        val ids = students.map { it.id }.toSet()
        selection.keys.retainAll(ids)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val totalCount = students.size
    val presentCount = selection.count { it.value }
    val absentCount = totalCount - presentCount


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bugünün Yoklaması") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    // YENİ: Toplu seçim butonları
                    AnimatedVisibility(visible = students.isNotEmpty()) {
                        Row {
                            IconButton(onClick = { students.forEach { selection[it.id] = true } }) {
                                Icon(Icons.Outlined.SelectAll, contentDescription = "Tümünü Seç")
                            }
                            IconButton(onClick = { selection.clear() }) {
                                Icon(Icons.Outlined.Deselect, contentDescription = "Seçimi Kaldır")
                            }
                        }
                    }
                    IconButton(onClick = onHistoryClick) {
                        Icon(Icons.Outlined.History, contentDescription = "Geçmiş Yoklamalar")
                    }
                }
            )
        },
        floatingActionButton = {
            // YENİ: Ana eylem için Extended FAB
            ExtendedFloatingActionButton(
                onClick = {
                    val now = System.currentTimeMillis()
                    var presentCount = 0
                    students.forEach { s ->
                        val isPresent = selection[s.id] == true
                        trackerVm.addAttendance(s.id, now, isPresent)
                        if (isPresent) presentCount++
                    }
                    scope.launch {
                        snackbarHostState.showSnackbar("Kaydedildi: ${presentCount} öğrenci derste.")
                    }
                },
                icon = { Icon(Icons.Filled.Check, contentDescription = null) },
                text = { Text("Yoklamayı Kaydet") }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        if (students.isEmpty()) {
            EmptyState(message = "Yoklama alınacak öğrenci bulunmuyor.")
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(students, key = { it.id }) { student ->
                        StudentAttendanceItem(
                            student = student,
                            isSelected = selection[student.id] == true,
                            onSelect = { isSelected -> selection[student.id] = isSelected }
                        )
                    }
                }

                // Alt özet satırı: gelecekte ek özelliklere uygun sade yapı
                Text(
                    text = "Toplam: $totalCount • Derste: $presentCount • Yok: $absentCount",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(72.dp)) // FAB için boşluk
            }
        }
    }
}

// YENİ: Modernize edilmiş liste elemanı
@Composable
private fun StudentAttendanceItem(
    student: Student,
    isSelected: Boolean,
    onSelect: (Boolean) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    ListItem(
        // YENİ: Tüm satıra tıklama özelliği
        modifier = Modifier
            .clip(MaterialTheme.shapes.large)
            .clickable { onSelect(!isSelected) },
        headlineContent = { Text(student.name, fontWeight = FontWeight.Medium) },
        supportingContent = { Text("Sınıf: ${student.clazz}") },
        leadingContent = {
            val bmp = remember(student.photoBase64) {
                student.photoBase64?.let { ImageUtils.base64ToBitmap(it) }
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "avatar",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Outlined.Person, contentDescription = null, tint = colors.onSurfaceVariant)
                }
            }
        },
        trailingContent = {
            Checkbox(
                checked = isSelected,
                onCheckedChange = null // Tıklama satır tarafından yönetiliyor
            )
        },
        colors = ListItemDefaults.colors(
            containerColor = if (isSelected) colors.primaryContainer else colors.surfaceVariant
        )
    )
}

// YENİ: Boş liste durumu için Composable
@Composable
private fun EmptyState(message: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.PlaylistAddCheck,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
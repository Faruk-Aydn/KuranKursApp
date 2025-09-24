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
    val context = LocalContext.current
    val selection = remember { mutableStateMapOf<Long, Boolean>() }

    LaunchedEffect(students) {
        val ids = students.map { it.id }.toSet()
        selection.keys.retainAll(ids)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    // --- Business Logic Fonksiyonları (İdealde ViewModel'de olmalı) ---
    val absentCount = students.size - selection.count { it.value }
    // WhatsApp ile ilgili tüm fonksiyonlar (normalizePhone, openWhatsAppMessage, vs.) ve
    // bulkQueue state yönetimi ideal olarak bir ViewModel'e taşınmalıdır.
    // Bu örnekte UI modernizasyonu için Composable içinde bırakılmıştır.
    // ... (Mevcut WhatsApp ve bildirim fonksiyonlarınız burada yer alıyor)
    // ... (startSequentialBulk, openNextInBulk, normalizePhone, vb...)
    // Not: Bu fonksiyonların içeriği değiştirilmedi, sadece çağrıldıkları yerler güncellendi.
    fun normalizePhone(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        val withoutCountry = when {
            digits.startsWith("90") -> digits.removePrefix("90")
            digits.startsWith("0") -> digits.removePrefix("0")
            else -> digits
        }
        return if (withoutCountry.startsWith("5")) "90$withoutCountry" else "90$withoutCountry"
    }

    fun openWhatsAppMessage(phone: String, message: String) {
        val encoded = try { URLEncoder.encode(message, "UTF-8") } catch (e: Exception) { message }
        val url = "https://wa.me/$phone?text=$encoded"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply { setPackage("com.whatsapp") }
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            intent.setPackage(null)
            try { context.startActivity(intent) } catch (_: Exception) {}
        }
    }

    val bulkQueue = remember { mutableStateListOf<Student>() }
    var bulkStarted by remember { mutableStateOf(false) }
    val dateStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }

    fun openNextInBulk() {
        if (bulkQueue.isEmpty()) {
            bulkStarted = false
            scope.launch { snackbarHostState.showSnackbar("Toplu gönderim tamamlandı.") }
            return
        }
        val s = bulkQueue.removeAt(0)
        val phone = s.parentPhone.trim()
        if (phone.isNotEmpty()) {
            val normalized = normalizePhone(phone)
            val msg = "Sayın ${s.contactInfo?.takeIf { it.isNotBlank() } ?: "Veli"}, öğrenciniz ${s.name} $dateStr tarihli derse katılmamıştır. Bilginize."
            openWhatsAppMessage(normalized, msg)
        }
    }

    DisposableEffect(bulkStarted) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && bulkStarted && bulkQueue.isNotEmpty()) {
                openNextInBulk()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }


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

                // YENİ: İkincil eylem butonu
                FilledTonalButton(
                    onClick = {
                        val absents = students.filter { selection[it.id] != true }
                        if (absents.isEmpty()) {
                            scope.launch { snackbarHostState.showSnackbar("Yoklama listesinde devamsız öğrenci bulunmuyor.") }
                            return@FilledTonalButton
                        }
                        bulkQueue.clear()
                        bulkQueue.addAll(absents)
                        bulkStarted = true
                        scope.launch { snackbarHostState.showSnackbar("Toplu gönderim başladı...") }
                        openNextInBulk()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    enabled = absentCount > 0
                ) {
                    Text("Velilere Bildir ($absentCount)")
                }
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
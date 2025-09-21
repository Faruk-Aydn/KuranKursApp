package com.example.kurankursapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kurankursapp.ui.viewmodel.TrackerViewModel
import com.example.kurankursapp.data.entity.Student
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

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
    // Öğrenciler değişince, listede olmayan seçimleri temizle
    LaunchedEffect(students) {
        val ids = students.map { it.id }.toSet()
        selection.keys.filter { it !in ids }.forEach { selection.remove(it) }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    fun saveAndNotify() {
        val now = System.currentTimeMillis()
        var presentCount = 0
        students.forEach { s ->
            val isPresent = selection[s.id] == true
            trackerVm.addAttendance(s.id, now, isPresent)
            if (isPresent) presentCount++
        }
        val total = students.size
        val absent = total - presentCount
        scope.launch {
            snackbarHostState.showSnackbar(
                message = "Kaydedildi • Var=$presentCount • Yok=$absent • Toplam=$total"
            )
        }
    }

    fun normalizePhone(raw: String): String {
        // Kabul edilen girişler: 05xx..., +90 5xx..., 90 5xx..., 5xx...
        val digits = raw.filter { it.isDigit() }
        val withoutCountry = when {
            digits.startsWith("90") -> digits.removePrefix("90")
            digits.startsWith("0") -> digits.removePrefix("0")
            else -> digits
        }
        // Sonuç 905xxxxxxxxx formatında olmalı
        return if (withoutCountry.startsWith("5")) "90$withoutCountry" else "90$withoutCountry"
    }

    fun openWhatsAppMessage(phone: String, message: String) {
        val encoded = try { URLEncoder.encode(message, "UTF-8") } catch (e: Exception) { message }
        val url = "https://wa.me/$phone?text=$encoded"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        // Tercihen WhatsApp uygulamasına yönlendir
        intent.setPackage("com.whatsapp")
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            // WhatsApp yoksa paketi kaldırıp genel tarayıcı ile açalım
            intent.setPackage(null)
            try { context.startActivity(intent) } catch (_: Exception) {}
        }
    }

    fun notifyGuardiansViaWhatsAppForAbsents() {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val absents = students.filter { selection[it.id] != true }
        if (absents.isEmpty()) {
            scope.launch { snackbarHostState.showSnackbar("Bugün yok listesi boş.") }
            return
        }
        if (absents.size == 1) {
            val s = absents.first()
            val phone = s.parentPhone.trim()
            if (phone.isNotEmpty()) {
                val normalized = normalizePhone(phone)
                val msg = "Sayın ${s.contactInfo ?: "Veli"}, öğrenciniz ${s.name} $date tarihli derse katılmamıştır. Bilginize."
                openWhatsAppMessage(normalized, msg)
            } else {
                scope.launch { snackbarHostState.showSnackbar("Veli telefonu bulunamadı.") }
            }
        } else {
            // Çoklu alıcı: WhatsApp genel paylaşım, alıcı seçimini kullanıcı yapar
            val lines = absents.mapIndexed { index, s -> "${index + 1}) ${s.name}" }
            val msg = buildString {
                appendLine("Aşağıdaki öğrenciler $date tarihli derse katılmamıştır:")
                lines.forEach { appendLine(it) }
            }
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, msg)
                setPackage("com.whatsapp")
            }
            try {
                context.startActivity(sendIntent)
            } catch (e: ActivityNotFoundException) {
                // WhatsApp yoksa genel paylaşım
                sendIntent.setPackage(null)
                try { context.startActivity(Intent.createChooser(sendIntent, "WhatsApp ile paylaş")) } catch (_: Exception) {}
            }
        }
    }

    // Sırayla toplu gönderim durumu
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
            val msg = "Sayın ${s.contactInfo ?: "Veli"}, öğrenciniz ${s.name} $dateStr tarihli derse katılmamıştır. Bilginize."
            openWhatsAppMessage(normalized, msg)
        } else {
            // Telefon yoksa sıradakine geçmek üzere ON_RESUME’da tekrar tetiklenecek
        }
    }

    fun startSequentialBulk() {
        val absents = students.filter { selection[it.id] != true }
        if (absents.isEmpty()) {
            scope.launch { snackbarHostState.showSnackbar("Bugün yok listesi boş.") }
            return
        }
        bulkQueue.clear()
        bulkQueue.addAll(absents)
        bulkStarted = true
        scope.launch { snackbarHostState.showSnackbar("Toplu gönderim başladı. WhatsApp’dan geri dönünce sıradaki otomatik açılacak.") }
        openNextInBulk()
    }

    // Uygulamaya dönüldüğünde sıradaki kişiyi aç
    DisposableEffect(bulkStarted) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && bulkStarted && bulkQueue.isNotEmpty()) {
                openNextInBulk()
            }
        }
        val lifecycle = lifecycleOwner.lifecycle
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Yoklama") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Geri") } },
                actions = {
                    TextButton(onClick = onHistoryClick) { Text("Geçmiş") }
                    TextButton(onClick = { saveAndNotify() }) { Text("Bugün Kaydet") }
                    TextButton(onClick = { notifyGuardiansViaWhatsAppForAbsents() }) { Text("WhatsApp Bildir") }
                    TextButton(onClick = { startSequentialBulk() }) { Text("Toplu gönder (sırayla)") }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Öğrenci listesi + checkbox
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(students, key = { it.id }) { s ->
                    Card {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(s.name)
                                Text("Sınıf: ${s.clazz}", style = MaterialTheme.typography.bodySmall)
                            }
                            Checkbox(
                                checked = selection[s.id] == true,
                                onCheckedChange = { selection[s.id] = it }
                            )
                        }
                    }
                }
            }

            // Alt kısımda büyük Kaydet butonu
            Button(
                onClick = { saveAndNotify() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text("Bugün Kaydet")
            }

            OutlinedButton(
                onClick = { notifyGuardiansViaWhatsAppForAbsents() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) { Text("WhatsApp ile Velilere Bildir") }

            OutlinedButton(
                onClick = { startSequentialBulk() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) { Text("Toplu gönder (sırayla)") }
        }
    }
}

package com.example.kurankursapp.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.kurankursapp.data.entity.Student
import com.example.kurankursapp.ui.common.DuaCatalog
import com.example.kurankursapp.ui.viewmodel.TrackerViewModel
import com.example.kurankursapp.util.ImageUtils
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun StatisticsScreen(
    students: List<Student>,
    trackerVm: TrackerViewModel,
    onBack: () -> Unit
) {
    var selectedId by remember { mutableStateOf<Long?>(null) }
    val selectedStudent = remember(selectedId, students) {
        students.find { it.id == selectedId }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (selectedStudent == null) "İstatistikler" else selectedStudent.name) },
                navigationIcon = {
                    IconButton(onClick = {
                        if (selectedId != null) selectedId = null else onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { padding ->
        // YENİ: Liste ve detay arasında animasyonlu geçiş
        AnimatedContent(
            targetState = selectedId,
            modifier = Modifier.padding(padding),
            transitionSpec = {
                if (targetState != null) { // Listeden detaya geçiş
                    slideInHorizontally { width -> width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> -width } + fadeOut()
                } else { // Detaydan listeye geçiş
                    slideInHorizontally { width -> -width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> width } + fadeOut()
                }
            }
        ) { targetId ->
            if (targetId == null) {
                // Öğrenci listesi
                StudentListForStats(students = students, onStudentClick = { selectedId = it })
            } else {
                // Seçili öğrenci detay istatistikleri
                selectedStudent?.let {
                    StudentStatsDetail(student = it, trackerVm = trackerVm)
                }
            }
        }
    }
}

@Composable
private fun StudentListForStats(students: List<Student>, onStudentClick: (Long) -> Unit) {
    if (students.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Outlined.QueryStats, contentDescription = null, modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(16.dp))
            Text("İstatistik görüntülenecek öğrenci bulunmuyor.")
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(students, key = { it.id }) { student ->
                // YENİ: Diğer ekranlarla tutarlı liste elemanı tasarımı
                ListItem(
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.large)
                        .clickable { onStudentClick(student.id) },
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
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            if (bmp != null) {
                                Image(bitmap = bmp.asImageBitmap(), contentDescription = "avatar", modifier = Modifier.fillMaxSize())
                            } else {
                                Icon(Icons.Outlined.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    },
                    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                )
            }
        }
    }
}

@Composable
private fun StudentStatsDetail(student: Student, trackerVm: TrackerViewModel) {
    val context = LocalContext.current
    val duas by trackerVm.duaList(student.id).collectAsState(initial = emptyList())
    val juz by trackerVm.juzList(student.id).collectAsState(initial = emptyList())
    val readings by trackerVm.readingList(student.id).collectAsState(initial = emptyList())
    val attendance by trackerVm.attendanceList(student.id).collectAsState(initial = emptyList())

    val duaLearned = DuaCatalog.DUAS.count { name -> duas.any { it.duaName == name && it.learned } }
    val duaTotal = DuaCatalog.DUAS.size
    val juzCompleted = juz.count { it.completed }
    val lastPage = readings.maxOfOrNull { it.targetPages } ?: 0
    val attendancePresent = attendance.count { it.present }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Eğitim İlerlemesi", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(16.dp))
                    // YENİ: İstatistiklerin Grid içinde gösterimi
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 140.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.heightIn(max= 400.dp) // Grid'in yüksekliğini ayarla
                    ) {
                        item {
                            StatIndicator(
                                icon = Icons.Outlined.Book,
                                title = "Dua Ezberi",
                                progress = if (duaTotal > 0) duaLearned / duaTotal.toFloat() else 0f,
                                progressText = "$duaLearned / $duaTotal"
                            )
                        }
                        item {
                            StatIndicator(
                                icon = Icons.Outlined.Bookmark,
                                title = "Cüz Tamamlama",
                                progress = juzCompleted / 30f,
                                progressText = "$juzCompleted / 30"
                            )
                        }
                        item {
                            StatIndicator(
                                icon = Icons.Outlined.MenuBook,
                                title = "Okuma İlerlemesi",
                                progress = lastPage / 604f,
                                progressText = "$lastPage / 604"
                            )
                        }
                    }
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Devamlılık", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(16.dp))
                    StatIndicator(
                        icon = Icons.Outlined.CoPresent,
                        title = "Derse Katılım",
                        progress = if (attendance.isNotEmpty()) attendancePresent / attendance.size.toFloat() else 0f,
                        progressText = "$attendancePresent / ${attendance.size} gün"
                    )
                }
            }
        }
        item {
            Button(
                onClick = { exportPdfSingle(context, student, trackerVm) },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                Text("Raporu PDF Olarak İndir")
            }
        }
    }
}

// YENİ: Her bir istatistiği gösteren modern bileşen
@Composable
private fun StatIndicator(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    progress: Float,
    progressText: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(100.dp)) {
            CircularProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxSize(),
                strokeWidth = 8.dp,
                strokeCap = StrokeCap.Round,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(8.dp))
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        Text(progressText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// Not: Bu fonksiyonun ViewModel veya ayrı bir Repository/Manager sınıfına taşınması
// en iyi mimari yaklaşımdır. Composable içinde dosya işlemleri yapmak önerilmez.
private fun exportPdfSingle(context: Context, student: Student, trackerVm: TrackerViewModel) {
    try {
        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val paint = android.graphics.Paint().apply { isAntiAlias = true; textSize = 12f }
        val titlePaint = android.graphics.Paint().apply { isAntiAlias = true; textSize = 16f; isFakeBoldText = true }

        var y = 40
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create())
        var canvas = page.canvas

        canvas.drawText("Öğrenci Gelişim Raporu", 40f, y.toFloat(), titlePaint); y += 30
        canvas.drawText("Öğrenci: ${student.name}", 40f, y.toFloat(), paint); y += 18
        canvas.drawText("Sınıf: ${student.clazz}", 40f, y.toFloat(), paint); y += 18
        canvas.drawText("Rapor Tarihi: ${SimpleDateFormat("d MMMM yyyy", Locale("tr")).format(Date())}", 40f, y.toFloat(), paint); y += 30

        val duas = trackerVm.duaList(student.id).value
        val juz = trackerVm.juzList(student.id).value
        val readings = trackerVm.readingList(student.id).value
        val attendance = trackerVm.attendanceList(student.id).value

        val duaLearned = DuaCatalog.DUAS.count { name -> duas.any { it.duaName == name && it.learned } }
        val juzCompleted = juz.count { it.completed }
        val lastPage = readings.maxOfOrNull { it.targetPages } ?: 0
        val attendancePresent = attendance.count { it.present }

        val lines = listOf(
            "Dua Ezberi: $duaLearned / ${DuaCatalog.DUAS.size}",
            "Cüz Tamamlama: $juzCompleted / 30",
            "Okuma İlerlemesi: $lastPage / 604. sayfa",
            "Derse Katılım: $attendancePresent / ${attendance.size} gün"
        )
        lines.forEach { line ->
            canvas.drawText(line, 40f, y.toFloat(), paint)
            y += 18
        }

        doc.finishPage(page)

        val outDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
        val file = File(outDir, "rapor_${student.name.replace(" ", "_")}.pdf")
        FileOutputStream(file).use { out ->
            doc.writeTo(out)
        }
        doc.close()

        val uri: Uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(viewIntent, "PDF'i Görüntüle"))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
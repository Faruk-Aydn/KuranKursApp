package com.example.kurankursapp.ui.screens

import android.content.Context
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.content.Intent
import androidx.core.content.FileProvider
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.kurankursapp.data.entity.Student
import com.example.kurankursapp.ui.viewmodel.TrackerViewModel
import com.example.kurankursapp.ui.common.DuaCatalog
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
private fun ProgressBar(progress: Float, modifier: Modifier = Modifier, height: Int = 8) {
    val p = progress.coerceIn(0f, 1f)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val indicatorColor = MaterialTheme.colorScheme.primary
    Box(
        modifier
            .height(height.dp)
            .clip(RoundedCornerShape(50))
            .background(trackColor)
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(p)
                .background(indicatorColor)
        )
    }
}

@Composable
fun StatisticsScreen(
    students: List<Student>,
    trackerVm: TrackerViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedId by remember { mutableStateOf<Long?>(null) }

    val selected = students.find { it.id == selectedId }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = {
                if (selectedId != null) selectedId = null else onBack()
            }) { Text("Geri") }
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (selected == null) "İstatistikler" else "${selected.name} — İstatistik",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.weight(1f))
        }

        if (selected == null) {
            // Öğrenci listesi
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(students, key = { it.id }) { s ->
                    Card(Modifier
                        .fillMaxWidth()
                        .clickable { selectedId = s.id }
                        .padding(4.dp)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(s.name, style = MaterialTheme.typography.titleMedium)
                            Text("Sınıf: ${s.clazz}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        } else {
            // Seçili öğrenci detay istatistik
            val duas = trackerVm.duaList(selected.id).collectAsState().value
            val juz = trackerVm.juzList(selected.id).collectAsState().value
            val readings = trackerVm.readingList(selected.id).collectAsState().value
            val attendance = trackerVm.attendanceList(selected.id).collectAsState().value

            // Katalog: 21 sabit dua ismine göre learned sayısı
            val duaMap = duas.associateBy { it.duaName }
            val duaLearned = DuaCatalog.DUAS.count { name -> duaMap[name]?.learned == true }
            val duaTotal = DuaCatalog.DUAS.size
            val juzCompleted = juz.count { it.completed }
            val readingTotalPages = readings.sumOf { it.targetPages }
            val attendancePresent = attendance.count { it.present }
            val attendanceTotal = attendance.size

            Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Dua ilerleme
                val duaRatio = if (duaTotal > 0) duaLearned / duaTotal.toFloat() else 0f
                Text("Dua: $duaLearned / $duaTotal (${"%.0f".format(duaRatio * 100)}%)")
                ProgressBar(progress = duaRatio, modifier = Modifier.fillMaxWidth())

                // Cüz ilerleme (30 üzerinden)
                val juzTotal = 30
                val juzRatio = juzCompleted / juzTotal.toFloat()
                Text("Cüz: $juzCompleted / $juzTotal (${"%.0f".format(juzRatio * 100)}%)")
                ProgressBar(progress = juzRatio, modifier = Modifier.fillMaxWidth())

                // Okuma ilerleme (604 sayfa üzerinden)
                val lastPage = readings.maxOfOrNull { it.targetPages } ?: 0
                val readTotal = 604
                val readClamped = lastPage.coerceIn(0, readTotal)
                val readRatio = readClamped / readTotal.toFloat()
                Text("Okuma: $readClamped / $readTotal (${"%.0f".format(readRatio * 100)}%)")
                ProgressBar(progress = readRatio, modifier = Modifier.fillMaxWidth())

                // Yoklama özet
                Text("Yoklama: Var $attendancePresent / Toplam $attendanceTotal")

                Spacer(Modifier.height(8.dp))
                Button(onClick = { exportPdfSingle(context, selected, trackerVm) }, modifier = Modifier.fillMaxWidth()) {
                    Text("PDF Olarak İndir")
                }
            }
        }
    }
}

private fun exportPdfSingle(context: Context, student: Student, trackerVm: TrackerViewModel) {
    try {
        val doc = PdfDocument()
        val pageWidth = 595 // A4 width (72dpi * 8.27in)
        val pageHeight = 842 // A4 height (72dpi * 11.69in)
        val paint = android.graphics.Paint().apply {
            isAntiAlias = true
            textSize = 12f
        }
        val titlePaint = android.graphics.Paint().apply {
            isAntiAlias = true
            textSize = 16f
            isFakeBoldText = true
        }

        var y = 40
        var pageNumber = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas

        fun newPage() {
            doc.finishPage(page)
            pageNumber++
            page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
            canvas = page.canvas
            y = 40
        }

        canvas.drawText("KuranKursApp - Öğrenci İstatistik Raporu", 40f, y.toFloat(), titlePaint)
        y += 24

        val s = student
        val duas = trackerVm.duaList(s.id).value
        val juz = trackerVm.juzList(s.id).value
        val readings = trackerVm.readingList(s.id).value
        val attendance = trackerVm.attendanceList(s.id).value

        // Katalog: 21 sabit dua ismine göre learned sayısı
        val duaMap = duas.associateBy { it.duaName }
        val duaLearned = DuaCatalog.DUAS.count { name -> duaMap[name]?.learned == true }
        val duaTotal = DuaCatalog.DUAS.size
        val juzCompleted = juz.count { it.completed }
        val readingTotalPages = readings.sumOf { it.targetPages }
        val attendancePresent = attendance.count { it.present }
        val attendanceTotal = attendance.size

        val lines = listOf(
            "Öğrenci: ${s.name}",
            "Dua: $duaLearned / $duaTotal",
            "Cüz: $juzCompleted / 30",
            "Okuma: $readingTotalPages sayfa",
            "Yoklama: Var $attendancePresent / Toplam $attendanceTotal",
            ""
        )

        lines.forEach { line ->
            if (y > pageHeight - 40) newPage()
            canvas.drawText(line, 40f, y.toFloat(), paint)
            y += 18
        }

        doc.finishPage(page)

        val outDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
        val file = File(outDir, "istatistik_${student.id}_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { fos -> doc.writeTo(fos) }
        doc.close()

        // Açmayı dene
        val uri: Uri = FileProvider.getUriForFile(
            context,
            context.packageName + ".fileprovider",
            file
        )
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(viewIntent)
        } catch (e: Exception) {
            // PDF görüntüleyici yoksa sessiz geç
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

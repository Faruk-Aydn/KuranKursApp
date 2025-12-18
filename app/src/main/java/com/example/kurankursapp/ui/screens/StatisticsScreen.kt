package com.example.kurankursapp.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path // Correct import for graphics
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.text.StaticLayout // Correct import for multi-line text
import android.text.TextPaint     // Correct import for multi-line text paint
import android.util.Base64     // Correct import for Base64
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
        AnimatedContent(
            targetState = selectedId,
            modifier = Modifier.padding(padding),
            transitionSpec = {
                if (targetState != null) {
                    slideInHorizontally { width -> width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> -width } + fadeOut()
                } else {
                    slideInHorizontally { width -> -width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> width } + fadeOut()
                }
            }
        ) { targetId ->
            if (targetId == null) {
                StudentListForStats(students = students, onStudentClick = { selectedId = it })
            } else {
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
                ListItem(
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.large)
                        .clickable { onStudentClick(student.id) },
                    headlineContent = { Text(student.name, fontWeight = FontWeight.Medium) },
                    supportingContent = { Text("Sınıf: ${student.clazz}") },
                    leadingContent = {
                        val bmp = remember(student.photoBase64) {
                            // Using a local helper to avoid dependency issues for now
                            fun base64ToBitmap(base64Str: String?): Bitmap? {
                                if (base64Str.isNullOrEmpty()) return null
                                return try {
                                    val decodedBytes = Base64.decode(base64Str, Base64.DEFAULT)
                                    BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
                                } catch (e: Exception) { null }
                            }
                            base64ToBitmap(student.photoBase64)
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

    val learnedSet = remember(duas) { duas.filter { it.learned }.map { DuaCatalog.normalize(it.duaName) }.toSet() }

    // Katalog duaları için öğrenilen sayısı
    val catalogLearnedCount = remember(learnedSet) {
        DuaCatalog.DUAS.count { name -> DuaCatalog.normalize(name) in learnedSet }
    }

    // Öğretmenin eklediği (katalogta olmayan) tüm dualar (isim bazında benzersiz)
    val extraAllDistinct = remember(duas) {
        duas
            .filter { it.duaName !in DuaCatalog.DUAS }
            .map { it.duaName }
            .distinct()
    }

    // Ekstra dualar içinde öğrenilenler
    val extraLearnedNames = remember(duas) {
        duas
            .filter { it.learned && it.duaName !in DuaCatalog.DUAS }
            .map { it.duaName }
            .distinct()
    }

    val duaLearned = catalogLearnedCount + extraLearnedNames.size
    val duaTotal = DuaCatalog.DUAS.size + extraAllDistinct.size

    // EKRAN: Katalog + ekstra (öğretmenin ekledikleri) learned isimleri listele
    val learnedDuaNames = remember(duas) {
        val catalogLearned = DuaCatalog.DUAS.filter { name -> DuaCatalog.normalize(name) in learnedSet }
        catalogLearned + extraLearnedNames
    }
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
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 140.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.heightIn(max = 400.dp)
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
                    Text("Dualar", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Verilen: $duaLearned / $duaTotal",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    if (learnedDuaNames.isEmpty()) {
                        Text("Henüz verilen dua yok.", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp)
                        ) {
                            items(learnedDuaNames, key = { it }) { name ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(8.dp))
                                    Text(name, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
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
                onClick = { exportPdfSingle(context, student, duas, juz, readings, attendance) },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                Text("Raporu PDF Olarak İndir")
            }
        }
    }
}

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


private fun exportPdfSingle(
    context: Context,
    student: Student,
    duas: List<com.example.kurankursapp.data.entity.DuaProgress>,
    juz: List<com.example.kurankursapp.data.entity.JuzProgress>,
    readings: List<com.example.kurankursapp.data.entity.ReadingProgress>,
    attendance: List<com.example.kurankursapp.data.entity.Attendance>
) {
    try {
        fun base64ToBitmap(base64Str: String?): Bitmap? {
            if (base64Str.isNullOrEmpty()) return null
            return try {
                val decodedBytes = Base64.decode(base64Str, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }

        // --- TASARIM SABİTLERİ ---
        val pageWidth = 595
        val pageHeight = 842
        val sideBarWidth = 40f
        val marginX = sideBarWidth + 25f
        val marginTop = 35f

        // Renkler
        val colorPrimary = Color.parseColor("#6750A4")
        val colorPrimaryLight = Color.parseColor("#EADDFF")
        val colorAccent = Color.parseColor("#00897B")
        val colorTextPrimary = Color.parseColor("#1D1B20")
        val colorTextSecondary = Color.parseColor("#49454F")
        val colorSurface = Color.parseColor("#FEF7FF")
        val colorSurfaceVariant = Color.parseColor("#E7E0EC")

        // Paint Nesneleri
        val basePaint = Paint().apply { isAntiAlias = true }
        val titlePaint = Paint(basePaint).apply { textSize = 24f; isFakeBoldText = true; color = colorTextPrimary }
        val headerPaint = Paint(basePaint).apply { textSize = 16f; isFakeBoldText = true; color = colorPrimary }
        val bodyPaint = TextPaint(basePaint).apply { textSize = 10f; color = colorTextSecondary }
        val bodyBoldPaint = TextPaint(bodyPaint).apply { color = colorTextPrimary; isFakeBoldText = true }
        val smallPaint = TextPaint(basePaint).apply { textSize = 9f; color = colorTextSecondary }
        val initialsPaint = Paint(basePaint).apply { textSize = 48f; color = colorPrimary; isFakeBoldText = true; textAlign = Paint.Align.CENTER }
        val sideBarPaint = Paint(basePaint).apply { color = colorSurface }
        val cardBgPaint = Paint(basePaint).apply { color = Color.WHITE }
        val cardStrokePaint = Paint(basePaint).apply { color = colorSurfaceVariant; style = Paint.Style.STROKE; strokeWidth = 2f }
        val progressBarTrackPaint = Paint(basePaint).apply { color = colorSurfaceVariant }
        val progressBarIndicatorPaint = Paint(basePaint).apply { color = colorAccent }

        // --- VERİ HAZIRLIĞI ---
        val learnedDuaNames = DuaCatalog.DUAS.filter { name -> DuaCatalog.normalize(name) in duas.filter { it.learned }.map { DuaCatalog.normalize(it.duaName) }.toSet() }
        val duaProgress = (learnedDuaNames.size.toFloat() / DuaCatalog.DUAS.size).coerceIn(0f, 1f)
        val juzProgress = (juz.count { it.completed }.toFloat() / 30f).coerceIn(0f, 1f)
        val lastPage = readings.maxOfOrNull { it.targetPages } ?: 0
        val readingProgress = (lastPage.toFloat() / 604f).coerceIn(0f, 1f)
        val attendanceTotal = attendance.size
        val attendancePresent = attendance.count { it.present }
        val attendanceProgress = if (attendanceTotal > 0) (attendancePresent.toFloat() / attendanceTotal) else 0f

        val progressMap = mapOf(
            "Dua Ezberi" to duaProgress,
            "Cüz Tamamlama" to juzProgress,
            "Okuma Alışkanlığı" to readingProgress,
            "Derse Devamlılık" to attendanceProgress
        )
        val bestArea = progressMap.maxByOrNull { it.value }?.key ?: "çalışmaları"

        // --- PDF OLUŞTURMA ---
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create())
        val canvas = page.canvas
        var yPos = marginTop

        canvas.drawColor(Color.WHITE)
        canvas.drawRect(0f, 0f, sideBarWidth, pageHeight.toFloat(), sideBarPaint)

        val photoSize = 100f
        val photoX = marginX
        val photoY = yPos
        val studentBitmap = base64ToBitmap(student.photoBase64)
        val photoRect = RectF(photoX, photoY, photoX + photoSize, photoY + photoSize)
        val path = Path().apply { addOval(photoRect, Path.Direction.CCW) }
        canvas.drawOval(photoRect, Paint(basePaint).apply { color = colorPrimaryLight })

        if (studentBitmap != null) {
            canvas.save()
            canvas.clipPath(path)
            canvas.drawBitmap(studentBitmap, null, photoRect, null)
            canvas.restore()
        } else {
            val initials = student.name.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString("")
            val textY = photoY + photoSize / 2 - (initialsPaint.descent() + initialsPaint.ascent()) / 2
            canvas.drawText(initials, photoX + photoSize / 2, textY, initialsPaint)
        }

        val nameX = photoX + photoSize + 20f
        canvas.drawText(student.name, nameX, yPos + 45f, titlePaint)
        canvas.drawText("Sınıf: ${student.clazz}", nameX, yPos + 70f, bodyBoldPaint)
        yPos += photoSize + 30f

        canvas.drawText("Akademik Gelişim", marginX, yPos, headerPaint); yPos += 25f

        fun drawProgressItem(title: String, progress: Float, value: String) {
            canvas.drawText(title, marginX, yPos, bodyBoldPaint)
            yPos += 15f
            val barWidth = pageWidth - marginX - 40f
            val barHeight = 6f
            canvas.drawRoundRect(marginX, yPos, marginX + barWidth, yPos + barHeight, barHeight, barHeight, progressBarTrackPaint)
            canvas.drawRoundRect(marginX, yPos, marginX + (barWidth * progress), yPos + barHeight, barHeight, barHeight, progressBarIndicatorPaint)
            val textWidth = smallPaint.measureText(value)
            canvas.drawText(value, pageWidth - 40f - textWidth, yPos - 5f, smallPaint)
            yPos += 25f
        }

        drawProgressItem("Dua Ezberi", duaProgress, "${learnedDuaNames.size} / ${DuaCatalog.DUAS.size}")
        drawProgressItem("Cüz Tamamlama", juzProgress, "${juz.count{it.completed}} / 30")
        drawProgressItem("Okuma İlerlemesi", readingProgress, "$lastPage / 604 sayfa")
        drawProgressItem("Derse Devamlılık", attendanceProgress, "$attendancePresent / $attendanceTotal gün")
        yPos += 15f

        canvas.drawText("Ezber Başarıları (Verilen Dualar)", marginX, yPos, headerPaint); yPos += 25f

        val duaListText = if(learnedDuaNames.isNotEmpty()) {
            learnedDuaNames.joinToString("  •  ") { it.substringBefore(" Suresi") }
        } else {
            "Henüz tamamlanan bir ezber bulunmuyor."
        }
        val textPaint = if(learnedDuaNames.isNotEmpty()) bodyPaint else smallPaint
        val staticLayout = StaticLayout.Builder.obtain(duaListText, 0, duaListText.length, textPaint, (pageWidth - marginX - 40f).toInt()).build()
        canvas.save()
        canvas.translate(marginX, yPos)
        staticLayout.draw(canvas)
        canvas.restore()
        yPos += staticLayout.height + 30f

        val noteCardY = yPos
        val noteText = "Sayın velimiz, öğrenciniz ${student.name.substringBefore(" ")}'ın kursumuzdaki gayretini ve azmini takdirle karşılıyoruz. Özellikle $bestArea alanındaki istikrarlı ilerlemesi bizleri çok memnun ediyor. Bu motivasyonla devam etmesini temenni ederiz."
        val staticLayoutNote = StaticLayout.Builder.obtain(noteText, 0, noteText.length, bodyPaint, (pageWidth - marginX - 70f).toInt()).build()
        val cardHeight = staticLayoutNote.height + 60f
        canvas.drawRoundRect(marginX, noteCardY, pageWidth - 40f, noteCardY + cardHeight, 15f, 15f, cardStrokePaint)
        canvas.drawRoundRect(marginX, noteCardY, pageWidth - 40f, noteCardY + cardHeight, 15f, 15f, cardBgPaint)
        canvas.drawText("Öğretmen Notu", marginX + 20f, noteCardY + 30f, bodyBoldPaint.apply{color=colorPrimary})
        canvas.save()
        canvas.translate(marginX + 20f, noteCardY + 50f)
        staticLayoutNote.draw(canvas)
        canvas.restore()

        val footerText = "\"Çalışmak, en hayırlı sermayedir.\""
        smallPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(footerText, pageWidth / 2f, pageHeight - 20f, smallPaint)

        doc.finishPage(page)
        val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "rapor_${student.name.replace(" ", "_")}_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { out -> doc.writeTo(out) }
        doc.close()

        val uri: Uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(viewIntent, "PDF Raporunu Görüntüle"))

    } catch (e: Exception) {
        e.printStackTrace()
        android.widget.Toast.makeText(context, "PDF oluşturulurken bir hata oluştu: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
    }
}
package com.example.kurankursapp.ui.screens

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.kurankursapp.data.entity.Student
import com.example.kurankursapp.ui.common.DuaCatalog
import com.example.kurankursapp.ui.viewmodel.TrackerViewModel
import com.example.kurankursapp.util.ImageUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun StudentDetailScreen(
    studentId: Long,
    student: Student?,
    trackerVm: TrackerViewModel,
    onBack: () -> Unit,
    onUpdatePhoto: (String?) -> Unit
) {
    val tabs = listOf("Dualar", "Cüzler", "Okuma Takibi")
    val pagerState = rememberPagerState { tabs.size }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(student?.name ?: "Öğrenci Detayı") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier
            .padding(padding)
            .fillMaxSize()) {

            StudentProfileHeader(student = student, onUpdatePhoto = onUpdatePhoto)

            PrimaryTabRow(selectedTabIndex = pagerState.currentPage) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = { coroutineScope.launch { pagerState.animateScrollToPage(index) } },
                        text = { Text(title) }
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                when (page) {
                    0 -> DuaTab(studentId, trackerVm)
                    1 -> JuzTab(studentId, trackerVm)
                    2 -> ReadingTab(studentId, trackerVm)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudentProfileHeader(
    student: Student?,
    onUpdatePhoto: (String?) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    var showPickerSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val coroutineScope = rememberCoroutineScope()

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    onUpdatePhoto(ImageUtils.bitmapToBase64(BitmapFactory.decodeStream(stream)))
                }
            } catch (_: Exception) {}
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) {
            onUpdatePhoto(ImageUtils.bitmapToBase64(bmp))
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val bmp = remember(student?.photoBase64) {
            student?.photoBase64?.let { ImageUtils.base64ToBitmap(it) }
        }

        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(colors.secondaryContainer)
                .clickable { showPickerSheet = true },
            contentAlignment = Alignment.Center
        ) {
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Profil Fotoğrafı",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text("Ekle", style = MaterialTheme.typography.bodyMedium, color = colors.onSecondaryContainer)
            }
        }
        Spacer(Modifier.width(16.dp))

        if (student != null) {
            Column(modifier = Modifier.weight(1f)) {
                Text(student.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("Sınıf: ${student.clazz}", style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant)

                // Veli telefon numarası burada gösteriliyor
                student.parentPhone.takeIf { it.isNotBlank() }?.let { phone ->
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.clickable {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                            context.startActivity(intent)
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Phone,
                            contentDescription = "Veli Telefonu",
                            modifier = Modifier.size(18.dp),
                            tint = colors.onSurfaceVariant
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = phone,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showPickerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPickerSheet = false },
            sheetState = sheetState
        ) {
            Column(modifier = Modifier.padding(bottom = 32.dp)) {
                ListItem(
                    headlineContent = { Text("Kamerayı Kullan") },
                    leadingContent = { Icon(Icons.Outlined.PhotoCamera, contentDescription = null) },
                    modifier = Modifier.clickable {
                        coroutineScope.launch { sheetState.hide() }.invokeOnCompletion { cameraLauncher.launch(null); showPickerSheet = false }
                    }
                )
                ListItem(
                    headlineContent = { Text("Galeriden Seç") },
                    leadingContent = { Icon(Icons.Outlined.PhotoLibrary, contentDescription = null) },
                    modifier = Modifier.clickable {
                        coroutineScope.launch { sheetState.hide() }.invokeOnCompletion { galleryLauncher.launch("image/*"); showPickerSheet = false }
                    }
                )
            }
        }
    }
}

@Composable
private fun DuaTab(studentId: Long, vm: TrackerViewModel) {
    val currentItems by vm.duaList(studentId).collectAsState(initial = emptyList())
    val masterDuaList = DuaCatalog.DUAS
    var pendingChange by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(masterDuaList) { name ->
            val existing = currentItems.find { it.duaName == name }
            val learned = existing?.learned == true

            ListItem(
                headlineContent = { Text(name, fontWeight = FontWeight.Medium) },
                supportingContent = { Text(if (learned) "Öğrenildi" else "Öğrenilmedi") },
                trailingContent = {
                    Switch(
                        checked = learned,
                        onCheckedChange = { newStatus -> pendingChange = name to newStatus }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            )
        }
    }

    pendingChange?.let { (name, newStatus) ->
        AlertDialog(
            onDismissRequest = { pendingChange = null },
            title = { Text("Emin misiniz?") },
            text = { Text("\"$name\" duasının durumunu '${if (newStatus) "Öğrenildi" else "Öğrenilmedi"}' olarak değiştirmek üzeresiniz.") },
            confirmButton = {
                TextButton(onClick = {
                    val existing = currentItems.find { it.duaName == name }
                    if (existing != null) vm.setDuaLearned(existing, newStatus)
                    else if (newStatus) vm.addDuaWithStatus(studentId, name, true)
                    pendingChange = null
                }) { Text("Değiştir") }
            },
            dismissButton = { TextButton(onClick = { pendingChange = null }) { Text("İptal") } }
        )
    }
}

@Composable
private fun JuzTab(studentId: Long, vm: TrackerViewModel) {
    val items by vm.juzList(studentId).collectAsState(initial = emptyList())
    val lessonNumbers = remember { (1..30).toList() }
    var pendingChange by remember { mutableStateOf<Pair<Int, Boolean>?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(lessonNumbers) { n ->
            val existing = items.find { it.juzNumber == n }
            val completed = existing?.completed == true

            ListItem(
                headlineContent = { Text("Cüz $n", fontWeight = FontWeight.Medium) },
                supportingContent = { Text(if (completed) "Tamamlandı" else "Tamamlanmadı") },
                trailingContent = {
                    Switch(
                        checked = completed,
                        onCheckedChange = { newStatus -> pendingChange = n to newStatus }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            )
        }
    }

    pendingChange?.let { (number, newStatus) ->
        AlertDialog(
            onDismissRequest = { pendingChange = null },
            title = { Text("Emin misiniz?") },
            text = { Text("\"Cüz $number\" durumunu '${if (newStatus) "Tamamlandı" else "Tamamlanmadı"}' olarak değiştirmek üzeresiniz.") },
            confirmButton = {
                TextButton(onClick = {
                    val existing = items.find { it.juzNumber == number }
                    if (existing != null) vm.setJuzCompleted(existing, newStatus)
                    else if (newStatus) vm.addJuzWithStatus(studentId, number, true)
                    pendingChange = null
                }) { Text("Değiştir") }
            },
            dismissButton = { TextButton(onClick = { pendingChange = null }) { Text("İptal") } }
        )
    }
}

@Composable
private fun ReadingTab(studentId: Long, vm: TrackerViewModel) {
    var lastPage by remember { mutableStateOf("") }
    val items by vm.readingList(studentId).collectAsState(initial = emptyList())
    val lastRecorded = remember(items) { items.maxOfOrNull { it.targetPages } ?: 0 }

    Column(Modifier
        .fillMaxSize()
        .padding(16.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Son Okunan Sayfayı Gir", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text("En son kaydedilen sayfa: $lastRecorded", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = lastPage,
                        onValueChange = { lastPage = it.filter { c -> c.isDigit() } },
                        label = { Text("Sayfa (1-604)") },
                        leadingIcon = { Icon(Icons.Outlined.MenuBook, contentDescription = null) },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Button(onClick = {
                        val p = lastPage.toIntOrNull()
                        if (p != null && p in 1..604) {
                            vm.addReading(studentId, "page", p)
                            lastPage = ""
                        }
                    }) { Text("Ekle") }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Geçmiş Kayıtlar", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items.sortedByDescending { it.id }) { item ->
                ListItem(
                    headlineContent = { Text("Kaydedilen Sayfa: ${item.targetPages}") },
                    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                )
            }
        }
    }
}
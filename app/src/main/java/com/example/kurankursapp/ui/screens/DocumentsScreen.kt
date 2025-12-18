package com.example.kurankursapp.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.kurankursapp.data.entity.Document
import com.example.kurankursapp.data.entity.DocumentFolder
import com.example.kurankursapp.ui.viewmodel.DocumentViewModel
import com.example.kurankursapp.ui.viewmodel.SortOption
import com.example.kurankursapp.ui.viewmodel.ViewMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DocumentsScreen(
    docVm: DocumentViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val docs by docVm.userAdded.collectAsState()
    val folders by docVm.folders.collectAsState()
    val searchQuery by docVm.searchQuery.collectAsState()
    val viewMode by docVm.viewMode.collectAsState()
    val sortOption by docVm.sortOption.collectAsState()

    var currentFolder by remember { mutableStateOf<DocumentFolder?>(null) }
    
    // UI States
    var isSearchActive by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var selectedIds = remember { mutableStateMapOf<Long, Boolean>() }
    val hasSelection = selectedIds.values.any { it }

    // Dialog States
    var showAddDialog by remember { mutableStateOf(false) }
    var showRenameFolderDialog by remember { mutableStateOf<DocumentFolder?>(null) }
    var deleteConfirmDoc by remember { mutableStateOf<Document?>(null) }

    // Pickers
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {}
            
            val name = deriveDisplayName(context, uri) ?: uri.lastPathSegment ?: "Döküman"
            if (currentFolder != null) {
                docVm.addLocalToFolder(currentFolder!!.id, name, uri.toString())
            } else {
                docVm.addLocal(name, uri.toString())
            }
        }
    }

    BackHandler(enabled = currentFolder != null || isSearchActive || hasSelection) {
        when {
            hasSelection -> selectedIds.clear()
            isSearchActive -> {
                isSearchActive = false
                docVm.setSearchQuery("")
            }
            currentFolder != null -> currentFolder = null
        }
    }

    Scaffold(
        topBar = {
            if (hasSelection) {
                TopAppBar(
                    title = { Text("${selectedIds.count { it.value }} Seçildi") },
                    navigationIcon = {
                        IconButton(onClick = { selectedIds.clear() }) {
                            Icon(Icons.Default.Close, "Kapat")
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            // Folder creation logic from selection
                            val selectedDocs = (if (currentFolder == null) docs else docs.filter { it.folderId == currentFolder?.id })
                                .filter { selectedIds[it.id] == true }
                            if (selectedDocs.isNotEmpty()) {
                                docVm.createFolderForDocs("Yeni Klasör", selectedDocs) { id ->
                                    selectedIds.clear()
                                }
                            }
                        }) {
                            Icon(Icons.Outlined.Folder, "Klasöre Taşı")
                        }
                        IconButton(onClick = {
                            val selectedDocs = (if (currentFolder == null) docs else docs.filter { it.folderId == currentFolder?.id })
                                .filter { selectedIds[it.id] == true }
                            selectedDocs.forEach { docVm.delete(it) }
                            selectedIds.clear()
                        }) {
                            Icon(Icons.Outlined.Delete, "Sil")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            } else if (isSearchActive) {
                TopAppBar(
                    title = {
                        TextField(
                            value = searchQuery,
                            onValueChange = docVm::setSearchQuery,
                            placeholder = { Text("Döküman ara...", style = MaterialTheme.typography.bodyLarge) },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                cursorColor = MaterialTheme.colorScheme.primary
                            ),
                            textStyle = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            isSearchActive = false
                            docVm.setSearchQuery("")
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Aramadan Çık")
                        }
                    },
                    actions = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { docVm.setSearchQuery("") }) {
                                Icon(Icons.Default.Close, "Temizle")
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            } else {
                TopAppBar(
                    title = { 
                        Column {
                            Text(currentFolder?.title ?: "Dökümanlar")
                            if (currentFolder != null) {
                                Text("Klasör", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { 
                            if (currentFolder != null) currentFolder = null else onBack() 
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri")
                        }
                    },
                    actions = {
                        IconButton(onClick = { isSearchActive = true }) {
                            Icon(Icons.Default.Search, "Ara")
                        }
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(Icons.Default.Sort, "Sırala")
                        }
                        IconButton(onClick = docVm::toggleViewMode) {
                            Icon(
                                if (viewMode == ViewMode.GRID) Icons.Default.ViewList else Icons.Default.GridView,
                                "Görünüm"
                            )
                        }
                        
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false },
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            DropdownMenuItem(
                                text = { Text("İsim (A-Z)") },
                                onClick = { docVm.setSortOption(SortOption.NAME); showSortMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Tarih (Yeni)") },
                                onClick = { docVm.setSortOption(SortOption.DATE_NEWEST); showSortMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Tarih (Eski)") },
                                onClick = { docVm.setSortOption(SortOption.DATE_OLDEST); showSortMenu = false }
                            )
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            if (!hasSelection) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Add, "Ekle")
                }
            }
        }
    ) { padding ->
        // Content Logic
        val docsToShow = remember(docs, currentFolder) {
            docs.filter { it.folderId == currentFolder?.id }
        }
        val foldersToShow = remember(folders, currentFolder) {
            if (currentFolder == null) folders else emptyList()
        }

        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (docsToShow.isEmpty() && foldersToShow.isEmpty()) {
                EmptyState()
            } else {
                AnimatedContent(targetState = viewMode, label = "ViewMode") { mode ->
                    if (mode == ViewMode.GRID) {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(160.dp),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(foldersToShow, key = { "f_${it.id}" }) { folder ->
                                FolderCard(
                                    folder = folder,
                                    itemCount = docs.count { it.folderId == folder.id },
                                    onClick = { currentFolder = folder },
                                    onLongClick = { showRenameFolderDialog = folder }
                                )
                            }
                            items(docsToShow, key = { "d_${it.id}" }) { doc ->
                                DocumentGridItem(
                                    doc = doc,
                                    selected = selectedIds[doc.id] == true,
                                    onClick = {
                                        if (hasSelection) {
                                            selectedIds[doc.id] = !(selectedIds[doc.id] ?: false)
                                        } else {
                                            openDocument(context, doc) { deleteConfirmDoc = doc } // on Error callback?
                                        }
                                    },
                                    onLongClick = { selectedIds[doc.id] = true }
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(foldersToShow, key = { "f_${it.id}" }) { folder ->
                                FolderListItem(
                                    folder = folder,
                                    itemCount = docs.count { it.folderId == folder.id },
                                    onClick = { currentFolder = folder },
                                    onLongClick = { showRenameFolderDialog = folder }
                                )
                            }
                            items(docsToShow, key = { "d_${it.id}" }) { doc ->
                                DocumentListItem(
                                    doc = doc,
                                    selected = selectedIds[doc.id] == true,
                                    onClick = {
                                        if (hasSelection) {
                                            selectedIds[doc.id] = !(selectedIds[doc.id] ?: false)
                                        } else {
                                            openDocument(context, doc) { deleteConfirmDoc = doc }
                                        }
                                    },
                                    onLongClick = { selectedIds[doc.id] = true }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Dialog
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Yeni Ekle") },
            text = { Text("Ne eklemek istersiniz?") },
            confirmButton = {
                TextButton(onClick = { 
                    showAddDialog = false
                    filePicker.launch(arrayOf("application/pdf")) 
                }) { Text("PDF Dökümanı") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("İptal") }
            }
        )
    }

    // Rename Folder Dialog
    showRenameFolderDialog?.let { folder ->
        var newTitle by remember { mutableStateOf(folder.title) }
        AlertDialog(
            onDismissRequest = { showRenameFolderDialog = null },
            title = { Text("Klasörü Düzenle") },
            text = {
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    label = { Text("Klasör Adı") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    docVm.renameFolder(folder, newTitle)
                    showRenameFolderDialog = null
                }) { Text("Kaydet") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        docVm.deleteFolder(folder)
                        showRenameFolderDialog = null
                    }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { 
                        Text("Sil") 
                    }
                    TextButton(onClick = { showRenameFolderDialog = null }) { Text("İptal") }
                }
            }
        )
    }
}

// --- Components ---

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderCard(
    folder: DocumentFolder,
    itemCount: Int,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.Folder, null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            Text(folder.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("$itemCount öğe", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderListItem(
    folder: DocumentFolder,
    itemCount: Int,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    ListItem(
        headlineContent = { Text(folder.title) },
        supportingContent = { Text("$itemCount öğe") },
        leadingContent = { 
            Icon(Icons.Filled.Folder, null, tint = MaterialTheme.colorScheme.primary) 
        },
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface)
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DocumentGridItem(
    doc: Document,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val context = LocalContext.current
    var thumbnail by remember(doc.localPath) { mutableStateOf<ImageBitmap?>(null) }
    
    LaunchedEffect(doc.localPath) {
        doc.localPath?.let { path ->
            thumbnail = withContext(Dispatchers.IO) { loadPdfThumbnail(context, path) }
        }
    }

    Card(
        modifier = Modifier
            .aspectRatio(0.75f)
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp)
            )
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            Box(modifier = Modifier.weight(1f).fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) {
                if (thumbnail != null) {
                    Image(
                        bitmap = thumbnail!!,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        Icons.Outlined.Description,
                        null,
                        modifier = Modifier.align(Alignment.Center).size(40.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                    )
                }
                if (selected) {
                    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)))
                    Icon(
                        Icons.Default.CheckCircle,
                        null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(doc.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                Text("PDF", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DocumentListItem(
    doc: Document,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    ListItem(
        headlineContent = { Text(doc.title, fontWeight = FontWeight.SemiBold) },
        supportingContent = { Text("PDF Dökümanı") },
        leadingContent = {
             Icon(Icons.Outlined.Description, null, tint = MaterialTheme.colorScheme.primary)
        },
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else Color.Transparent)
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
    )
}

@Composable
fun EmptyState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Outlined.FolderOpen, null, modifier = Modifier.size(100.dp), tint = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.height(16.dp))
        Text("Henüz döküman yok", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Eklemek için + butonuna basın", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// --- Utils ---
private fun openDocument(context: android.content.Context, doc: Document, onError: () -> Unit) {
    if (doc.localPath != null) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(Uri.parse(doc.localPath), "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
        }.onFailure { onError() }
    } else if (doc.url != null) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(doc.url)))
        }.onFailure { onError() }
    }
}

private fun loadPdfThumbnail(
    context: android.content.Context,
    uriString: String,
    pageIndex: Int = 0,
    maxWidth: Int = 400,
    maxHeight: Int = 600
): ImageBitmap? {
    return runCatching {
        val uri = Uri.parse(uriString)
        context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd: ParcelFileDescriptor ->
            PdfRenderer(pfd).use { renderer ->
                if (renderer.pageCount == 0) return null
                renderer.openPage(pageIndex.coerceIn(0, renderer.pageCount - 1)).use { page ->
                    val width = maxWidth
                    val height = (width.toFloat() / page.width * page.height).toInt().coerceAtMost(maxHeight)
                    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    return bitmap.asImageBitmap()
                }
            }
        }
        null
    }.getOrNull()
}

private fun deriveDisplayName(context: android.content.Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0 && cursor.moveToFirst()) cursor.getString(nameIndex) else null
        }
    }.getOrNull()
}

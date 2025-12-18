package com.example.kurankursapp.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kurankursapp.data.entity.Document
import com.example.kurankursapp.data.entity.DocumentFolder
import com.example.kurankursapp.data.repository.DocumentRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SortOption { NAME, DATE_NEWEST, DATE_OLDEST }
enum class ViewMode { GRID, LIST }

class DocumentViewModel(
    app: Application,
    private val repo: DocumentRepository
) : AndroidViewModel(app) {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.DATE_NEWEST)
    val sortOption = _sortOption.asStateFlow()

    private val _viewMode = MutableStateFlow(ViewMode.GRID)
    val viewMode = _viewMode.asStateFlow()

    private val _rawDocs = repo.userAdded()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val folders: StateFlow<List<DocumentFolder>> =
        repo.folders().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Filtered and Sorted Documents
    val userAdded: StateFlow<List<Document>> = combine(_rawDocs, _searchQuery, _sortOption) { docs, query, sort ->
        var result = docs
        if (query.isNotBlank()) {
            result = result.filter { it.title.contains(query, ignoreCase = true) }
        }
        when (sort) {
            SortOption.NAME -> result.sortedBy { it.title.lowercase() }
            SortOption.DATE_NEWEST -> result.sortedByDescending { it.id } // Assuming ID correlates with time or add a date field later
            SortOption.DATE_OLDEST -> result.sortedBy { it.id }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortOption(option: SortOption) {
        _sortOption.value = option
    }

    fun toggleViewMode() {
        _viewMode.value = if (_viewMode.value == ViewMode.GRID) ViewMode.LIST else ViewMode.GRID
    }

    fun add(title: String, url: String?) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val current = _rawDocs.value
            val nextOrder = (current.maxOfOrNull { it.sortOrder } ?: 0) + 1
            repo.addUserDocument(title.trim(), url?.trim(), null, nextOrder, folderId = null)
        }
    }

    fun addLocal(title: String, uriString: String) {
        val t = title.ifBlank { "Belgesiz" }.trim()
        viewModelScope.launch {
            val current = _rawDocs.value
            val nextOrder = (current.maxOfOrNull { it.sortOrder } ?: 0) + 1
            repo.addUserDocument(t, null, uriString, nextOrder, folderId = null)
        }
    }

    fun delete(doc: Document) {
        viewModelScope.launch { repo.delete(doc) }
    }

    fun updateLocal(doc: Document, newUriString: String) {
        viewModelScope.launch { repo.updateLocalPath(doc, newUriString) }
    }

    fun createFolderForDocs(title: String, docs: List<Document>, onCreated: (Long) -> Unit = {}) {
        val trimmed = title.ifBlank { "Klasör" }.trim()
        if (docs.isEmpty()) return
        viewModelScope.launch {
            val id = repo.createFolder(trimmed, docs)
            onCreated(id)
        }
    }

    fun addLocalToFolder(folderId: Long, title: String, uriString: String) {
        val t = title.ifBlank { "Belgesiz" }.trim()
        viewModelScope.launch {
            val current = _rawDocs.value
            val nextOrder = (current.maxOfOrNull { it.sortOrder } ?: 0) + 1
            repo.addUserDocument(t, null, uriString, nextOrder, folderId = folderId)
        }
    }

    fun renameFolder(folder: DocumentFolder, newTitle: String) {
        viewModelScope.launch { repo.renameFolder(folder, newTitle) }
    }

    fun deleteFolder(folder: DocumentFolder) {
        viewModelScope.launch { repo.deleteFolder(folder) }
    }

    fun moveDocumentsToFolder(folderId: Long, docs: List<Document>) {
        if (docs.isEmpty()) return
        viewModelScope.launch {
            repo.moveDocumentsToFolder(folderId, docs)
        }
    }

    fun moveUp(id: Long) {
        viewModelScope.launch {
            val list = _rawDocs.value
            val index = list.indexOfFirst { it.id == id }
            if (index <= 0) return@launch
            val current = list[index]
            val previous = list[index - 1]
            repo.update(current.copy(sortOrder = previous.sortOrder))
            repo.update(previous.copy(sortOrder = current.sortOrder))
        }
    }

    fun moveDown(id: Long) {
        viewModelScope.launch {
            val list = _rawDocs.value
            val index = list.indexOfFirst { it.id == id }
            if (index == -1 || index >= list.lastIndex) return@launch
            val current = list[index]
            val next = list[index + 1]
            repo.update(current.copy(sortOrder = next.sortOrder))
            repo.update(next.copy(sortOrder = current.sortOrder))
        }
    }
}

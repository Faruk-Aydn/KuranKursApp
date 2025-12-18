package com.example.kurankursapp.data.repository

import com.example.kurankursapp.data.dao.DocumentDao
import com.example.kurankursapp.data.dao.DocumentFolderDao
import com.example.kurankursapp.data.entity.Document
import com.example.kurankursapp.data.entity.DocumentFolder
import kotlinx.coroutines.flow.Flow

class DocumentRepository(
    private val dao: DocumentDao,
    private val folderDao: DocumentFolderDao
) {
    fun builtIn(): Flow<List<Document>> = dao.builtIn()
    fun userAdded(): Flow<List<Document>> = dao.userAdded()
    fun folders(): Flow<List<DocumentFolder>> = folderDao.getAll()

    suspend fun addUserDocument(
        title: String,
        url: String?,
        localPath: String?,
        sortOrder: Int,
        folderId: Long? = null
    ) {
        dao.insert(
            Document(
                title = title,
                url = url,
                localPath = localPath,
                isBuiltIn = false,
                sortOrder = sortOrder,
                folderId = folderId
            )
        )
    }

    suspend fun updateLocalPath(doc: Document, newLocalPath: String) {
        dao.update(doc.copy(localPath = newLocalPath, url = null, isBuiltIn = false))
    }

    suspend fun update(doc: Document) {
        dao.update(doc)
    }

    suspend fun delete(doc: Document) = dao.delete(doc)

    suspend fun createFolder(title: String, documents: List<Document>): Long {
        val folderId = folderDao.insert(DocumentFolder(title = title))
        documents.forEach { doc ->
            dao.update(doc.copy(folderId = folderId))
        }
        return folderId
    }

    suspend fun renameFolder(folder: DocumentFolder, newTitle: String) {
        val t = newTitle.trim()
        if (t.isNotEmpty()) {
            folderDao.update(folder.copy(title = t))
        }
    }

    suspend fun deleteFolder(folder: DocumentFolder) {
        // İçindeki dokümanları birlikte sil
        dao.deleteByFolderId(folder.id)
        folderDao.delete(folder)
    }

    suspend fun moveDocumentsToFolder(folderId: Long, documents: List<Document>) {
        documents.forEach { doc ->
            dao.update(doc.copy(folderId = folderId))
        }
    }

    suspend fun seedBuiltInsIfEmpty(defaults: List<Document>) {
        // basit strateji: built-in listesi boşsa verilenleri ekle
        // Not: DAO'da count yok; basitçe mevcut akış dışı bir okuma yerine REPLACE ile ekleme yapabiliriz
        defaults.forEach { dao.insert(it.copy(id = 0, isBuiltIn = true)) }
    }
}

package com.example.kurankursapp.data.dao

import androidx.room.*
import com.example.kurankursapp.data.entity.Document
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents WHERE isBuiltIn = 1 ORDER BY title ASC")
    fun builtIn(): Flow<List<Document>>

    @Query("SELECT * FROM documents WHERE isBuiltIn = 0 ORDER BY sortOrder ASC, createdAt DESC")
    fun userAdded(): Flow<List<Document>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: Document): Long

    @Update
    suspend fun update(item: Document)

    @Delete
    suspend fun delete(item: Document)

    @Query("UPDATE documents SET folderId = NULL WHERE folderId = :folderId")
    suspend fun clearFolderForDocuments(folderId: Long)

    @Query("DELETE FROM documents WHERE folderId = :folderId")
    suspend fun deleteByFolderId(folderId: Long)
}

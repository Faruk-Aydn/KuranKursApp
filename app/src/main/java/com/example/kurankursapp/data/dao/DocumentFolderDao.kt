package com.example.kurankursapp.data.dao

import androidx.room.*
import com.example.kurankursapp.data.entity.DocumentFolder
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentFolderDao {
    @Query("SELECT * FROM document_folders ORDER BY createdAt ASC")
    fun getAll(): Flow<List<DocumentFolder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(folder: DocumentFolder): Long

    @Update
    suspend fun update(folder: DocumentFolder)

    @Delete
    suspend fun delete(folder: DocumentFolder)
}

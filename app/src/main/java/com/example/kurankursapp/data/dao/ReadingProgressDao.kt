package com.example.kurankursapp.data.dao

import androidx.room.*
import com.example.kurankursapp.data.entity.ReadingProgress
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingProgressDao {
    @Query("SELECT * FROM reading_progress WHERE studentId = :studentId ORDER BY id DESC")
    fun getByStudent(studentId: Long): Flow<List<ReadingProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ReadingProgress): Long

    @Update
    suspend fun update(item: ReadingProgress)

    @Delete
    suspend fun delete(item: ReadingProgress)
}

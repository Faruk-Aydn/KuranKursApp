package com.example.kurankursapp.data.dao

import androidx.room.*
import com.example.kurankursapp.data.entity.JuzProgress
import kotlinx.coroutines.flow.Flow

@Dao
interface JuzProgressDao {
    @Query("SELECT * FROM juz_progress WHERE studentId = :studentId ORDER BY juzNumber ASC")
    fun getByStudent(studentId: Long): Flow<List<JuzProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: JuzProgress): Long

    @Update
    suspend fun update(item: JuzProgress)

    @Delete
    suspend fun delete(item: JuzProgress)
}

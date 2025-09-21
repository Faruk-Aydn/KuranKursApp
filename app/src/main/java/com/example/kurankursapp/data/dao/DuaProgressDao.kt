package com.example.kurankursapp.data.dao

import androidx.room.*
import com.example.kurankursapp.data.entity.DuaProgress
import kotlinx.coroutines.flow.Flow

@Dao
interface DuaProgressDao {
    @Query("SELECT * FROM dua_progress WHERE studentId = :studentId ORDER BY id DESC")
    fun getByStudent(studentId: Long): Flow<List<DuaProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: DuaProgress): Long

    @Update
    suspend fun update(item: DuaProgress)

    @Delete
    suspend fun delete(item: DuaProgress)
}

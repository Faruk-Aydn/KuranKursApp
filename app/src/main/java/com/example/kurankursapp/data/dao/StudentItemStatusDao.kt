package com.example.kurankursapp.data.dao

import androidx.room.*
import com.example.kurankursapp.data.entity.StudentItemStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentItemStatusDao {
    @Query("SELECT * FROM student_item_status WHERE studentId = :studentId")
    fun getByStudent(studentId: Long): Flow<List<StudentItemStatus>>

    @Query("SELECT * FROM student_item_status WHERE studentId = :studentId AND itemId = :itemId LIMIT 1")
    suspend fun find(studentId: Long, itemId: Long): StudentItemStatus?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: StudentItemStatus): Long

    @Update
    suspend fun update(item: StudentItemStatus)

    @Delete
    suspend fun delete(item: StudentItemStatus)
}

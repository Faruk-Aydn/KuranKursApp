package com.example.kurankursapp.data.dao

import androidx.room.*
import com.example.kurankursapp.data.entity.Attendance
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance WHERE studentId = :studentId ORDER BY date DESC")
    fun getByStudent(studentId: Long): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance ORDER BY date DESC")
    fun getAll(): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance WHERE studentId = :studentId AND date BETWEEN :dayStart AND :dayEnd LIMIT 1")
    suspend fun findByStudentOnDay(studentId: Long, dayStart: Long, dayEnd: Long): Attendance?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: Attendance): Long

    @Update
    suspend fun update(item: Attendance)

    @Delete
    suspend fun delete(item: Attendance)
}

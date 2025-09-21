package com.example.kurankursapp.data.repository

import com.example.kurankursapp.data.dao.AttendanceDao
import com.example.kurankursapp.data.entity.Attendance
import kotlinx.coroutines.flow.Flow

class AttendanceRepository(private val dao: AttendanceDao) {
    fun list(studentId: Long): Flow<List<Attendance>> = dao.getByStudent(studentId)
    fun all(): Flow<List<Attendance>> = dao.getAll()
    suspend fun add(item: Attendance) = dao.insert(item)
    suspend fun update(item: Attendance) = dao.update(item)
    suspend fun delete(item: Attendance) = dao.delete(item)
}

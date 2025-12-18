package com.example.kurankursapp.data.repository

import com.example.kurankursapp.data.dao.AttendanceDao
import com.example.kurankursapp.data.entity.Attendance
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class AttendanceRepository(private val dao: AttendanceDao) {
    fun list(studentId: Long): Flow<List<Attendance>> = dao.getByStudent(studentId)
    fun all(): Flow<List<Attendance>> = dao.getAll()
    suspend fun add(item: Attendance) {
        // Aynı gün içinde tek kayıt tutalım: gün başlangıcı ve bitişini hesapla
        val cal = Calendar.getInstance().apply { timeInMillis = item.date; set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }
        val dayStart = cal.timeInMillis
        val dayEnd = dayStart + 24L * 60 * 60 * 1000 - 1
        val existing = dao.findByStudentOnDay(item.studentId, dayStart, dayEnd)
        if (existing != null) {
            val updated = existing.copy(present = item.present, date = dayStart)
            dao.update(updated)
        } else {
            val normalized = item.copy(date = dayStart)
            dao.insert(normalized)
        }
    }
    suspend fun update(item: Attendance) {
        dao.update(item)
    }
    suspend fun delete(item: Attendance) = dao.delete(item)
}

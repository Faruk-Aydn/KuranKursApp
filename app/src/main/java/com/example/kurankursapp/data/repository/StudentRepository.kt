package com.example.kurankursapp.data.repository

import com.example.kurankursapp.data.dao.StudentDao
import com.example.kurankursapp.data.entity.Student
import kotlinx.coroutines.flow.Flow
import com.example.kurankursapp.data.remote.FirestoreSyncService

class StudentRepository(private val dao: StudentDao) {
    fun getStudents(): Flow<List<Student>> = dao.getAll()
    suspend fun getById(id: Long): Student? = dao.getById(id)
    suspend fun add(student: Student): Long {
        val id = dao.insert(student)
        FirestoreSyncService.pushStudent(student.copy(id = id))
        return id
    }
    suspend fun update(student: Student) {
        dao.update(student)
        FirestoreSyncService.pushStudent(student)
    }
    suspend fun delete(student: Student) = dao.delete(student)
}

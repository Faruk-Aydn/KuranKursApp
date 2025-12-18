package com.example.kurankursapp.data.repository

import com.example.kurankursapp.data.dao.StudentDao
import com.example.kurankursapp.data.entity.Student
import kotlinx.coroutines.flow.Flow

class StudentRepository(private val dao: StudentDao) {
    fun getStudents(): Flow<List<Student>> = dao.getAll()
    suspend fun getById(id: Long): Student? = dao.getById(id)
    suspend fun add(student: Student): Long {
        return dao.insert(student)
    }
    suspend fun update(student: Student) {
        dao.update(student)
    }
    suspend fun delete(student: Student) {
        dao.delete(student)
    }
}

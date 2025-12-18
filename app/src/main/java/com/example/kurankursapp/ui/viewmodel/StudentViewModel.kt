package com.example.kurankursapp.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kurankursapp.data.entity.Student
import com.example.kurankursapp.data.repository.StudentRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudentViewModel(app: Application, private val repo: StudentRepository) : AndroidViewModel(app) {
    val students: StateFlow<List<Student>> = repo.getStudents()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun addStudent(name: String, clazz: String, contactInfo: String?, parentPhone: String, photoBase64: String? = null, tcKimlikNo: String? = null) {
        viewModelScope.launch {
            repo.add(Student(name = name, clazz = clazz, contactInfo = contactInfo, parentPhone = parentPhone, photoBase64 = photoBase64, tcKimlikNo = tcKimlikNo))
        }
    }

    fun updateStudent(student: Student) {
        viewModelScope.launch { repo.update(student) }
    }

    fun deleteStudent(student: Student) {
        viewModelScope.launch { repo.delete(student) }
    }
}

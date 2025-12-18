package com.example.kurankursapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kurankursapp.data.repository.AttendanceRepository
import com.example.kurankursapp.data.repository.DocumentRepository
import com.example.kurankursapp.data.repository.StudentRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

class DashboardViewModel(
    private val studentRepo: StudentRepository,
    private val docRepo: DocumentRepository,
    private val attendanceRepo: AttendanceRepository
) : ViewModel() {

    val studentCount: StateFlow<Int> = studentRepo.getStudents()
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val documentCount: StateFlow<Int> = docRepo.userAdded()
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    
    // Basitçe tüm yoklamaları çekip bugüne ait olanları bellekte filtreliyoruz.
    // Veri büyüdükçe Repository'de gün bazlı query olması daha doğru olur ama şimdilik çevrimdışı/küçük veri için bu yeterli.
    val todayAttendanceCount: StateFlow<Int> = attendanceRepo.all()
        .map { list ->
            val now = Calendar.getInstance()
            val startOfDay = now.apply { 
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0) 
                set(Calendar.SECOND, 0) 
                set(Calendar.MILLISECOND, 0) 
            }.timeInMillis
            val endOfDay = startOfDay + 24 * 60 * 60 * 1000

            list.count { it.date in startOfDay until endOfDay && it.present }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)
}

class DashboardViewModelFactory(
    private val studentRepo: StudentRepository,
    private val docRepo: DocumentRepository,
    private val attendanceRepo: AttendanceRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(studentRepo, docRepo, attendanceRepo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

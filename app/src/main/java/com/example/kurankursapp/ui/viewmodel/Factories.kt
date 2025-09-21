package com.example.kurankursapp.ui.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.kurankursapp.data.repository.AuthRepository
import com.example.kurankursapp.data.repository.AttendanceRepository
import com.example.kurankursapp.data.repository.ProgressRepository
import com.example.kurankursapp.data.repository.StudentRepository

class AuthViewModelFactory(
    private val app: Application,
    private val repo: AuthRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(app, repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class StudentViewModelFactory(
    private val app: Application,
    private val repo: StudentRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StudentViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StudentViewModel(app, repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class TrackerViewModelFactory(
    private val app: Application,
    private val progressRepo: ProgressRepository,
    private val attendanceRepo: AttendanceRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TrackerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TrackerViewModel(app, progressRepo, attendanceRepo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

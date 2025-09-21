package com.example.kurankursapp.di

import android.content.Context
import com.example.kurankursapp.data.AppDatabase
import com.example.kurankursapp.data.repository.AuthRepository
import com.example.kurankursapp.data.repository.AttendanceRepository
import com.example.kurankursapp.data.repository.ProgressRepository
import com.example.kurankursapp.data.repository.StudentRepository

object ServiceLocator {
    fun provideDatabase(context: Context) = AppDatabase.getInstance(context)
    fun provideAuthRepository(context: Context) = AuthRepository()

    fun provideStudentRepository(context: Context): StudentRepository {
        val db = provideDatabase(context)
        return StudentRepository(db.studentDao())
    }

    fun provideProgressRepository(context: Context): ProgressRepository {
        val db = provideDatabase(context)
        return ProgressRepository(db.duaProgressDao(), db.juzProgressDao(), db.readingProgressDao())
    }

    fun provideAttendanceRepository(context: Context): AttendanceRepository {
        val db = provideDatabase(context)
        return AttendanceRepository(db.attendanceDao())
    }
}

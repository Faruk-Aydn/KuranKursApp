package com.example.kurankursapp.di

import android.content.Context
import com.example.kurankursapp.data.AppDatabase
import com.example.kurankursapp.data.repository.AttendanceRepository
import com.example.kurankursapp.data.repository.ProgressRepository
import com.example.kurankursapp.data.repository.StudentRepository
import com.example.kurankursapp.data.repository.DocumentRepository

object ServiceLocator {
    private var database: AppDatabase? = null
    
    @Synchronized
    fun provideDatabase(context: Context): AppDatabase {
        return database ?: synchronized(this) {
            database ?: AppDatabase.getInstance(context).also { database = it }
        }
    }

    @Synchronized
    fun provideDocumentRepository(context: Context): DocumentRepository {
        val db = provideDatabase(context)
        return DocumentRepository(db.documentDao(), db.documentFolderDao())
    }

    @Synchronized
    fun provideStudentRepository(context: Context): StudentRepository {
        val db = provideDatabase(context)
        return StudentRepository(db.studentDao())
    }

    @Synchronized
    fun provideProgressRepository(context: Context): ProgressRepository {
        val db = provideDatabase(context)
        return ProgressRepository(
            db.duaProgressDao(),
            db.juzProgressDao(),
            db.readingProgressDao(),
            db.customCategoryDao(),
            db.customItemDao(),
            db.studentItemStatusDao()
        )
    }

    @Synchronized
    fun provideAttendanceRepository(context: Context): AttendanceRepository {
        val db = provideDatabase(context)
        return AttendanceRepository(db.attendanceDao())
    }
}

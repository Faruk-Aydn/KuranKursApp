package com.example.kurankursapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.kurankursapp.data.dao.*
import com.example.kurankursapp.data.entity.*

@Database(
    entities = [
        Student::class,
        DuaProgress::class,
        JuzProgress::class,
        ReadingProgress::class,
        Attendance::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studentDao(): StudentDao
    abstract fun duaProgressDao(): DuaProgressDao
    abstract fun juzProgressDao(): JuzProgressDao
    abstract fun readingProgressDao(): ReadingProgressDao
    abstract fun attendanceDao(): AttendanceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kuran_kurs_app.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
    }
}

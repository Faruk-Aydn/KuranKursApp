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
        Attendance::class,
        CustomCategory::class,
        CustomItem::class,
        StudentItemStatus::class,
        Document::class,
        DocumentFolder::class
    ],
    version = 7,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studentDao(): StudentDao
    abstract fun duaProgressDao(): DuaProgressDao
    abstract fun juzProgressDao(): JuzProgressDao
    abstract fun readingProgressDao(): ReadingProgressDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun customCategoryDao(): CustomCategoryDao
    abstract fun customItemDao(): CustomItemDao
    abstract fun studentItemStatusDao(): StudentItemStatusDao
    abstract fun documentDao(): DocumentDao
    abstract fun documentFolderDao(): DocumentFolderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kuran_kurs_offline.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}

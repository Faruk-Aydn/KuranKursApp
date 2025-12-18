package com.example.kurankursapp.data

import android.content.Context
import android.util.Base64
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.kurankursapp.data.dao.*
import com.example.kurankursapp.data.entity.*
import com.example.kurankursapp.data.security.DbPassphraseProvider
import net.sqlcipher.database.SupportFactory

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
                val appContext = context.applicationContext
                val dbName = "kuran_kurs_offline.db"

                val passphraseB64 = DbPassphraseProvider.getOrCreatePassphraseString(appContext)
                val passphraseBytes = Base64.decode(passphraseB64, Base64.NO_WRAP)
                val factory = SupportFactory(passphraseBytes)

                fun buildDb(): AppDatabase {
                    return Room.databaseBuilder(
                        appContext,
                        AppDatabase::class.java,
                        dbName
                    )
                        .openHelperFactory(factory)
                        .fallbackToDestructiveMigration()
                        .build()
                }

                val instance = try {
                    buildDb().also { it.openHelper.writableDatabase }
                } catch (_: Throwable) {
                    appContext.deleteDatabase(dbName)
                    buildDb().also { it.openHelper.writableDatabase }
                }

                INSTANCE = instance
                instance
            }
        }
    }
}

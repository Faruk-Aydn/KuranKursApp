package com.example.kurankursapp.data.repository

import com.example.kurankursapp.data.dao.DuaProgressDao
import com.example.kurankursapp.data.dao.JuzProgressDao
import com.example.kurankursapp.data.dao.ReadingProgressDao
import com.example.kurankursapp.data.entity.DuaProgress
import com.example.kurankursapp.data.entity.JuzProgress
import com.example.kurankursapp.data.entity.ReadingProgress
import kotlinx.coroutines.flow.Flow

class ProgressRepository(
    private val duaDao: DuaProgressDao,
    private val juzDao: JuzProgressDao,
    private val readingDao: ReadingProgressDao
) {
    // Dua
    fun duas(studentId: Long): Flow<List<DuaProgress>> = duaDao.getByStudent(studentId)
    suspend fun addDua(item: DuaProgress) = duaDao.insert(item)
    suspend fun updateDua(item: DuaProgress) = duaDao.update(item)
    suspend fun deleteDua(item: DuaProgress) = duaDao.delete(item)

    // Juz
    fun juzList(studentId: Long): Flow<List<JuzProgress>> = juzDao.getByStudent(studentId)
    suspend fun addJuz(item: JuzProgress) = juzDao.insert(item)
    suspend fun updateJuz(item: JuzProgress) = juzDao.update(item)
    suspend fun deleteJuz(item: JuzProgress) = juzDao.delete(item)

    // Reading
    fun readings(studentId: Long): Flow<List<ReadingProgress>> = readingDao.getByStudent(studentId)
    suspend fun addReading(item: ReadingProgress) = readingDao.insert(item)
    suspend fun updateReading(item: ReadingProgress) = readingDao.update(item)
    suspend fun deleteReading(item: ReadingProgress) = readingDao.delete(item)
}

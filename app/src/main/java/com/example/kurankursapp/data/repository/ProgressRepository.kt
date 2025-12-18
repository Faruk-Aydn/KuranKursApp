package com.example.kurankursapp.data.repository

import com.example.kurankursapp.data.dao.DuaProgressDao
import com.example.kurankursapp.data.dao.JuzProgressDao
import com.example.kurankursapp.data.dao.ReadingProgressDao
import com.example.kurankursapp.data.dao.CustomCategoryDao
import com.example.kurankursapp.data.dao.CustomItemDao
import com.example.kurankursapp.data.dao.StudentItemStatusDao
import com.example.kurankursapp.data.entity.DuaProgress
import com.example.kurankursapp.data.entity.JuzProgress
import com.example.kurankursapp.data.entity.ReadingProgress
import com.example.kurankursapp.data.entity.CustomCategory
import com.example.kurankursapp.data.entity.CustomItem
import com.example.kurankursapp.data.entity.StudentItemStatus
import kotlinx.coroutines.flow.Flow

class ProgressRepository(
    private val duaDao: DuaProgressDao,
    private val juzDao: JuzProgressDao,
    private val readingDao: ReadingProgressDao,
    private val customCategoryDao: CustomCategoryDao,
    private val customItemDao: CustomItemDao,
    private val studentItemStatusDao: StudentItemStatusDao
) {
    // Dua
    fun duas(studentId: Long): Flow<List<DuaProgress>> = duaDao.getByStudent(studentId)
    suspend fun addDua(item: DuaProgress) {
        duaDao.insert(item)
    }
    suspend fun updateDua(item: DuaProgress) {
        duaDao.update(item)
    }
    suspend fun deleteDua(item: DuaProgress) = duaDao.delete(item)

    suspend fun deleteAllDuasByStudent(studentId: Long) {
        duaDao.deleteAllByStudent(studentId)
    }

    suspend fun seedDuasIfEmpty(studentId: Long, names: List<String>) {
        if (duaDao.countByStudent(studentId) == 0) {
            val items = names.map { name -> DuaProgress(studentId = studentId, duaName = name) }
            duaDao.insertAll(items)
        }
    }

    // Juz
    fun juzList(studentId: Long): Flow<List<JuzProgress>> = juzDao.getByStudent(studentId)
    suspend fun addJuz(item: JuzProgress) {
        juzDao.insert(item)
    }
    suspend fun updateJuz(item: JuzProgress) {
        juzDao.update(item)
    }
    suspend fun deleteJuz(item: JuzProgress) = juzDao.delete(item)

    // Reading
    fun readings(studentId: Long): Flow<List<ReadingProgress>> = readingDao.getByStudent(studentId)
    suspend fun addReading(item: ReadingProgress) {
        readingDao.insert(item)
    }
    suspend fun updateReading(item: ReadingProgress) {
        readingDao.update(item)
    }
    suspend fun deleteReading(item: ReadingProgress) = readingDao.delete(item)

    // Custom Categories & Items (global)
    fun categories(): Flow<List<CustomCategory>> = customCategoryDao.getAll()
    fun allItems(): Flow<List<CustomItem>> = customItemDao.getAll()
    suspend fun addCategory(name: String) {
        customCategoryDao.insert(CustomCategory(name = name))
    }
    suspend fun updateCategory(item: CustomCategory) = customCategoryDao.update(item)
    suspend fun deleteCategory(item: CustomCategory) {
        // items cascade by FK when category deleted
        customCategoryDao.delete(item)
    }

    fun itemsByCategory(categoryId: Long): Flow<List<CustomItem>> = customItemDao.getByCategory(categoryId)
    suspend fun addItem(categoryId: Long, title: String, sortOrder: Int = 0) {
        customItemDao.insert(CustomItem(categoryId = categoryId, title = title, sortOrder = sortOrder))
    }

    suspend fun addGlobalItem(title: String, sortOrder: Int = 0) {
        val defaultName = "Genel Kazanımlar"
        val existing = customCategoryDao.findByName(defaultName)
        val category = if (existing != null) {
            existing
        } else {
            val id = customCategoryDao.insert(CustomCategory(name = defaultName))
            CustomCategory(id = id, name = defaultName)
        }
        customItemDao.insert(CustomItem(categoryId = category.id, title = title, sortOrder = sortOrder))
    }
    suspend fun updateItem(item: CustomItem) = customItemDao.update(item)
    suspend fun deleteItem(item: CustomItem) = customItemDao.delete(item)

    // Student-specific completion status
    fun studentStatuses(studentId: Long): Flow<List<StudentItemStatus>> = studentItemStatusDao.getByStudent(studentId)
    suspend fun setItemCompleted(studentId: Long, itemId: Long, completed: Boolean) {
        val current = studentItemStatusDao.find(studentId, itemId)
        if (current != null) {
            if (current.completed != completed) studentItemStatusDao.update(current.copy(completed = completed))
        } else {
            if (completed) studentItemStatusDao.upsert(StudentItemStatus(studentId = studentId, itemId = itemId, completed = true))
        }
    }
}

package com.example.kurankursapp.data.dao

import androidx.room.*
import com.example.kurankursapp.data.entity.CustomItem
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomItemDao {
    @Query("SELECT * FROM custom_item ORDER BY categoryId ASC, sortOrder ASC, id ASC")
    fun getAll(): Flow<List<CustomItem>>

    @Query("SELECT * FROM custom_item WHERE categoryId = :categoryId ORDER BY sortOrder ASC, id ASC")
    fun getByCategory(categoryId: Long): Flow<List<CustomItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CustomItem): Long

    @Update
    suspend fun update(item: CustomItem)

    @Delete
    suspend fun delete(item: CustomItem)

    @Query("DELETE FROM custom_item WHERE categoryId = :categoryId")
    suspend fun deleteByCategory(categoryId: Long)
}

package com.example.kurankursapp.data.dao

import androidx.room.*
import com.example.kurankursapp.data.entity.CustomCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomCategoryDao {
    @Query("SELECT * FROM custom_category ORDER BY name ASC")
    fun getAll(): Flow<List<CustomCategory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CustomCategory): Long

    @Update
    suspend fun update(item: CustomCategory)

    @Delete
    suspend fun delete(item: CustomCategory)

    @Query("SELECT * FROM custom_category WHERE name = :name LIMIT 1")
    suspend fun findByName(name: String): CustomCategory?
}

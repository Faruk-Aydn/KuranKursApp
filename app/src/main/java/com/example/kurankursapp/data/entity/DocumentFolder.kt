package com.example.kurankursapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "document_folders")
data class DocumentFolder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val createdAt: Long = System.currentTimeMillis()
)

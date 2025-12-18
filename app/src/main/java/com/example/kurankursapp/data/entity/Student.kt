package com.example.kurankursapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val clazz: String, // sınıf bilgisi
    val contactInfo: String?,
    val parentPhone: String,
    val photoBase64: String? = null,
    val tcKimlikNo: String? = null
)

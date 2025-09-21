package com.example.kurankursapp.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "dua_progress",
    foreignKeys = [
        ForeignKey(
            entity = Student::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("studentId")]
)
data class DuaProgress(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val duaName: String,
    val learned: Boolean = false,
    val repeatCount: Int = 0
)

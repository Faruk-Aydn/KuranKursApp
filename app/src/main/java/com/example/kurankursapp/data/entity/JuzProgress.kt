package com.example.kurankursapp.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "juz_progress",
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
data class JuzProgress(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val juzNumber: Int, // 1..30
    val completed: Boolean = false,
    val notes: String? = null
)

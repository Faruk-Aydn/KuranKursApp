package com.example.kurankursapp.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "student_item_status",
    foreignKeys = [
        ForeignKey(
            entity = Student::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CustomItem::class,
            parentColumns = ["id"],
            childColumns = ["itemId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("studentId"), Index("itemId"), Index(value = ["studentId", "itemId"], unique = true)]
)
data class StudentItemStatus(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val itemId: Long,
    val completed: Boolean = false
)

package com.ec.fieldops.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(tableName = "checklistItem",
    foreignKeys = [
        ForeignKey(entity = Task::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE) // o task silindiğinde burayi da silmemizi sagliyo.
    ])
data class ChecklistItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long=0,
    val taskId: Long,
    val text: String,
    val isDone: Boolean,
    val createdAt: Long
)

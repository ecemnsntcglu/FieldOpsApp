package com.ec.fieldops.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "checklistItem")
data class ChecklistItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long,
    val taskId: Long, //bunu fk yapcakmısız ?
    val text: String,
    val isDone: Boolean,
    val createdAt: Long
)

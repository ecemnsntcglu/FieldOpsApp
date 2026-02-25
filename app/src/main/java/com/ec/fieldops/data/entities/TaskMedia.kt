package com.ec.fieldops.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(tableName = "taskMedia",
    foreignKeys = [
        ForeignKey(
            entity = Task::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
    )
data class TaskMedia(
    @PrimaryKey(autoGenerate = true)
    val id:Long=0,
    val taskId:Long,
    val uri:String,
    val createdAt: Long
)
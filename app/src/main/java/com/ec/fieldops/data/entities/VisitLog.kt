package com.ec.fieldops.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.ec.fieldops.data.enums.VisitType

@Entity("visitlog",
    foreignKeys = [
        ForeignKey(
            entity = Task::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ])
data class VisitLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long=0,
    val taskId: Long,
    val type: VisitType,
    val lat: Double,
    val lng:Double,
    val timestamp: Long

)
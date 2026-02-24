package com.ec.fieldops.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ec.fieldops.data.enums.VisitType

@Entity("visit log")
data class VisitLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long,
    val taskId: Long,
    val type: VisitType,
    val lat: Double,
    val lng:Double,
    val timestamp: Long

)
package com.ec.fieldops.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ec.fieldops.data.enums.Priority
import com.ec.fieldops.data.enums.TaskStatus

@Entity(tableName="tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id : Long=0,
    val title: String,
    val description: String?,
    val status: TaskStatus,
    val priority: Priority,
    val dueAt: Long?, // bitis
    val locationLat: Double? = null,
    val locationLng: Double? = null,
    val createdAt: Long?=null, //olusturma zamani
    val updatedAt: Long?=null //son guncelleme tarihi
)
package com.ec.fieldops.data

import com.ec.fieldops.data.entities.Task


//ekranin ayni anda sadece tek bir durumda olmasini saglamak icin sealed
sealed class TaskState {
    object Loading : TaskState() //cikti yok sadece durum -> object
    data class Success(val tasks: List<Task>) : TaskState()
    data class Error(val message: String) : TaskState()

}
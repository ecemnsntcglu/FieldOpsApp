package com.ec.fieldops.data.enums

import com.ec.fieldops.data.entities.Task
import kotlinx.coroutines.flow.Flow

//ekranin ayni anda sadece tek bir durumda olmasini saglamak icin sealed
sealed class TaskState {
    object Loading : TaskState() //cikti yok sadece durum -> object
    data class Success(val tasks: List<Task>) : TaskState()
    data class Error(val message: String) : TaskState()
    data class SuccessDetail(val task: Task) : TaskState()

}
package com.ec.fieldops.data.enums

import com.ec.fieldops.data.entities.Task
import kotlinx.coroutines.flow.Flow

//ekranin ayni anda sadece tek bir durumda olmasini saglamak icin sealed
sealed class TaskState {
    object Loading : TaskState()
    data class Success(
        val tasks: List<Task> = emptyList(),
        val doneTaskCount: Int = 0,
        val processingTaskCount: Int = 0,
        val totalTaskCount: Int = 0
    ) : TaskState()
    data class SuccessDetail(val task: Task) : TaskState()
    data class Error(val message: String) : TaskState()
}
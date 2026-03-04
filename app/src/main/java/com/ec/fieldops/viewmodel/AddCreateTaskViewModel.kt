package com.ec.fieldops.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ec.fieldops.data.entities.Task
import com.ec.fieldops.data.enums.Priority
import com.ec.fieldops.data.enums.TaskState
import com.ec.fieldops.data.enums.TaskStatus
import com.ec.fieldops.repository.FopsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class AddCreateTaskViewModel @Inject constructor(
    private val repository: FopsRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val taskId: Long? = savedStateHandle.get<String>("taskId")?.toLongOrNull()
    private val _uiState = MutableStateFlow<TaskState>(TaskState.Loading)
    val uiState = _uiState.asStateFlow()

    // Form State'leri
    var title by mutableStateOf("")
    var description by mutableStateOf("")
    var priority by mutableStateOf(Priority.MEDIUM)
    var dueAt by mutableStateOf<Long?>(null)

    init {
        if (taskId != null) {
            loadExistingTask(taskId) // edit mode
        } else {
            _uiState.value = TaskState.Success() // create mod
        }
    }

    private fun loadExistingTask(id: Long) {
        viewModelScope.launch {
            repository.getTaskById(id).collect { task ->
                if (task != null) {
                    title = task.title
                    description = task.description ?: ""
                    priority = task.priority
                    dueAt = task.dueAt
                    _uiState.value = TaskState.Success()
                } else {
                    _uiState.value = TaskState.Success()
                }
            }
        }
    }

    fun saveTask(onSuccess: () -> Unit) {
        if (title.isBlank()) return

        viewModelScope.launch {
            val task = Task(
                id = taskId ?: 0L,
                title = title,
                description = description,
                priority = priority,
                status = TaskStatus.TODO,
                dueAt = dueAt
            )

            if (taskId == null) repository.insertTask(task) else repository.updateTasks(task)
            onSuccess() //bitince ekrani kapat
        }
    }

    fun deleteTask(onSuccess: () -> Unit) {
        taskId?.let { id ->
            viewModelScope.launch {
                val task = Task(
                    id = id,
                    title = title,
                    priority = priority,
                    status = TaskStatus.TODO,
                    description = description,
                    dueAt = dueAt
                )
                repository.deleteTask(task)
                onSuccess()
            }
        }
    }

}
package com.ec.fieldops.viewmodel

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ec.fieldops.data.entities.ChecklistItem
import com.ec.fieldops.data.enums.TaskState
import com.ec.fieldops.repository.FopsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskDetailViewModel @Inject constructor(
    private val repository: FopsRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {



    private val taskId: Long = checkNotNull(savedStateHandle["taskId"])
    private val _uiState = MutableStateFlow<TaskState>(TaskState.Loading)
    val uiState = _uiState.asStateFlow()

    private val _checklistItems = MutableStateFlow<List<ChecklistItem>>(emptyList())
    val checklistItems = _checklistItems.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            // gorev detayını çekiyoruz
            repository.getTaskById(taskId).collect { task ->
                if (task != null) {
                    _uiState.value = TaskState.SuccessDetail(task)
                }
            }
        }
        viewModelScope.launch {
            // checklist maddelerini çekiyoruz
            repository.getCheckListItems(taskId).collect { items ->
                _checklistItems.value = items
            }
        }
    }

    fun addChecklistItem(text: String) {
        viewModelScope.launch {
            val newItem = ChecklistItem(
                taskId = taskId,
                text = text,
                isDone = false,
                createdAt = System.currentTimeMillis()
            )
            repository.insertItem(newItem)
        }
    }

    fun toggleChecklistItem(item: ChecklistItem) {
        viewModelScope.launch {
            repository.updateItem(item.copy(isDone = !item.isDone))
        }
    }

    fun deleteChecklistItem(item: ChecklistItem) {
        viewModelScope.launch {
            repository.deleteItem(item)
        }
    }

    fun allCheck() {
        viewModelScope.launch {
            val updatedList = _checklistItems.value.map { it.copy(isDone = true) }
            updatedList.forEach { item ->
                repository.updateItem(item)
            }
        }
    }

    fun clearCheck() {
        viewModelScope.launch {
            val uncheckedList = _checklistItems.value.map { it.copy(isDone = false) }
            _checklistItems.value = uncheckedList
            repository.updateItems(uncheckedList)
        }
    }


}
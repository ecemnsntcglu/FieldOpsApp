package com.ec.fieldops.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ec.fieldops.data.entities.Task
import com.ec.fieldops.data.enums.TaskState
import com.ec.fieldops.repository.FopsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.count
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class ReportViewModel @Inject constructor(
    private val repository : FopsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<TaskState>(TaskState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        getTaskAnalysis()
    }

    private fun getTaskAnalysis() {
        viewModelScope.launch {
            try {
                val doneCount = repository.getDoneTasksCount()
                val processingCount = repository.getProcessingTasksCount()

                _uiState.value = TaskState.Success(
                    doneTaskCount = doneCount,
                    processingTaskCount = processingCount,
                    totalTaskCount = doneCount + processingCount
                )
            } catch (e: Exception) {
                _uiState.value = TaskState.Error(e.message ?: "Bilinmeyen hata")
            }
        }
    }
}
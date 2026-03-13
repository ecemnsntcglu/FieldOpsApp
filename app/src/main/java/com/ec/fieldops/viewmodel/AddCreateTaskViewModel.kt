package com.ec.fieldops.viewmodel

import android.content.Context
import android.net.Uri
import android.os.Looper
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ec.fieldops.data.entities.Task
import com.ec.fieldops.data.entities.TaskMedia // 💡 Eklendi
import com.ec.fieldops.data.enums.Priority
import com.ec.fieldops.data.enums.TaskState
import com.ec.fieldops.data.enums.TaskStatus
import com.ec.fieldops.repository.FopsRepository
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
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

    var selectedImageUri by mutableStateOf<Uri?>(null)
    var tempCameraUri by mutableStateOf<Uri?>(null)

    val taskId: Long? = savedStateHandle.get<String>("taskId")?.toLongOrNull()

    private val _uiState = MutableStateFlow<TaskState>(TaskState.Loading)
    val uiState = _uiState.asStateFlow()

    // form state
    var title by mutableStateOf("")
    var description by mutableStateOf("")
    var priority by mutableStateOf(Priority.MEDIUM)
    var dueAt by mutableStateOf<Long?>(null)

    init {

        if (taskId != null) {
            loadExistingTask(taskId)
        } else {
            _uiState.value = TaskState.Success()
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

                }

                _uiState.value = TaskState.Success()
            }
        }
    }

    fun saveTask(onSuccess: () -> Unit) {

        if (title.isBlank()) return

        viewModelScope.launch {

            try {

                val isEditMode = taskId != null && taskId > 0
                // 💡 Değişkeni parantez dışına aldık ki altta kullanabilelim
                var savedTaskId: Long = 0L

                val taskToSave = Task(
                    id = if (isEditMode) taskId!! else 0L,
                    title = title.trim(),
                    description = description.trim(),
                    priority = priority,
                    status = TaskStatus.TODO,
                    dueAt = dueAt,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )

                if (isEditMode) {
                    repository.updateTasks(taskToSave)
                    savedTaskId = taskId!!
                } else {
                    // 💡 insertTask Long döndürdüğü için kaydedilen ID'yi alıyoruz
                    savedTaskId = repository.insertTask(taskToSave)
                }

                // 💡 FOTOĞRAF KAYDETME: Seçilen fotoğrafı TaskMedia tablosuna yazıyoruz
                selectedImageUri?.let { uri ->
                    val media = TaskMedia(
                        taskId = savedTaskId,
                        uri = uri.toString(),
                        createdAt = System.currentTimeMillis()
                    )
                    repository.insertMedia(media)
                }

                onSuccess()

            } catch (e: Exception) {
                e.printStackTrace()
            }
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

    fun prepareCameraUri(context: Context) {

        val storageDir =
            context.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES)

        val tmpFile = java.io.File.createTempFile(
            "FIELD_OPS_${System.currentTimeMillis()}",
            ".jpg",
            storageDir
        )

        tempCameraUri =
            androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                tmpFile
            )
    }
}
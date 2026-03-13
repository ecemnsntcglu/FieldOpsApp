package com.ec.fieldops.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ec.fieldops.data.entities.ChecklistItem
import com.ec.fieldops.data.entities.Task
import com.ec.fieldops.data.entities.TaskMedia
import com.ec.fieldops.data.entities.VisitLog
import com.ec.fieldops.data.enums.TaskState
import com.ec.fieldops.data.enums.TaskStatus
import com.ec.fieldops.data.enums.VisitType
import com.ec.fieldops.repository.FopsRepository
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority // 🛰️ Doğru import
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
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

    private val _visitLogs = MutableStateFlow<List<VisitLog>>(emptyList())
    val visitLogs = _visitLogs.asStateFlow()
    private val _taskMedia = MutableStateFlow<List<TaskMedia>>(emptyList())
    val taskMedia: StateFlow<List<TaskMedia>> = _taskMedia.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.getTaskById(taskId).collect { task ->
                if (task != null) {
                    _uiState.value = TaskState.SuccessDetail(task)
                }
            }
        }
        viewModelScope.launch {
            repository.getCheckListItems(taskId).collect { items ->
                _checklistItems.value = items
            }
        }
        viewModelScope.launch {
            repository.getLogsByTaskId(taskId).collect { logs ->
                _visitLogs.value = logs
            }
        }
        viewModelScope.launch {
            repository.getTaskMedia(taskId).collect { mediaList ->
                _taskMedia.value = mediaList
            }
        }
    }

        // gpsle konum
        @SuppressLint("MissingPermission")
        fun getCurrentLocation(context: Context, onLocationReceived: (Double, Double) -> Unit) {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            Log.d("GPS_LOG", "Cihazdan taze konum isteniyor...")

            // yuksek hassasiyet
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null
            ).addOnSuccessListener { location ->
                if (location != null) {
                    Log.d(
                        "GPS_LOG",
                        "Konum Başarıyla Alındı: ${location.latitude}, ${location.longitude}"
                    )
                    onLocationReceived(location.latitude, location.longitude)
                } else {
                    Log.w("GPS_LOG", "Konum taze gelmedi, son bilinen veriye bakılıyor...")
                    fusedLocationClient.lastLocation.addOnSuccessListener { lastLoc ->
                        lastLoc?.let {
                            onLocationReceived(it.latitude, it.longitude)
                        } ?: Log.e("GPS_LOG", "Hata: Emülatör hiçbir konum verisi döndürmedi!")
                    }
                }
            }.addOnFailureListener { e ->
                Log.e("GPS_LOG", "GPS Hatası: ${e.message}")
            }
        }

        // checkin checkout
        fun performVisitAction(task: Task, lat: Double, lng: Double) {
            viewModelScope.launch {
                val currentTime = System.currentTimeMillis()
                val lastLog = repository.getLastLogForTask(task.id)


                val visitType = if (lastLog == null || lastLog.type == VisitType.CHECKOUT) {
                    VisitType.CHECKIN
                } else {
                    VisitType.CHECKOUT
                }

                val newLog = VisitLog(
                    taskId = task.id,
                    type = visitType,
                    lat = lat,
                    lng = lng,
                    timestamp = currentTime
                )

                repository.insertLog(newLog)

                // checkinse devam outsa done
                val newStatus =
                    if (visitType == VisitType.CHECKIN) TaskStatus.IN_PROGRESS else TaskStatus.DONE
                repository.updateTasks(task.copy(status = newStatus, updatedAt = currentTime))
                Log.d("ACTION_LOG", "Görev durumu güncellendi: $newStatus")
            }
        }

        //CL funct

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
                repository.updateItems(updatedList)
            }
        }

        fun clearCheck() {
            viewModelScope.launch {
                val uncheckedList = _checklistItems.value.map { it.copy(isDone = false) } //listeyi kopyaladik
                repository.updateItems(uncheckedList)
            }
        }

    fun deleteMedia(media: TaskMedia) {
        viewModelScope.launch {
            repository.deleteMedia(media)
        }
    }
    }

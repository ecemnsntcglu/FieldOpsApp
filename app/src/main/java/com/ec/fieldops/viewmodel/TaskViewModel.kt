package com.ec.fieldops.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ec.fieldops.data.enums.TaskState
import com.ec.fieldops.data.entities.Task
import com.ec.fieldops.data.enums.Priority
import com.ec.fieldops.data.enums.TaskStatus
import com.ec.fieldops.repository.FopsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject


@HiltViewModel
class TaskViewModel @Inject constructor(
    private val repository: FopsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<TaskState>(TaskState.Loading)
    val uiState: StateFlow<TaskState> = _uiState.asStateFlow()

    init {
        seedDatabase()
        getTasks()
    }

    private fun seedDatabase() {
        viewModelScope.launch {
            val currentTasks = repository.getAllTasks().first()
            if (currentTasks.isEmpty()) {
                mockTasks.forEach { task ->
                    repository.insertTask(task)
                }
            }

            repository.getAllTasks().collect { tasks ->
                _uiState.value = TaskState.Success(
                    tasks = tasks,
                    doneTaskCount = tasks.count { it.status == TaskStatus.DONE },
                    processingTaskCount = tasks.count { it.status != TaskStatus.DONE },
                    totalTaskCount = tasks.size
                )
            }
        }
    }


    fun getTasks()
    {
        viewModelScope.launch {
            _uiState.value = TaskState.Loading
            try{
                repository.getAllTasks().collect{
                    _uiState.value = TaskState.Success(it)
                }

            } catch (e: Exception)
            {
                _uiState.value = TaskState.Error(e.message ?: "Beklenmedik bir hata oluştu.")
            }


        }
    }

    fun getTaskForToday()
    {
        viewModelScope.launch {
            _uiState.value = TaskState.Loading
            val calendar = Calendar.getInstance()

            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            val start = calendar.timeInMillis

            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            val end = calendar.timeInMillis
            repository.getTaskForToday(start, end).collect { _uiState.value = TaskState.Success(it) }
        }
    }

    fun getDoneTask()
    {
        viewModelScope.launch {
            _uiState.value = TaskState.Loading
            repository.getDoneTasks().collect { _uiState.value = TaskState.Success(it) }
        }
    }

    fun getProcessingTasks()
    {
        viewModelScope.launch {
            _uiState.value= TaskState.Loading
            val endOfToday = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
            }.timeInMillis
            repository.getProcessingTasks(endOfToday).collect { _uiState.value = TaskState.Success(it) }

        }
    }

    fun updateTask(task: Task) = viewModelScope.launch {
        repository.updateTasks(task)
    }

    fun deleteTask(task: Task) = viewModelScope.launch {
        repository.deleteTask(task)
    }

    fun searchTasks(query:String)
    {
        viewModelScope.launch {
            if(query.isEmpty())
            {
                getTasks()

            }
            else
            {
                repository.searchTasks(query).collect {
                    _uiState.value = TaskState.Success(it)

                }
            }
        }
    }

    fun getTasksForPriority(isDesc : Boolean)
    {
        viewModelScope.launch {
            _uiState.value = TaskState.Loading
            val flow = if (isDesc)
            {
                repository.getAllTasksSortedByPriorityDesc()
            }

            else
            {
                repository.getAllTasksSortedByPriority()

            }
            flow.collect{
                _uiState.value = TaskState.Success(it)
            }

        }
    }
    fun toggleTaskStatus(task: Task) {
        val newStatus = if (task.status == TaskStatus.DONE) TaskStatus.IN_PROGRESS else TaskStatus.DONE
        viewModelScope.launch {
            repository.updateTasks(task.copy(status = newStatus))
            getTasks()
        }
    }



}


val mockTasks = listOf(
    Task(
        title = "Asansör Periyodik Bakımı",
        description = "A Blok 3 numaralı asansörün halat kontrolü yapılacak.",
        priority = Priority.HIGH,
        dueAt = System.currentTimeMillis(),
        status = TaskStatus.TODO
    ),
    Task(
        title = "Jeneratör Yağ Değişimi",
        description = "Ana bina jeneratörü için 10W-40 yağ değişimi.",
        priority = Priority.MEDIUM,
        dueAt = System.currentTimeMillis() + 86400000,
        status = TaskStatus.TODO
    ),
    Task(
        title = "İnternet Arızası - Kafe",
        description = "Zemin kat kafeterya Wi-Fi sinyal sorunu kontrol edilecek.",
        priority = Priority.HIGH,
        dueAt = System.currentTimeMillis() - 3600000,
        status = TaskStatus.DONE
    ),
    Task(
        title = "Bahçe Aydınlatma Onarımı",
        description = "Kuzey bahçesindeki 4 adet LED projektör değişimi.",
        priority = Priority.L0W,
        dueAt = System.currentTimeMillis() + (86400000 * 2),
        status = TaskStatus.TODO
    ),
    Task(
        title = "Güvenlik Kameraları Kontrolü",
        description = "Otopark girişindeki kameraların açıları düzeltilecek.",
        priority = Priority.MEDIUM,
        dueAt = System.currentTimeMillis() + 7200000,
        status = TaskStatus.IN_PROGRESS
    ),
    Task(
        title = "Klima Filtre Temizliği",
        description = "Toplantı odası klimalarının sezonluk bakımı.",
        priority = Priority.L0W,
        dueAt = System.currentTimeMillis() - 86400000,
        status = TaskStatus.DONE
    ),
    Task(
        title = "Yangın Tüpü Dolumu",
        description = "Tüm katlardaki tüplerin son kullanma tarihi kontrolü.",
        priority = Priority.HIGH,
        dueAt = System.currentTimeMillis() + (86400000 * 5),
        status = TaskStatus.TODO
    ),
    Task(
        title = "Personel Giriş Kartları",
        description = "Yeni stajyerler için NFC kartların tanımlanması.",
        priority = Priority.MEDIUM,
        dueAt = System.currentTimeMillis() + 10000,
        status = TaskStatus.TODO
    ),
    Task(
        title = "Su Deposu Temizliği",
        description = "B2 katındaki ana depo klor seviyesi ölçümü.",
        priority = Priority.HIGH,
        dueAt = System.currentTimeMillis() + 3600000,
        status = TaskStatus.IN_PROGRESS
    ),
    Task(
        title = "Ofis Mobilya Montajı",
        description = "3. kat yeni çalışma masalarının kurulumu.",
        priority = Priority.L0W,
        dueAt = System.currentTimeMillis() + (86400000 * 3),
        status = TaskStatus.TODO
    )
)
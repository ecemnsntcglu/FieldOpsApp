package com.ec.fieldops.repository

import com.ec.fieldops.data.entities.ChecklistItem
import com.ec.fieldops.data.entities.Task
import com.ec.fieldops.data.entities.TaskMedia
import com.ec.fieldops.data.entities.VisitLog
import com.ec.fieldops.data.enums.Priority
import kotlinx.coroutines.flow.Flow

//repoda sorgusuz fonkları cektik.
interface FopsRepository {

    //taskDao icin
    fun getAllTasks() : Flow<List<Task>>
    fun getTaskById(taskId: Long) : Flow<Task?>
    fun getAllTasksSortedByPriority(): Flow<List<Task>>
    fun getAllTasksSortedByPriorityDesc(): Flow<List<Task>>
    fun getTasksByPriority(priority: Priority) : Flow<List<Task>>
    fun searchTasks(query: String): Flow<List<Task>>
    fun getTaskForToday(start: Long, end: Long): Flow<List<Task>>
    fun getDoneTasks():Flow<List<Task>>
    fun getProcessingTasks(endOfDay: Long?): Flow<List<Task>>

    //taskmediaDao icin
    fun getTaskMedia(taskId:Long) : Flow<List<TaskMedia>>

    //visitlogDao icin
    fun getLogsByTaskId(taskId:Long) : Flow<List<VisitLog>>

    //checklistDao icin
    fun getCheckListItems(taskId:Long) : Flow<List<ChecklistItem>>

    suspend fun deleteTask(task: Task)
    suspend fun clearAllTasks()
    suspend fun insertTask(task: Task) : Long
    suspend fun updateTasks(task: Task)
    suspend fun deleteMedia(media: TaskMedia)
    suspend fun insertMedia(media: TaskMedia)
    suspend fun insertLog(log: VisitLog)
    suspend fun getLastLogForTask(taskId: Long): VisitLog?
    suspend fun deleteItem(item: ChecklistItem)
    suspend fun insertItem(item: ChecklistItem)
    suspend fun updateItem(item: ChecklistItem)
    suspend fun getDoneTasksCount(): Int
    suspend fun getProcessingTasksCount(): Int

    suspend fun updateItems(items: List<ChecklistItem>)
    suspend fun deleteChecklistByTaskId(taskId: Long)


}






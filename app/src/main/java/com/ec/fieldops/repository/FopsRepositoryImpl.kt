package com.ec.fieldops.repository

import com.ec.fieldops.data.dao.ChecklistDAO
import com.ec.fieldops.data.dao.TaskDAO
import com.ec.fieldops.data.dao.TaskMediaDAO
import com.ec.fieldops.data.dao.VisitLogDAO
import com.ec.fieldops.data.entities.ChecklistItem
import com.ec.fieldops.data.entities.Task
import com.ec.fieldops.data.entities.TaskMedia
import com.ec.fieldops.data.entities.VisitLog
import com.ec.fieldops.data.enums.Priority
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

//burda repoyu implement ediyoruz.
class FopsRepositoryImpl @Inject constructor
    (private val taskDao: TaskDAO,
     private val checklistItemDao: ChecklistDAO,
     private val taskMediaDao: TaskMediaDAO,
     private val visitLogDao: VisitLogDAO

)  : FopsRepository{
    override fun getAllTasks(): Flow<List<Task>> {
        return taskDao.getAllTasks()
    }

    override fun getTaskById(taskId: Long): Flow<Task?> {
        return taskDao.getTaskById(taskId)
    }

    override fun getAllTasksSortedByPriority(): Flow<List<Task>> {
        return taskDao.getAllTasksSortedByPriority()
    }

    override fun getAllTasksSortedByPriorityDesc(): Flow<List<Task>> {
        return taskDao.getAllTasksSortedByPriorityDesc()
    }

    override fun getTasksByPriority(priority: Priority): Flow<List<Task>> {
        return taskDao.getTasksByPriority(priority)
    }

    override fun searchTasks(query: String): Flow<List<Task>> {
        return taskDao.searchTasks(query)
    }

    override fun getTaskForToday(
        start: Long,
        end: Long
    ): Flow<List<Task>> {
        return taskDao.getTaskForToday(start,end)

    }

    override fun getDoneTasks(): Flow<List<Task>> {
        return taskDao.getDoneTasks()
    }

    override fun getProcessingTasks(endOfDay: Long?): Flow<List<Task>> {
        return taskDao.getProcessingTasks(endOfDay)
    }

    override fun getTaskMedia(taskId: Long): Flow<List<TaskMedia>> {
        return taskMediaDao.getTaskMedia(taskId)
    }

    override fun getLogsByTaskId(taskId: Long): Flow<List<VisitLog>> {
        return visitLogDao.getLogsByTaskId(taskId)
    }

    override fun getCheckListItems(taskId: Long): Flow<List<ChecklistItem>> {
        return checklistItemDao.getCheckListItems(taskId)

    }

    override suspend fun deleteTask(task: Task) {
        taskDao.deleteTask(task)

    }

    override suspend fun clearAllTasks() {

        taskMediaDao.clearAllMedia()
        visitLogDao.clearAllVisits()
        taskDao.clearAllTasks()

    }

    override suspend fun insertTask(task: Task) : Long{
        return taskDao.insertTask(task)
    }

    override suspend fun updateTasks(task: Task) {
        taskDao.updateTasks(task)
    }

    override suspend fun deleteMedia(media: TaskMedia) {
        taskMediaDao.deleteMedia(media)
    }

    override suspend fun insertMedia(media: TaskMedia) {
       taskMediaDao.insertMedia(media)
    }

    override suspend fun insertLog(log: VisitLog) {
        visitLogDao.insertLog(log)
    }

    override suspend fun getLastLogForTask(taskId: Long): VisitLog? {
        return visitLogDao.getLastLogForTask(taskId)
    }

    override suspend fun deleteItem(item: ChecklistItem) {
        checklistItemDao.deleteItem(item)
    }

    override suspend fun insertItem(item: ChecklistItem) {
        checklistItemDao.insertItem(item)
    }

    override suspend fun updateItem(item: ChecklistItem) {
        checklistItemDao.updateItem(item)
    }

    override suspend fun getDoneTasksCount(): Int {
        return taskDao.getDoneTasksCount()
    }

    override suspend fun getProcessingTasksCount(): Int {
        return taskDao.getProcessingTasksCount()
    }

    override suspend fun updateItems(items: List<ChecklistItem>) {
        checklistItemDao.updateItems(items)
    }

    override suspend fun deleteChecklistByTaskId(taskId: Long) {
        checklistItemDao.clearItems(taskId)
    }




}
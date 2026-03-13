package com.ec.fieldops.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ec.fieldops.data.entities.Task
import com.ec.fieldops.data.enums.Priority
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDAO
{

    @Query("SELECT * FROM tasks WHERE priority = :priority")
    fun getTasksByPriority(priority: Priority): Flow<List<Task>>

    @Query("SELECT * FROM tasks")
    fun getAllTasks() : Flow<List<Task>>


    @Query(""" SELECT * FROM tasks ORDER BY
        CASE priority
        WHEN 'LOW' THEN 1
        WHEN 'MEDIUM' THEN 2
        WHEN 'HIGH' THEN 3
        ELSE 4 
        END ASC""")
    fun getAllTasksSortedByPriority() : Flow<List<Task>>

    @Query("""SELECT * FROM tasks ORDER BY
        CASE priority
        WHEN 'HIGH' THEN 1
        WHEN 'MEDIUM' THEN 2
        WHEN 'LOW' THEN 3
        ELSE 4 END ASC""")
    fun getAllTasksSortedByPriorityDesc() : Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%'")
    fun searchTasks(query : String) : Flow<List<Task>>

    @Delete
    suspend fun deleteTask(task: Task)

    @Query("DELETE FROM tasks")
    suspend fun clearAllTasks()
    @Insert(onConflict = OnConflictStrategy.REPLACE) //eğer sadece titleı değiştircekse, ayni idyi vermeyi sağliyo
    suspend fun insertTask(task:Task): Long

    @Update
    suspend fun updateTasks(task: Task)



    //bugun,yaklasan,tamamlanan sekmeleri icin sorgular
    @Query("SELECT * FROM tasks WHERE dueAt BETWEEN :start AND :end AND status!='DONE' ORDER BY priority DESC")
    fun getTaskForToday(start:Long,end:Long) : Flow<List<Task>> //bugunun gorevleri

    @Query("SELECT * FROM tasks WHERE status='DONE' ORDER BY priority DESC")
    fun getDoneTasks() : Flow<List<Task>> //tamamlanan gorevler

    @Query("SELECT * FROM tasks WHERE dueAt > :endOfDay AND status!='DONE'")
    fun getProcessingTasks(endOfDay: Long?) : Flow<List<Task>> //yaklasan gorevler

    @Query("SELECT * FROM tasks WHERE id = :id")
    fun getTaskById(id: Long): Flow<Task?>

    @Query("SELECT COUNT(*) FROM Tasks WHERE status = 'DONE'")
    suspend fun getDoneTasksCount(): Int

    @Query("SELECT COUNT(*) FROM Tasks WHERE status != 'DONE'")
    suspend fun getProcessingTasksCount(): Int


}
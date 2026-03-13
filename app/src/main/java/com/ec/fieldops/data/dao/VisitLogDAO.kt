package com.ec.fieldops.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.ec.fieldops.data.entities.VisitLog
import kotlinx.coroutines.flow.Flow

//idk
@Dao
interface VisitLogDAO {

    @Query("SELECT * FROM visitlog WHERE taskId = :taskId ORDER BY timestamp ASC")
    fun getLogsByTaskId(taskId: Long): Flow<List<VisitLog>>

    @Insert
    suspend fun insertLog(log: VisitLog)

    @Query("SELECT * FROM visitlog WHERE taskId = :taskId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastLogForTask(taskId: Long): VisitLog?

    @Query("DELETE FROM visitlog")
    suspend fun clearAllVisits()
}

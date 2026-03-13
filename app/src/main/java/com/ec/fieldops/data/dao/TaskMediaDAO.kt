package com.ec.fieldops.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ec.fieldops.data.entities.TaskMedia
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskMediaDAO {

    @Query("SELECT * FROM taskMedia WHERE taskId=:taskId")
    fun getTaskMedia(taskId:Long) : Flow<List<TaskMedia>>

    @Delete
    suspend fun deleteMedia(media: TaskMedia)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(media: TaskMedia)

    @Query("DELETE FROM taskMedia")
    suspend fun clearAllMedia()
}
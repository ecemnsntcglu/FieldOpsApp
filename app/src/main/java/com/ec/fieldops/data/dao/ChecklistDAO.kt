package com.ec.fieldops.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ec.fieldops.data.entities.ChecklistItem
import kotlinx.coroutines.flow.Flow


@Dao
interface ChecklistDAO {

     @Query("SELECT * FROM checklistItem WHERE taskId =:taskId ORDER BY createdAt ASC")
     fun getCheckListItems(taskId:Long) : Flow<List<ChecklistItem>>

     @Delete
     suspend fun deleteItem(item: ChecklistItem)

     @Insert(onConflict = OnConflictStrategy.REPLACE)
     suspend fun insertItem(item: ChecklistItem)

     @Update
     suspend fun updateItem(item : ChecklistItem)

     @Query("DELETE FROM checklistItem WHERE taskId = :taskId")
     suspend fun clearItems(taskId: Long)

     @Update
     suspend fun updateItems(items: List<ChecklistItem>)


}
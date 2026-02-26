package com.ec.fieldops.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ec.fieldops.data.converters.Converters
import com.ec.fieldops.data.dao.ChecklistDAO
import com.ec.fieldops.data.dao.TaskDAO
import com.ec.fieldops.data.dao.TaskMediaDAO
import com.ec.fieldops.data.dao.VisitLogDAO
import com.ec.fieldops.data.entities.ChecklistItem
import com.ec.fieldops.data.entities.Task
import com.ec.fieldops.data.entities.TaskMedia
import com.ec.fieldops.data.entities.VisitLog


@Database(entities = [Task::class , ChecklistItem::class, TaskMedia::class, VisitLog::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class FopsDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDAO

    abstract fun checklistItemDao() : ChecklistDAO

    abstract fun taskMediaDao() : TaskMediaDAO

    abstract fun visitLogDao() : VisitLogDAO
}

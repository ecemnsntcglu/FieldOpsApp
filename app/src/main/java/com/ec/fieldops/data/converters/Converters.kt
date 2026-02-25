package com.ec.fieldops.data.converters

import androidx.room.TypeConverter
import com.ec.fieldops.data.enums.Priority
import com.ec.fieldops.data.enums.TaskStatus
import com.ec.fieldops.data.enums.VisitType

class Converters {
    @TypeConverter
    //vtye kaydederken
    fun fromStatus(status: TaskStatus): String = status.name

    //vtden okurken
    @TypeConverter
    fun toStatus(value: String): TaskStatus = TaskStatus.valueOf(value)

    @TypeConverter
    fun fromPriority(priority: Priority): String = priority.name

    @TypeConverter
    fun toPriority(value: String): Priority = Priority.valueOf(value)

    @TypeConverter
    fun fromVisitType(type: VisitType): String = type.name

    @TypeConverter
    fun toVisitType(value: String): VisitType = VisitType.valueOf(value)
}
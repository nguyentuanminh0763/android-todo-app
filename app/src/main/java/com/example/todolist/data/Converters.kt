package com.example.todolist.data

import androidx.room.TypeConverter
import com.example.todolist.model.Priority
import java.time.LocalDate

class Converters {
    @TypeConverter fun toPriority(v: String?): Priority? = v?.let { Priority.valueOf(it) }
    @TypeConverter fun fromPriority(p: Priority?): String? = p?.name
    @TypeConverter fun toDate(v: String?): LocalDate? = v?.let { LocalDate.parse(it) }
    @TypeConverter fun fromDate(d: LocalDate?): String? = d?.toString()
}

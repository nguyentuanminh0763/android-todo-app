package com.example.todolist.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.todolist.model.Priority
import java.time.LocalDate

@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val text: String,
    val description: String = "",
    val done: Boolean = false,
    val priority: Priority = Priority.MEDIUM,
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val createdAt: Long = System.currentTimeMillis()
)


package com.example.todolist.model

import java.util.UUID

data class TodoItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val done: Boolean = false,
    val createdAt: Long = System.currentTimeMillis() // phục vụ sắp xếp
)

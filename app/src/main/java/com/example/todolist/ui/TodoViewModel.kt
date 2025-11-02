package com.example.todolist.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.*
import com.example.todolist.model.Priority
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class TodoViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = TodoRepository(AppDatabase.get(app))
    val items = repo.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun add(text: String, desc: String, prio: Priority, start: LocalDate?, end: LocalDate?) =
        viewModelScope.launch {
            repo.add(TodoEntity(text = text, description = desc, priority = prio, startDate = start, endDate = end))
        }

    fun update(e: TodoEntity) = viewModelScope.launch { repo.update(e) }
    fun delete(e: TodoEntity) = viewModelScope.launch { repo.delete(e) }
    fun toggleDone(e: TodoEntity) = viewModelScope.launch { repo.setDone(e.id, !e.done) }
}

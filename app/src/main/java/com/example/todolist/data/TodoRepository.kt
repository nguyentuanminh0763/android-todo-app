package com.example.todolist.data

class TodoRepository(private val db: AppDatabase) {
    private val dao = db.todoDao()
    fun observeAll() = dao.observeAll()
    suspend fun add(i: TodoEntity) = dao.insert(i)
    suspend fun update(i: TodoEntity) = dao.update(i)
    suspend fun delete(i: TodoEntity) = dao.delete(i)
    suspend fun setDone(id: Long, done: Boolean) = dao.setDone(id, done)
}

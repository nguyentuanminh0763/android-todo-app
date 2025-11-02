package com.example.todolist.data

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.todolist.model.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

@Database(entities = [TodoEntity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun todoDao(): TodoDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                val db = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "todos.db"
                ).addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // prepopulate demo data
                        CoroutineScope(Dispatchers.IO).launch {
                            get(context).todoDao().apply {
                                insert(TodoEntity(text = "Hoc", description = "Hoc hoc hoch", priority = Priority.HIGH, startDate = LocalDate.now(), endDate = LocalDate.now().plusDays(2)))
                                insert(TodoEntity(text = "Di choi", description = "ddddddddi", priority = Priority.HIGH, startDate = LocalDate.now(), endDate = LocalDate.now().plusDays(2)))
                                insert(TodoEntity(text = "Hoc tieng anh", description = "Part 1 2 3", priority = Priority.HIGH, startDate = LocalDate.now(), endDate = LocalDate.now().plusDays(2)))

                            }
                        }
                    }
                }).build()
                INSTANCE = db
                db
            }
    }
}

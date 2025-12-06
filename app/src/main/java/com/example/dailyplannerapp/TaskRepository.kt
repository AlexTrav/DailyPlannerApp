package com.example.dailyplannerapp

import android.content.ContentValues
import android.content.Context

class TaskRepository(context: Context) {

    private val db = TaskDatabaseHelper(context).writableDatabase

    fun add(task: Task) {
        val values = ContentValues().apply {
            put("title", task.title)
            put("description", task.description)
            put("status", if (task.status) 1 else 0)
            put("created_at", task.createdAt)
            put("updated_at", task.updatedAt)
        }
        db.insert("tasks", null, values)
    }

    fun update(task: Task) {
        val values = ContentValues().apply {
            put("title", task.title)
            put("description", task.description)
            put("status", if (task.status) 1 else 0)
            put("updated_at", System.currentTimeMillis())
        }

        db.update("tasks", values, "id=?", arrayOf(task.id.toString()))
    }

    fun delete(id: Int) {
        db.delete("tasks", "id=?", arrayOf(id.toString()))
    }

    fun getAll(): List<Task> {
        val list = mutableListOf<Task>()

        val cursor = db.rawQuery("SELECT * FROM tasks ORDER BY created_at DESC", null)

        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Task(
                        id = cursor.getInt(0),
                        title = cursor.getString(1),
                        description = cursor.getString(2),
                        status = cursor.getInt(3) == 1,
                        createdAt = cursor.getLong(4),
                        updatedAt = cursor.getLong(5)
                    )
                )
            } while (cursor.moveToNext())
        }

        cursor.close()
        return list
    }

    fun getActiveTasks(): List<Task> =
        getAll().filter { !it.status }

    fun getCompletedTasks(): List<Task> =
        getAll().filter { it.status }
}

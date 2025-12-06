package com.example.dailyplannerapp

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.dailyplannerapp.databinding.ActivityAddTaskBinding

class AddTaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddTaskBinding
    private lateinit var repository: TaskRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAddTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = TaskRepository(this)

        binding.btnSaveTask.setOnClickListener {
            saveTask()
        }
    }

    private fun saveTask() {
        val title = binding.etTaskName.text.toString().trim()
        val desc = binding.etTaskDescription.text.toString().trim()

        if (title.isEmpty()) {
            showInfoDialog("Введите название задачи")
            return
        }

        val task = Task(
            id = 0,
            title = title,
            description = desc,
            status = false,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )

        repository.add(task)

        showSavedDialog()
    }

    private fun showSavedDialog() {
        val dialog = AlertDialog.Builder(this)
            .setTitle("Готово")
            .setMessage("Задача сохранена")
            .setCancelable(false)
            .create()

        dialog.show()

        // Закрываем через 1 секунду и возвращаемся на главный экран
        Handler(Looper.getMainLooper()).postDelayed({
            dialog.dismiss()
            setResult(RESULT_OK)
            finish()
        }, 100)
    }

    private fun showInfoDialog(message: String) {
        AlertDialog.Builder(this)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
}

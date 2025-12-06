package com.example.dailyplannerapp

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.dailyplannerapp.databinding.ActivityEditTaskBinding

class EditTaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditTaskBinding
    private lateinit var repository: TaskRepository
    private var task: Task? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEditTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = TaskRepository(this)

        val taskId = intent.getIntExtra("task_id", -1)
        task = repository.getAll().find { it.id == taskId }

        if (task == null) {
            setResult(RESULT_OK)
            finish()
            return
        }

        fillFields()
        setupSaveButton()
    }

    private fun fillFields() {
        binding.etEditName.setText(task!!.title)
        binding.etEditDescription.setText(task!!.description)
    }

    private fun setupSaveButton() {
        binding.btnSaveChanges.setOnClickListener {

            val newTitle = binding.etEditName.text.toString().trim()
            val newDesc = binding.etEditDescription.text.toString().trim()

            if (newTitle.isEmpty()) {
                Toast.makeText(this, getString(R.string.edit_task_error_empty), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val updated = task!!.copy(
                title = newTitle,
                description = newDesc,
                updatedAt = System.currentTimeMillis()
            )

            repository.update(updated)
            setResult(RESULT_OK)

            Handler(Looper.getMainLooper()).post { finish() }
        }
    }
}

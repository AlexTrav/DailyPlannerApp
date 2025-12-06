@file:Suppress("DEPRECATION")

package com.example.dailyplannerapp

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.dailyplannerapp.databinding.ActivityTaskDetailsBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TaskDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTaskDetailsBinding
    private lateinit var repository: TaskRepository
    private var task: Task? = null

    private val MAX_LINES = 6

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTaskDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = TaskRepository(this)

        val taskId = intent.getIntExtra("task_id", -1)
        task = repository.getAll().find { it.id == taskId }

        if (task == null) {
            setResult(RESULT_OK)
            finish()
            return
        }

        showTaskData()
        setupDescriptionExpander()
        setupCompleteButton()

        binding.btnEditTask.setOnClickListener {
            val intent = Intent(this, EditTaskActivity::class.java)
            intent.putExtra("task_id", task!!.id)
            startActivityForResult(intent, 1001)
        }

        binding.btnDeleteTask.setOnClickListener {
            repository.delete(task!!.id)
            setResult(RESULT_OK)
            Handler(Looper.getMainLooper()).post { finish() }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun showTaskData() {
        val t = task ?: return

        binding.tvDetailTitle.text = t.title
        binding.tvDetailDescription.text = t.description

        val dateText = SimpleDateFormat("dd MMMM yyyy HH:mm", Locale("ru"))
            .format(Date(t.createdAt))

        binding.tvDetailDate.text =
            getString(R.string.task_created_prefix, dateText)
    }

    private fun setupDescriptionExpander() {
        val t = task ?: return

        val isLong = binding.tvDetailDescription.text.length > 120 ||
                binding.tvDetailDescription.text.count { it == '\n' } > 3

        binding.tvMore.visibility = if (isLong) android.view.View.VISIBLE else android.view.View.GONE

        if (t.isExpanded) {
            binding.tvDetailDescription.maxLines = Integer.MAX_VALUE
            binding.tvMore.text = getString(R.string.task_less)
        } else {
            binding.tvDetailDescription.maxLines = MAX_LINES
            binding.tvMore.text = getString(R.string.task_more)
        }

        binding.tvMore.setOnClickListener {
            t.isExpanded = !t.isExpanded

            if (t.isExpanded) {
                binding.tvDetailDescription.maxLines = Integer.MAX_VALUE
                binding.tvMore.text = getString(R.string.task_less)
            } else {
                binding.tvDetailDescription.maxLines = MAX_LINES
                binding.tvMore.text = getString(R.string.task_more)
            }
        }
    }

    private fun setupCompleteButton() {
        val t = task ?: return

        if (t.status) {
            binding.btnCompleteTask.text = getString(R.string.task_activate)
            binding.btnCompleteTask.setIconResource(R.drawable.ic_return)
            binding.btnCompleteTask.setBackgroundColor(0xFF7B68EE.toInt())
        } else {
            binding.btnCompleteTask.text = getString(R.string.task_complete)
            binding.btnCompleteTask.setIconResource(R.drawable.ic_check)
            binding.btnCompleteTask.setBackgroundColor(0xFF4CAF50.toInt())
        }

        binding.btnCompleteTask.setOnClickListener {
            val updated = t.copy(
                status = !t.status,
                updatedAt = System.currentTimeMillis()
            )

            repository.update(updated)
            task = updated

            setResult(RESULT_OK)
            finish()
        }
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 1001 && resultCode == RESULT_OK) {

            task = repository.getAll().find { it.id == task!!.id }

            showTaskData()
            setupDescriptionExpander()
            setupCompleteButton()
        }
    }
}

package com.example.dailyplannerapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dailyplannerapp.databinding.ActivityMainBinding
import com.google.android.material.tabs.TabLayout

@Suppress("DEPRECATION")
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var repository: TaskRepository
    private lateinit var adapter: TaskAdapter

    private var currentTab = 0
    private var searchQuery = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = TaskRepository(this)

        setupTabs()
        setupRecycler()
        setupListeners()
        setupSearch()
    }

    override fun onResume() {
        super.onResume()
        loadTasks()
        updateSubtitle()
    }

    // -------------------- SEARCH ------------------------
    private fun setupSearch() {
        binding.etSearch.doOnTextChanged { text, _, _, _ ->
            searchQuery = text?.toString() ?: ""
            binding.btnClearSearch.visibility =
                if (searchQuery.isEmpty()) View.GONE else View.VISIBLE

            loadTasks()
        }

        binding.btnClearSearch.setOnClickListener {
            binding.etSearch.setText("")
            searchQuery = ""
            loadTasks()
        }
    }

    // -------------------- TABS ---------------------------
    private fun setupTabs() {
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Активные"))
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Завершённые"))

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentTab = tab?.position ?: 0
                loadTasks()
                updateSubtitle()
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    // -------------------- RECYCLER ------------------------
    private fun setupRecycler() {
        adapter = TaskAdapter()
        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        binding.rvTasks.adapter = adapter

        adapter.onTaskClick = { task ->
            val intent = Intent(this, TaskDetailsActivity::class.java)
            intent.putExtra("task_id", task.id)
            startActivity(intent)
        }
    }

    // -------------------- LOAD TASKS ----------------------
    private fun loadTasks() {
        val tasks = when (currentTab) {
            0 -> repository.getActiveTasks()
            1 -> repository.getCompletedTasks()
            else -> repository.getActiveTasks()
        }

        val filtered = if (searchQuery.isNotEmpty()) {
            tasks.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                        it.description.contains(searchQuery, ignoreCase = true)
            }
        } else tasks

        val grouped = groupTasksByDate(filtered)
        adapter.setGroupedData(grouped)

        binding.tvEmpty.visibility =
            if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    // -------------------- SUBTITLE ------------------------
    private fun updateSubtitle() {
        binding.tvMainSubtitle.text = when (currentTab) {
            0 -> "Активные задачи"
            else -> "Завершённые задачи"
        }
    }

    // -------------------- GROUPING ------------------------
    private fun groupTasksByDate(tasks: List<Task>): LinkedHashMap<String, List<Task>> {
        val today = mutableListOf<Task>()
        val yesterday = mutableListOf<Task>()
        val earlier = mutableListOf<Task>()

        val now = System.currentTimeMillis()
        val day = 24 * 60 * 60 * 1000

        tasks.forEach { t ->
            val diff = now - t.createdAt
            when {
                diff < day -> today.add(t)
                diff < 2 * day -> yesterday.add(t)
                else -> earlier.add(t)
            }
        }

        return LinkedHashMap<String, List<Task>>().apply {
            if (today.isNotEmpty()) put("Сегодня", today)
            if (yesterday.isNotEmpty()) put("Вчера", yesterday)
            if (earlier.isNotEmpty()) put("Ранее", earlier)
        }
    }

    // -------------------- BUTTONS -------------------------
    private fun setupListeners() {
        binding.btnAddTask.setOnClickListener {
            startActivity(Intent(this, AddTaskActivity::class.java))
        }
    }
}

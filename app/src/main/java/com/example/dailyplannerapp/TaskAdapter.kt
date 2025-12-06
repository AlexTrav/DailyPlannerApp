package com.example.dailyplannerapp

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TaskAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_SECTION = 0
        private const val TYPE_TASK = 1
    }

    private val items = mutableListOf<Any>()

    var onTaskClick: ((Task) -> Unit)? = null

    @SuppressLint("NotifyDataSetChanged")
    fun setGroupedData(grouped: LinkedHashMap<String, List<Task>>) {
        items.clear()

        grouped.forEach { (sectionTitle, tasks) ->
            items.add(sectionTitle)  // Добавляем секцию
            items.addAll(tasks)      // Добавляем задачи
        }

        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return if (items[position] is String) TYPE_SECTION else TYPE_TASK
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_SECTION) {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_section, parent, false)
            SectionViewHolder(view)
        } else {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_task, parent, false)
            TaskViewHolder(view)
        }
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is SectionViewHolder) {
            holder.bind(items[position] as String)
        } else if (holder is TaskViewHolder) {
            holder.bind(items[position] as Task)
        }
    }

    // ---------------------------
    // СЕКЦИЯ (Сегодня / Вчера / Ранее)
    // ---------------------------
    inner class SectionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvSectionTitle: TextView = itemView.findViewById(R.id.tvSectionTitle)

        fun bind(title: String) {
            tvSectionTitle.text = title
        }
    }

    // ---------------------------
    // ЗАДАЧА
    // ---------------------------
    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val tvTitle: TextView = itemView.findViewById(R.id.tvTaskTitle)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvTaskDescription)
        private val tvMore: TextView = itemView.findViewById(R.id.tvMore)

        private val MAX_LINES = 3

        fun bind(task: Task) {
            tvTitle.text = task.title
            tvDescription.text = task.description

            val isLong = task.description.length > 120 || task.description.count { it == '\n' } > 2

            // Показываем "ещё" только если текст реально длинный
            tvMore.visibility = if (isLong) View.VISIBLE else View.GONE

            // Восстанавливаем правильное состояние для RecyclerView
            if (task.isExpanded == true) {
                tvDescription.maxLines = Integer.MAX_VALUE
                tvMore.text = itemView.context.getString(R.string.task_less)
            } else {
                tvDescription.maxLines = MAX_LINES
                tvMore.text = itemView.context.getString(R.string.task_more)
            }

            // Кнопка "ещё/скрыть"
            tvMore.setOnClickListener {
                val expanded = !(task.isExpanded ?: false)
                task.isExpanded = expanded   // сохраняем состояние

                if (expanded) {
                    tvDescription.maxLines = Integer.MAX_VALUE
                    tvMore.text = itemView.context.getString(R.string.task_less)
                } else {
                    tvDescription.maxLines = MAX_LINES
                    tvMore.text = itemView.context.getString(R.string.task_more)
                }
            }

            // Клик по самой карточке
            itemView.setOnClickListener {
                onTaskClick?.invoke(task)
            }
        }
    }

}

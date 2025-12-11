package com.itoshikonurahman.post8_271

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.itoshikonurahman.post8_271.databinding.ItemTaskBinding

class TaskAdapter(
    private val tasks: List<Task>,
    private val onDeleteClick: (Task) -> Unit,
    private val onEditClick: (Task) -> Unit,
    private val onCheckChanged: (Task, Boolean) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        val context = holder.itemView.context

        holder.binding.apply {
            tvTitle.text = task.title
            tvDescription.text = task.description
            tvDate.text = task.date

            // Detach listener sebentar untuk hindari bug recycling
            cbTask.setOnCheckedChangeListener(null)
            cbTask.isChecked = task.isCompleted

            // Style Logic
            toggleStrikeThrough(tvTitle, tvDescription, task.isCompleted, context)

            // Listener
            cbTask.setOnCheckedChangeListener { _, isChecked ->
                toggleStrikeThrough(tvTitle, tvDescription, isChecked, context)
                onCheckChanged(task, isChecked)
            }

            btnDelete.setOnClickListener { onDeleteClick(task) }
            root.setOnClickListener { onEditClick(task) }
        }
    }

    private fun toggleStrikeThrough(tvTitle: TextView, tvDesc: TextView, isCompleted: Boolean, context: android.content.Context) {
        if (isCompleted) {
            tvTitle.paintFlags = tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            tvTitle.setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            tvDesc.alpha = 0.5f
        } else {
            tvTitle.paintFlags = tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            tvTitle.setTextColor(ContextCompat.getColor(context, R.color.primary_dark))
            tvDesc.alpha = 1.0f
        }
    }

    override fun getItemCount() = tasks.size
}
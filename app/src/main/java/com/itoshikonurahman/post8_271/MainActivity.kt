package com.itoshikonurahman.post8_271

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.itoshikonurahman.post8_271.databinding.ActivityMainBinding
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var dbRef: DatabaseReference
    private lateinit var taskList: MutableList<Task>
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbRef = FirebaseDatabase.getInstance().getReference("tasks")

        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        taskList = mutableListOf()

        adapter = TaskAdapter(taskList,
            onDeleteClick = { task ->
                deleteTask(task)
            },
            onEditClick = { task ->
                val dialog = TaskFormDialog(this, dbRef, task)
                dialog.show()
            },
            onCheckChanged = { task, isChecked ->
                task.id?.let { id ->
                    dbRef.child(id).child("completed").setValue(isChecked)
                }
            }
        )
        binding.rvTasks.adapter = adapter

        binding.fabAdd.setOnClickListener {
            val dialog = TaskFormDialog(this, dbRef, null)
            dialog.show()
        }

        fetchData()
    }

    private fun fetchData() {
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                taskList.clear()
                if (snapshot.exists()) {
                    for (taskSnap in snapshot.children) {
                        val task = taskSnap.getValue(Task::class.java)
                        task?.let { taskList.add(it) }
                    }
                }

                // Logic Toggle Empty State
                if (taskList.isEmpty()) {
                    binding.rvTasks.visibility = View.GONE
                    binding.llEmptyState.visibility = View.VISIBLE
                } else {
                    binding.rvTasks.visibility = View.VISIBLE
                    binding.llEmptyState.visibility = View.GONE
                }

                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun deleteTask(task: Task) {
        task.id?.let {
            dbRef.child(it).removeValue()
                .addOnSuccessListener {
                    Toast.makeText(this, "Tugas dihapus", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
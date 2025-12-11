package com.itoshikonurahman.post8_271

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.itoshikonurahman.post8_271.databinding.DialogTaskBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TaskFormDialog(
    private val context: Context,
    private val dbRef: DatabaseReference,
    private val existingTask: Task? = null
) {

    fun show() {
        val binding = DialogTaskBinding.inflate(LayoutInflater.from(context))

        if (existingTask != null) {
            binding.tvDialogTitle.text = "Edit Tugas"
            binding.etTitle.setText(existingTask.title)
            binding.etDescription.setText(existingTask.description)
            binding.etDate.setText(existingTask.date)
        }

        binding.etDate.setOnClickListener {
            val calendar = Calendar.getInstance()

            val datePickerDialog = DatePickerDialog(
                context,
                { _, year, month, day ->
                    val selectedDate = Calendar.getInstance()
                    selectedDate.set(year, month, day)
                    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    binding.etDate.setText(dateFormat.format(selectedDate.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )

            // VALIDASI: Minimal tanggal hari ini
            datePickerDialog.datePicker.minDate = System.currentTimeMillis()
            datePickerDialog.show()
        }

        MaterialAlertDialogBuilder(context)
            .setView(binding.root)
            .setPositiveButton("Simpan") { _, _ ->
                val title = binding.etTitle.text.toString().trim()
                val desc = binding.etDescription.text.toString().trim()
                val date = binding.etDate.text.toString().trim()

                // VALIDASI: Judul & Tanggal tidak boleh kosong
                if (title.isEmpty() || date.isEmpty()) {
                    Toast.makeText(context, "Judul dan Tanggal tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                } else {
                    if (existingTask == null) {
                        saveData(title, desc, date)
                    } else {
                        updateData(existingTask.id!!, title, desc, date, existingTask.isCompleted)
                    }
                }
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun saveData(title: String, desc: String, date: String) {
        val key = dbRef.push().key
        val task = Task(key, title, desc, date, false)
        key?.let {
            dbRef.child(it).setValue(task)
                .addOnSuccessListener {
                    Toast.makeText(context, "Tugas berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun updateData(id: String, title: String, desc: String, date: String, isCompleted: Boolean) {
        val task = Task(id, title, desc, date, isCompleted)
        dbRef.child(id).setValue(task)
            .addOnSuccessListener {
                Toast.makeText(context, "Tugas diperbarui", Toast.LENGTH_SHORT).show()
            }
    }
}
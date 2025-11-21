package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CalendarView
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var db: TasksDB
    private lateinit var arrayAdapter: ArrayAdapter<Tasks>
    private var tasksList = ArrayList<Tasks>()

    private var selectedDate: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = TasksDB.getInstance(this)

        val etTaskName = findViewById<EditText>(R.id.et_task_name)
        val calendarView = findViewById<CalendarView>(R.id.calendar_view)
        val btnAdd = findViewById<Button>(R.id.btn_add)
        val btnFilter = findViewById<Button>(R.id.btn_filter)
        val btnShowAll = findViewById<Button>(R.id.btn_show_all)
        val listView = findViewById<ListView>(R.id.list_view_tasks)


        arrayAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, tasksList)
        listView.adapter = arrayAdapter

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        selectedDate = sdf.format(Date())

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val m = String.format("%02d", month + 1)
            val d = String.format("%02d", dayOfMonth)
            selectedDate = "$year-$m-$d"
        }

        btnAdd.setOnClickListener {
            val name = etTaskName.text.toString()
            if (name.isNotEmpty()) {
                val task = Tasks(taskName = name, createdDate = selectedDate)

                lifecycleScope.launch(Dispatchers.IO) {
                    db.tasksDao().insertTask(task)

                    withContext(Dispatchers.Main) {
                        Toast.makeText(applicationContext, "Task Added", Toast.LENGTH_SHORT).show()
                        etTaskName.text.clear()
                        loadAllTasks() // Refresh List
                    }
                }
            }
        }

        btnFilter.setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {
                val filtered = db.tasksDao().getTasksByDate(selectedDate)
                withContext(Dispatchers.Main) {
                    updateListView(filtered)
                    if (filtered.isEmpty()) {
                        Toast.makeText(applicationContext, "No tasks found", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        btnShowAll.setOnClickListener {
            loadAllTasks()
        }

        listView.setOnItemClickListener { _, _, position, _ ->
            val selectedTask = tasksList[position]
            shareTask(selectedTask)
        }

        loadAllTasks()
    }

    private fun loadAllTasks() {
        lifecycleScope.launch(Dispatchers.IO) {
            val allTasks = db.tasksDao().getAllTasks()
            withContext(Dispatchers.Main) {
                updateListView(allTasks)
            }
        }
    }

    private fun updateListView(newTasks: List<Tasks>) {
        tasksList.clear()
        tasksList.addAll(newTasks)
        arrayAdapter.notifyDataSetChanged()
    }

    private fun shareTask(task: Tasks) {
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, "Task: ${task.taskName} \nDate: ${task.createdDate}")
        startActivity(Intent.createChooser(intent, "Share via"))
    }
}
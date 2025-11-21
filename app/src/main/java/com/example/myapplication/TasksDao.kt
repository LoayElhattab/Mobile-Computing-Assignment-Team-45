package com.example.myapplication


import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface TasksDao {
    @Insert
    suspend fun insertTask(task: Tasks)

    @Query("SELECT * FROM tasks")
    suspend fun getAllTasks(): List<Tasks>

    @Query("SELECT * FROM tasks WHERE createdDate = :targetDate")
    suspend fun getTasksByDate(targetDate: String): List<Tasks>
}

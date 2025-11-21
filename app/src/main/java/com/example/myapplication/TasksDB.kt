package com.example.myapplication

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
@Database(entities = [Tasks::class], version = 1)
abstract class TasksDB : RoomDatabase() {
    abstract fun tasksDao(): TasksDao

    companion object {
        @Volatile
        private var INSTANCE: TasksDB? = null

        fun getInstance(context: Context): TasksDB {
            if (INSTANCE == null) {
                synchronized(this) {
                    INSTANCE = Room.databaseBuilder(
                        context.applicationContext,
                        TasksDB::class.java,
                        "tasks_db"
                    ).build()
                }
            }
            return INSTANCE!!
        }
    }
}
package com.example.myapplication

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Tasks(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val taskName: String,
    val createdDate: String

)
{
    override fun toString(): String {
        return "$taskName - $createdDate"
    }
}
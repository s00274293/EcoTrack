package com.example.androidassignmentapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "observations")
data class Observation(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val category: String,
    val notes: String,
    val photoPath: String = "",
    val lightLux: Float = 0f,
    val tiltAngle: Float = 0f,
    val timestamp: Long = System.currentTimeMillis()
)

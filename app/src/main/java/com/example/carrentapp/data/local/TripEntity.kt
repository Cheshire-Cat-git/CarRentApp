package com.example.carrentapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val carId: String,
    val carModel: String,
    val startedAt: Long,
    val finishedAt: Long,
    val cost: Double
)
package com.example.carrentapp.domain.model

data class Trip(
    val id: Long = 0,
    val carId: String,
    val carModel: String,
    val startedAt: Long,
    val finishedAt: Long,
    val cost: Double
)

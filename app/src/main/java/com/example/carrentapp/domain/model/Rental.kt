package com.example.carrentapp.domain.model

import kotlin.math.ceil
import kotlin.math.roundToLong

data class Rental(
    val carId: String,
    val carModel: String,
    val pricePerMinute: Double,
    val status: RentalStatus,
    val reservedAt: Long,
    val startedAt: Long?,
    val finishedAt: Long?
)

fun calculateCost(pricePerMinute: Double, startedAt: Long, finishedAt: Long): Double {
    val minutes = ceil((finishedAt - startedAt) / 60_000.0).coerceAtLeast(1.0)
    return (pricePerMinute * minutes * 100).roundToLong() / 100.0
}

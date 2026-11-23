package com.example.carrentapp.data.model

import com.example.carrentapp.data.local.TripEntity

fun Trip.toEntity() = TripEntity(
    id = id, carId = carId, carModel = carModel,
    startedAt = startedAt, finishedAt = finishedAt, cost = cost
)

fun TripEntity.toDomain() = Trip(
    id = id, carId = carId, carModel = carModel,
    startedAt = startedAt, finishedAt = finishedAt, cost = cost
)
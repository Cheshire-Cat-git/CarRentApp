package com.example.carrentapp.data.model

import com.example.carrentapp.data.local.TripEntity
import com.example.carrentapp.domain.model.Trip

fun TripEntity.toDomain(): Trip = Trip(
    id = id,
    carId = carId,
    carModel = carModel,
    startedAt = startedAt,
    finishedAt = finishedAt,
    cost = cost
)

fun Trip.toEntity(): TripEntity = TripEntity(
    id = id,
    carId = carId,
    carModel = carModel,
    startedAt = startedAt,
    finishedAt = finishedAt,
    cost = cost
)

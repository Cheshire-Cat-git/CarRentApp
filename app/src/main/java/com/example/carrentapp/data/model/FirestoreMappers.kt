package com.example.carrentapp.data.model

import com.example.carrentapp.data.local.TripEntity
import com.example.carrentapp.domain.model.Car
import com.google.firebase.firestore.DocumentSnapshot

fun DocumentSnapshot.toCar(): Car? {
    val model = getString("model") ?: return null
    val pricePerMinute = getDouble("pricePerMinute") ?: return null
    val lat = getDouble("lat") ?: return null
    val lng = getDouble("lng") ?: return null
    val isElectric = getBoolean("isElectric") ?: false
    val imageUrl = getString("imageUrl")

    return Car(
        id = id,
        model = model,
        pricePerMinute = pricePerMinute,
        lat = lat,
        lng = lng,
        isElectric = isElectric,
        imageUrl = imageUrl
    )
}

fun DocumentSnapshot.toTripEntity(userId: String): TripEntity? {
    val carId = getString("carId") ?: return null
    val carModel = getString("carModel").orEmpty()
    val startedAt = getLong("startedAt") ?: return null
    val finishedAt = getLong("finishedAt") ?: return null
    val cost = getDouble("cost") ?: 0.0

    return TripEntity(
        id = id,
        userId = userId,
        carId = carId,
        carModel = carModel,
        startedAt = startedAt,
        finishedAt = finishedAt,
        cost = cost
    )
}

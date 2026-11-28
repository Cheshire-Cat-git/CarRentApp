package com.example.carrentapp.domain.model

data class Car(
    val id: String,
    val model: String,
    val pricePerMinute: Double,
    val lat: Double,
    val lng: Double,
    val isElectric: Boolean,
    val imageUrl: String?
)

package com.example.carrentapp.data.model

data class Car(
    val id: String,
    val model: String,
    val pricePerMinute: Double,
    val lat: Double,
    val lng: Double,
    val isElectric: Boolean,
    val imageUrl: String?
)
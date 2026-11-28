package com.example.carrentapp.data.model

import com.google.gson.annotations.SerializedName

data class CarDto(
    @SerializedName("Id")
    val id: String,
    @SerializedName("model")
    val model: String,
    @SerializedName("pricePerMinutes")
    val pricePerMinute: Double,
    @SerializedName("lat")
    val lat: Double,
    @SerializedName("lan")
    val lng: Double,
    @SerializedName("isElectric")
    val isElectric: Boolean,
    @SerializedName("isAvalable")
    val isAvailable: Boolean? = true,
    @SerializedName("ImageUrl")
    val imageUrl: String?
)
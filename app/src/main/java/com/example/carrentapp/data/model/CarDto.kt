package com.example.carrentapp.data.model

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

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

interface CarApi {
    @GET("cars")
    suspend fun getAvailableCars(
        @Query("isAvalable") isAvailable: Boolean = true
    ): List<CarDto>
}

object ApiConfig {
    const val BASE_URL = "https://6b0479679e7cafb37dc067ad.mockapi.io/api/v1/"
}
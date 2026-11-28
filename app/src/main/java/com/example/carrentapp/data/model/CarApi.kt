package com.example.carrentapp.data.model

import retrofit2.http.GET
import retrofit2.http.Query

interface CarApi {
    @GET("cars")
    suspend fun getAvailableCars(
        @Query("isAvalable") isAvailable: Boolean = true
    ): List<CarDto>
}

object ApiConfig {
    const val BASE_URL = "https://6b0479679e7cafb37dc067ad.mockapi.io/api/v1/"
}
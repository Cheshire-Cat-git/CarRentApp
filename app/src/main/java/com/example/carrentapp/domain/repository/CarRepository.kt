package com.example.carrentapp.domain.repository

import com.example.carrentapp.domain.model.Car
import io.reactivex.rxjava3.core.Single

interface CarRepository {
    suspend fun getAvailableCars(): Result<List<Car>>
    fun getAvailableCarsRx(): Single<List<Car>>
    suspend fun setCarAvailability(carId: String, isAvailable: Boolean): Result<Unit>
}

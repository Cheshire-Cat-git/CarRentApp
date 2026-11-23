package com.example.carrentapp.data

import com.example.carrentapp.data.model.Car
import com.example.carrentapp.data.model.CarApi
import com.example.carrentapp.data.model.toDomain
import com.example.carrentapp.domain.repository.CarRepository
import kotlin.coroutines.cancellation.CancellationException

class CarRepositoryImpl(private val api: CarApi) : CarRepository {

    override suspend fun getAvailableCars(): Result<List<Car>> =
        try {
            Result.success(api.getAvailableCars().map { it.toDomain() })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
}
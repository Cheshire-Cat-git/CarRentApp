package com.example.carrentapp.data

import com.example.carrentapp.data.model.CarApi
import com.example.carrentapp.data.model.toDomain
import com.example.carrentapp.domain.model.Car
import com.example.carrentapp.domain.repository.CarRepository

class CarRepositoryImpl(private val api: CarApi) : CarRepository {

    override suspend fun getAvailableCars(): Result<List<Car>> = runCatching {
        api.getAvailableCars().map { it.toDomain() }
    }
}

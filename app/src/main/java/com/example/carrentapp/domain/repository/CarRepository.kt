package com.example.carrentapp.domain.repository

import com.example.carrentapp.data.model.Car

interface CarRepository {
    suspend fun getAvailableCars(): Result<List<Car>>
}
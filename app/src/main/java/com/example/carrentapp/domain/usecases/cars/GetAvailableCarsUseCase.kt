package com.example.carrentapp.domain.usecases.cars

import com.example.carrentapp.domain.model.Car
import com.example.carrentapp.domain.repository.CarRepository

class GetAvailableCarsUseCase(private val repo: CarRepository) {
    suspend operator fun invoke(): Result<List<Car>> = repo.getAvailableCars()
}

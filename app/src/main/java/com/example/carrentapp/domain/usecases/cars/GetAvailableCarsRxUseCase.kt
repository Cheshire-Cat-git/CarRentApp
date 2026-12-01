package com.example.carrentapp.domain.usecases.cars

import com.example.carrentapp.domain.model.Car
import com.example.carrentapp.domain.repository.CarRepository
import io.reactivex.rxjava3.core.Single

class GetAvailableCarsRxUseCase(private val repo: CarRepository) {
    operator fun invoke(): Single<List<Car>> = repo.getAvailableCarsRx()
}

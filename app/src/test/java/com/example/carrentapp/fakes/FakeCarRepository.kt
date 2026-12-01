package com.example.carrentapp.fakes

import com.example.carrentapp.domain.model.Car
import com.example.carrentapp.domain.repository.CarRepository
import io.reactivex.rxjava3.core.Single

class FakeCarRepository : CarRepository {
    val availabilityMap = mutableMapOf<String, Boolean>()

    override suspend fun getAvailableCars(): Result<List<Car>> = Result.success(emptyList())

    override fun getAvailableCarsRx(): Single<List<Car>> = Single.just(emptyList())

    override suspend fun setCarAvailability(carId: String, isAvailable: Boolean): Result<Unit> {
        availabilityMap[carId] = isAvailable
        return Result.success(Unit)
    }
}

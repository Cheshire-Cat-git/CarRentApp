package com.example.carrentapp.domain.usecases.trip

import com.example.carrentapp.data.model.Car
import com.example.carrentapp.data.model.Rental
import com.example.carrentapp.data.model.RentalStatus
import com.example.carrentapp.domain.repository.RentalRepository
import com.example.carrentapp.domain.repository.ReserveResult

class ReserveCarUseCase(
    private val repo: RentalRepository,
    private val now: () -> Long = { System.currentTimeMillis() }
) {
    suspend operator fun invoke(car: Car): ReserveResult {
        if (repo.getCurrent() != null) return ReserveResult.AlreadyHasRental
        repo.save(
            Rental(
                carId = car.id,
                carModel = car.model,
                pricePerMinute = car.pricePerMinute,
                status = RentalStatus.RESERVED,
                reservedAt = now(),
                startedAt = null,
                finishedAt = null,
            )
        )
        return ReserveResult.Success
    }
}
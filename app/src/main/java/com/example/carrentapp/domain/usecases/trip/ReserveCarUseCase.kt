package com.example.carrentapp.domain.usecases.trip

import com.example.carrentapp.domain.model.Car
import com.example.carrentapp.domain.model.Rental
import com.example.carrentapp.domain.model.RentalStatus
import com.example.carrentapp.domain.model.ReserveResult
import com.example.carrentapp.domain.repository.CarRepository
import com.example.carrentapp.domain.repository.RentalReminders
import com.example.carrentapp.domain.repository.RentalRepository

class ReserveCarUseCase(
    private val repo: RentalRepository,
    private val reminders: RentalReminders,
    private val carRepository: CarRepository,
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
        carRepository.setCarAvailability(car.id, false)
        reminders.scheduleReservationReminder()
        return ReserveResult.Success
    }
}

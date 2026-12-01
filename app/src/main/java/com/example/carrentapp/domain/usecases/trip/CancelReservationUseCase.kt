package com.example.carrentapp.domain.usecases.trip

import com.example.carrentapp.domain.model.RentalStatus
import com.example.carrentapp.domain.repository.CarRepository
import com.example.carrentapp.domain.repository.RentalReminders
import com.example.carrentapp.domain.repository.RentalRepository

class CancelReservationUseCase(
    private val repo: RentalRepository,
    private val reminders: RentalReminders,
    private val carRepository: CarRepository
) {
    suspend operator fun invoke() {
        val current = repo.getCurrent()
        if (current?.status == RentalStatus.RESERVED) {
            val carId = current.carId
            repo.clear()
            carRepository.setCarAvailability(carId, true)
            reminders.cancelReservationReminder()
        }
    }
}

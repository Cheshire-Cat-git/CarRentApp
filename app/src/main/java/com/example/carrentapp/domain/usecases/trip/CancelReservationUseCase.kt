package com.example.carrentapp.domain.usecases.trip

import com.example.carrentapp.domain.model.RentalStatus
import com.example.carrentapp.domain.repository.RentalReminders
import com.example.carrentapp.domain.repository.RentalRepository

class CancelReservationUseCase(
    private val repo: RentalRepository,
    private val reminders: RentalReminders
) {
    suspend operator fun invoke() {
        if (repo.getCurrent()?.status == RentalStatus.RESERVED) {
            repo.clear()
            reminders.cancelReservationReminder()
        }
    }
}

package com.example.carrentapp.domain.usecases.trip

import com.example.carrentapp.domain.model.RentalStatus
import com.example.carrentapp.domain.model.reservationExpiresAt
import com.example.carrentapp.domain.repository.RentalReminders
import com.example.carrentapp.domain.repository.RentalRepository

class ConfirmPickupUseCase(
    private val repo: RentalRepository,
    private val reminders: RentalReminders,
    private val now: () -> Long = { System.currentTimeMillis() }
) {
    suspend operator fun invoke(): Boolean {
        val rental = repo.getCurrent() ?: return false
        if (rental.status != RentalStatus.RESERVED) return false

        if (now() >= rental.reservationExpiresAt()) {
            repo.clear()
            reminders.cancelReservationReminder()
            return false
        }

        repo.save(rental.copy(status = RentalStatus.ACTIVE, startedAt = now()))
        reminders.cancelReservationReminder()
        return true
    }
}

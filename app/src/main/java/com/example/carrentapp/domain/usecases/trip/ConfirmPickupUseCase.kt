package com.example.carrentapp.domain.usecases.trip

import com.example.carrentapp.data.model.RentalStatus
import com.example.carrentapp.domain.repository.RentalRepository

class ConfirmPickupUseCase(
    private val repo: RentalRepository,
    private val now: () -> Long = { System.currentTimeMillis() }
) {
    suspend operator fun invoke(): Boolean {
        val rental = repo.getCurrent() ?: return false
        if (rental.status != RentalStatus.RESERVED) return false
        repo.save(rental.copy(status = RentalStatus.ACTIVE, startedAt = now()))
        return true
    }
}
package com.example.carrentapp.domain.usecases.trip

import com.example.carrentapp.data.model.RentalStatus
import com.example.carrentapp.domain.repository.RentalRepository

class CancelReservationUseCase(private val repo: RentalRepository) {
    suspend operator fun invoke() {
        if (repo.getCurrent()?.status == RentalStatus.RESERVED) repo.clear()
    }
}

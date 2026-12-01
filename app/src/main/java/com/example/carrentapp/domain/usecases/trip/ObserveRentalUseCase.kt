package com.example.carrentapp.domain.usecases.trip

import com.example.carrentapp.domain.model.Rental
import com.example.carrentapp.domain.repository.RentalRepository
import kotlinx.coroutines.flow.Flow

class ObserveRentalUseCase(private val repo: RentalRepository) {
    operator fun invoke(): Flow<Rental?> = repo.observeCurrent()
}

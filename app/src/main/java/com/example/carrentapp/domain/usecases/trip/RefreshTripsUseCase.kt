package com.example.carrentapp.domain.usecases.trip

import com.example.carrentapp.domain.repository.TripRepository

class RefreshTripsUseCase(private val repo: TripRepository) {
    suspend operator fun invoke(): Result<Unit> = runCatching { repo.refreshTrips() }
}

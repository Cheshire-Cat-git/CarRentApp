package com.example.carrentapp.domain.usecases.trip

import com.example.carrentapp.domain.model.Trip
import com.example.carrentapp.domain.repository.TripRepository

class AddTripUseCase(private val repo: TripRepository) {
    suspend operator fun invoke(trip: Trip): Result<Unit> = runCatching { repo.addTrip(trip) }
}

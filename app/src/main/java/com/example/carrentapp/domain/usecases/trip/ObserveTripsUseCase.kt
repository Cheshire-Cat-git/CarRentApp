package com.example.carrentapp.domain.usecases.trip

import com.example.carrentapp.domain.model.Trip
import com.example.carrentapp.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow

class ObserveTripsUseCase(private val repo: TripRepository) {
    operator fun invoke(): Flow<List<Trip>> = repo.observeTrips()
}

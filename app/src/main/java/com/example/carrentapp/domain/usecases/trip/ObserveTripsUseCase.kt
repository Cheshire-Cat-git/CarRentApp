package com.example.carrentapp.domain.usecases.trip

import com.example.carrentapp.domain.model.Trip
import com.example.carrentapp.domain.repository.SessionRepository
import com.example.carrentapp.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow

class ObserveTripsUseCase(
    private val trips: TripRepository,
    private val session: SessionRepository
) {
    operator fun invoke(): Flow<List<Trip>> =
        trips.observeTrips(session.getUserId().orEmpty())
}
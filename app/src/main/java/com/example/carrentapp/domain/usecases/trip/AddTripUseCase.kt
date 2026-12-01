package com.example.carrentapp.domain.usecases.trip

import com.example.carrentapp.domain.model.Trip
import com.example.carrentapp.domain.repository.SessionRepository
import com.example.carrentapp.domain.repository.TripRepository

class AddTripUseCase(
    private val trips: TripRepository,
    private val session: SessionRepository
) {
    suspend operator fun invoke(trip: Trip): Result<Unit> =
        trips.addTrip(session.getUserId().orEmpty(), trip)
}
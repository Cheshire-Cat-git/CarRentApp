package com.example.carrentapp.domain.usecases.trip

import com.example.carrentapp.domain.repository.SessionRepository
import com.example.carrentapp.domain.repository.TripRepository

class RefreshTripsUseCase(
    private val trips: TripRepository,
    private val session: SessionRepository
) {
    suspend operator fun invoke(): Result<Unit> =
        trips.refresh(session.getUserId().orEmpty())
}
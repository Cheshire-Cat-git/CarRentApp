package com.example.carrentapp.fakes

import com.example.carrentapp.domain.model.Trip
import com.example.carrentapp.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeTripRepository : TripRepository {
    val tripsList = mutableListOf<Trip>()
    private val tripsFlow = MutableStateFlow<List<Trip>>(emptyList())
    var shouldFailAdd: Boolean = false

    override fun observeTrips(userId: String): Flow<List<Trip>> = tripsFlow

    override suspend fun addTrip(userId: String, trip: Trip): Result<Unit> {
        if (shouldFailAdd) return Result.failure(RuntimeException("Database error"))
        tripsList.add(trip)
        tripsFlow.value = tripsList.toList()
        return Result.success(Unit)
    }

    override suspend fun refresh(userId: String): Result<Unit> {
        tripsFlow.value = tripsList.toList()
        return Result.success(Unit)
    }
}

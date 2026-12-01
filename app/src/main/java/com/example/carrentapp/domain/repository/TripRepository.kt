package com.example.carrentapp.domain.repository

import com.example.carrentapp.domain.model.Trip
import kotlinx.coroutines.flow.Flow

interface TripRepository {
    fun observeTrips(userId: String): Flow<List<Trip>>
    suspend fun refresh(userId: String): Result<Unit>
    suspend fun addTrip(userId: String, trip: Trip): Result<Unit>
}

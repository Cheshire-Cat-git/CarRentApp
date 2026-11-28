package com.example.carrentapp.domain.repository

import com.example.carrentapp.domain.model.Trip
import kotlinx.coroutines.flow.Flow

interface TripRepository {
    fun observeTrips(): Flow<List<Trip>>
    suspend fun addTrip(trip: Trip)
    suspend fun refreshTrips()
}

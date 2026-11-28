package com.example.carrentapp.fakes

import com.example.carrentapp.domain.model.Trip
import com.example.carrentapp.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeTripRepository : TripRepository {
    val tripsList = mutableListOf<Trip>()
    private val tripsFlow = MutableStateFlow<List<Trip>>(emptyList())
    var shouldFailAdd: Boolean = false

    override fun observeTrips(): Flow<List<Trip>> = tripsFlow

    override suspend fun addTrip(trip: Trip) {
        if (shouldFailAdd) throw RuntimeException("Database error")
        tripsList.add(trip)
        tripsFlow.value = tripsList.toList()
    }

    override suspend fun refreshTrips() {
        tripsFlow.value = tripsList.toList()
    }
}

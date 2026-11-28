package com.example.carrentapp.data

import com.example.carrentapp.data.local.TripDao
import com.example.carrentapp.data.model.toDomain
import com.example.carrentapp.data.model.toEntity
import com.example.carrentapp.domain.model.Trip
import com.example.carrentapp.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TripRepositoryImpl(private val dao: TripDao) : TripRepository {

    override fun observeTrips(): Flow<List<Trip>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun addTrip(trip: Trip) = dao.insert(trip.toEntity())

    override suspend fun refreshTrips() {
        // Room local database is the source of truth for trip history
    }
}

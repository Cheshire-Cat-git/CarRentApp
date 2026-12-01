package com.example.carrentapp.data

import com.example.carrentapp.data.local.TripDao
import com.example.carrentapp.data.local.TripEntity
import com.example.carrentapp.data.model.toDomain
import com.example.carrentapp.data.model.toTripEntity
import com.example.carrentapp.data.util.runCatchingCancellable
import com.example.carrentapp.domain.model.Trip
import com.example.carrentapp.domain.repository.TripRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

class TripRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val dao: TripDao
) : TripRepository {

    private fun tripsOf(userId: String) =
        firestore.collection("users").document(userId).collection("trips")

    override fun observeTrips(userId: String): Flow<List<Trip>> =
        dao.observeByUser(userId).map { list -> list.map { it.toDomain() } }

    override suspend fun refresh(userId: String): Result<Unit> = runCatchingCancellable {
        if (userId.isEmpty()) return@runCatchingCancellable
        val remote = tripsOf(userId)
            .orderBy("startedAt", Query.Direction.DESCENDING)
            .get()
            .await()
            .documents
            .mapNotNull { it.toTripEntity(userId) }

        dao.replaceForUser(userId, remote)
    }

    override suspend fun addTrip(userId: String, trip: Trip): Result<Unit> =
        runCatchingCancellable {
            if (userId.isEmpty()) error("No user id")
            val id = "${trip.startedAt}_${trip.carId}"
            val data = mapOf(
                "carId" to trip.carId,
                "carModel" to trip.carModel,
                "startedAt" to trip.startedAt,
                "finishedAt" to trip.finishedAt,
                "cost" to trip.cost
            )

            val confirmed = withTimeoutOrNull(WRITE_TIMEOUT_MS) {
                tripsOf(userId).document(id).set(data).await()
                true
            }
            if (confirmed != true) error("The server did not confirm the trip")

            dao.insert(
                TripEntity(
                    id = id,
                    userId = userId,
                    carId = trip.carId,
                    carModel = trip.carModel,
                    startedAt = trip.startedAt,
                    finishedAt = trip.finishedAt,
                    cost = trip.cost
                )
            )
        }

    private companion object {
        const val WRITE_TIMEOUT_MS = 10_000L
    }
}

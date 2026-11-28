package com.example.carrentapp.domain.usecases.trip

import com.example.carrentapp.data.model.Trip
import com.example.carrentapp.data.model.calculateCost
import com.example.carrentapp.domain.repository.FinishResult
import com.example.carrentapp.domain.repository.RentalRepository

class FinishRentalUseCase(
    private val repo: RentalRepository,
    private val addTrip: AddTripUseCase,
    private val now: () -> Long = { System.currentTimeMillis() },
) {
    suspend operator fun invoke(): FinishResult {
        val rental = repo.getCurrent() ?: return FinishResult.NothingToFinish
        val startedAt = rental.startedAt ?: return FinishResult.NothingToFinish

        val finishedAt = rental.finishedAt ?: now().also { repo.save(rental.copy(finishedAt = it)) }

        val trip = Trip(
            carId = rental.carId,
            carModel = rental.carModel,
            startedAt = startedAt,
            finishedAt = finishedAt,
            cost = calculateCost(rental.pricePerMinute, startedAt, finishedAt),
        )

        return try {
            addTrip(trip)
            repo.clear()
            FinishResult.Saved
        } catch (_: Exception) {
            FinishResult.SaveFailed
        }
    }
}

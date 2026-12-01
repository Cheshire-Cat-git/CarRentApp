package com.example.carrentapp.domain.usecases.trip

import com.example.carrentapp.domain.model.FinishResult
import com.example.carrentapp.domain.model.Trip
import com.example.carrentapp.domain.model.calculateCost
import com.example.carrentapp.domain.repository.CarRepository
import com.example.carrentapp.domain.repository.RentalReminders
import com.example.carrentapp.domain.repository.RentalRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FinishRentalUseCase(
    private val repo: RentalRepository,
    private val addTrip: AddTripUseCase,
    private val reminders: RentalReminders,
    private val carRepository: CarRepository,
    private val now: () -> Long = { System.currentTimeMillis() },
) {
    private val mutex = Mutex()

    suspend operator fun invoke(): FinishResult = mutex.withLock {
        val rental = repo.getCurrent() ?: return@withLock FinishResult.NothingToFinish
        val startedAt = rental.startedAt ?: return@withLock FinishResult.NothingToFinish
        val finishedAt = rental.finishedAt ?: now().also { repo.save(rental.copy(finishedAt = it)) }

        val trip = Trip(
            carId = rental.carId,
            carModel = rental.carModel,
            startedAt = startedAt,
            finishedAt = finishedAt,
            cost = calculateCost(rental.pricePerMinute, startedAt, finishedAt),
        )

        val carId = rental.carId
        addTrip(trip).fold(
            onSuccess = {
                repo.clear()
                carRepository.setCarAvailability(carId, true)
                FinishResult.Saved
            },
            onFailure = {
                reminders.scheduleTripRetry()
                FinishResult.SaveFailed
            },
        )
    }
}

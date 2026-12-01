package com.example.carrentapp.domain.usecases

import com.example.carrentapp.domain.model.FinishResult
import com.example.carrentapp.domain.model.Rental
import com.example.carrentapp.domain.model.RentalStatus
import com.example.carrentapp.domain.usecases.trip.AddTripUseCase
import com.example.carrentapp.domain.usecases.trip.FinishRentalUseCase
import com.example.carrentapp.fakes.FakeCarRepository
import com.example.carrentapp.fakes.FakeRentalReminders
import com.example.carrentapp.fakes.FakeRentalRepository
import com.example.carrentapp.fakes.FakeSessionRepository
import com.example.carrentapp.fakes.FakeTripRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FinishRentalUseCaseTest {

    private lateinit var rentalRepository: FakeRentalRepository
    private lateinit var tripRepository: FakeTripRepository
    private lateinit var sessionRepository: FakeSessionRepository
    private lateinit var carRepository: FakeCarRepository
    private lateinit var reminders: FakeRentalReminders
    private lateinit var finishRentalUseCase: FinishRentalUseCase

    @Before
    fun setUp() {
        tripRepository = FakeTripRepository()
        sessionRepository = FakeSessionRepository()
        carRepository = FakeCarRepository()
        reminders = FakeRentalReminders()
    }

    @Test
    fun finishRental_whenNoRental_returnsNothingToFinish() = runBlocking {
        rentalRepository = FakeRentalRepository(null)
        finishRentalUseCase = FinishRentalUseCase(rentalRepository, AddTripUseCase(tripRepository, sessionRepository), reminders, carRepository)

        val result = finishRentalUseCase()

        assertEquals(FinishResult.NothingToFinish, result)
    }

    @Test
    fun finishRental_whenActive_addsTripAndClearsRental() = runBlocking {
        val startedAt = 1_000_000L
        val rental = Rental("car1", "BMW i3", 0.60, RentalStatus.ACTIVE, startedAt - 60_000, startedAt, null)
        rentalRepository = FakeRentalRepository(rental)

        finishRentalUseCase = FinishRentalUseCase(rentalRepository, AddTripUseCase(tripRepository, sessionRepository), reminders, carRepository) { startedAt + 120_000L }

        val result = finishRentalUseCase()

        assertEquals(FinishResult.Saved, result)
        assertNull(rentalRepository.getCurrent())
        assertEquals(1, tripRepository.tripsList.size)
        assertEquals("BMW i3", tripRepository.tripsList[0].carModel)
        assertEquals(true, carRepository.availabilityMap["car1"])
    }

    @Test
    fun finishRental_whenAddTripFails_schedulesRetryAndReturnsSaveFailed() = runBlocking {
        val startedAt = 1_000_000L
        val rental = Rental("car1", "BMW i3", 0.60, RentalStatus.ACTIVE, startedAt - 60_000, startedAt, null)
        rentalRepository = FakeRentalRepository(rental)
        tripRepository.shouldFailAdd = true

        finishRentalUseCase = FinishRentalUseCase(rentalRepository, AddTripUseCase(tripRepository, sessionRepository), reminders, carRepository) { startedAt + 120_000L }

        val result = finishRentalUseCase()

        assertEquals(FinishResult.SaveFailed, result)
        assertTrue(reminders.isTripRetryScheduled)
    }
}

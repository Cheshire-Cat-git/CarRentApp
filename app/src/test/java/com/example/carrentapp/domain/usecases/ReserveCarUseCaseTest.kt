package com.example.carrentapp.domain.usecases

import com.example.carrentapp.domain.model.Car
import com.example.carrentapp.domain.model.RentalStatus
import com.example.carrentapp.domain.model.ReserveResult
import com.example.carrentapp.domain.usecases.trip.ReserveCarUseCase
import com.example.carrentapp.fakes.FakeCarRepository
import com.example.carrentapp.fakes.FakeRentalReminders
import com.example.carrentapp.fakes.FakeRentalRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ReserveCarUseCaseTest {

    private lateinit var rentalRepository: FakeRentalRepository
    private lateinit var reminders: FakeRentalReminders
    private lateinit var carRepository: FakeCarRepository
    private lateinit var reserveCarUseCase: ReserveCarUseCase

    private val testCar = Car(
        id = "1",
        model = "Tesla Model Y",
        pricePerMinute = 0.75,
        lat = 55.0,
        lng = 37.0,
        isElectric = true,
        imageUrl = "http://image.url"
    )

    @Before
    fun setUp() {
        rentalRepository = FakeRentalRepository()
        reminders = FakeRentalReminders()
        carRepository = FakeCarRepository()
        reserveCarUseCase = ReserveCarUseCase(rentalRepository, reminders, carRepository) { 1_000_000L }
    }

    @Test
    fun reserveCar_whenNoRental_succeedsAndSchedulesReminder() = runBlocking {
        val result = reserveCarUseCase(testCar)

        assertEquals(ReserveResult.Success, result)
        val currentRental = rentalRepository.getCurrent()
        assertEquals("1", currentRental?.carId)
        assertEquals(RentalStatus.RESERVED, currentRental?.status)
        assertTrue(reminders.isReservationReminderScheduled)
        assertEquals(false, carRepository.availabilityMap["1"])
    }

    @Test
    fun reserveCar_whenAlreadyHasRental_returnsAlreadyHasRental() = runBlocking {
        reserveCarUseCase(testCar)

        val secondResult = reserveCarUseCase(testCar)

        assertEquals(ReserveResult.AlreadyHasRental, secondResult)
    }
}

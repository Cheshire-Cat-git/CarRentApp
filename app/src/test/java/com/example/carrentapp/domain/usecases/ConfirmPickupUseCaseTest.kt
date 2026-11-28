package com.example.carrentapp.domain.usecases

import com.example.carrentapp.domain.model.Rental
import com.example.carrentapp.domain.model.RentalRules
import com.example.carrentapp.domain.model.RentalStatus
import com.example.carrentapp.domain.usecases.trip.ConfirmPickupUseCase
import com.example.carrentapp.fakes.FakeRentalReminders
import com.example.carrentapp.fakes.FakeRentalRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ConfirmPickupUseCaseTest {

    private lateinit var rentalRepository: FakeRentalRepository
    private lateinit var reminders: FakeRentalReminders

    @Before
    fun setUp() {
        reminders = FakeRentalReminders()
    }

    @Test
    fun confirmPickup_beforeExpiry_activatesRentalAndCancelsReminder() = runBlocking {
        val reservedAt = 100_000L
        val rental = Rental("car1", "Tesla 3", 0.5, RentalStatus.RESERVED, reservedAt, null, null)
        rentalRepository = FakeRentalRepository(rental)

        val confirmPickupUseCase = ConfirmPickupUseCase(rentalRepository, reminders) { reservedAt + 10_000L }

        val result = confirmPickupUseCase()

        assertTrue(result)
        val updated = rentalRepository.getCurrent()
        assertEquals(RentalStatus.ACTIVE, updated?.status)
        assertEquals(reservedAt + 10_000L, updated?.startedAt)
        assertTrue(reminders.isReservationReminderCancelled)
    }

    @Test
    fun confirmPickup_afterExpiry_clearsRentalAndReturnsFalse() = runBlocking {
        val reservedAt = 100_000L
        val rental = Rental("car1", "Tesla 3", 0.5, RentalStatus.RESERVED, reservedAt, null, null)
        rentalRepository = FakeRentalRepository(rental)

        val expiredTime = reservedAt + RentalRules.RESERVATION_DURATION_MS + 1L
        val confirmPickupUseCase = ConfirmPickupUseCase(rentalRepository, reminders) { expiredTime }

        val result = confirmPickupUseCase()

        assertFalse(result)
        assertNull(rentalRepository.getCurrent())
        assertTrue(reminders.isReservationReminderCancelled)
    }
}

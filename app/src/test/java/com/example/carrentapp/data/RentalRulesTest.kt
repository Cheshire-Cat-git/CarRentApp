package com.example.carrentapp.data

import com.example.carrentapp.domain.model.Rental
import com.example.carrentapp.domain.model.RentalRules
import com.example.carrentapp.domain.model.RentalStatus
import com.example.carrentapp.domain.model.calculateCost
import com.example.carrentapp.domain.model.reservationExpiresAt
import org.junit.Assert.assertEquals
import org.junit.Test

class RentalRulesTest {

    @Test
    fun calculateCost_roundsUpToNearestMinute() {
        val pricePerMin = 0.50
        val startedAt = 1_000_000L
        val finishedAt = startedAt + 90_000L // 1.5 minutes -> rounds up to 2 minutes

        val cost = calculateCost(pricePerMin, startedAt, finishedAt)

        assertEquals(1.00, cost, 0.001)
    }

    @Test
    fun calculateCost_minimumOneMinute() {
        val pricePerMin = 0.50
        val startedAt = 1_000_000L
        val finishedAt = startedAt + 10_000L // 10 seconds -> rounds up to 1 minute

        val cost = calculateCost(pricePerMin, startedAt, finishedAt)

        assertEquals(0.50, cost, 0.001)
    }

    @Test
    fun reservationExpiresAt_addsReservationDuration() {
        val reservedAt = 1_000_000L
        val rental = Rental(
            carId = "car1",
            carModel = "Tesla Model 3",
            pricePerMinute = 0.5,
            status = RentalStatus.RESERVED,
            reservedAt = reservedAt,
            startedAt = null,
            finishedAt = null
        )

        assertEquals(reservedAt + RentalRules.RESERVATION_DURATION_MS, rental.reservationExpiresAt())
    }
}

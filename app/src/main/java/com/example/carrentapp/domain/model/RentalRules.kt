package com.example.carrentapp.domain.model

object RentalRules {
    const val RESERVATION_DURATION_MS = 15 * 60_000L
    const val REMINDER_BEFORE_EXPIRY_MS = 5 * 60_000L

    fun reservationReminderDelayMs(): Long =
        (RESERVATION_DURATION_MS - REMINDER_BEFORE_EXPIRY_MS).coerceAtLeast(0)
}

fun Rental.reservationExpiresAt(): Long = reservedAt + RentalRules.RESERVATION_DURATION_MS

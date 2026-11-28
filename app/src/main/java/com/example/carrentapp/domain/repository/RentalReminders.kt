package com.example.carrentapp.domain.repository

interface RentalReminders {
    fun scheduleReservationReminder()
    fun cancelReservationReminder()
    fun scheduleTripRetry()
}
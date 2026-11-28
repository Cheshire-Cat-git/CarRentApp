package com.example.carrentapp.fakes

import com.example.carrentapp.domain.repository.RentalReminders

class FakeRentalReminders : RentalReminders {
    var isReservationReminderScheduled = false
    var isReservationReminderCancelled = false
    var isTripRetryScheduled = false

    override fun scheduleReservationReminder() {
        isReservationReminderScheduled = true
    }

    override fun cancelReservationReminder() {
        isReservationReminderCancelled = true
    }

    override fun scheduleTripRetry() {
        isTripRetryScheduled = true
    }
}

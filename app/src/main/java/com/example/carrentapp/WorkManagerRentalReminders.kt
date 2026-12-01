package com.example.carrentapp

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.carrentapp.domain.model.RentalRules
import com.example.carrentapp.domain.repository.RentalReminders
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class WorkManagerRentalReminders @Inject constructor(
    @ApplicationContext context: Context
) : RentalReminders {

    private val workManager = WorkManager.getInstance(context.applicationContext)

    override fun scheduleReservationReminder() {
        val request = OneTimeWorkRequestBuilder<ReservationReminderWorker>()
            .setInitialDelay(RentalRules.reservationReminderDelayMs(), TimeUnit.MILLISECONDS)
            .build()

        workManager.enqueueUniqueWork(WORK_RESERVATION, ExistingWorkPolicy.REPLACE, request)
    }

    override fun cancelReservationReminder() {
        workManager.cancelUniqueWork(WORK_RESERVATION)
    }

    override fun scheduleTripRetry() {
        val request = OneTimeWorkRequestBuilder<SaveTripWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()

        workManager.enqueueUniqueWork(WORK_SAVE_TRIP, ExistingWorkPolicy.KEEP, request)
    }

    private companion object {
        const val WORK_RESERVATION = "reservation_reminder"
        const val WORK_SAVE_TRIP = "save_trip"
    }
}

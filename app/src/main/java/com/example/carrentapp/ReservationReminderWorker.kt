package com.example.carrentapp

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.carrentapp.domain.model.RentalStatus
import com.example.carrentapp.di.workerEntryPoint

class ReservationReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val entryPoint = applicationContext.workerEntryPoint()
        val rental = entryPoint.rentalRepository().getCurrent()
        if (rental?.status == RentalStatus.RESERVED) {
            Notifications.showReminder(
                applicationContext,
                Notifications.ID_RESERVATION_REMINDER,
                applicationContext.getString(R.string.reminder_reservation_title),
                applicationContext.getString(R.string.reminder_reservation_text, rental.carModel)
            )
        }
        return Result.success()
    }
}

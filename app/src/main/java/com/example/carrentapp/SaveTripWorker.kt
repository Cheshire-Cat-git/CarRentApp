package com.example.carrentapp

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.carrentapp.domain.model.FinishResult
import com.example.carrentapp.presentation.common.appContainer

class SaveTripWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val container = applicationContext.appContainer()
        val pending = container.rentalRepository.getCurrent()
        if (pending?.finishedAt == null) return Result.success()

        return when (container.finishRentalUseCase()) {
            FinishResult.Saved -> {
                Notifications.showReminder(
                    applicationContext,
                    Notifications.ID_TRIP_SAVED,
                    applicationContext.getString(R.string.reminder_trip_saved_title),
                    applicationContext.getString(R.string.reminder_trip_saved_text)
                )
                Result.success()
            }
            FinishResult.NothingToFinish -> Result.success()
            FinishResult.SaveFailed -> Result.retry()
        }
    }
}
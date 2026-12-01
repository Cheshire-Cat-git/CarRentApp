package com.example.carrentapp

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.carrentapp.domain.model.Rental
import com.example.carrentapp.domain.model.RentalStatus
import com.example.carrentapp.domain.model.calculateCost
import com.example.carrentapp.domain.model.reservationExpiresAt
import com.example.carrentapp.domain.repository.RentalRepository
import com.example.carrentapp.domain.usecases.trip.CancelReservationUseCase
import com.example.carrentapp.domain.usecases.trip.ExpireReservationUseCase
import com.example.carrentapp.domain.usecases.trip.ObserveRentalUseCase
import com.example.carrentapp.presentation.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@AndroidEntryPoint
class RentalService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var observeJob: Job? = null
    private var expiryJob: Job? = null

    @Inject lateinit var rentalRepository: RentalRepository
    @Inject lateinit var observeRentalUseCase: ObserveRentalUseCase
    @Inject lateinit var cancelReservationUseCase: CancelReservationUseCase
    @Inject lateinit var expireReservationUseCase: ExpireReservationUseCase

    private val notificationManager by lazy {
        getSystemService(NotificationManager::class.java)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_CANCEL) {
            scope.launch { cancelReservationUseCase() }
        }

        val rental = rentalRepository.getCurrent()
        ServiceCompat.startForeground(this, NOTIFICATION_ID, buildNotification(rental), foregroundType())

        if (observeJob == null) {
            observeJob = scope.launch { observeRental() }
        }
        return START_STICKY
    }

    private suspend fun observeRental() {
        combine(observeRentalUseCase(), ticker()) { rental, _ -> rental }
            .collect { rental ->
                when {
                    rental != null && rental.status == RentalStatus.RESERVED -> {
                        scheduleExpiry(rental)
                        notificationManager.notify(NOTIFICATION_ID, buildReservedNotification(rental))
                    }

                    rental != null && rental.isRunning() -> {
                        expiryJob?.cancel()
                        notificationManager.notify(NOTIFICATION_ID, buildNotification(rental))
                    }

                    else -> {
                        expiryJob?.cancel()
                        stopForeground(STOP_FOREGROUND_REMOVE)
                        stopSelf()
                    }
                }
            }
    }

    private fun scheduleExpiry(rental: Rental) {
        expiryJob?.cancel()
        expiryJob = scope.launch {
            delay((rental.reservationExpiresAt() - System.currentTimeMillis()).coerceAtLeast(0).milliseconds)
            if (expireReservationUseCase()) {
                Notifications.showReminder(
                    applicationContext,
                    Notifications.ID_RESERVATION_EXPIRED,
                    getString(R.string.reminder_reservation_expired_title),
                    getString(R.string.reminder_reservation_expired_text, rental.carModel)
                )
            }
        }
    }

    private fun ticker(): Flow<Unit> = flow {
        while (true) {
            emit(Unit)
            delay(UPDATE_PERIOD_MS)
        }
    }

    private fun Rental.isRunning(): Boolean =
        status == RentalStatus.ACTIVE && finishedAt == null

    private fun buildNotification(rental: Rental?): Notification = when {
        rental != null && rental.status == RentalStatus.RESERVED -> buildReservedNotification(rental)
        rental != null && rental.isRunning() && rental.startedAt != null ->
            buildActiveNotification(rental, rental.startedAt)
        else -> buildIdleNotification()
    }

    private fun baseBuilder(): NotificationCompat.Builder =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_car)
            .setContentIntent(openAppIntent())
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)

    private fun buildReservedNotification(rental: Rental): Notification {
        val startRental = PendingIntent.getActivity(
            this,
            REQUEST_START_RENTAL,
            Intent(this, MainActivity::class.java).apply {
                action = MainActivity.ACTION_CONFIRM_PICKUP
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val cancel = PendingIntent.getService(
            this,
            REQUEST_CANCEL,
            Intent(this, RentalService::class.java).setAction(ACTION_CANCEL),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return baseBuilder()
            .setContentTitle(getString(R.string.notification_reserved_title, rental.carModel))
            .setContentText(getString(R.string.notification_reserved_text))
            .setWhen(rental.reservationExpiresAt())
            .setShowWhen(true)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .addAction(0, getString(R.string.notification_action_start), startRental)
            .addAction(0, getString(R.string.notification_action_cancel), cancel)
            .build()
    }

    private fun buildActiveNotification(rental: Rental, startedAt: Long): Notification {
        val cost = calculateCost(rental.pricePerMinute, startedAt, System.currentTimeMillis())
        return baseBuilder()
            .setContentTitle(getString(R.string.notification_rental_title, rental.carModel))
            .setContentText(getString(R.string.notification_rental_cost, cost))
            .setWhen(startedAt)
            .setShowWhen(true)
            .setUsesChronometer(true)
            .build()
    }

    private fun buildIdleNotification(): Notification =
        baseBuilder()
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.notification_rental_idle))
            .build()

    private fun openAppIntent(): PendingIntent =
        PendingIntent.getActivity(
            this,
            REQUEST_OPEN_APP,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.notification_channel_description)
        }
        notificationManager.createNotificationChannel(channel)
    }

    private fun foregroundType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }

    override fun onTaskRemoved(rootIntent: Intent?) {
        notificationManager.notify(
            NOTIFICATION_ID,
            buildNotification(rentalRepository.getCurrent())
        )
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ID = "rental"
        private const val NOTIFICATION_ID = 1001
        private const val UPDATE_PERIOD_MS = 15_000L

        private const val ACTION_CANCEL = "com.example.carrentapp.action.CANCEL_RESERVATION"

        private const val REQUEST_OPEN_APP = 0
        private const val REQUEST_START_RENTAL = 1
        private const val REQUEST_CANCEL = 2

        fun start(context: Context) {
            ContextCompat.startForegroundService(
                context,
                Intent(context, RentalService::class.java)
            )
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, RentalService::class.java))
        }
    }
}

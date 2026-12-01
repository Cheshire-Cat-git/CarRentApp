package com.example.carrentapp.data

import android.content.Context
import androidx.core.content.edit
import com.example.carrentapp.domain.model.Rental
import com.example.carrentapp.domain.model.RentalStatus
import com.example.carrentapp.domain.repository.RentalRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject

class SharedPrefsRentalRepository @Inject constructor(
    @ApplicationContext context: Context
) : RentalRepository {

    private val prefs = context.getSharedPreferences("rental_prefs", Context.MODE_PRIVATE)
    private val _rentalFlow = MutableStateFlow<Rental?>(null)

    init {
        _rentalFlow.value = loadFromPrefs()
    }

    override fun observeCurrent(): Flow<Rental?> = _rentalFlow

    override fun getCurrent(): Rental? = _rentalFlow.value

    override suspend fun save(rental: Rental) {
        prefs.edit {
            putString(KEY_CAR_ID, rental.carId)
            putString(KEY_CAR_MODEL, rental.carModel)
            putFloat(KEY_PRICE_PER_MINUTE, rental.pricePerMinute.toFloat())
            putString(KEY_STATUS, rental.status.name)
            putLong(KEY_RESERVED_AT, rental.reservedAt)
            rental.startedAt?.let { putLong(KEY_STARTED_AT, it) } ?: remove(KEY_STARTED_AT)
            rental.finishedAt?.let { putLong(KEY_FINISHED_AT, it) } ?: remove(KEY_FINISHED_AT)
        }
        _rentalFlow.value = rental
    }

    override suspend fun clear() {
        prefs.edit { clear() }
        _rentalFlow.value = null
    }

    private fun loadFromPrefs(): Rental? {
        val carId = prefs.getString(KEY_CAR_ID, null) ?: return null
        val carModel = prefs.getString(KEY_CAR_MODEL, "") ?: ""
        val pricePerMinute = prefs.getFloat(KEY_PRICE_PER_MINUTE, 0f).toDouble()
        val statusName = prefs.getString(KEY_STATUS, null) ?: return null
        val status = RentalStatus.entries.firstOrNull { it.name == statusName } ?: return null
        val reservedAt = prefs.getLong(KEY_RESERVED_AT, 0L)
        val startedAt = if (prefs.contains(KEY_STARTED_AT)) prefs.getLong(KEY_STARTED_AT, 0L) else null
        val finishedAt = if (prefs.contains(KEY_FINISHED_AT)) prefs.getLong(KEY_FINISHED_AT, 0L) else null

        return Rental(carId, carModel, pricePerMinute, status, reservedAt, startedAt, finishedAt)
    }

    private companion object {
        const val KEY_CAR_ID = "car_id"
        const val KEY_CAR_MODEL = "car_model"
        const val KEY_PRICE_PER_MINUTE = "price_per_minute"
        const val KEY_STATUS = "status"
        const val KEY_RESERVED_AT = "reserved_at"
        const val KEY_STARTED_AT = "started_at"
        const val KEY_FINISHED_AT = "finished_at"
    }
}

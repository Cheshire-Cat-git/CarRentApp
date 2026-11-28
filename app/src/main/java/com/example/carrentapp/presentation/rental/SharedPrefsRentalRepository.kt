package com.example.carrentapp.presentation.rental

import android.content.Context
import androidx.core.content.edit
import com.example.carrentapp.data.model.Rental
import com.example.carrentapp.data.model.RentalStatus
import com.example.carrentapp.domain.repository.RentalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SharedPrefsRentalRepository(context: Context) : RentalRepository {

    private val prefs = context.getSharedPreferences("rental", Context.MODE_PRIVATE)
    private val state = MutableStateFlow(read())

    override fun observeCurrent(): Flow<Rental?> = state.asStateFlow()

    override fun getCurrent(): Rental? = state.value

    override suspend fun save(rental: Rental) {
        prefs.edit {
            putString(KEY_CAR_ID, rental.carId)
            putString(KEY_MODEL, rental.carModel)
            putString(KEY_PRICE, rental.pricePerMinute.toString())
            putString(KEY_STATUS, rental.status.name)
            putLong(KEY_RESERVED_AT, rental.reservedAt)
            putLong(KEY_STARTED_AT, rental.startedAt ?: NONE)
            putLong(KEY_FINISHED_AT, rental.finishedAt ?: NONE)
        }
        state.value = rental
    }

    override suspend fun clear() {
        prefs.edit { clear() }
        state.value = null
    }

    private fun read(): Rental? {
        val carId = prefs.getString(KEY_CAR_ID, null) ?: return null
        val status = RentalStatus.entries
            .firstOrNull { it.name == prefs.getString(KEY_STATUS, null) } ?: return null

        return Rental(
            carId = carId,
            carModel = prefs.getString(KEY_MODEL, "").orEmpty(),
            pricePerMinute = prefs.getString(KEY_PRICE, null)?.toDoubleOrNull() ?: 0.0,
            status = status,
            reservedAt = prefs.getLong(KEY_RESERVED_AT, 0L),
            startedAt = prefs.getLong(KEY_STARTED_AT, NONE).takeIf { it != NONE },
            finishedAt = prefs.getLong(KEY_FINISHED_AT, NONE).takeIf { it != NONE }
        )
    }

    private companion object {
        const val NONE = -1L
        const val KEY_CAR_ID = "car_id"
        const val KEY_MODEL = "car_model"
        const val KEY_PRICE = "price_per_minute"
        const val KEY_STATUS = "status"
        const val KEY_RESERVED_AT = "reserved_at"
        const val KEY_STARTED_AT = "started_at"
        const val KEY_FINISHED_AT = "finished_at"
    }
}
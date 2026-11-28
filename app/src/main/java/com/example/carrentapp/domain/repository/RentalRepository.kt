package com.example.carrentapp.domain.repository

import com.example.carrentapp.domain.model.Rental
import kotlinx.coroutines.flow.Flow

interface RentalRepository {
    fun observeCurrent(): Flow<Rental?>
    fun getCurrent(): Rental?
    suspend fun save(rental: Rental)
    suspend fun clear()
}

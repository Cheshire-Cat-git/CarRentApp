package com.example.carrentapp.fakes

import com.example.carrentapp.domain.model.Rental
import com.example.carrentapp.domain.repository.RentalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeRentalRepository(initialRental: Rental? = null) : RentalRepository {
    private val rentalFlow = MutableStateFlow(initialRental)

    override fun observeCurrent(): Flow<Rental?> = rentalFlow

    override fun getCurrent(): Rental? = rentalFlow.value

    override suspend fun save(rental: Rental) {
        rentalFlow.value = rental
    }

    override suspend fun clear() {
        rentalFlow.value = null
    }
}

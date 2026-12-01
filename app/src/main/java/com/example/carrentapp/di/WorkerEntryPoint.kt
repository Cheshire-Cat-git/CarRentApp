package com.example.carrentapp.di

import android.content.Context
import com.example.carrentapp.domain.repository.RentalRepository
import com.example.carrentapp.domain.usecases.trip.ExpireReservationUseCase
import com.example.carrentapp.domain.usecases.trip.FinishRentalUseCase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WorkerEntryPoint {
    fun rentalRepository(): RentalRepository
    fun finishRentalUseCase(): FinishRentalUseCase
    fun expireReservationUseCase(): ExpireReservationUseCase
}

fun Context.workerEntryPoint(): WorkerEntryPoint =
    EntryPointAccessors.fromApplication(applicationContext, WorkerEntryPoint::class.java)

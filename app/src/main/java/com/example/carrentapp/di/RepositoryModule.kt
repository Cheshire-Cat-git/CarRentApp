package com.example.carrentapp.di

import com.example.carrentapp.WorkManagerRentalReminders
import com.example.carrentapp.data.CarRepositoryImpl
import com.example.carrentapp.data.FirebaseAuthRepository
import com.example.carrentapp.data.FirebaseSessionRepository
import com.example.carrentapp.data.SettingsRepositoryImpl
import com.example.carrentapp.data.SharedPrefsRentalRepository
import com.example.carrentapp.data.TripRepositoryImpl
import com.example.carrentapp.domain.repository.AuthRepository
import com.example.carrentapp.domain.repository.CarRepository
import com.example.carrentapp.domain.repository.RentalReminders
import com.example.carrentapp.domain.repository.RentalRepository
import com.example.carrentapp.domain.repository.SessionRepository
import com.example.carrentapp.domain.repository.SettingsRepository
import com.example.carrentapp.domain.repository.TripRepository
import com.example.carrentapp.presentation.common.AppSchedulers
import com.example.carrentapp.presentation.common.DefaultAppSchedulers
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindSession(impl: FirebaseSessionRepository): SessionRepository

    @Binds @Singleton
    abstract fun bindAuth(impl: FirebaseAuthRepository): AuthRepository

    @Binds @Singleton
    abstract fun bindSettings(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds @Singleton
    abstract fun bindRental(impl: SharedPrefsRentalRepository): RentalRepository

    @Binds @Singleton
    abstract fun bindCars(impl: CarRepositoryImpl): CarRepository

    @Binds @Singleton
    abstract fun bindTrips(impl: TripRepositoryImpl): TripRepository

    @Binds @Singleton
    abstract fun bindReminders(impl: WorkManagerRentalReminders): RentalReminders

    @Binds @Singleton
    abstract fun bindSchedulers(impl: DefaultAppSchedulers): AppSchedulers
}

package com.example.carrentapp.di

import com.example.carrentapp.domain.repository.AuthRepository
import com.example.carrentapp.domain.repository.CarRepository
import com.example.carrentapp.domain.repository.RentalReminders
import com.example.carrentapp.domain.repository.RentalRepository
import com.example.carrentapp.domain.repository.SessionRepository
import com.example.carrentapp.domain.repository.TripRepository
import com.example.carrentapp.domain.usecases.cars.GetAvailableCarsRxUseCase
import com.example.carrentapp.domain.usecases.cars.GetAvailableCarsUseCase
import com.example.carrentapp.domain.usecases.login.GetUserEmailUseCase
import com.example.carrentapp.domain.usecases.login.IsLoggedInUseCase
import com.example.carrentapp.domain.usecases.login.LogoutUseCase
import com.example.carrentapp.domain.usecases.login.SignInUseCase
import com.example.carrentapp.domain.usecases.login.SignUpUseCase
import com.example.carrentapp.domain.usecases.trip.AddTripUseCase
import com.example.carrentapp.domain.usecases.trip.CancelReservationUseCase
import com.example.carrentapp.domain.usecases.trip.ConfirmPickupUseCase
import com.example.carrentapp.domain.usecases.trip.ExpireReservationUseCase
import com.example.carrentapp.domain.usecases.trip.FinishRentalUseCase
import com.example.carrentapp.domain.usecases.trip.ObserveRentalUseCase
import com.example.carrentapp.domain.usecases.trip.ObserveTripsUseCase
import com.example.carrentapp.domain.usecases.trip.RefreshTripsUseCase
import com.example.carrentapp.domain.usecases.trip.ReserveCarUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides fun signUp(auth: AuthRepository) = SignUpUseCase(auth)
    @Provides fun signIn(auth: AuthRepository) = SignInUseCase(auth)
    @Provides fun isLoggedIn(session: SessionRepository) = IsLoggedInUseCase(session)
    @Provides fun logout(session: SessionRepository) = LogoutUseCase(session)
    @Provides fun userEmail(session: SessionRepository) = GetUserEmailUseCase(session)

    @Provides fun availableCars(repo: CarRepository) = GetAvailableCarsUseCase(repo)
    @Provides fun availableCarsRx(repo: CarRepository) = GetAvailableCarsRxUseCase(repo)

    @Provides fun observeTrips(trips: TripRepository, session: SessionRepository) = ObserveTripsUseCase(trips, session)
    @Provides fun refreshTrips(trips: TripRepository, session: SessionRepository) = RefreshTripsUseCase(trips, session)
    @Provides fun addTrip(trips: TripRepository, session: SessionRepository) = AddTripUseCase(trips, session)

    @Provides fun observeRental(repo: RentalRepository) = ObserveRentalUseCase(repo)
    @Provides fun reserveCar(repo: RentalRepository, reminders: RentalReminders, cars: CarRepository) = ReserveCarUseCase(repo, reminders, cars)
    @Provides fun cancelReservation(repo: RentalRepository, reminders: RentalReminders, cars: CarRepository) = CancelReservationUseCase(repo, reminders, cars)
    @Provides fun confirmPickup(repo: RentalRepository, reminders: RentalReminders) = ConfirmPickupUseCase(repo, reminders)
    @Provides fun expireReservation(repo: RentalRepository, reminders: RentalReminders, cars: CarRepository) = ExpireReservationUseCase(repo, reminders, cars)

    @Provides @Singleton
    fun finishRental(repo: RentalRepository, addTrip: AddTripUseCase, reminders: RentalReminders, cars: CarRepository) =
        FinishRentalUseCase(repo, addTrip, reminders, cars)
}

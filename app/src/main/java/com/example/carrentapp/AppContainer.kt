package com.example.carrentapp

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.room.Room
import com.example.carrentapp.data.CarRepositoryImpl
import com.example.carrentapp.data.SessionRepositoryImpl
import com.example.carrentapp.data.SettingsRepositoryImpl
import com.example.carrentapp.data.TripRepositoryImpl
import com.example.carrentapp.data.local.AppDatabase
import com.example.carrentapp.data.model.ApiConfig
import com.example.carrentapp.data.model.CarApi
import com.example.carrentapp.domain.repository.CarRepository
import com.example.carrentapp.domain.repository.RentalReminders
import com.example.carrentapp.domain.repository.RentalRepository
import com.example.carrentapp.domain.repository.SessionRepository
import com.example.carrentapp.domain.repository.SettingsRepository
import com.example.carrentapp.domain.repository.TripRepository
import com.example.carrentapp.domain.usecases.cars.GetAvailableCarsUseCase
import com.example.carrentapp.domain.usecases.login.GetUserEmailUseCase
import com.example.carrentapp.domain.usecases.login.IsLoggedInUseCase
import com.example.carrentapp.domain.usecases.login.LoginUseCase
import com.example.carrentapp.domain.usecases.login.LogoutUseCase
import com.example.carrentapp.domain.usecases.trip.AddTripUseCase
import com.example.carrentapp.domain.usecases.trip.CancelReservationUseCase
import com.example.carrentapp.domain.usecases.trip.ConfirmPickupUseCase
import com.example.carrentapp.domain.usecases.trip.ExpireReservationUseCase
import com.example.carrentapp.domain.usecases.trip.FinishRentalUseCase
import com.example.carrentapp.domain.usecases.trip.ObserveRentalUseCase
import com.example.carrentapp.domain.usecases.trip.ObserveTripsUseCase
import com.example.carrentapp.domain.usecases.trip.RefreshTripsUseCase
import com.example.carrentapp.domain.usecases.trip.ReserveCarUseCase
import com.example.carrentapp.presentation.cars.CarsViewModel
import com.example.carrentapp.presentation.maps.MapViewModel
import com.example.carrentapp.presentation.profile.ProfileViewModel
import com.example.carrentapp.data.SharedPrefsRentalRepository
import com.example.carrentapp.presentation.rental.RentalViewModel
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AppContainer(context: Context) {
    val sessionRepository: SessionRepository = SessionRepositoryImpl(context)
    val loginUseCase = LoginUseCase(sessionRepository)
    val isLoggedInUseCase = IsLoggedInUseCase(sessionRepository)
    val logoutUseCase = LogoutUseCase(sessionRepository)
    val getUserEmailUseCase = GetUserEmailUseCase(sessionRepository)

    private val database = Room.databaseBuilder(
        context.applicationContext, AppDatabase::class.java, "car_share.db"
    ).build()

    private val okHttp = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    private val carApi: CarApi = Retrofit.Builder()
        .baseUrl(ApiConfig.BASE_URL)
        .client(okHttp)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(CarApi::class.java)

    val carRepository: CarRepository = CarRepositoryImpl(carApi)
    val getAvailableCarsUseCase = GetAvailableCarsUseCase(carRepository)

    val carsViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
        initializer { CarsViewModel(getAvailableCarsUseCase) }
    }

    val mapViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
        initializer { MapViewModel(getAvailableCarsUseCase) }
    }

    val tripRepository: TripRepository = TripRepositoryImpl(database.tripDao())
    val observeTripsUseCase = ObserveTripsUseCase(tripRepository)
    val addTripUseCase = AddTripUseCase(tripRepository)
    val refreshTripsUseCase = RefreshTripsUseCase(tripRepository)

    val settingsRepository: SettingsRepository = SettingsRepositoryImpl(context)

    val rentalRepository: RentalRepository = SharedPrefsRentalRepository(context)
    val observeRentalUseCase = ObserveRentalUseCase(rentalRepository)
        val rentalReminders: RentalReminders = WorkManagerRentalReminders(context)

    val reserveCarUseCase = ReserveCarUseCase(rentalRepository, rentalReminders)
    val cancelReservationUseCase = CancelReservationUseCase(rentalRepository, rentalReminders)
    val confirmPickupUseCase = ConfirmPickupUseCase(rentalRepository, rentalReminders)
    val finishRentalUseCase = FinishRentalUseCase(rentalRepository, addTripUseCase, rentalReminders)

    val expireReservationUseCase = ExpireReservationUseCase(rentalRepository, rentalReminders)

    val profileViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            ProfileViewModel(
                getUserEmailUseCase,
                observeRentalUseCase,
                observeTripsUseCase,
                refreshTripsUseCase,
                logoutUseCase,
                settingsRepository
            )
        }
    }

    val rentalViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            RentalViewModel(
                observeRentalUseCase,
                reserveCarUseCase,
                cancelReservationUseCase,
                confirmPickupUseCase,
                finishRentalUseCase,
                settingsRepository
            )
        }
    }
}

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
import com.example.carrentapp.domain.repository.SessionRepository
import com.example.carrentapp.domain.repository.SettingsRepository
import com.example.carrentapp.domain.repository.TripRepository
import com.example.carrentapp.domain.usecases.AddTripUseCase
import com.example.carrentapp.domain.usecases.GetAvailableCarsUseCase
import com.example.carrentapp.domain.usecases.IsLoggedInUseCase
import com.example.carrentapp.domain.usecases.LoginUseCase
import com.example.carrentapp.domain.usecases.LogoutUseCase
import com.example.carrentapp.domain.usecases.ObserveTripsUseCase
import com.example.carrentapp.presentation.cars.CarsViewModel
import com.example.carrentapp.presentation.maps.MapViewModel
import com.example.carrentapp.presentation.profile.ProfileViewModel
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AppContainer(context: Context) {
    val sessionRepository: SessionRepository = SessionRepositoryImpl(context)
    val loginUseCase = LoginUseCase(sessionRepository)
    val isLoggedInUseCase = IsLoggedInUseCase(sessionRepository)
    val logoutUseCase = LogoutUseCase(sessionRepository)

    private val database = Room.databaseBuilder(
        context.applicationContext, AppDatabase::class.java, "car_share.db"
    ).build()

    private val okHttp = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    private val carApi: CarApi = Retrofit.Builder()
        .baseUrl(ApiConfig.BASE_URL)
        .client(okHttp)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(CarApi::class.java)

    val profileViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            ProfileViewModel(sessionRepository, logoutUseCase)
        }
    }

    val carRepository: CarRepository = CarRepositoryImpl(carApi)
    val getAvailableCarsUseCase = GetAvailableCarsUseCase(carRepository)

    val carsViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
        initializer { CarsViewModel(getAvailableCarsUseCase) }
    }
    val tripRepository: TripRepository = TripRepositoryImpl(database.tripDao())
    val observeTripsUseCase = ObserveTripsUseCase(tripRepository)
    val addTripUseCase = AddTripUseCase(tripRepository)

    val mapViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
        initializer { MapViewModel(getAvailableCarsUseCase) }
    }

    val settingsRepository: SettingsRepository = SettingsRepositoryImpl(context)
}
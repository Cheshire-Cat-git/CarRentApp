package com.example.carrentapp

import android.app.Application
import android.content.Context
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.room.Room
import com.example.carrentapp.data.CarRepositoryImpl
import com.example.carrentapp.data.SessionRepositoryImpl
import com.example.carrentapp.data.TripRepositoryImpl
import com.example.carrentapp.data.local.AppDatabase
import com.example.carrentapp.data.model.ApiConfig
import com.example.carrentapp.data.model.CarApi
import com.example.carrentapp.domain.repository.CarRepository
import com.example.carrentapp.domain.repository.SessionRepository
import com.example.carrentapp.domain.repository.TripRepository
import com.example.carrentapp.domain.usecases.AddTripUseCase
import com.example.carrentapp.domain.usecases.GetAvailableCarsUseCase
import com.example.carrentapp.domain.usecases.IsLoggedInUseCase
import com.example.carrentapp.domain.usecases.LoginUseCase
import com.example.carrentapp.domain.usecases.LogoutUseCase
import com.example.carrentapp.domain.usecases.ObserveTripsUseCase
import com.example.carrentapp.presentation.cars.CarsViewModel
import com.example.carrentapp.presentation.common.applyToApp
import com.example.carrentapp.presentation.maps.MapViewModel
import com.example.carrentapp.presentation.profile.ProfileViewModel
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class App : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.settingsRepository.getThemeMode().applyToApp()
    }
}
package com.example.carrentapp

import android.app.Application
import android.content.Context
import com.example.carrentapp.data.SessionRepositoryImpl
import com.example.carrentapp.domain.repository.SessionRepository
import com.example.carrentapp.domain.usecases.IsLoggedInUseCase
import com.example.carrentapp.domain.usecases.LoginUseCase
import com.example.carrentapp.domain.usecases.LogoutUseCase

class AppContainer(context: Context) {
    val sessionRepository: SessionRepository = SessionRepositoryImpl(context)
    val loginUseCase = LoginUseCase(sessionRepository)
    val isLoggedInUseCase = IsLoggedInUseCase(sessionRepository)
    val logoutUseCase = LogoutUseCase(sessionRepository)
}

class App : Application() {
    lateinit var container: AppContainer
    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
package com.example.carrentapp

import android.app.Application
import com.example.carrentapp.presentation.common.applyToApp

class App : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.settingsRepository.getThemeMode().applyToApp()
        Notifications.createChannels(this)
    }
}
package com.example.carrentapp

import android.app.Application
import androidx.lifecycle.ProcessLifecycleOwner
import com.example.carrentapp.domain.repository.SettingsRepository
import com.example.carrentapp.presentation.common.AppLock
import com.example.carrentapp.presentation.common.applyToApp
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class App : Application() {

    @Inject lateinit var settings: SettingsRepository
    @Inject lateinit var appLock: AppLock

    override fun onCreate() {
        super.onCreate()
        settings.getThemeMode().applyToApp()
        Notifications.createChannels(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(appLock)
    }
}

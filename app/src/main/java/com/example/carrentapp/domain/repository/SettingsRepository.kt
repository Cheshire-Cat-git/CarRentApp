package com.example.carrentapp.domain.repository

import com.example.carrentapp.data.model.ThemeMode

interface SettingsRepository {
    fun getThemeMode(): ThemeMode
    fun setThemeMode(mode: ThemeMode)

    fun isBiometricRequired(): Boolean
    fun setBiometricRequired(required: Boolean)
}

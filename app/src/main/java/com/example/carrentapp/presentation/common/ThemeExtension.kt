package com.example.carrentapp.presentation.common

import androidx.appcompat.app.AppCompatDelegate
import com.example.carrentapp.domain.model.ThemeMode

fun ThemeMode.toNightMode(): Int = when (this) {
    ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
    ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
    ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
}

fun ThemeMode.applyToApp() = AppCompatDelegate.setDefaultNightMode(toNightMode())

package com.example.carrentapp.presentation.common

import android.content.Context
import android.content.Intent
import com.example.carrentapp.App
import com.example.carrentapp.AppContainer
import com.example.carrentapp.presentation.auth.AuthActivity
import com.example.carrentapp.presentation.MainActivity

fun Context.appContainer(): AppContainer =
    (applicationContext as App).container

fun Context.openAuthScreen() {
    startActivity(
        Intent(this, AuthActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
    )
}

fun Context.openMainScreen() {
    startActivity(
        Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
    )
}
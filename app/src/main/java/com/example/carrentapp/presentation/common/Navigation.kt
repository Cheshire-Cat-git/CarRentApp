package com.example.carrentapp.presentation.common

import android.content.Context
import android.content.Intent
import com.example.carrentapp.presentation.auth.AuthActivity
import com.example.carrentapp.presentation.auth.AuthViewModel
import com.example.carrentapp.presentation.MainActivity

fun Context.openAuthScreen(signIn: Boolean = false) {
    startActivity(
        Intent(this, AuthActivity::class.java)
            .putExtra(AuthViewModel.EXTRA_SIGN_IN, signIn)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
    )
}

fun Context.openMainScreen() {
    startActivity(
        Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
    )
}

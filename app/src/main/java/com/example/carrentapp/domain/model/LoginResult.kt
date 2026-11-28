package com.example.carrentapp.domain.model

sealed interface LoginResult {
    data object Success : LoginResult
    data class Invalid(val emailInvalid: Boolean, val passwordInvalid: Boolean) : LoginResult
}

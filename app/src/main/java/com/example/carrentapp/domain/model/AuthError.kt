package com.example.carrentapp.domain.model

enum class AuthError { INVALID_CREDENTIALS, EMAIL_ALREADY_IN_USE, WEAK_PASSWORD, NETWORK, UNKNOWN }

class AuthException(val error: AuthError) : Exception()

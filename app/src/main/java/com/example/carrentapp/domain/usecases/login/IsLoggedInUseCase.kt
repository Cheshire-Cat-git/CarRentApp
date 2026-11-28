package com.example.carrentapp.domain.usecases.login

import com.example.carrentapp.domain.repository.SessionRepository

class IsLoggedInUseCase(private val session: SessionRepository) {
    operator fun invoke(): Boolean = session.isLoggedIn()
}
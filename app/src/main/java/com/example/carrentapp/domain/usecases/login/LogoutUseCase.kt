package com.example.carrentapp.domain.usecases.login

import com.example.carrentapp.domain.repository.SessionRepository

class LogoutUseCase(private val session: SessionRepository) {
    operator fun invoke() = session.clear()
}
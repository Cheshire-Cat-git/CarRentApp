package com.example.carrentapp.domain.usecases.login

import com.example.carrentapp.domain.repository.SessionRepository

class GetUserEmailUseCase(private val session: SessionRepository) {
    operator fun invoke(): String? = session.getEmail()
}

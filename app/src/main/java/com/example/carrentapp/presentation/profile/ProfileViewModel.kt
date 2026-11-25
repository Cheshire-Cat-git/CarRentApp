package com.example.carrentapp.presentation.profile

import androidx.lifecycle.ViewModel
import com.example.carrentapp.domain.repository.SessionRepository
import com.example.carrentapp.domain.usecases.LogoutUseCase

class ProfileViewModel(
    private val sessionRepository: SessionRepository,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    val email: String
        get() = sessionRepository.getEmail() ?: ""

    fun onLogoutClick() {
        logoutUseCase()
    }
}
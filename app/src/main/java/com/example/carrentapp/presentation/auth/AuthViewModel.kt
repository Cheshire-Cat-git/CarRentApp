package com.example.carrentapp.presentation.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.carrentapp.domain.usecases.IsLoggedInUseCase
import com.example.carrentapp.domain.usecases.LoginResult
import com.example.carrentapp.domain.usecases.LoginUseCase

class AuthViewModel(
    private val login: LoginUseCase,
    private val isLoggedInUseCase: IsLoggedInUseCase
) : ViewModel() {

    private val _result = MutableLiveData<LoginResult>()
    val result: LiveData<LoginResult> = _result

    fun isLoggedIn() = isLoggedInUseCase()

    fun onLoginClick(email: String, password: String) {
        _result.value = login(email, password)
    }
}
package com.example.carrentapp.presentation.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carrentapp.domain.model.AuthError
import com.example.carrentapp.domain.usecases.login.AuthResult
import com.example.carrentapp.domain.usecases.login.GetUserEmailUseCase
import com.example.carrentapp.domain.usecases.login.IsLoggedInUseCase
import com.example.carrentapp.domain.usecases.login.SignInUseCase
import com.example.carrentapp.domain.usecases.login.SignUpUseCase
import com.example.carrentapp.presentation.common.AppLock
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AuthMode { SIGN_UP, SIGN_IN }

sealed interface AuthScreen {
    data object Locked : AuthScreen
    data class Form(val mode: AuthMode) : AuthScreen
}

data class AuthFormErrors(
    val email: Boolean = false,
    val password: Boolean = false,
    val confirm: Boolean = false
)

enum class AuthMessage { EMAIL_IN_USE, WEAK_PASSWORD, INVALID_CREDENTIALS, NETWORK, UNKNOWN }

sealed interface AuthEvent {
    data object NavigateToMain : AuthEvent
    data class Message(val message: AuthMessage) : AuthEvent
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val signUp: SignUpUseCase,
    private val signIn: SignInUseCase,
    isLoggedIn: IsLoggedInUseCase,
    getUserEmail: GetUserEmailUseCase,
    private val appLock: AppLock
) : ViewModel() {

    val email: String = getUserEmail().orEmpty()

    private val _screen = MutableLiveData<AuthScreen>(
        when {
            isLoggedIn() -> AuthScreen.Locked
            savedStateHandle.get<Boolean>(EXTRA_SIGN_IN) == true -> AuthScreen.Form(AuthMode.SIGN_IN)
            else -> AuthScreen.Form(AuthMode.SIGN_UP)
        }
    )
    val screen: LiveData<AuthScreen> = _screen

    private val _errors = MutableLiveData(AuthFormErrors())
    val errors: LiveData<AuthFormErrors> = _errors

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _events = Channel<AuthEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun isLoggedIn(): Boolean = appLock.isUnlocked

    fun onUnlocked() {
        appLock.unlock()
        _events.trySend(AuthEvent.NavigateToMain)
    }

    fun onUsePasswordClick() {
        _errors.value = AuthFormErrors()
        _screen.value = AuthScreen.Form(AuthMode.SIGN_IN)
    }

    fun onSwitchModeClick() {
        val current = _screen.value as? AuthScreen.Form ?: return
        _errors.value = AuthFormErrors()
        _screen.value = AuthScreen.Form(
            if (current.mode == AuthMode.SIGN_UP) AuthMode.SIGN_IN else AuthMode.SIGN_UP
        )
    }

    fun onFieldEdited() {
        if (_errors.value != AuthFormErrors()) _errors.value = AuthFormErrors()
    }

    fun onSubmit(email: String, password: String, confirm: String) {
        val form = _screen.value as? AuthScreen.Form ?: return
        if (_isLoading.value == true) return

        viewModelScope.launch {
            _isLoading.value = true
            val result = when (form.mode) {
                AuthMode.SIGN_UP -> signUp(email, password, confirm)
                AuthMode.SIGN_IN -> signIn(email, password)
            }
            _isLoading.value = false

            when (result) {
                AuthResult.Success -> {
                    _errors.value = AuthFormErrors()
                    appLock.unlock()
                    _events.send(AuthEvent.NavigateToMain)
                }
                is AuthResult.InvalidInput -> _errors.value = AuthFormErrors(
                    email = result.emailInvalid,
                    password = result.passwordInvalid,
                    confirm = result.confirmInvalid
                )
                is AuthResult.Failure -> _events.send(AuthEvent.Message(result.error.toMessage()))
            }
        }
    }

    private fun AuthError.toMessage(): AuthMessage = when (this) {
        AuthError.EMAIL_ALREADY_IN_USE -> AuthMessage.EMAIL_IN_USE
        AuthError.WEAK_PASSWORD -> AuthMessage.WEAK_PASSWORD
        AuthError.INVALID_CREDENTIALS -> AuthMessage.INVALID_CREDENTIALS
        AuthError.NETWORK -> AuthMessage.NETWORK
        AuthError.UNKNOWN -> AuthMessage.UNKNOWN
    }

    companion object {
        const val EXTRA_SIGN_IN = "signIn"
    }
}

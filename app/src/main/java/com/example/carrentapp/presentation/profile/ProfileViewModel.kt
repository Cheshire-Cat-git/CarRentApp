package com.example.carrentapp.presentation.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.carrentapp.domain.model.ThemeMode
import com.example.carrentapp.domain.model.Trip
import com.example.carrentapp.domain.repository.SettingsRepository
import com.example.carrentapp.domain.usecases.login.GetUserEmailUseCase
import com.example.carrentapp.domain.usecases.login.LogoutUseCase
import com.example.carrentapp.domain.usecases.trip.ObserveRentalUseCase
import com.example.carrentapp.domain.usecases.trip.ObserveTripsUseCase
import com.example.carrentapp.domain.usecases.trip.RefreshTripsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class TripSummary(val count: Int, val total: Double)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    getUserEmail: GetUserEmailUseCase,
    observeRental: ObserveRentalUseCase,
    observeTrips: ObserveTripsUseCase,
    private val refreshTrips: RefreshTripsUseCase,
    private val logout: LogoutUseCase,
    private val settings: SettingsRepository
) : ViewModel() {

    val email: String = getUserEmail().orEmpty()
    val hasRental: LiveData<Boolean> = observeRental().map { it != null }.asLiveData()
    private val _themeMode = MutableLiveData(settings.getThemeMode())
    val themeMode: LiveData<ThemeMode> = _themeMode

    private val _biometricRequired = MutableLiveData(settings.isBiometricRequired())
    val biometricRequired: LiveData<Boolean> = _biometricRequired
    val trips: LiveData<List<Trip>> = observeTrips().asLiveData()

    val summary: LiveData<TripSummary> = trips.map { list ->
        TripSummary(count = list.size, total = list.sumOf { it.cost })
    }

    private val _isRefreshing = MutableLiveData(false)
    val isRefreshing: LiveData<Boolean> = _isRefreshing

    private val _errors = Channel<Unit>(Channel.BUFFERED)
    val errors = _errors.receiveAsFlow()

    private var refreshJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        if (refreshJob?.isActive == true) return

        refreshJob = viewModelScope.launch {
            _isRefreshing.value = true
            refreshTrips().onFailure { _errors.send(Unit) }
            _isRefreshing.value = false
        }
    }

    fun onThemeSelected(mode: ThemeMode) {
        settings.setThemeMode(mode)
        _themeMode.value = mode
    }

    fun onBiometricRequiredChanged(required: Boolean) {
        settings.setBiometricRequired(required)
        _biometricRequired.value = required
    }

    fun onLogoutClick() = logout()
}

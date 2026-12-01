package com.example.carrentapp.presentation.rental

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.carrentapp.domain.model.Car
import com.example.carrentapp.domain.model.FinishResult
import com.example.carrentapp.domain.model.Rental
import com.example.carrentapp.domain.model.ReserveResult
import com.example.carrentapp.domain.repository.SettingsRepository
import com.example.carrentapp.domain.usecases.trip.CancelReservationUseCase
import com.example.carrentapp.domain.usecases.trip.ConfirmPickupUseCase
import com.example.carrentapp.domain.usecases.trip.FinishRentalUseCase
import com.example.carrentapp.domain.usecases.trip.ObserveRentalUseCase
import com.example.carrentapp.domain.usecases.trip.ReserveCarUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

@HiltViewModel
class RentalViewModel @Inject constructor(
    observeRental: ObserveRentalUseCase,
    private val reserveCar: ReserveCarUseCase,
    private val cancelReservation: CancelReservationUseCase,
    private val confirmPickup: ConfirmPickupUseCase,
    private val finishRental: FinishRentalUseCase,
    private val settings: SettingsRepository
) : ViewModel() {

    val rental: LiveData<Rental?> = observeRental().asLiveData()

    private val _isFinishing = MutableLiveData(false)
    val isFinishing: LiveData<Boolean> = _isFinishing

    private val _events = Channel<RentalEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    suspend fun onReserveClick(car: Car) {
        when (reserveCar(car)) {
            ReserveResult.Success -> Unit
            ReserveResult.AlreadyHasRental ->
                _events.trySend(RentalEvent.Message(RentalMessage.ALREADY_HAS_RENTAL))
        }
    }

    suspend fun onCancelReservationClick() = cancelReservation()

    suspend fun onPickupClick() {
        if (settings.isBiometricRequired()) {
            _events.trySend(RentalEvent.RequestBiometric)
        } else {
            onPickupConfirmed()
        }
    }

    suspend fun onPickupConfirmed() {
        if (confirmPickup()) {
            _events.trySend(RentalEvent.RentalStarted)
        } else {
            _events.trySend(RentalEvent.Message(RentalMessage.RESERVATION_INACTIVE))
        }
    }

    fun onFinishClick() {
        if (_isFinishing.value == true) return

        viewModelScope.launch {
            _isFinishing.value = true
            when (finishRental()) {
                FinishResult.Saved -> {
                    _events.send(RentalEvent.RentalStopped)
                    _events.send(RentalEvent.Message(RentalMessage.TRIP_SAVED))
                }
                FinishResult.SaveFailed -> {
                    _events.send(RentalEvent.RentalStopped)
                    _events.send(RentalEvent.Message(RentalMessage.SAVE_FAILED))
                }
                FinishResult.NothingToFinish -> Unit
            }
            _isFinishing.value = false
        }
    }
}

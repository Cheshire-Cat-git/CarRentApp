package com.example.carrentapp.presentation.maps

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carrentapp.domain.model.Car
import com.example.carrentapp.domain.usecases.cars.GetAvailableCarsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
@HiltViewModel
class MapViewModel @Inject constructor(
    private val getAvailableCars: GetAvailableCarsUseCase
) : ViewModel() {

    private val _cars = MutableLiveData<List<Car>>(emptyList())
    val cars: LiveData<List<Car>> = _cars

    private val _sheetCar = MutableLiveData<Car?>(null)
    val sheetCar: LiveData<Car?> = _sheetCar

    private val _errors = Channel<Unit>(Channel.BUFFERED)
    val errors = _errors.receiveAsFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    fun load() {
        if (loadJob?.isActive == true) return

        loadJob = viewModelScope.launch {
            getAvailableCars().fold(
                onSuccess = { _cars.value = it },
                onFailure = { _errors.send(Unit) }
            )
        }
    }

    fun onMarkerClick(car: Car) {
        _sheetCar.value = car
    }

    fun onSheetDismissed() {
        _sheetCar.value = null
    }
}

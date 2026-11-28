package com.example.carrentapp.presentation.maps

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carrentapp.data.model.Car
import com.example.carrentapp.domain.usecases.cars.GetAvailableCarsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class MapViewModel(
    private val getAvailableCars: GetAvailableCarsUseCase
) : ViewModel() {

    private val _cars = MutableLiveData<List<Car>>(emptyList())
    val cars: LiveData<List<Car>> = _cars
    private val _sheetCar = MutableLiveData<Car?>(null)
    val sheetCar: LiveData<Car?> = _sheetCar
    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading
    private val _errors = Channel<Unit>(Channel.BUFFERED)
    val errors = _errors.receiveAsFlow()
    private var loadJob: Job? = null

    init {
        load()
    }

    fun load() {
        if (loadJob?.isActive == true) return

        loadJob = viewModelScope.launch {
            _isLoading.value = true
            getAvailableCars()
                .onSuccess { cars ->
                    _cars.value = cars
                    _sheetCar.value = _sheetCar.value?.let { selected ->
                        cars.firstOrNull { it.id == selected.id }
                    }
                }
                .onFailure { _errors.send(Unit) }
            _isLoading.value = false
        }
    }

    fun onCarSelected(car: Car) {
        _sheetCar.value = car
    }

    fun onSheetDismissed() {
        _sheetCar.value = null
    }
}
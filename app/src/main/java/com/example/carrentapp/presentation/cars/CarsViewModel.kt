package com.example.carrentapp.presentation.cars

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carrentapp.data.model.Car
import com.example.carrentapp.data.model.CarListItem
import com.example.carrentapp.data.model.CarSection
import com.example.carrentapp.domain.repository.CarUiState
import com.example.carrentapp.domain.usecases.cars.GetAvailableCarsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch


class CarsViewModel(
    private val getAvailableCars: GetAvailableCarsUseCase
) : ViewModel() {

    private val _state = MutableLiveData<CarUiState>(CarUiState.Loading)
    val state: LiveData<CarUiState> = _state

    private val _isRefreshing = MutableLiveData(false)
    val isRefreshing: LiveData<Boolean> = _isRefreshing
    private val _errors = Channel<Unit>(Channel.BUFFERED)
    val errors = _errors.receiveAsFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    fun load(fromSwipe: Boolean = false) {
        if (loadJob?.isActive == true) return

        loadJob = viewModelScope.launch {
            val hasContent = _state.value is CarUiState.Content

            if (fromSwipe) {
                _isRefreshing.value = true
            } else if (!hasContent) {
                _state.value = CarUiState.Loading
            }

            getAvailableCars().fold(
                onSuccess = { cars ->
                    _state.value =
                        if (cars.isEmpty()) CarUiState.Empty
                        else CarUiState.Content(buildItems(cars))
                },
                onFailure = {
                    if (hasContent) _errors.send(Unit) else _state.value = CarUiState.Error
                }
            )

            _isRefreshing.value = false
        }
    }

    private fun buildItems(cars: List<Car>): List<CarListItem> {
        val electric = cars.filter { it.isElectric }
        val fuel = cars.filterNot { it.isElectric }
        return buildList {
            if (electric.isNotEmpty()) {
                add(CarListItem.Header(CarSection.ELECTRIC))
                electric.forEach { add(CarListItem.CarRow(it)) }
            }
            if (fuel.isNotEmpty()) {
                add(CarListItem.Header(CarSection.FUEL))
                fuel.forEach { add(CarListItem.CarRow(it)) }
            }
        }
    }
}

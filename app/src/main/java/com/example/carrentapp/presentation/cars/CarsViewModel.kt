package com.example.carrentapp.presentation.cars

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carrentapp.domain.model.Car
import com.example.carrentapp.domain.model.CarListItem
import com.example.carrentapp.domain.model.CarSection
import com.example.carrentapp.domain.model.CarUiState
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
        load(fromSwipe = false)
    }

    fun load(fromSwipe: Boolean = false) {
        if (loadJob?.isActive == true) return

        loadJob = viewModelScope.launch {
            if (fromSwipe) _isRefreshing.value = true

            getAvailableCars().fold(
                onSuccess = { cars ->
                    val items = buildListItems(cars)
                    _state.value = if (items.isEmpty()) CarUiState.Empty else CarUiState.Content(items)
                },
                onFailure = {
                    if (fromSwipe) {
                        _errors.send(Unit)
                    } else if (_state.value !is CarUiState.Content) {
                        _state.value = CarUiState.Error
                    }
                }
            )

            if (fromSwipe) _isRefreshing.value = false
        }
    }

    private fun buildListItems(cars: List<Car>): List<CarListItem> {
        val electrics = cars.filter { it.isElectric }
        val fuels = cars.filter { !it.isElectric }

        val result = mutableListOf<CarListItem>()

        if (electrics.isNotEmpty()) {
            result.add(CarListItem.Header(CarSection.ELECTRIC))
            electrics.forEach { result.add(CarListItem.CarRow(it)) }
        }

        if (fuels.isNotEmpty()) {
            result.add(CarListItem.Header(CarSection.FUEL))
            fuels.forEach { result.add(CarListItem.CarRow(it)) }
        }

        return result
    }
}

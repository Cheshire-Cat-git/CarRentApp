package com.example.carrentapp.domain

import com.example.carrentapp.data.model.CarListItem

sealed interface CarsUiState {
    data object Loading : CarsUiState
    data class Content(val items: List<CarListItem>) : CarsUiState
    data object Empty : CarsUiState
    data object Error : CarsUiState
}
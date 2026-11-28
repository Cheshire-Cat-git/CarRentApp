package com.example.carrentapp.domain.model

sealed interface CarUiState {
    data object Loading : CarUiState
    data class Content(val items: List<CarListItem>) : CarUiState
    data object Empty : CarUiState
    data object Error : CarUiState
}

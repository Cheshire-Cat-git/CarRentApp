package com.example.carrentapp.domain.model

sealed interface ReserveResult {
    data object Success : ReserveResult
    data object AlreadyHasRental : ReserveResult
}

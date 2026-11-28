package com.example.carrentapp.domain.repository

sealed interface ReserveResult {
    data object Success : ReserveResult
    data object AlreadyHasRental : ReserveResult
}
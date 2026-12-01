package com.example.carrentapp.presentation.rental

sealed interface RentalEvent {
    data object RequestBiometric : RentalEvent
    data object RentalStarted : RentalEvent
    data object RentalStopped : RentalEvent
    data class Message(val message: RentalMessage) : RentalEvent
}
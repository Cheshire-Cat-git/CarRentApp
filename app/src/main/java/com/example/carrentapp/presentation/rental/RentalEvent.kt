package com.example.carrentapp.presentation.rental

sealed interface RentalEvent {
    data object RequestBiometric : RentalEvent
    data object RentalStarted : RentalEvent      // запустить foreground-сервис
    data object RentalStopped : RentalEvent      // остановить foreground-сервис
    data class Message(val message: RentalMessage) : RentalEvent
}
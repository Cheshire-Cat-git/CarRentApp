package com.example.carrentapp.domain.model

sealed interface CarListItem {
    data class Header(val section: CarSection) : CarListItem
    data class CarRow(val car: Car) : CarListItem
}

package com.example.carrentapp.data.model

enum class CarSection { ELECTRIC, FUEL }

sealed interface CarListItem {
    data class Header(val section: CarSection) : CarListItem
    data class CarRow(val car: Car) : CarListItem
}
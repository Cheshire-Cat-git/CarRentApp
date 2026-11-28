package com.example.carrentapp.presentation.cars

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.carrentapp.domain.model.Car

class SelectedCarViewModel : ViewModel() {

    private val _selectedCar = MutableLiveData<Car?>(null)
    val selectedCar: LiveData<Car?> = _selectedCar

    fun select(car: Car) {
        _selectedCar.value = car
    }
}

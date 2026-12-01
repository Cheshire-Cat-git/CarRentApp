package com.example.carrentapp.presentation.cars

import com.example.carrentapp.domain.model.Car
import com.example.carrentapp.domain.model.CarListItem

interface CarsContract {

    interface View {
        fun showLoading()
        fun showCars(items: List<CarListItem>)
        fun showEmpty()
        fun showError()
        fun showRefreshing(refreshing: Boolean)
        fun showRefreshError()
        fun openDetails(car: Car)
    }

    interface Presenter {
        fun attach(view: View)
        fun detach()
        fun destroy()
        fun onRefresh()
        fun onRetry()
        fun onCarClicked(car: Car)
    }
}

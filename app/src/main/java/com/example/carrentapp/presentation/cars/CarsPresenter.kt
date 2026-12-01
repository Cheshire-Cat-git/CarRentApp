package com.example.carrentapp.presentation.cars

import com.example.carrentapp.domain.model.Car
import com.example.carrentapp.domain.model.CarListItem
import com.example.carrentapp.domain.model.CarSection
import com.example.carrentapp.domain.usecases.cars.GetAvailableCarsRxUseCase
import com.example.carrentapp.presentation.common.AppSchedulers
import io.reactivex.rxjava3.disposables.CompositeDisposable
import javax.inject.Inject

class CarsPresenter @Inject constructor(
    private val getAvailableCars: GetAvailableCarsRxUseCase,
    private val schedulers: AppSchedulers
) : CarsContract.Presenter {

    private var view: CarsContract.View? = null
    private val disposables = CompositeDisposable()

    private var items: List<CarListItem>? = null
    private var isLoading = false
    private var hasError = false

    override fun attach(view: CarsContract.View) {
        this.view = view
        if (items == null && !isLoading) load() else render()
    }

    override fun detach() {
        view = null
    }

    override fun destroy() {
        disposables.clear()
        view = null
    }

    override fun onRefresh() = load()

    override fun onRetry() = load()

    override fun onCarClicked(car: Car) {
        view?.openDetails(car)
    }

    private fun load() {
        if (isLoading) return
        isLoading = true
        hasError = false
        render()

        disposables.add(
            getAvailableCars()
                .map { cars -> buildItems(cars) }
                .subscribeOn(schedulers.io)
                .observeOn(schedulers.main)
                .subscribe(
                    { result ->
                        isLoading = false
                        items = result
                        render()
                    },
                    {
                        isLoading = false
                        if (items != null) {
                            render()
                            view?.showRefreshError()
                        } else {
                            hasError = true
                            render()
                        }
                    }
                )
        )
    }

    private fun render() {
        val v = view ?: return
        val current = items

        v.showRefreshing(isLoading && current != null)

        when {
            current == null && isLoading -> v.showLoading()
            current == null && hasError -> v.showError()
            current == null -> Unit
            current.isEmpty() -> v.showEmpty()
            else -> v.showCars(current)
        }
    }

    private fun buildItems(cars: List<Car>): List<CarListItem> {
        val electric = cars.filter { it.isElectric }
        val fuel = cars.filterNot { it.isElectric }
        return buildList {
            if (electric.isNotEmpty()) {
                add(CarListItem.Header(CarSection.ELECTRIC))
                electric.forEach { add(CarListItem.CarRow(it)) }
            }
            if (fuel.isNotEmpty()) {
                add(CarListItem.Header(CarSection.FUEL))
                fuel.forEach { add(CarListItem.CarRow(it)) }
            }
        }
    }
}

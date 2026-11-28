package com.example.carrentapp.presentation.cars

import android.os.Bundle
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.carrentapp.R
import com.example.carrentapp.databinding.FragmentCarDetailBinding
import com.example.carrentapp.domain.model.Car
import com.example.carrentapp.domain.model.Rental
import com.example.carrentapp.domain.model.RentalStatus
import com.example.carrentapp.domain.model.calculateCost
import com.example.carrentapp.domain.model.reservationExpiresAt
import com.example.carrentapp.presentation.common.appContainer
import com.example.carrentapp.presentation.rental.RentalViewModel
import kotlinx.coroutines.launch

class CarDetailFragment : Fragment() {

    private var _binding: FragmentCarDetailBinding? = null
    private val binding get() = _binding!!

    private val selectedCarViewModel: SelectedCarViewModel by activityViewModels()
    private val rentalViewModel: RentalViewModel by activityViewModels {
        requireContext().appContainer().rentalViewModelFactory
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCarDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.reserveButton.setOnClickListener {
            selectedCarViewModel.selectedCar.value?.let { car ->
                viewLifecycleOwner.lifecycleScope.launch {
                    rentalViewModel.onReserveClick(car)
                }
            }
        }
        binding.cancelButton.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                rentalViewModel.onCancelReservationClick()
            }
        }
        binding.pickupButton.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                rentalViewModel.onPickupClick()
            }
        }
        binding.finishButton.setOnClickListener {
            rentalViewModel.onFinishClick()
        }

        selectedCarViewModel.selectedCar.observe(viewLifecycleOwner) { car ->
            when {
                car != null -> {
                    showCar(car)
                    renderRental()
                }
                else -> findNavController().navigateUp()
            }
        }

        rentalViewModel.rental.observe(viewLifecycleOwner) { renderRental() }
        rentalViewModel.isFinishing.observe(viewLifecycleOwner) { renderRental() }
    }

    private fun showCar(car: Car) = with(binding) {
        content.isVisible = true
        emptyText.isVisible = false

        model.text = car.model
        price.text = getString(R.string.car_price_per_minute, car.pricePerMinute)
        type.text = if (car.isElectric) getString(R.string.cars_section_electric) else getString(R.string.cars_section_fuel)

        Glide.with(image)
            .load(car.imageUrl)
            .placeholder(R.drawable.ic_car)
            .error(R.drawable.ic_car)
            .centerCrop()
            .into(image)
    }

    private fun renderRental() {
        val car = selectedCarViewModel.selectedCar.value ?: return
        val rental = rentalViewModel.rental.value
        val mine = rental?.takeIf { it.carId == car.id }
        val isFinishing = rentalViewModel.isFinishing.value == true

        with(binding) {
            reserveButton.isVisible = false
            pickupButton.isVisible = false
            cancelButton.isVisible = false
            finishButton.isVisible = false
            rentalNote.isVisible = false
            rentalCard.isVisible = mine != null
            stopTimer()

            when {
                rental == null -> {
                    reserveButton.isVisible = true
                    reserveButton.isEnabled = true
                }

                mine == null -> {
                    reserveButton.isVisible = true
                    reserveButton.isEnabled = false
                    rentalNote.isVisible = true
                    rentalNote.text = getString(R.string.rental_other_car, rental.carModel)
                }

                mine.status == RentalStatus.RESERVED -> {
                    rentalStatus.setText(R.string.rental_status_reserved)
                    showCountdown(mine)
                    rentalEstimate.isVisible = false
                    pickupButton.isVisible = true
                    cancelButton.isVisible = true
                }

                mine.finishedAt == null -> {
                    rentalStatus.setText(R.string.rental_status_active)
                    showTimer(mine, running = true)
                    finishButton.isVisible = true
                    finishButton.isEnabled = !isFinishing
                    finishButton.setText(R.string.car_finish)
                }

                else -> {
                    rentalStatus.setText(R.string.rental_status_unsaved)
                    showTimer(mine, running = false)
                    finishButton.isVisible = true
                    finishButton.isEnabled = !isFinishing
                    finishButton.setText(R.string.car_save_trip)
                }
            }
        }
    }

    private fun showTimer(rental: Rental, running: Boolean) = with(binding) {
        rentalTimer.isCountDown = false
        val startedAt = rental.startedAt ?: return
        val endAt = rental.finishedAt ?: System.currentTimeMillis()

        rentalTimer.isVisible = true
        rentalEstimate.isVisible = true

        rentalTimer.base = SystemClock.elapsedRealtime() - (endAt - startedAt)
        updateEstimate(rental, endAt)

        if (running) {
            rentalTimer.start()
            rentalTimer.setOnChronometerTickListener {
                updateEstimate(rental, System.currentTimeMillis())
            }
        } else {
            rentalTimer.stop()
            rentalTimer.setOnChronometerTickListener(null)
        }
    }

    private fun updateEstimate(rental: Rental, endAt: Long) {
        val startedAt = rental.startedAt ?: return
        val cost = calculateCost(rental.pricePerMinute, startedAt, endAt)
        binding.rentalEstimate.text = getString(R.string.rental_cost_estimate, cost)
    }

    private fun stopTimer() {
        binding.rentalTimer.stop()
        binding.rentalTimer.setOnChronometerTickListener(null)
    }

    private fun showCountdown(rental: Rental) = with(binding) {
        val remaining = (rental.reservationExpiresAt() - System.currentTimeMillis()).coerceAtLeast(0)

        rentalTimer.isVisible = true
        rentalTimer.isCountDown = true
        rentalTimer.base = SystemClock.elapsedRealtime() + remaining
        rentalTimer.start()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

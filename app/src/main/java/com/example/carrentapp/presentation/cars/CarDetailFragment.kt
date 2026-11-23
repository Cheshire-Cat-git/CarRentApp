package com.example.carrentapp.presentation.cars

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.carrentapp.R
import com.example.carrentapp.data.model.Car
import com.example.carrentapp.databinding.FragmentCarDetailBinding

class CarDetailFragment : Fragment() {

    private var _binding: FragmentCarDetailBinding? = null
    private val binding get() = _binding!!

    private val selectedCarViewModel: SelectedCarViewModel by activityViewModels()
    private val isTwoPane: Boolean get() = parentFragment is CarsFragment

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

        selectedCarViewModel.selectedCar.observe(viewLifecycleOwner) { car ->
            when {
                car != null -> showCar(car)
                isTwoPane -> showEmptyState()
                // Телефон, а выбранной машины нет (например, процесс был перезапущен)
                else -> findNavController().navigateUp()
            }
        }
    }

    private fun showCar(car: Car) = with(binding) {
        content.isVisible = true
        emptyText.isVisible = false

        model.text = car.model
        price.text = getString(R.string.car_price_per_minute, car.pricePerMinute)
        type.setText(if (car.isElectric) R.string.cars_section_electric else R.string.cars_section_fuel)

        Glide.with(image)
            .load(car.imageUrl)
            .placeholder(R.drawable.ic_car)
            .error(R.drawable.ic_car)
            .centerCrop()
            .into(image)
    }

    private fun showEmptyState() = with(binding) {
        content.isVisible = false
        emptyText.isVisible = true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
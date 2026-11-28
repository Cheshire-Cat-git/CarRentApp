package com.example.carrentapp.presentation.cars

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.carrentapp.R
import com.example.carrentapp.data.model.Car
import com.example.carrentapp.databinding.FragmentCarsBinding
import com.example.carrentapp.domain.repository.CarUiState
import com.example.carrentapp.presentation.common.appContainer
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class CarsFragment : Fragment() {

    private var _binding: FragmentCarsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CarsViewModel by viewModels {
        requireContext().appContainer().carsViewModelFactory
    }

    private val selectedCarViewModel: SelectedCarViewModel by activityViewModels()

    private val adapter = CarsAdapter { car -> onCarClicked(car) }

    private fun onCarClicked(car: Car) {
        selectedCarViewModel.select(car)
            findNavController().navigate(R.id.action_cars_to_details)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCarsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.carsList.adapter = adapter
        binding.swipeRefresh.setOnRefreshListener { viewModel.load(fromSwipe = true) }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                is CarUiState.Content -> {
                    adapter.submitList(state.items)
                    binding.emptyText.isVisible = false
                }
                is CarUiState.Empty -> {
                    adapter.submitList(emptyList())
                    binding.emptyText.isVisible = true
                }
                is CarUiState.Loading -> {
                    // Handled by swipeRefresh
                }
                is CarUiState.Error -> {
                    adapter.submitList(emptyList())
                    binding.emptyText.isVisible = true
                }
            }
        }

        viewModel.isRefreshing.observe(viewLifecycleOwner) { refreshing ->
            binding.swipeRefresh.isRefreshing = refreshing
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.errors.collect {
                    Snackbar.make(binding.root, R.string.cars_error, Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.carsList.adapter = null
        _binding = null
    }
}
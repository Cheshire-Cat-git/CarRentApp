package com.example.carrentapp.presentation.cars

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.carrentapp.R
import com.example.carrentapp.databinding.FragmentCarsBinding
import com.example.carrentapp.domain.model.Car
import com.example.carrentapp.domain.model.CarListItem
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class CarsFragment : Fragment(), CarsContract.View {

    private var _binding: FragmentCarsBinding? = null
    private val binding get() = _binding!!

    @Inject lateinit var presenter: CarsPresenter

    private val selectedCarViewModel: SelectedCarViewModel by activityViewModels()

    private val adapter = CarsAdapter { car -> presenter.onCarClicked(car) }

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
        binding.swipeRefresh.setOnRefreshListener { presenter.onRefresh() }

        presenter.attach(this)
    }

    override fun showLoading() {
        binding.swipeRefresh.isRefreshing = true
        binding.emptyText.isVisible = false
    }

    override fun showCars(items: List<CarListItem>) {
        binding.swipeRefresh.isRefreshing = false
        binding.emptyText.isVisible = false
        binding.swipeRefresh.isVisible = true
        adapter.submitList(items)
    }

    override fun showEmpty() {
        binding.swipeRefresh.isRefreshing = false
        binding.swipeRefresh.isVisible = false
        binding.emptyText.isVisible = true
        binding.emptyText.setText(R.string.cars_empty)
    }

    override fun showError() {
        binding.swipeRefresh.isRefreshing = false
        binding.swipeRefresh.isVisible = false
        binding.emptyText.isVisible = true
        binding.emptyText.setText(R.string.cars_empty)
    }

    override fun showRefreshing(refreshing: Boolean) {
        binding.swipeRefresh.isRefreshing = refreshing
    }

    override fun showRefreshError() {
        Snackbar.make(binding.root, R.string.cars_error, Snackbar.LENGTH_LONG).show()
    }

    override fun openDetails(car: Car) {
        selectedCarViewModel.select(car)
        findNavController().navigate(R.id.action_cars_to_details)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        presenter.detach()
        binding.carsList.adapter = null
        _binding = null
    }

    override fun onDestroy() {
        super.onDestroy()
        presenter.destroy()
    }
}

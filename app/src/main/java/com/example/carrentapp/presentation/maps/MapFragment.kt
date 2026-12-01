package com.example.carrentapp.presentation.maps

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
import com.bumptech.glide.Glide
import com.example.carrentapp.R
import com.example.carrentapp.databinding.FragmentMapBinding
import com.example.carrentapp.domain.model.Car
import com.example.carrentapp.presentation.cars.SelectedCarViewModel
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
@AndroidEntryPoint
class MapFragment : Fragment(), OnMapReadyCallback {

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MapViewModel by viewModels()

    private val selectedCarViewModel: SelectedCarViewModel by activityViewModels()

    private var googleMap: GoogleMap? = null
    private lateinit var sheetBehavior: BottomSheetBehavior<View>
    private lateinit var iconFactory: MarkerIconFactory

    private val markersMap = mutableMapOf<String, Marker>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        iconFactory = MarkerIconFactory(requireContext())

        checkGooglePlayServices()

        val mapFragment = childFragmentManager.findFragmentById(R.id.mapContainer) as? SupportMapFragment
        mapFragment?.getMapAsync(this)

        setupSheet()
        observeViewModel()
    }

    private fun checkGooglePlayServices() {
        val googleApiAvailability = GoogleApiAvailability.getInstance()
        val resultCode = googleApiAvailability.isGooglePlayServicesAvailable(requireContext())
        if (resultCode != ConnectionResult.SUCCESS) {
            if (googleApiAvailability.isUserResolvableError(resultCode)) {
                googleApiAvailability.getErrorDialog(this, resultCode, 9000)?.show()
            }
        }
    }

    private fun setupSheet() {
        sheetBehavior = BottomSheetBehavior.from(binding.carSheet)
        sheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN

        sheetBehavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(sheet: View, newState: Int) {
                when (newState) {
                    BottomSheetBehavior.STATE_HIDDEN -> {
                        updateMapPadding()
                        viewModel.onSheetDismissed()
                    }
                    BottomSheetBehavior.STATE_EXPANDED -> updateMapPadding()
                }
            }

            override fun onSlide(sheet: View, slideOffset: Float) = Unit
        })

        binding.sheetDetailsButton.setOnClickListener {
            val car = viewModel.sheetCar.value ?: return@setOnClickListener
            selectedCarViewModel.select(car)
            findNavController().navigate(R.id.action_map_to_details)
        }
    }

    private fun showSheet(car: Car) = with(binding) {
        sheetModel.text = car.model
        sheetType.text = if (car.isElectric) getString(R.string.cars_section_electric) else getString(R.string.cars_section_fuel)
        sheetPrice.text = getString(R.string.car_price_per_minute, car.pricePerMinute)

        Glide.with(sheetImage)
            .load(car.imageUrl)
            .placeholder(R.drawable.ic_car)
            .error(R.drawable.ic_car)
            .centerCrop()
            .into(sheetImage)

        sheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
    }

    private fun hideSheet() {
        sheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
    }

    private fun updateMapPadding() {
        val bottom =
            if (sheetBehavior.state == BottomSheetBehavior.STATE_EXPANDED) binding.carSheet.height else 0
        googleMap?.setPadding(0, 0, 0, bottom)
    }

    private fun setupMap(map: GoogleMap) {
        map.uiSettings.isZoomControlsEnabled = true
        map.uiSettings.isMapToolbarEnabled = false

        val initialPosition = LatLng(55.751244, 37.618423)
        map.moveCamera(
            CameraUpdateFactory.newCameraPosition(
                CameraPosition.Builder()
                    .target(initialPosition)
                    .zoom(10f)
                    .build()
            )
        )

        map.setOnMarkerClickListener { marker ->
            val car = marker.tag as? Car ?: return@setOnMarkerClickListener false
            viewModel.onMarkerClick(car)
            true
        }

        map.setOnMapClickListener {
            hideSheet()
        }
    }

    private fun renderCars(cars: List<Car>) {
        val map = googleMap ?: return

        val currentCarIds = cars.map { it.id }.toSet()
        val existingIds = markersMap.keys.toList()

        for (id in existingIds) {
            if (id !in currentCarIds) {
                markersMap.remove(id)?.remove()
            }
        }

        for (car in cars) {
            val position = LatLng(car.lat, car.lng)
            val icon = iconFactory.placeholder

            val existing = markersMap[car.id]
            if (existing != null) {
                existing.position = position
                existing.setIcon(icon)
                existing.tag = car
            } else {
                val marker = map.addMarker(
                    MarkerOptions()
                        .position(position)
                        .icon(icon)
                        .title(car.model)
                )
                if (marker != null) {
                    marker.tag = car
                    markersMap[car.id] = marker
                }
            }
        }
    }

    private fun observeViewModel() {
        viewModel.cars.observe(viewLifecycleOwner) { cars ->
            renderCars(cars)
            binding.progress.isVisible = false
        }

        viewModel.sheetCar.observe(viewLifecycleOwner) { car ->
            if (car != null) showSheet(car) else hideSheet()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.errors.collect {
                    binding.progress.isVisible = false
                    Snackbar.make(binding.root, R.string.map_load_error, Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        setupMap(map)
        viewModel.cars.value?.let { renderCars(it) }
    }

    override fun onDestroyView() {
        markersMap.clear()
        googleMap = null
        _binding = null
        super.onDestroyView()
    }
}

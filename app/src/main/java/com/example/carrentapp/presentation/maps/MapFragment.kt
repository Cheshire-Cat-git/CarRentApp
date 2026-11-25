package com.example.carrentapp.presentation.maps

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.example.carrentapp.R
import com.example.carrentapp.data.model.Car
import com.example.carrentapp.databinding.FragmentMapBinding
import com.example.carrentapp.presentation.cars.SelectedCarViewModel
import com.example.carrentapp.presentation.common.appContainer
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class MapFragment : Fragment() {

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MapViewModel by viewModels {
        requireContext().appContainer().mapViewModelFactory
    }
    private val selectedCarViewModel: SelectedCarViewModel by activityViewModels()

    private var googleMap: GoogleMap? = null
    private val iconFactory by lazy { MarkerIconFactory(requireContext()) }

    private lateinit var sheetBehavior: BottomSheetBehavior<LinearLayout>

    private val photoTargets = mutableListOf<CustomTarget<Bitmap>>()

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

        setupBottomSheet()

        val mapFragment =
            childFragmentManager.findFragmentById(R.id.mapContainer) as SupportMapFragment
        mapFragment.getMapAsync { map ->
            googleMap = map
            setupMap(map)
            showCars()
            updateMapPadding()
        }

        viewModel.cars.observe(viewLifecycleOwner) { showCars() }

        viewModel.sheetCar.observe(viewLifecycleOwner) { car ->
            if (car != null) showSheet(car) else hideSheet()
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progress.isVisible = loading
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.errors.collect { showLoadError() }
            }
        }
    }

    private fun setupBottomSheet() {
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

        map.setOnMarkerClickListener { marker ->
            (marker.tag as? Car)?.let { car ->
                viewModel.onCarSelected(car)
                map.animateCamera(CameraUpdateFactory.newLatLng(marker.position))
            }
            true
        }

        map.setOnMapClickListener { viewModel.onSheetDismissed() }
    }
    private fun showCars() {
        val map = googleMap ?: return
        val cars = viewModel.cars.value.orEmpty()

        clearPhotoTargets()
        map.clear()
        if (cars.isEmpty()) return

        val bounds = LatLngBounds.Builder()

        cars.forEach { car ->
            val position = LatLng(car.lat, car.lng)
            bounds.include(position)

            val marker = map.addMarker(
                MarkerOptions()
                    .position(position)
                    .title(car.model)
                    .icon(iconFactory.placeholder)
            )
            marker?.tag = car

            val url = car.imageUrl
            if (marker != null && !url.isNullOrBlank()) {
                loadPhotoIcon(marker, url)
            }
        }

        moveCameraToCars(map, cars, bounds.build())
    }

    private fun loadPhotoIcon(marker: Marker, url: String) {
        val target = object : CustomTarget<Bitmap>(iconFactory.photoSizePx, iconFactory.photoSizePx) {
            override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                marker.setIcon(iconFactory.fromPhoto(resource))
            }

            override fun onLoadCleared(placeholder: Drawable?) = Unit
        }
        photoTargets += target

        Glide.with(this)
            .asBitmap()
            .load(url)
            .circleCrop()
            .into(target)
    }

    private fun moveCameraToCars(map: GoogleMap, cars: List<Car>, bounds: LatLngBounds) {
        if (viewModel.sheetCar.value != null) return

        if (cars.size == 1) {
            val car = cars.first()
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(car.lat, car.lng), 14f))
        } else {
            val metrics = resources.displayMetrics
            val padding = (64 * metrics.density).toInt()
            map.moveCamera(
                CameraUpdateFactory.newLatLngBounds(
                    bounds, metrics.widthPixels, metrics.heightPixels, padding
                )
            )
        }
    }

    private fun showLoadError() {
        Snackbar.make(binding.root, R.string.map_load_error, Snackbar.LENGTH_LONG)
            .setAction(R.string.cars_retry) { viewModel.load() }
            .show()
    }

    private fun clearPhotoTargets() {
        photoTargets.forEach { Glide.with(this).clear(it) }
        photoTargets.clear()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        clearPhotoTargets()
        googleMap = null
        _binding = null
    }
}

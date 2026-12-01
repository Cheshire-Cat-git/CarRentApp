package com.example.carrentapp.presentation

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.carrentapp.R
import com.example.carrentapp.RentalService
import com.example.carrentapp.databinding.ActivityMainBinding
import com.example.carrentapp.domain.usecases.login.IsLoggedInUseCase
import com.example.carrentapp.presentation.common.AppLock
import com.example.carrentapp.presentation.common.BiometricAuthenticator
import com.example.carrentapp.presentation.common.openAuthScreen
import com.example.carrentapp.presentation.rental.RentalEvent
import com.example.carrentapp.presentation.rental.RentalMessage
import com.example.carrentapp.presentation.rental.RentalViewModel
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    @Inject lateinit var isLoggedInUseCase: IsLoggedInUseCase
    @Inject lateinit var appLock: AppLock

    private val rentalViewModel: RentalViewModel by viewModels()

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private val biometric by lazy { BiometricAuthenticator(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!isLoggedInUseCase() || !appLock.isUnlocked) {
            openAuthScreen()
            finish()
            return
        }

        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyWindowInsets()
        setupBottomNavigation()
        collectRentalEvents()
        keepServiceRunningDuringRental()
        requestNotificationPermissionIfNeeded()
        if (savedInstanceState == null) handleIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        if (!appLock.isUnlocked) {
            openAuthScreen()
            finish()
        }
    }

    private fun setupBottomNavigation() {
        val navHost = supportFragmentManager.findFragmentById(R.id.navHost) as NavHostFragment
        binding.bottomNav.setupWithNavController(navHost.navController)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent) {
        if (intent.action == ACTION_CONFIRM_PICKUP) {
            lifecycleScope.launch {
                rentalViewModel.onPickupClick()
            }
        }
    }

    private fun RentalMessage.toResId(): Int = when (this) {
        RentalMessage.ALREADY_HAS_RENTAL -> R.string.rental_already_active
        RentalMessage.TRIP_SAVED -> R.string.rental_trip_saved
        RentalMessage.SAVE_FAILED -> R.string.rental_save_failed
        RentalMessage.RESERVATION_INACTIVE -> R.string.rental_reservation_inactive
    }

    private fun collectRentalEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                rentalViewModel.events.collect { event ->
                    when (event) {
                        is RentalEvent.Message -> Snackbar.make(
                            binding.root,
                            event.message.toResId(),
                            Snackbar.LENGTH_SHORT
                        ).show()

                        RentalEvent.RequestBiometric -> biometric.authenticate(
                            title = getString(R.string.biometric_title),
                            subtitle = getString(R.string.biometric_subtitle),
                            onSuccess = {
                                lifecycleScope.launch {
                                    rentalViewModel.onPickupConfirmed()
                                }
                            },
                            onError = { msg ->
                                Snackbar.make(binding.root, msg, Snackbar.LENGTH_SHORT).show()
                            }
                        )

                        RentalEvent.RentalStarted -> {
                            RentalService.start(this@MainActivity)
                            Snackbar.make(binding.root, R.string.rental_status_active, Snackbar.LENGTH_SHORT).show()
                        }

                        RentalEvent.RentalStopped -> {
                            RentalService.stop(this@MainActivity)
                        }
                    }
                }
            }
        }
    }

    private fun keepServiceRunningDuringRental() {
        rentalViewModel.rental.observe(this) { rental ->
            if (rental != null && rental.finishedAt == null) {
                RentalService.start(this)
            } else {
                RentalService.stop(this)
            }
        }
    }

    private fun applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.navHost.setPadding(0, 0, 0, systemBars.bottom)
            insets
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    companion object {
        const val ACTION_CONFIRM_PICKUP = "com.example.carrentapp.action.CONFIRM_PICKUP"
    }
}

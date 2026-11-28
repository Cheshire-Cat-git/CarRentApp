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
import androidx.biometric.BiometricManager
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
import com.example.carrentapp.domain.model.RentalStatus
import com.example.carrentapp.presentation.common.BiometricAuthenticator
import com.example.carrentapp.presentation.common.appContainer
import com.example.carrentapp.presentation.common.openAuthScreen
import com.example.carrentapp.presentation.rental.RentalEvent
import com.example.carrentapp.presentation.rental.RentalMessage
import com.example.carrentapp.presentation.rental.RentalViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val rentalViewModel: RentalViewModel by viewModels {
        appContainer().rentalViewModelFactory
    }

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private val biometric by lazy { BiometricAuthenticator(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!appContainer().isLoggedInUseCase()) {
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

    private fun setupBottomNavigation() {
        val navHost = supportFragmentManager.findFragmentById(R.id.navHost) as NavHostFragment
        binding.bottomNav.setupWithNavController(navHost.navController)
    }

    private fun applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
    }

    private fun collectRentalEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                rentalViewModel.events.collect { event ->
                    when (event) {
                        RentalEvent.RequestBiometric -> confirmPickupWithBiometrics()
                        RentalEvent.RentalStarted -> RentalService.start(this@MainActivity)
                        RentalEvent.RentalStopped -> RentalService.stop(this@MainActivity)
                        is RentalEvent.Message -> showMessage(getString(event.message.toStringRes()))
                    }
                }
            }
        }
    }

    private fun confirmPickupWithBiometrics() {
        when (biometric.status()) {
            BiometricManager.BIOMETRIC_SUCCESS ->
                biometric.authenticate(
                    onSuccess = { lifecycleScope.launch { rentalViewModel.onPickupConfirmed() } },
                    onFailure = { showMessage(it) },
                )
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
                showMessage(getString(R.string.biometric_not_enrolled))
            else ->
                showMessage(getString(R.string.biometric_unavailable))
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.action == ACTION_CONFIRM_PICKUP) {
            lifecycleScope.launch {
                rentalViewModel.onPickupClick()
            }
        }
    }

    private fun RentalMessage.toStringRes(): Int = when (this) {
        RentalMessage.ALREADY_HAS_RENTAL -> R.string.rental_already_active
        RentalMessage.TRIP_SAVED -> R.string.rental_trip_saved
        RentalMessage.SAVE_FAILED -> R.string.rental_save_failed
        RentalMessage.RESERVATION_INACTIVE -> R.string.rental_reservation_inactive
    }

    private fun showMessage(text: String) {
        Snackbar.make(binding.root, text, Snackbar.LENGTH_LONG)
            .setAnchorView(binding.bottomNav)
            .show()
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

        val granted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun keepServiceRunningDuringRental() {
        rentalViewModel.rental.observe(this) { rental ->
            val needsService = rental != null && (
                    rental.status == RentalStatus.RESERVED ||
                            (rental.status == RentalStatus.ACTIVE && rental.finishedAt == null)
                    )
            if (needsService) RentalService.start(this)
        }
    }

    companion object {
        const val ACTION_CONFIRM_PICKUP = "com.example.carrentapp.action.CONFIRM_PICKUP"
    }
}

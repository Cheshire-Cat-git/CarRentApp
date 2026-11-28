package com.example.carrentapp.presentation

import android.content.Context
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.carrentapp.R
import com.example.carrentapp.databinding.ActivityMainBinding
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

    private val biometric by lazy { BiometricAuthenticator(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Охрана: без сессии в основное приложение не попадаем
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

    private fun RentalMessage.toStringRes(): Int = when (this) {
        RentalMessage.ALREADY_HAS_RENTAL -> R.string.rental_already_active
        RentalMessage.TRIP_SAVED -> R.string.rental_trip_saved
        RentalMessage.SAVE_FAILED -> R.string.rental_save_failed
    }

    private fun showMessage(text: String) {
        Snackbar.make(binding.root, text, Snackbar.LENGTH_LONG)
            .setAnchorView(binding.bottomNav)
            .show()
    }

    object RentalService {
        fun start(context: Context) = Unit
        fun stop(context: Context) = Unit
    }
}

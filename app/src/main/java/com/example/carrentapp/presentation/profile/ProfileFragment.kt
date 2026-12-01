package com.example.carrentapp.presentation.profile

import android.content.ClipData
import android.content.ClipboardManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.carrentapp.R
import com.example.carrentapp.databinding.FragmentProfileBinding
import com.example.carrentapp.domain.model.ThemeMode
import com.example.carrentapp.presentation.common.applyToApp
import com.example.carrentapp.presentation.common.openAuthScreen
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels()

    private val tripsAdapter = TripsAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.emailText.text = viewModel.email
        binding.tripsList.adapter = tripsAdapter

        setupSettings()
        setupTrips()
        setupLogout()
        setupDeveloperTools()
    }

    private fun setupSettings() {
        viewModel.themeMode.observe(viewLifecycleOwner) { mode ->
            val buttonId = buttonIdFor(mode)
            if (binding.themeToggleGroup.checkedButtonId != buttonId) {
                binding.themeToggleGroup.check(buttonId)
            }
        }

        binding.themeToggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            val mode = modeFor(checkedId)
            if (mode != viewModel.themeMode.value) {
                viewModel.onThemeSelected(mode)
                mode.applyToApp()
            }
        }

        viewModel.biometricRequired.observe(viewLifecycleOwner) { required ->
            if (binding.biometricSwitch.isChecked != required) {
                binding.biometricSwitch.isChecked = required
            }
        }

        binding.biometricSwitch.setOnCheckedChangeListener { _, checked ->
            viewModel.onBiometricRequiredChanged(checked)
        }
    }

    private fun setupTrips() {
        binding.swipeRefresh.setOnRefreshListener { viewModel.refresh() }

        viewModel.trips.observe(viewLifecycleOwner) { trips ->
            tripsAdapter.submitList(trips)
            updateEmptyState()
        }

        viewModel.summary.observe(viewLifecycleOwner) { summary ->
            binding.tripsSummary.isVisible = summary.count > 0
            binding.tripsSummary.text =
                getString(R.string.trips_summary, summary.count, summary.total)
        }

        viewModel.isRefreshing.observe(viewLifecycleOwner) { refreshing ->
            binding.swipeRefresh.isRefreshing = refreshing
            updateEmptyState()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.errors.collect {
                    Snackbar.make(binding.root, R.string.trip_history_error, Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setupLogout() {
        viewModel.hasRental.observe(viewLifecycleOwner) { hasRental ->
            binding.logoutButton.isEnabled = !hasRental
            binding.logoutHint.isVisible = hasRental
        }

        binding.logoutButton.setOnClickListener {
            viewModel.onLogoutClick()
            requireContext().openAuthScreen(signIn = true)
        }
    }

    private fun setupDeveloperTools() {
        binding.crashButton.setOnClickListener {
            throw RuntimeException("Test crash from the Profile screen")
        }

        binding.copyTokenButton.setOnClickListener {
            FirebaseMessaging.getInstance().token
                .addOnSuccessListener { token ->
                    val clipboard = requireContext().getSystemService(ClipboardManager::class.java)
                    clipboard.setPrimaryClip(ClipData.newPlainText("FCM token", token))
                    Snackbar.make(binding.root, R.string.dev_token_copied, Snackbar.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Snackbar.make(binding.root, R.string.dev_token_failed, Snackbar.LENGTH_SHORT).show()
                }
        }
    }

    private fun updateEmptyState() {
        val isEmpty = viewModel.trips.value.isNullOrEmpty()
        val isLoading = viewModel.isRefreshing.value == true
        binding.tripsEmptyText.isVisible = isEmpty && !isLoading
    }

    private fun buttonIdFor(mode: ThemeMode): Int = when (mode) {
        ThemeMode.SYSTEM -> R.id.themeSystemButton
        ThemeMode.LIGHT -> R.id.themeLightButton
        ThemeMode.DARK -> R.id.themeDarkButton
    }

    private fun modeFor(buttonId: Int): ThemeMode = when (buttonId) {
        R.id.themeLightButton -> ThemeMode.LIGHT
        R.id.themeDarkButton -> ThemeMode.DARK
        else -> ThemeMode.SYSTEM
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.tripsList.adapter = null
        _binding = null
    }
}

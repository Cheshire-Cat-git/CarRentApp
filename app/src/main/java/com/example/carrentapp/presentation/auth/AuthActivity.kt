package com.example.carrentapp.presentation.auth

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.carrentapp.R
import com.example.carrentapp.databinding.ActivityAuthBinding
import com.example.carrentapp.presentation.common.BiometricAuthenticator
import com.example.carrentapp.presentation.common.openMainScreen
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding
    private val viewModel: AuthViewModel by viewModels()
    private val biometric by lazy { BiometricAuthenticator(this) }

    private var autoPrompt = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        autoPrompt = savedInstanceState == null

        playEnterAnimation()
        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.submitButton.setOnClickListener { submit() }
        binding.switchModeButton.setOnClickListener { viewModel.onSwitchModeClick() }
        binding.unlockButton.setOnClickListener { unlockWithBiometrics() }
        binding.usePasswordButton.setOnClickListener { viewModel.onUsePasswordClick() }

        binding.confirmPasswordInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit()
                true
            } else {
                false
            }
        }

        listOf(binding.emailInput, binding.passwordInput, binding.confirmPasswordInput)
            .forEach { it.doOnTextChanged { _, _, _, _ -> viewModel.onFieldEdited() } }
    }

    private fun observeViewModel() {
        viewModel.screen.observe(this) { render(it) }

        viewModel.errors.observe(this) { errors ->
            binding.emailLayout.error = if (errors.email) getString(R.string.error_email) else null
            binding.passwordLayout.error = if (errors.password) getString(R.string.error_password) else null
            binding.confirmPasswordLayout.error =
                if (errors.confirm) getString(R.string.error_passwords_dont_match) else null
        }

        viewModel.isLoading.observe(this) { loading ->
            binding.progress.visibility = if (loading) View.VISIBLE else View.INVISIBLE
            binding.submitButton.isEnabled = !loading
            binding.switchModeButton.isEnabled = !loading
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collect { event ->
                    when (event) {
                        AuthEvent.NavigateToMain -> {
                            openMainScreen()
                            finish()
                        }
                        is AuthEvent.Message -> showMessage(getString(event.message.toStringRes()))
                    }
                }
            }
        }
    }

    private fun render(screen: AuthScreen) = with(binding) {
        when (screen) {
            AuthScreen.Locked -> {
                title.setText(R.string.auth_title_welcome_back)
                subtitle.setText(R.string.auth_subtitle_locked)
                lockedEmail.text = viewModel.email
                lockedGroup.isVisible = true
                formGroup.isVisible = false

                if (autoPrompt) {
                    autoPrompt = false
                    unlockWithBiometrics()
                }
            }

            is AuthScreen.Form -> {
                val isSignUp = screen.mode == AuthMode.SIGN_UP
                title.setText(R.string.auth_title)
                subtitle.setText(if (isSignUp) R.string.auth_subtitle_sign_up else R.string.auth_subtitle_sign_in)
                lockedGroup.isVisible = false
                formGroup.isVisible = true

                confirmPasswordLayout.isVisible = isSignUp
                passwordInput.imeOptions =
                    if (isSignUp) EditorInfo.IME_ACTION_NEXT else EditorInfo.IME_ACTION_DONE
                submitButton.setText(if (isSignUp) R.string.auth_create_account else R.string.auth_login)
                switchModeButton.setText(
                    if (isSignUp) R.string.auth_switch_to_sign_in else R.string.auth_switch_to_sign_up
                )
            }
        }
    }

    private fun unlockWithBiometrics() {
        when (biometric.status()) {
            BiometricManager.BIOMETRIC_SUCCESS ->
                biometric.authenticate(
                    title = getString(R.string.auth_biometric_title),
                    subtitle = getString(R.string.auth_biometric_subtitle),
                    onSuccess = { viewModel.onUnlocked() },
                    onError = { showMessage(it) }
                )

            else -> {
                showMessage(getString(R.string.auth_biometric_unavailable))
                viewModel.onUsePasswordClick()
            }
        }
    }

    private fun submit() {
        viewModel.onSubmit(
            email = binding.emailInput.text?.toString().orEmpty(),
            password = binding.passwordInput.text?.toString().orEmpty(),
            confirm = binding.confirmPasswordInput.text?.toString().orEmpty()
        )
    }

    private fun AuthMessage.toStringRes(): Int = when (this) {
        AuthMessage.EMAIL_IN_USE -> R.string.auth_error_email_in_use
        AuthMessage.WEAK_PASSWORD -> R.string.auth_error_weak_password
        AuthMessage.INVALID_CREDENTIALS -> R.string.auth_error_invalid_credentials
        AuthMessage.NETWORK -> R.string.auth_error_network
        AuthMessage.UNKNOWN -> R.string.auth_error_unknown
    }

    private fun showMessage(text: String) {
        Snackbar.make(binding.root, text, Snackbar.LENGTH_LONG).show()
    }

    private fun playEnterAnimation() {
        binding.form.apply {
            alpha = 0f
            translationY = 48f
            animate().alpha(1f).translationY(0f).setDuration(500).start()
        }
    }
}

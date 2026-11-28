package com.example.carrentapp.presentation.auth

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.carrentapp.App
import com.example.carrentapp.R
import com.example.carrentapp.databinding.ActivityAuthBinding
import com.example.carrentapp.domain.repository.LoginResult
import com.example.carrentapp.presentation.MainActivity

class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding

    private val viewModel: AuthViewModel by viewModels {
        viewModelFactory {
            initializer {
                val c = (application as App).container
                AuthViewModel(c.loginUseCase, c.isLoggedInUseCase)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (viewModel.isLoggedIn()) {
            openMain()
            return
        }

        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        playEnterAnimation()
        setupListeners()
        observeResult()
    }

    private fun setupListeners() {
        binding.loginButton.setOnClickListener { submit() }

        binding.passwordInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) { submit(); true } else false
        }

        binding.emailInput.doOnTextChanged { _, _, _, _ -> binding.emailLayout.error = null }
        binding.passwordInput.doOnTextChanged { _, _, _, _ -> binding.passwordLayout.error = null }
    }

    private fun submit() {
        viewModel.onLoginClick(
            email = binding.emailInput.text?.toString().orEmpty(),
            password = binding.passwordInput.text?.toString().orEmpty()
        )
    }

    private fun observeResult() {
        viewModel.result.observe(this) { result ->
            when (result) {
                is LoginResult.Success -> openMain()
                is LoginResult.Invalid -> {
                    binding.emailLayout.error =
                        if (result.emailInvalid) getString(R.string.error_email) else null
                    binding.passwordLayout.error =
                        if (result.passwordInvalid) getString(R.string.error_password) else null
                }
            }
        }
    }

    private fun playEnterAnimation() {
        binding.form.apply {
            alpha = 0f
            translationY = 48f
            animate().alpha(1f).translationY(0f).setDuration(500).start()
        }
    }

    private fun openMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
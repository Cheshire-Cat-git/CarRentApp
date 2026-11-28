package com.example.carrentapp.presentation.common

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.carrentapp.R

class BiometricAuthenticator(private val activity: FragmentActivity) {

    private val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG

    fun status(): Int = BiometricManager.from(activity).canAuthenticate(authenticators)

    fun authenticate(onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        val executor = ContextCompat.getMainExecutor(activity)

        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    onFailure(errString.toString())
                }
            },
        )

        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(activity.getString(R.string.biometric_title))
            .setSubtitle(activity.getString(R.string.biometric_subtitle))
            .setAllowedAuthenticators(authenticators)
            .setNegativeButtonText(activity.getString(R.string.biometric_cancel))
            .build()

        prompt.authenticate(info)
    }
}

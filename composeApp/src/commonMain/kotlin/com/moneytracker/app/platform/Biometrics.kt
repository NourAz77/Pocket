package com.moneytracker.app.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

/** Fingerprint / face unlock. Android: BiometricPrompt. iOS: Face ID / Touch ID. */
interface BiometricAuthenticator {
    /** Whether the device has strong biometrics set up and usable right now. */
    fun isAvailable(): Boolean

    /** Shows the system prompt. User cancellation reports neither callback. */
    fun authenticate(onSuccess: () -> Unit, onError: (String) -> Unit)
}

@Composable
expect fun rememberBiometricAuthenticator(): BiometricAuthenticator

val LocalBiometricAuthenticator = staticCompositionLocalOf<BiometricAuthenticator> {
    error("No BiometricAuthenticator provided")
}

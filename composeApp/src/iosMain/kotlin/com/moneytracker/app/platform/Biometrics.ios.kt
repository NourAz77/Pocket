package com.moneytracker.app.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.cinterop.ExperimentalForeignApi
import platform.LocalAuthentication.LAContext
import platform.LocalAuthentication.LAErrorAppCancel
import platform.LocalAuthentication.LAErrorSystemCancel
import platform.LocalAuthentication.LAErrorUserCancel
import platform.LocalAuthentication.LAErrorUserFallback
import platform.LocalAuthentication.LAPolicyDeviceOwnerAuthenticationWithBiometrics
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

private val cancelCodes = setOf(LAErrorUserCancel, LAErrorUserFallback, LAErrorSystemCancel, LAErrorAppCancel)

@OptIn(ExperimentalForeignApi::class)
private class IosBiometricAuthenticator : BiometricAuthenticator {

    override fun isAvailable(): Boolean =
        LAContext().canEvaluatePolicy(LAPolicyDeviceOwnerAuthenticationWithBiometrics, error = null)

    override fun authenticate(onSuccess: () -> Unit, onError: (String) -> Unit) {
        val context = LAContext().apply { localizedFallbackTitle = "Use PIN" }
        context.evaluatePolicy(
            LAPolicyDeviceOwnerAuthenticationWithBiometrics,
            localizedReason = "Unlock Pocket",
        ) { success, error ->
            dispatch_async(dispatch_get_main_queue()) {
                when {
                    success -> onSuccess()
                    error != null && error.code !in cancelCodes -> onError(error.localizedDescription)
                }
            }
        }
    }
}

@Composable
actual fun rememberBiometricAuthenticator(): BiometricAuthenticator = remember { IosBiometricAuthenticator() }

package com.moneytracker.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.moneytracker.app.platform.LocalBiometricAuthenticator
import com.moneytracker.app.platform.rememberBiometricAuthenticator
import com.moneytracker.app.ui.lock.AppLockGate
import com.moneytracker.app.ui.navigation.MoneyTrackerAppScaffold
import com.moneytracker.app.ui.theme.MoneyTrackerTheme

/** Root composable shared by Android and iOS. */
@Composable
fun App() {
    val securityRepository = AppContainer.instance.securityRepository

    // Leaving the foreground forces re-authentication next time the app is opened.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) securityRepository.markLocked()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    CompositionLocalProvider(LocalBiometricAuthenticator provides rememberBiometricAuthenticator()) {
        MoneyTrackerTheme {
            AppLockGate(securityRepository = securityRepository) {
                MoneyTrackerAppScaffold()
            }
        }
    }
}

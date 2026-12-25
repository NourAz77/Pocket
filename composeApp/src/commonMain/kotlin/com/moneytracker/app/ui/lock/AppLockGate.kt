package com.moneytracker.app.ui.lock

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.moneytracker.app.data.security.SecurityRepository

/** Shows the PIN/biometric lock screen instead of [content] until the current session is unlocked. */
@Composable
fun AppLockGate(securityRepository: SecurityRepository, content: @Composable () -> Unit) {
    val sessionUnlocked by securityRepository.sessionUnlocked.collectAsState()
    if (sessionUnlocked) {
        content()
    } else {
        LockScreen()
    }
}

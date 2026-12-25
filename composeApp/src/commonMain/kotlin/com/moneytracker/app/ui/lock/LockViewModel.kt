package com.moneytracker.app.ui.lock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.moneytracker.app.data.security.SecurityRepository
import com.moneytracker.app.ui.appContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LockViewModel(private val securityRepository: SecurityRepository) : ViewModel() {

    private val _pinInput = MutableStateFlow("")
    val pinInput: StateFlow<String> = _pinInput.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    val biometricEnabled: StateFlow<Boolean> = securityRepository.biometricEnabled

    fun appendDigit(digit: String) {
        if (_pinInput.value.length >= PIN_LENGTH) return
        val next = _pinInput.value + digit
        _pinInput.value = next
        _errorMessage.value = null
        if (next.length == PIN_LENGTH) {
            if (securityRepository.verifyPin(next)) {
                _pinInput.value = ""
                securityRepository.markUnlocked()
            } else {
                _errorMessage.value = "Wrong PIN"
                _pinInput.value = ""
            }
        }
    }

    fun backspace() {
        _pinInput.value = _pinInput.value.dropLast(1)
        _errorMessage.value = null
    }

    fun onBiometricSuccess() {
        _pinInput.value = ""
        _errorMessage.value = null
        securityRepository.markUnlocked()
    }

    fun onBiometricError(message: String) {
        _errorMessage.value = message
    }

    companion object {
        const val PIN_LENGTH = 8

        val Factory = viewModelFactory {
            initializer {
                val app = appContainer()
                LockViewModel(app.securityRepository)
            }
        }
    }
}

package com.moneytracker.app.data.security

import com.moneytracker.app.platform.SecureStore
import com.moneytracker.app.platform.secureRandomBytes
import com.moneytracker.app.platform.sha256
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Holds the app-lock PIN (salted + hashed, never in plaintext) and lock/biometric toggles in the
 * platform's secure storage (Android Keystore-backed prefs, iOS Keychain).
 */
class SecurityRepository(private val store: SecureStore) {

    private val _lockEnabled = MutableStateFlow(store.getBoolean(KEY_LOCK_ENABLED, false))
    val lockEnabled: StateFlow<Boolean> = _lockEnabled.asStateFlow()

    private val _biometricEnabled = MutableStateFlow(store.getBoolean(KEY_BIOMETRIC_ENABLED, false))
    val biometricEnabled: StateFlow<Boolean> = _biometricEnabled.asStateFlow()

    /** Whether this app process has already been unlocked — reset to false whenever the app backgrounds. */
    private val _sessionUnlocked = MutableStateFlow(!_lockEnabled.value)
    val sessionUnlocked: StateFlow<Boolean> = _sessionUnlocked.asStateFlow()

    fun hasPin(): Boolean = store.contains(KEY_PIN_HASH)

    fun setPin(pin: String) {
        val salt = secureRandomBytes(16).toHex()
        store.putString(KEY_PIN_SALT, salt)
        store.putString(KEY_PIN_HASH, hash(pin, salt))
    }

    fun verifyPin(pin: String): Boolean {
        val salt = store.getString(KEY_PIN_SALT) ?: return false
        val expected = store.getString(KEY_PIN_HASH) ?: return false
        return hash(pin, salt) == expected
    }

    fun setLockEnabled(enabled: Boolean) {
        store.putBoolean(KEY_LOCK_ENABLED, enabled)
        _lockEnabled.value = enabled
        if (!enabled) {
            store.remove(KEY_PIN_HASH)
            store.remove(KEY_PIN_SALT)
            store.putBoolean(KEY_BIOMETRIC_ENABLED, false)
            _biometricEnabled.value = false
            _sessionUnlocked.value = true
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        store.putBoolean(KEY_BIOMETRIC_ENABLED, enabled)
        _biometricEnabled.value = enabled
    }

    fun markUnlocked() {
        _sessionUnlocked.value = true
    }

    /** Called when the app leaves the foreground — forces re-authentication next time it's opened. */
    fun markLocked() {
        if (_lockEnabled.value) _sessionUnlocked.value = false
    }

    private fun hash(pin: String, salt: String): String =
        sha256(salt.encodeToByteArray() + pin.encodeToByteArray()).toHex()

    private fun ByteArray.toHex(): String =
        joinToString("") { (it.toInt() and 0xff).toString(16).padStart(2, '0') }

    companion object {
        private const val KEY_LOCK_ENABLED = "lock_enabled"
        private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_PIN_SALT = "pin_salt"
    }
}

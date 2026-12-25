package com.moneytracker.app.platform

/**
 * Small encrypted key-value store for the app lock settings.
 * Android: EncryptedSharedPreferences (Android Keystore). iOS: the Keychain.
 */
interface SecureStore {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
    fun getBoolean(key: String, default: Boolean): Boolean
    fun putBoolean(key: String, value: Boolean)
    fun remove(key: String)
    fun contains(key: String): Boolean
}

/** SHA-256 digest of [data]. */
expect fun sha256(data: ByteArray): ByteArray

/** [size] cryptographically secure random bytes. */
expect fun secureRandomBytes(size: Int): ByteArray

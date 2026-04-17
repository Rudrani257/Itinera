package com.example.itinera.data.local

import android.content.Context
import java.security.MessageDigest

data class AuthSnapshot(
    val isAuthenticated: Boolean = false,
    val hasRegisteredAccount: Boolean = false,
    val currentUserName: String = "",
    val currentUserEmail: String = ""
)

sealed interface AuthResult {
    data class Success(val snapshot: AuthSnapshot) : AuthResult
    data class Failure(val message: String) : AuthResult
}

class AuthPreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun snapshot(): AuthSnapshot {
        val email = prefs.getString(KEY_EMAIL, "").orEmpty()
        return AuthSnapshot(
            isAuthenticated = prefs.getBoolean(KEY_LOGGED_IN, false) && email.isNotBlank(),
            hasRegisteredAccount = email.isNotBlank(),
            currentUserName = prefs.getString(KEY_NAME, "").orEmpty(),
            currentUserEmail = email
        )
    }

    fun register(name: String, email: String, password: String): AuthResult {
        val normalizedEmail = normalizeEmail(email)
        prefs.edit()
            .putString(KEY_NAME, name.trim())
            .putString(KEY_EMAIL, normalizedEmail)
            .putString(KEY_PASSWORD_HASH, hash(password))
            .putBoolean(KEY_LOGGED_IN, true)
            .apply()

        return AuthResult.Success(snapshot())
    }

    fun login(email: String, password: String): AuthResult {
        val storedEmail = prefs.getString(KEY_EMAIL, "").orEmpty()
        val storedPasswordHash = prefs.getString(KEY_PASSWORD_HASH, "").orEmpty()

        if (storedEmail.isBlank() || storedPasswordHash.isBlank()) {
            return AuthResult.Failure("Create an account before signing in.")
        }

        if (normalizeEmail(email) != storedEmail || hash(password) != storedPasswordHash) {
            return AuthResult.Failure("Wrong email or password.")
        }

        prefs.edit()
            .putBoolean(KEY_LOGGED_IN, true)
            .apply()

        return AuthResult.Success(snapshot())
    }

    fun logout() {
        prefs.edit()
            .putBoolean(KEY_LOGGED_IN, false)
            .apply()
    }

    private fun normalizeEmail(email: String): String = email.trim().lowercase()

    private fun hash(value: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(value.toByteArray())
        return bytes.joinToString(separator = "") { "%02x".format(it) }
    }

    private companion object {
        const val PREFS_NAME = "itinera_auth"
        const val KEY_NAME = "registered_name"
        const val KEY_EMAIL = "registered_email"
        const val KEY_PASSWORD_HASH = "registered_password_hash"
        const val KEY_LOGGED_IN = "logged_in"
    }
}

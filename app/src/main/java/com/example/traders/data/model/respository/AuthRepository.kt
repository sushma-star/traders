package com.example.traders.data.model.respository

import com.example.traders.core.session.SessionManager

/**
 * Login check. The web portal validates against these same users locally
 * (there is no login API), so the app mirrors that list.
 */
class AuthRepository(
    private val sessionManager: SessionManager
) {
    private data class AppUser(val phone: String, val password: String)

    private val users = listOf(
        AppUser(phone = "7674974902", password = "1234"),
        AppUser(phone = "8142225616", password = "1234")
    )

    val isLoggedIn: Boolean get() = sessionManager.isLoggedIn
    val loggedInPhone: String? get() = sessionManager.loggedInPhone

    /** Returns true and saves the session when the phone/password match. */
    fun login(phone: String, password: String): Boolean {
        val trimmedPhone = phone.trim()
        val valid = users.any { it.phone == trimmedPhone && it.password == password }
        if (valid) sessionManager.saveLogin(trimmedPhone)
        return valid
    }

    fun logout() = sessionManager.logout()
}

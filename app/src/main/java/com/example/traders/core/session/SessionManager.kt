package com.example.traders.core.session

import android.content.Context
import android.content.SharedPreferences

/** Keeps the logged-in phone number so the user stays logged in until they log out. */
class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val loggedInPhone: String?
        get() = prefs.getString(KEY_AUTH_PHONE, null)

    val isLoggedIn: Boolean
        get() = !loggedInPhone.isNullOrBlank()

    fun saveLogin(phone: String) {
        prefs.edit().putString(KEY_AUTH_PHONE, phone).apply()
    }

    fun logout() {
        prefs.edit().remove(KEY_AUTH_PHONE).apply()
    }

    private companion object {
        const val PREFS_NAME = "pv_session"
        const val KEY_AUTH_PHONE = "pv_auth"
    }
}

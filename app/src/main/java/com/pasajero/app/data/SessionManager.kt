package com.pasajero.app.data

import android.content.Context
import com.pasajero.app.data.model.UserAccount

/** Persists the signed-in session using SharedPreferences (DEMO). */
class SessionManager(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_LOGGED_IN, false)
        private set(value) = prefs.edit().putBoolean(KEY_LOGGED_IN, value).apply()

    fun saveUser(user: UserAccount) {
        prefs.edit()
            .putBoolean(KEY_LOGGED_IN, true)
            .putString(KEY_ID, user.id)
            .putString(KEY_NAME, user.name)
            .putString(KEY_EMAIL, user.email)
            .putString(KEY_PHOTO, user.photoUrl)
            .apply()
    }

    fun currentUser(): UserAccount? {
        if (!isLoggedIn) return null
        return UserAccount(
            id = prefs.getString(KEY_ID, "") ?: "",
            name = prefs.getString(KEY_NAME, "") ?: "",
            email = prefs.getString(KEY_EMAIL, "") ?: "",
            photoUrl = prefs.getString(KEY_PHOTO, null)
        )
    }

    fun logout() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS = "pasajero_session"
        private const val KEY_LOGGED_IN = "logged_in"
        private const val KEY_ID = "user_id"
        private const val KEY_NAME = "user_name"
        private const val KEY_EMAIL = "user_email"
        private const val KEY_PHOTO = "user_photo"
    }
}

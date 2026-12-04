package com.example.karflex.util

import android.content.Context

class SessionManager(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun saveUserId(userId: Int) {
        prefs.edit().putInt(KEY_USER_ID, userId).apply()
    }

    /** @return UserID yang sedang login, atau [NO_USER] jika belum ada. */
    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, NO_USER)

    fun isLoggedIn(): Boolean = getUserId() != NO_USER

    fun logout() {
        prefs.edit().clear().apply()
    }

    companion object {
        const val NO_USER = -1
        private const val PREF_NAME = "karflex_session"
        private const val KEY_USER_ID = "user_id"
    }
}
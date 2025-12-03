package com.bignerbranch.android.zd2_v4.Room

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel

class LoginViewModel : ViewModel() {

    companion object {
        private const val PREFS_NAME = "login_prefs"
        private const val KEY_USERNAME = "username"
        private const val KEY_PASSWORD = "password"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_REMEMBER_ME = "remember_me"
    }

    private fun getSharedPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun saveCredentials(context: Context, username: String, password: String) {
        val prefs = getSharedPreferences(context)
        with(prefs.edit()) {
            putString(KEY_USERNAME, username)
            putString(KEY_PASSWORD, password)
            putBoolean(KEY_REMEMBER_ME, true)
            apply()
        }
    }

    fun getSavedCredentials(context: Context): Pair<String, String>? {
        val prefs = getSharedPreferences(context)
        val username = prefs.getString(KEY_USERNAME, null)
        val password = prefs.getString(KEY_PASSWORD, null)

        return if (username != null && password != null) {
            Pair(username, password)
        } else {
            null
        }
    }

    fun clearCredentials(context: Context) {
        val prefs = getSharedPreferences(context)
        with(prefs.edit()) {
            remove(KEY_USERNAME)
            remove(KEY_PASSWORD)
            putBoolean(KEY_REMEMBER_ME, false)
            apply()
        }
    }

    fun setUserLoggedIn(context: Context, isLoggedIn: Boolean) {
        val prefs = getSharedPreferences(context)
        with(prefs.edit()) {
            putBoolean(KEY_IS_LOGGED_IN, isLoggedIn)
            apply()
        }
    }

    fun isUserLoggedIn(context: Context): Boolean {
        val prefs = getSharedPreferences(context)
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun shouldRememberCredentials(context: Context): Boolean {
        val prefs = getSharedPreferences(context)
        return prefs.getBoolean(KEY_REMEMBER_ME, false)
    }
}
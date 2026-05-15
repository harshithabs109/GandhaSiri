package com.example.gandha_siri.auth

import android.content.Context
import java.security.MessageDigest

object AuthManager {
    private const val PREFS = "gandha_siri_auth"
    private const val KEY_NAME = "name"
    private const val KEY_PHONE = "phone"
    private const val KEY_PASSWORD_HASH = "password_hash"
    private const val KEY_LOGGED_IN = "logged_in"

    fun register(context: Context, name: String, phone: String, password: String) {
        prefs(context).edit()
            .putString(KEY_NAME, name)
            .putString(KEY_PHONE, phone)
            .putString(KEY_PASSWORD_HASH, hash(password))
            .putBoolean(KEY_LOGGED_IN, true)
            .apply()
    }

    fun login(context: Context, phone: String, password: String): Boolean {
        val storedPhone = prefs(context).getString(KEY_PHONE, null)
        val storedHash = prefs(context).getString(KEY_PASSWORD_HASH, null)
        val valid = storedPhone == phone && storedHash == hash(password)
        if (valid) {
            prefs(context).edit().putBoolean(KEY_LOGGED_IN, true).apply()
        }
        return valid
    }

    fun logout(context: Context) {
        prefs(context).edit().putBoolean(KEY_LOGGED_IN, false).apply()
    }

    fun isLoggedIn(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_LOGGED_IN, false)
    }

    fun hasAccount(context: Context): Boolean {
        return prefs(context).contains(KEY_PHONE)
    }

    fun farmerName(context: Context): String {
        return prefs(context).getString(KEY_NAME, "") ?: ""
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun hash(value: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(value.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

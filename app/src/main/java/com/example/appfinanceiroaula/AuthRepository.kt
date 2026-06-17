package com.example.appfinanceiroaula

import android.content.Context
import android.content.SharedPreferences
import java.security.MessageDigest

object AuthRepository {

    private const val PREFS_NAME = "auth_prefs"
    private const val KEY_USERNAME = "username"
    private const val KEY_PASSWORD_HASH = "password_hash"

    private lateinit var prefs: SharedPreferences
    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        initialized = true
    }

    fun hasAccount(): Boolean = prefs.contains(KEY_USERNAME)

    fun getUsername(): String? = prefs.getString(KEY_USERNAME, null)

    fun register(username: String, password: String) {
        prefs.edit()
            .putString(KEY_USERNAME, username)
            .putString(KEY_PASSWORD_HASH, hash(password))
            .apply()
    }

    fun login(username: String, password: String): Boolean {
        val savedUsername = prefs.getString(KEY_USERNAME, null) ?: return false
        val savedHash = prefs.getString(KEY_PASSWORD_HASH, null) ?: return false
        return savedUsername == username && savedHash == hash(password)
    }

    private fun hash(value: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(value.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

package com.example.todolist.auth

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import android.util.Base64

val Context.authDataStore by preferencesDataStore("auth_prefs")

object AuthKeys {
    val EMAIL = stringPreferencesKey("email")
    val HASH  = stringPreferencesKey("hash")
    val SALT  = stringPreferencesKey("salt")
    val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
}

object HashUtil {
    private val rng = SecureRandom()

    fun newSalt(bytes: Int = 16): String {
        val b = ByteArray(bytes)
        rng.nextBytes(b)
        return Base64.encodeToString(b, Base64.NO_WRAP)
    }

    fun hash(password: String, saltB64: String): String {
        val salt = Base64.decode(saltB64, Base64.NO_WRAP)
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt)
        md.update(password.toByteArray(Charsets.UTF_8))
        val digest = md.digest()
        return Base64.encodeToString(digest, Base64.NO_WRAP)
    }
}

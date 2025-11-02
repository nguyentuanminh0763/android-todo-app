package com.example.todolist.auth

import android.content.Context
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class LocalAuthRepository(private val appContext: Context) {

    val isLoggedIn: Flow<Boolean> =
        appContext.authDataStore.data.map { it[AuthKeys.IS_LOGGED_IN] == true }

    suspend fun signUp(email: String, password: String) {
        val salt = HashUtil.newSalt()
        val hash = HashUtil.hash(password, salt)
        appContext.authDataStore.edit {
            it[AuthKeys.EMAIL] = email
            it[AuthKeys.SALT]  = salt
            it[AuthKeys.HASH]  = hash
            it[AuthKeys.IS_LOGGED_IN] = true
        }
    }

    suspend fun signIn(email: String, password: String) {
        val prefs = appContext.authDataStore.data.first()
        val savedEmail = prefs[AuthKeys.EMAIL] ?: throw IllegalStateException("Chưa có tài khoản. Hãy đăng ký.")
        val salt = prefs[AuthKeys.SALT] ?: ""
        val savedHash = prefs[AuthKeys.HASH] ?: ""
        val inputHash = HashUtil.hash(password, salt)
        if (email != savedEmail || inputHash != savedHash) {
            throw IllegalArgumentException("Email hoặc mật khẩu không đúng")
        }
        appContext.authDataStore.edit { it[AuthKeys.IS_LOGGED_IN] = true }
    }

    suspend fun signOut() {
        appContext.authDataStore.edit { it[AuthKeys.IS_LOGGED_IN] = false }
    }
}

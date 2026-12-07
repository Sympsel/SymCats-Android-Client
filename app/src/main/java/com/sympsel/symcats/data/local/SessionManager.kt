package com.sympsel.symcats.data.local

import android.content.Context
import androidx.core.content.edit
import com.sympsel.symcats.model.LoginResponse

class SessionManager(context: Context) {
    private val preferences = context.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )

    val accessToken: String?
        get() = preferences.getString(KEY_ACCESS_TOKEN, null)

    fun saveSession(response: LoginResponse) {
        preferences.edit {
            putString(KEY_TOKEN_TYPE, response.tokenType)
            putString(KEY_ACCESS_TOKEN, response.accessToken)
            putLong(
                KEY_EXPIRES_AT,
                System.currentTimeMillis() + response.expiresIn * 1000L
            )
            putString(KEY_USER_ID, response.user.id)
            putString(KEY_USERNAME, response.user.username)
            putString(KEY_NICKNAME, response.user.nickname)
            putString(KEY_ROLE, response.user.role.dbValue)
        }
    }

    fun clearSession() {
        preferences.edit { clear() }
    }

    private companion object {
        const val PREFERENCES_NAME = "symcats_auth_session"
        const val KEY_TOKEN_TYPE = "token_type"
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_EXPIRES_AT = "expires_at"
        const val KEY_USER_ID = "user_id"
        const val KEY_USERNAME = "username"
        const val KEY_NICKNAME = "nickname"
        const val KEY_ROLE = "role"
    }
}

package com.sympsel.symcats.data.local

import android.content.Context
import androidx.core.content.edit
import com.sympsel.symcats.model.LoginResponse
import com.sympsel.symcats.model.LoginUser
import com.sympsel.symcats.model.User
import com.sympsel.symcats.model.enums.UserRole

/**
 * 管理本地会话上下文
 */
class SessionManager(context: Context) {
    // 获取一个私有的 SharedPreferences 实例，用于持久化存储登录会话数据
    private val preferences = context.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )

    val accessToken: String?
        get() = preferences.getString(KEY_ACCESS_TOKEN, null)

    fun currentUser(): LoginUser? {
        val id = preferences.getString(KEY_USER_ID, null) ?: return null
        val username = preferences.getString(KEY_USERNAME, null) ?: return null
        val nickname = preferences.getString(KEY_NICKNAME, null) ?: return null
        val role = preferences.getString(KEY_ROLE, null)
            ?.let { value ->
                UserRole.entries.firstOrNull { it.dbValue == value }
            }
            ?: UserRole.USER
        return LoginUser(
            id = id,
            username = username,
            nickname = nickname,
            avatarUrl = preferences.getString(KEY_AVATAR_URL, null),
            role = role
        )
    }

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
            putString(KEY_AVATAR_URL, response.user.avatarUrl)
            putString(KEY_ROLE, response.user.role.dbValue)
        }
    }

    fun updateCachedUser(user: User) {
        preferences.edit {
            putString(KEY_USER_ID, user.id)
            putString(KEY_USERNAME, user.username)
            putString(KEY_NICKNAME, user.nickname)
            putString(KEY_AVATAR_URL, user.avatarUrl)
            putString(KEY_ROLE, user.role.dbValue)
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
        const val KEY_AVATAR_URL = "avatar_url"
        const val KEY_ROLE = "role"
    }
}

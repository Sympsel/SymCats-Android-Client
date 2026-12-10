package com.sympsel.symcats.data.local

import android.content.Context
import androidx.core.content.edit
import com.sympsel.symcats.model.LoginResponse
import com.sympsel.symcats.model.LoginUser
import com.sympsel.symcats.model.User
import com.sympsel.symcats.model.enums.UserRole

/**
 * 使用私有 [android.content.SharedPreferences] 持久化登录 Token 和用户摘要。
 *
 * 该类是应用冷启动恢复登录态的唯一数据源。
 */
class SessionManager(context: Context) {
    private val preferences = context.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )

    /**
     * 当前保存的访问 Token
     * - 空值表示尚未登录。
     */
    val accessToken: String?
        get() = preferences.getString(KEY_ACCESS_TOKEN, null)

    /**
     * 判断当前 Token、用户信息和过期时间是否构成有效会话。
     *
     * 无效会话会被立即清除，避免继续携带失效 Token 请求接口。
     */
    val hasValidSession: Boolean
        get() {
            val valid = hasUsableSession(
                accessToken = accessToken,
                userId = preferences.getString(KEY_USER_ID, null),
                expiresAt = preferences.getLong(KEY_EXPIRES_AT, 0L)
            )
            if (!valid) {
                clearSession()
            }
            return valid
        }

    /**
     * 读取当前缓存用户；会话失效时返回 `null`。
     */
    fun currentUser(): LoginUser? {
        if (!hasValidSession) return null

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

    /**
     * 持久化完整登录响应，并根据 `expiresIn` 计算本地过期时间。
     */
    fun saveSession(response: LoginResponse) {
        preferences.edit {
            putString(KEY_TOKEN_TYPE, response.tokenType)
            putString(KEY_ACCESS_TOKEN, response.accessToken)
            // 记录当前时间，用于计算登录是否过期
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

    /**
     * 在个人资料接口返回后刷新缓存中的用户展示信息，不修改 Token以及过期时间。
     */
    fun updateCachedUser(user: User) {
        preferences.edit {
            putString(KEY_USER_ID, user.id)
            putString(KEY_USERNAME, user.username)
            putString(KEY_NICKNAME, user.nickname)
            putString(KEY_AVATAR_URL, user.avatarUrl)
            putString(KEY_ROLE, user.role.dbValue)
        }
    }

    /**
     * 清除全部登录态数据，用于主动退出或 Token 失效。
     */
    fun clearSession() {
        preferences.edit { clear() }
    }

    // key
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

package com.sympsel.symcats.model

import com.sympsel.symcats.model.enums.UserGender
import com.sympsel.symcats.model.enums.UserRole
import com.sympsel.symcats.model.enums.UserStatus

/**
 * 注册接口请求体。
 */
data class RegisterRequest(
    val username: String,
    val password: String,
    val nickname: String,
    val phone: String? = null,
    val email: String? = null
)

/**
 * 注册成功后返回的安全用户摘要。
 */
data class RegisterResponse(
    val id: String,
    val username: String,
    val nickname: String,
    val role: UserRole,
    val status: UserStatus,
    val createdAt: String
)

/**
 * 登录接口请求体。
 */
data class LoginRequest(
    val account: String,
    val password: String
)

/**
 * 登录成功后的 Token 和用户信息。
 */
data class LoginResponse(
    val tokenType: String,
    val accessToken: String,
    val expiresIn: Long,
    val user: LoginUser
)

/**
 * 可持久化到本地会话的最小用户信息。
 */
data class LoginUser(
    val id: String,
    val username: String,
    val nickname: String,
    val avatarUrl: String? = null,
    val role: UserRole
)

/**
 * 当前用户完整资料。
 */
data class User(
    val id: String,
    val username: String,
    val nickname: String,
    val phone: String? = null,
    val email: String? = null,
    val avatarUrl: String? = null,
    val gender: UserGender = UserGender.UNKNOWN,
    val bio: String? = null,
    val role: UserRole = UserRole.USER,
    val status: UserStatus = UserStatus.ACTIVE,
    val lastLoginAt: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

/**
 * 当前用户资料增量更新请求。
 */
data class UserProfileUpdateRequest(
    val nickname: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val avatarUrl: String? = null,
    val gender: UserGender? = null,
    val bio: String? = null
)

/**
 * 修改密码请求。
 */
data class PasswordUpdateRequest(
    val oldPassword: String,
    val newPassword: String
)

/**
 * “我的”页面个人业务统计。
 */
data class UserOverview(
    val pendingApplicationCount: Int = 0,
    val approvedApplicationCount: Int = 0,
    val replyCount: Int = 0,
    val openConsultationCount: Int = 0
)

/**
 * 管理员修改用户状态请求。
 */
data class UserStatusUpdateRequest(
    val status: UserStatus,
    val remark: String? = null
)

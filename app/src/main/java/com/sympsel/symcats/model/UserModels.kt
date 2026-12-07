package com.sympsel.symcats.model

import com.sympsel.symcats.model.enums.UserGender
import com.sympsel.symcats.model.enums.UserRole
import com.sympsel.symcats.model.enums.UserStatus

data class RegisterRequest(
    val username: String,
    val password: String,
    val nickname: String,
    val phone: String? = null,
    val email: String? = null
)

data class RegisterResponse(
    val id: String,
    val username: String,
    val nickname: String,
    val role: UserRole,
    val status: UserStatus,
    val createdAt: String
)

data class LoginRequest(
    val account: String,
    val password: String
)

data class LoginResponse(
    val tokenType: String,
    val accessToken: String,
    val expiresIn: Long,
    val user: LoginUser
)

data class LoginUser(
    val id: String,
    val username: String,
    val nickname: String,
    val avatarUrl: String? = null,
    val role: UserRole
)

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

data class UserProfileUpdateRequest(
    val nickname: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val avatarUrl: String? = null,
    val gender: UserGender? = null,
    val bio: String? = null
)

data class PasswordUpdateRequest(
    val oldPassword: String,
    val newPassword: String
)

data class UserOverview(
    val pendingApplicationCount: Int = 0,
    val approvedApplicationCount: Int = 0,
    val replyCount: Int = 0,
    val openConsultationCount: Int = 0
)

data class UserStatusUpdateRequest(
    val status: UserStatus,
    val remark: String? = null
)

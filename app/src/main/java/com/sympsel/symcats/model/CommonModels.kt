package com.sympsel.symcats.model

import com.sympsel.symcats.model.enums.UserRole

data class ApiResponse<T>(
    val code: Int,
    val message: String,
    val data: T? = null,
    val timestamp: String? = null,
    val traceId: String? = null
) {
    val isSuccess: Boolean
        get() = code == 0
}

data class PageResponse<T>(
    val records: List<T> = emptyList(),
    val page: Int = 1,
    val size: Int = 10,
    val total: Long = 0,
    val pages: Int = 0
)

data class PageQuery(
    val page: Int = 1,
    val size: Int = 10,
    val sortBy: String? = null,
    val sortOrder: String = "desc"
)

data class UserBrief(
    val id: String,
    val nickname: String,
    val avatarUrl: String? = null,
    val role: UserRole? = null
)

data class PetBrief(
    val id: String,
    val name: String,
    val coverUrl: String? = null
)

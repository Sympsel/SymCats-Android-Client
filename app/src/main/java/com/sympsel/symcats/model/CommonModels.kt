package com.sympsel.symcats.model

import com.sympsel.symcats.model.enums.UserRole

/**
 * 后端统一响应信封，`code == 0` 表示业务成功。
 */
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

/**
 * 通用分页响应。
 */
data class PageResponse<T>(
    val records: List<T> = emptyList(),
    val page: Int = 1,
    val size: Int = 10,
    val total: Long = 0,
    val pages: Int = 0
)

/**
 * 分页查询参数。
 */
data class PageQuery(
    val page: Int = 1,
    val size: Int = 10,
    val sortBy: String? = null,
    val sortOrder: String = "desc"
)

/**
 * 在关联对象中展示的用户摘要。
 */
data class UserBrief(
    val id: String,
    val nickname: String,
    val avatarUrl: String? = null,
    val role: UserRole? = null
)

/**
 * 在关联对象中展示的宠物摘要。
 */
data class PetBrief(
    val id: String,
    val name: String,
    val coverUrl: String? = null
)

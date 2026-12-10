package com.sympsel.symcats.data.local

/**
 * 判断本地登录会话是否仍可用于自动登录。
 *
 * 会话必须同时具备访问 Token、用户 ID 和尚未到达的过期时间。
 */
internal fun hasUsableSession(
    accessToken: String?,
    userId: String?,
    expiresAt: Long,
    now: Long = System.currentTimeMillis()
): Boolean =
    !accessToken.isNullOrBlank() &&
        !userId.isNullOrBlank() &&
        expiresAt > now

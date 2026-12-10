package com.sympsel.symcats.ui.presentation

import com.sympsel.symcats.data.remote.BackendEndpoint
import java.net.URI

/**
 * 将后端相对资源路径转换为当前 API 主机的绝对 URL。
 *
 * - 已是 HTTP(S) 的地址会原样返回
 * - 空值、非法相对路径或无主机地址返回 `null`
 */
fun resolveMediaUrl(
    value: String?,
    baseUrl: String = BackendEndpoint.baseUrl
): String? {
    val path = value?.trim().orEmpty()
    if (path.isBlank()) return null
    if (path.startsWith("http://") || path.startsWith("https://")) {
        return path
    }
    if (!path.startsWith("/")) return null

    val baseUri = runCatching { URI(baseUrl) }.getOrNull()
        ?: return null
    val authority = baseUri.rawAuthority?.takeIf { it.isNotBlank() }
        ?: return null
    val scheme = baseUri.scheme?.takeIf { it.isNotBlank() } ?: return null
    // 主机地址 + 用户名 + 路径
    return "$scheme://$authority$path"
}

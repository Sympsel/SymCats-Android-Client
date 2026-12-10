package com.sympsel.symcats.data.repository

import com.google.gson.JsonParser
import com.sympsel.symcats.data.remote.ApiClient
import com.sympsel.symcats.data.remote.AuthApi
import com.sympsel.symcats.model.LoginRequest
import com.sympsel.symcats.model.LoginResponse
import com.sympsel.symcats.model.RegisterRequest
import com.sympsel.symcats.model.RegisterResponse
import kotlinx.coroutines.CancellationException
import retrofit2.Response

/**
 * 认证数据仓库，将后端响应转换为统一的 [Result]。
 */
class AuthRepository(
    private val authApi: AuthApi = ApiClient.authApi
) {
    /**
     * 发起登录请求并解析后端统一响应。
     *
     * HTTP 失败、业务码非零或缺少用户数据时均返回失败 Result。
     */
    suspend fun login(account: String, password: String): Result<LoginResponse> {
        return try {
            // 发起登录请求
            val response = authApi.login(
                LoginRequest(
                    account = account,
                    password = password
                )
            )

            if (!response.isSuccessful) {
                return Result.failure(
                    AuthException(response.resolveErrorMessage("登录"))
                )
            }

            val body = response.body()
                ?: return Result.failure(AuthException("服务器未返回登录结果"))
            if (!body.isSuccess) {
                return Result.failure(
                    AuthException(body.message.ifBlank { "登录失败" })
                )
            }

            val data = body.data
                ?: return Result.failure(AuthException("服务器未返回用户信息"))
            Result.success(data)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 校验两次密码一致后注册账号，并自动清理联系方式两端的空白。
     */
    suspend fun register(
        username: String,
        nickname: String,
        password: String,
        ensurePassword: String,
        phone: String? = null,
        email: String? = null
    ): Result<RegisterResponse> {
        if (password != ensurePassword) {
            return Result.failure(AuthException("两次输入密码不一致"))
        }

        return try {
            val response = authApi.register(
                RegisterRequest(
                    username = username.trim(),
                    password = password,
                    nickname = nickname.trim(),
                    // takeIf: 如果满足条件，就返回对象本身；如果不满足，就返回 null
                    phone = phone?.trim()?.takeIf { it.isNotEmpty() },
                    email = email?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }
                )
            )

            if (!response.isSuccessful) {
                return Result.failure(
                    AuthException(response.resolveErrorMessage("注册"))
                )
            }

            val body = response.body()
                ?: return Result.failure(AuthException("服务器未返回注册结果"))
            if (!body.isSuccess) {
                return Result.failure(
                    AuthException(body.message.ifBlank { "注册失败" })
                )
            }

            val data = body.data
                ?: return Result.failure(AuthException("服务器未返回注册用户信息"))
            // 其余字段已被后端填充
            Result.success(data)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

/**
 * 可直接展示给用户的认证业务异常。
 */
class AuthException(message: String) : Exception(message)

private fun Response<*>.resolveErrorMessage(operationName: String): String {
    val serverMessage = runCatching {
        errorBody()?.string()
            ?.takeIf { it.isNotBlank() }
            ?.let { JsonParser.parseString(it).asJsonObject.get("message")?.asString }
    }.getOrNull()

    return serverMessage?.takeIf { it.isNotBlank() }
        ?: when (code()) {
            400 -> "${operationName}参数不正确"
            401 -> if (operationName == "登录") {
                "账号或密码错误"
            } else {
                "登录状态无效"
            }
            403 -> if (operationName == "登录") {
                "账号已被封禁"
            } else {
                "当前操作没有权限"
            }
            404 -> "${operationName}接口不存在"
            409 -> if (operationName == "注册") {
                "用户名、手机号或邮箱已存在"
            } else {
                "数据已存在或状态冲突"
            }
            in 500..599 -> "服务暂时不可用"
            else -> "${operationName}失败（HTTP ${code()}）"
        }
}

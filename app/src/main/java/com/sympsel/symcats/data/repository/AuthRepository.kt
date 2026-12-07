package com.sympsel.symcats.data.repository

import com.google.gson.JsonParser
import com.sympsel.symcats.data.remote.ApiClient
import com.sympsel.symcats.data.remote.AuthApi
import com.sympsel.symcats.model.LoginRequest
import com.sympsel.symcats.model.LoginResponse
import kotlinx.coroutines.CancellationException
import retrofit2.Response

class AuthRepository(
    private val authApi: AuthApi = ApiClient.authApi
) {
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
                return Result.failure(AuthException(response.resolveErrorMessage()))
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
}

class AuthException(message: String) : Exception(message)

private fun Response<*>.resolveErrorMessage(): String {
    val serverMessage = runCatching {
        errorBody()?.string()
            ?.takeIf { it.isNotBlank() }
            ?.let { JsonParser.parseString(it).asJsonObject.get("message")?.asString }
    }.getOrNull()

    return serverMessage?.takeIf { it.isNotBlank() }
        ?: when (code()) {
            400 -> "登录参数不正确"
            401 -> "账号或密码错误"
            403 -> "账号已被禁用"
            404 -> "登录接口不存在"
            in 500..599 -> "服务暂时不可用"
            else -> "登录失败（HTTP ${code()}）"
        }
}

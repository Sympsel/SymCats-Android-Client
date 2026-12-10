package com.sympsel.symcats.data.remote

import com.sympsel.symcats.model.ApiResponse
import com.sympsel.symcats.model.LoginRequest
import com.sympsel.symcats.model.LoginResponse
import com.sympsel.symcats.model.RegisterRequest
import com.sympsel.symcats.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * 后端认证接口的 Retrofit 声明。
 */
interface AuthApi {
    /**
     * 使用用户名、手机号或邮箱加密码登录。
     */
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginResponse>>

    /**
     * 创建普通用户账号。
     */
    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<ApiResponse<RegisterResponse>>
}

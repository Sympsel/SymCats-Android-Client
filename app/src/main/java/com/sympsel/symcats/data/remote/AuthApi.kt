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
 * 调用后端认证接口
 */
interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginResponse>>

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<ApiResponse<RegisterResponse>>
}

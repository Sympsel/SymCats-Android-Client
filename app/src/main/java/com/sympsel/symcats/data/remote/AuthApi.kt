package com.sympsel.symcats.data.remote

import com.sympsel.symcats.model.ApiResponse
import com.sympsel.symcats.model.LoginRequest
import com.sympsel.symcats.model.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginResponse>>
}

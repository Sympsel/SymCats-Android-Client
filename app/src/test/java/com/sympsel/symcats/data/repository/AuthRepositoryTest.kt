package com.sympsel.symcats.data.repository

import com.sympsel.symcats.data.remote.AuthApi
import com.sympsel.symcats.model.enums.UserRole
import com.sympsel.symcats.model.ApiResponse
import com.sympsel.symcats.model.LoginRequest
import com.sympsel.symcats.model.LoginResponse
import com.sympsel.symcats.model.LoginUser
import com.sympsel.symcats.model.RegisterRequest
import com.sympsel.symcats.model.RegisterResponse
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class AuthRepositoryTest {
    @Test
    fun loginReturnsUserWhenResponseIsSuccessful() = runBlocking {
        val repository = AuthRepository(
            FakeAuthApi(loginProvider = {
                Response.success(
                    ApiResponse(
                        code = 0,
                        message = "登录成功",
                        data = sampleLoginResponse()
                    )
                )
            })
        )

        val result = repository.login("petlover", "Pet@123456")

        assertTrue(result.isSuccess)
        assertEquals("小爱", result.getOrNull()?.user?.nickname)
        assertEquals(UserRole.USER, result.getOrNull()?.user?.role)
    }

    @Test
    fun loginUsesServerMessageWhenCredentialsAreRejected() = runBlocking {
        val repository = AuthRepository(
            FakeAuthApi(loginProvider = {
                Response.error(
                    401,
                    """
                        {
                          "code": 40101,
                          "message": "账号或密码错误"
                        }
                    """.trimIndent()
                        .toResponseBody("application/json".toMediaType())
                )
            })
        )

        val result = repository.login("petlover", "wrong-password")

        assertTrue(result.isFailure)
        assertEquals(
            "账号或密码错误",
            result.exceptionOrNull()?.message
        )
    }

    @Test
    fun registerReturnsCreatedUserAndNormalizesBlankContacts() = runBlocking {
        val repository = AuthRepository(
            FakeAuthApi(registerProvider = { request ->
                assertNull(request.phone)
                assertNull(request.email)
                Response.success(
                    ApiResponse(
                        code = 0,
                        message = "注册成功",
                        data = RegisterResponse(
                            id = "2",
                            username = "new-user",
                            nickname = "新用户",
                            role = UserRole.USER,
                            status = com.sympsel.symcats.model.enums.UserStatus.ACTIVE,
                            createdAt = "2026-12-07 18:00:00"
                        )
                    )
                )
            })
        )

        val result = repository.register(
            username = "new-user",
            nickname = "新用户",
            password = "Pet@123456",
            ensurePassword = "Pet@123456",
            phone = "   ",
            email = ""
        )

        assertTrue(result.isSuccess)
        assertEquals("new-user", result.getOrNull()?.username)
    }

    @Test
    fun registerDoesNotCallApiWhenPasswordsDiffer() = runBlocking {
        var apiCalled = false
        val repository = AuthRepository(
            FakeAuthApi(registerProvider = {
                apiCalled = true
                error("API should not be called")
            })
        )

        val result = repository.register(
            username = "new-user",
            nickname = "新用户",
            password = "Pet@123456",
            ensurePassword = "different-password"
        )

        assertTrue(result.isFailure)
        assertFalse(apiCalled)
        assertEquals("两次输入密码不一致", result.exceptionOrNull()?.message)
    }

    private fun sampleLoginResponse(): LoginResponse {
        return LoginResponse(
            tokenType = "Bearer",
            accessToken = "test-access-token",
            expiresIn = 7200,
            user = LoginUser(
                id = "1",
                username = "petlover",
                nickname = "小爱",
                role = UserRole.USER
            )
        )
    }
}

private class FakeAuthApi(
    private val loginProvider: suspend (LoginRequest) -> Response<ApiResponse<LoginResponse>> = {
        error("Login API was not configured")
    },
    private val registerProvider: suspend (RegisterRequest) -> Response<ApiResponse<RegisterResponse>> = {
        error("Register API was not configured")
    }
) : AuthApi {
    override suspend fun login(
        request: LoginRequest
    ): Response<ApiResponse<LoginResponse>> {
        return loginProvider(request)
    }

    override suspend fun register(
        request: RegisterRequest
    ): Response<ApiResponse<RegisterResponse>> {
        return registerProvider(request)
    }
}

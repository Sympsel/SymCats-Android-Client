package com.sympsel.symcats.data.repository

import com.sympsel.symcats.data.remote.AuthApi
import com.sympsel.symcats.enums.UserRole
import com.sympsel.symcats.model.ApiResponse
import com.sympsel.symcats.model.LoginRequest
import com.sympsel.symcats.model.LoginResponse
import com.sympsel.symcats.model.LoginUser
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class AuthRepositoryTest {
    @Test
    fun loginReturnsUserWhenResponseIsSuccessful() = runBlocking {
        val repository = AuthRepository(
            FakeAuthApi {
                Response.success(
                    ApiResponse(
                        code = 0,
                        message = "登录成功",
                        data = sampleLoginResponse()
                    )
                )
            }
        )

        val result = repository.login("petlover", "Pet@123456")

        assertTrue(result.isSuccess)
        assertEquals("小爱", result.getOrNull()?.user?.nickname)
        assertEquals(UserRole.USER, result.getOrNull()?.user?.role)
    }

    @Test
    fun loginUsesServerMessageWhenCredentialsAreRejected() = runBlocking {
        val repository = AuthRepository(
            FakeAuthApi {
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
            }
        )

        val result = repository.login("petlover", "wrong-password")

        assertTrue(result.isFailure)
        assertEquals(
            "账号或密码错误",
            result.exceptionOrNull()?.message
        )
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
    private val responseProvider: suspend (LoginRequest) -> Response<ApiResponse<LoginResponse>>
) : AuthApi {
    override suspend fun login(
        request: LoginRequest
    ): Response<ApiResponse<LoginResponse>> {
        return responseProvider(request)
    }
}

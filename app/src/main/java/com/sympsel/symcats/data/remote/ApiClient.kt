package com.sympsel.symcats.data.remote

import com.sympsel.symcats.BuildConfig
import com.sympsel.symcats.data.local.SessionEvents
import com.sympsel.symcats.data.local.SessionManager
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Retrofit API 单例集合。
 *
 * 所有请求共享同一个 [OkHttpClient]，拦截器会在存在 Token 时自动附加
 * `Authorization: Bearer <token>`。
 */
object ApiClient {
    @Volatile
    private var sessionManager: SessionManager? = null

    /**
     * 注入会话存储；应由 [com.sympsel.symcats.SymCatsApplication] 在进程启动时调用。
     */
    fun initialize(sessionManager: SessionManager) {
        this.sessionManager = sessionManager
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val token = sessionManager?.accessToken
                val request = if (token.isNullOrBlank()) {
                    chain.request()
                } else {
                    chain.request()
                        .newBuilder()
                        .header("Authorization", "Bearer $token")
                        .build()
                }
                val response = chain.proceed(request)
                if (
                    response.code == 401 &&
                    !token.isNullOrBlank() &&
                    !request.url.encodedPath.endsWith("/auth/login")
                ) {
                    sessionManager?.clearSession()
                    SessionEvents.notifyExpired()
                }
                response
            }
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // === 服务端 API 变量，懒加载 ===

    val authApi: AuthApi by lazy { retrofit.create(AuthApi::class.java) }
    val petApi: PetApi by lazy { retrofit.create(PetApi::class.java) }
    val fileApi: FileApi by lazy { retrofit.create(FileApi::class.java) }
    val petCategoryApi: PetCategoryApi by lazy {
        retrofit.create(PetCategoryApi::class.java)
    }
    val userApi: UserApi by lazy { retrofit.create(UserApi::class.java) }
    val adoptionApplicationApi: AdoptionApplicationApi by lazy {
        retrofit.create(AdoptionApplicationApi::class.java)
    }
    val announcementApi: AnnouncementApi by lazy {
        retrofit.create(AnnouncementApi::class.java)
    }
    val consultationApi: ConsultationApi by lazy {
        retrofit.create(ConsultationApi::class.java)
    }
    val dashboardApi: DashboardApi by lazy {
        retrofit.create(DashboardApi::class.java)
    }
}

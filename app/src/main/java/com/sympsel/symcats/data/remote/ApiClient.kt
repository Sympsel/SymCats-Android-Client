package com.sympsel.symcats.data.remote

import com.sympsel.symcats.BuildConfig
import com.sympsel.symcats.data.local.SessionManager
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * 调用后端的各类接口
 */
object ApiClient {
    @Volatile
    private var sessionManager: SessionManager? = null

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
                chain.proceed(request)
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

    val authApi: AuthApi by lazy { retrofit.create(AuthApi::class.java) }
    val petApi: PetApi by lazy { retrofit.create(PetApi::class.java) }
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

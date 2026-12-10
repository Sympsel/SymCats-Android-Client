package com.sympsel.symcats

import android.app.Application
import com.sympsel.symcats.data.local.SessionManager
import com.sympsel.symcats.data.remote.ApiClient

/**
 * Android 应用进程入口。
 *
 * 在 Activity 启动前初始化 API 客户端和持久化会话管理器。
 */
class SymCatsApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ApiClient.initialize(SessionManager(this))
    }
}

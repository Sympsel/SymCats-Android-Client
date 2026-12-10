package com.sympsel.symcats.data.remote

import android.os.Build
import com.sympsel.symcats.BuildConfig

/**
 * 解析当前运行环境下应使用的后端地址。
 *
 * 未显式配置主机时，真机走 USB 反向端口，模拟器保留 10.0.2.2 映射。
 */
object BackendEndpoint {
    val baseUrl: String by lazy {
        if (BuildConfig.AUTO_SELECT_API_BASE_URL && isEmulator()) {
            BuildConfig.EMULATOR_API_BASE_URL
        } else {
            BuildConfig.API_BASE_URL
        }
    }

    private fun isEmulator(): Boolean {
        val fingerprint = Build.FINGERPRINT.orEmpty().lowercase()
        val model = Build.MODEL.orEmpty().lowercase()
        val product = Build.PRODUCT.orEmpty().lowercase()
        val hardware = Build.HARDWARE.orEmpty().lowercase()

        return fingerprint.startsWith("generic") ||
            fingerprint.contains("emulator") ||
            model.contains("google_sdk") ||
            model.contains("emulator") ||
            model.contains("android sdk built for") ||
            product.contains("sdk") ||
            hardware == "goldfish" ||
            hardware == "ranchu"
    }
}

import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("kotlin-parcelize")
}

android {
    namespace = "com.sympsel.symcats"
    compileSdk {
        version = release(37)
    }

    // 生成配置
    defaultConfig {
        applicationId = "com.sympsel.symcats"
        minSdk = 25
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        buildConfigField(
            "String",
            "API_BASE_URL",
            "\"http://10.0.2.2:8080/api/v1/\""
        )

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        debug {
            // 模拟器和真机开发时通过 adb reverse 将设备 8080 转发到宿主机。
            buildConfigField(
                "String",
                "API_BASE_URL",
                "\"http://127.0.0.1:8080/api/v1/\""
            )
        }
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

val androidSdkPath = System.getenv("ANDROID_SDK_ROOT")
    ?: System.getenv("ANDROID_HOME")
    ?: Properties().apply {
        rootProject.file("local.properties")
            .takeIf { it.exists() }
            ?.inputStream()
            ?.use(::load)
    }.getProperty("sdk.dir")

val adbExecutablePath = androidSdkPath?.let {
    file(it)
        .resolve("platform-tools")
        .resolve(if (System.getProperty("os.name").startsWith("Windows")) "adb.exe" else "adb")
        .absolutePath
} ?: "adb"

val reverseDebugPorts by tasks.registering(Exec::class) {
    group = "install"
    description = "Forward device port 8080 to the host backend for debug builds."
    commandLine(adbExecutablePath, "reverse", "tcp:8080", "tcp:8080")
    isIgnoreExitValue = true
}

tasks.matching { it.name == "installDebug" }.configureEach {
    finalizedBy(reverseDebugPorts)
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.material)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.gson)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.androidx.compose.material.icons.core)
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("kotlin-parcelize")
}

val configuredDebugBackendHost = (
    providers.gradleProperty("symcatsBackendHost").orNull
        ?: System.getenv("SYMCATS_BACKEND_HOST")
    )
    ?.trim()
    ?.takeIf { it.isNotEmpty() }
val debugBackendHost = configuredDebugBackendHost ?: "127.0.0.1"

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
            "\"http://127.0.0.1:8080/api/v1/\""
        )
        buildConfigField(
            "String",
            "EMULATOR_API_BASE_URL",
            "\"http://10.0.2.2:8080/api/v1/\""
        )
        buildConfigField(
            "boolean",
            "AUTO_SELECT_API_BASE_URL",
            "false"
        )

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        debug {
            // 真机默认走 adb reverse；模拟器自动使用 10.0.2.2。
            buildConfigField(
                "String",
                "API_BASE_URL",
                "\"http://$debugBackendHost:8080/api/v1/\""
            )
            buildConfigField(
                "boolean",
                "AUTO_SELECT_API_BASE_URL",
                if (configuredDebugBackendHost == null) "true" else "false"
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

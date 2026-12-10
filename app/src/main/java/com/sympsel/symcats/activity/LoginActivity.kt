package com.sympsel.symcats.activity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import com.sympsel.symcats.data.local.SessionManager
import com.sympsel.symcats.ui.component.KeyboardDismissArea
import com.sympsel.symcats.ui.screen.auth.LoginScreen
import com.sympsel.symcats.viewmodel.LoginViewModel

/**
 * 应用登录入口。
 *
 * 冷启动时会优先恢复本地有效会话；没有有效会话时展示登录表单。
 */
class LoginActivity : AppCompatActivity() {
    private val loginViewModel: LoginViewModel by viewModels()
    private val sessionManager by lazy { SessionManager(this) }

    /**
     * 标记登录操作是否正在等待本地网络权限结果。
     */
    private var loginAfterPermissionGrant = false

    private val localNetworkPermissionLauncher = registerForActivityResult(
        // 权限申请
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (loginAfterPermissionGrant) {
                loginViewModel.login()
            }
        } else {
            Toast.makeText(this, "需要允许本地网络权限才能连接后端", Toast.LENGTH_LONG).show()
        }
        loginAfterPermissionGrant = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (sessionManager.hasValidSession) {
            openMain()
            return
        }

        enableEdgeToEdge()
        requestLocalNetworkPermissionIfNeeded()

        setContent {
            KeyboardDismissArea {
                // 从 UI 层收集状态
                val uiState by loginViewModel.uiState.collectAsState()

                LaunchedEffect(uiState.loggedInUser?.username) {
                    if (uiState.loggedInUser != null) {
                        openMain()
                    }
                }

                LoginScreen(
                    uiState = uiState,
                    onAccountChange = loginViewModel::onAccountChange,
                    onPasswordChange = loginViewModel::onPasswordChange,
                    onAgreementChange = loginViewModel::onAgreementChange,
                    onLoginClick = ::onLoginClick,
                    onRegisterClick = {
                        startActivity(Intent(this@LoginActivity, RegisterActivity::class.java))
                    },
                    onGuestClick = {
                        openMain()
                    }
                )
            }
        }
    }

    /**
     * 打开主界面并结束当前登录页，避免返回键回到登录表单。
     */
    private fun openMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    /**
     * 在新系统版本尚未授权本地网络访问时发起权限请求。
     */
    private fun requestLocalNetworkPermissionIfNeeded() {
        if (!hasLocalNetworkPermission()) {
            localNetworkPermissionLauncher.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
        }
    }

    /**
     * 权限就绪后发起登录；权限缺失时先挂起登录意图。
     */
    private fun onLoginClick() {
        if (hasLocalNetworkPermission()) {
            loginViewModel.login()
        } else {
            loginAfterPermissionGrant = true
            // 点击登录时自动请求开发网络权限
            localNetworkPermissionLauncher.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
        }
    }

    /**
     * 判断当前系统版本是否需要并已经获得本地网络权限。
     */
    private fun hasLocalNetworkPermission(): Boolean =
        // api 版本
        Build.VERSION.SDK_INT < 37 ||
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_LOCAL_NETWORK
            ) == PackageManager.PERMISSION_GRANTED
}

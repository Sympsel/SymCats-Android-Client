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
import com.sympsel.symcats.ui.component.KeyboardDismissArea
import com.sympsel.symcats.ui.screen.auth.LoginScreen
import com.sympsel.symcats.viewmodel.LoginViewModel

/**
 * 登录页面
 */
class LoginActivity : AppCompatActivity() {
    private val loginViewModel: LoginViewModel by viewModels()

    /**
     * 等权限结果回来后是否要补一次登录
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
        enableEdgeToEdge()
        requestLocalNetworkPermissionIfNeeded()


        setContent {
            KeyboardDismissArea {
                // 从 UI 层收集状态
                val uiState by loginViewModel.uiState.collectAsState()

                LaunchedEffect(uiState.loggedInUser?.username) {
                    if (uiState.loggedInUser != null) {
                        startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                        finish()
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
                        startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                        finish()
                    }
                )
            }
        }
    }

    /**
     * 请求网络权限
     * - 发起时弹出系统的权限申请对话框
     */
    private fun requestLocalNetworkPermissionIfNeeded() {
        if (!hasLocalNetworkPermission()) {
            localNetworkPermissionLauncher.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
        }
    }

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
     * 是否有本地网络权限
     */
    private fun hasLocalNetworkPermission(): Boolean =
        // api 版本
        Build.VERSION.SDK_INT < 37 ||
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_LOCAL_NETWORK
            ) == PackageManager.PERMISSION_GRANTED
}

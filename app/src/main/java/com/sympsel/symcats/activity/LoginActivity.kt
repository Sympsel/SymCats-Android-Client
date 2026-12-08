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
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import com.sympsel.symcats.ui.screen.auth.LoginScreen
import com.sympsel.symcats.viewmodel.LoginViewModel

class LoginActivity : AppCompatActivity() {
    private val loginViewModel: LoginViewModel by viewModels()
    private var loginAfterPermissionGrant = false

    private val localNetworkPermissionLauncher = registerForActivityResult(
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
            localNetworkPermissionLauncher.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
        }
    }

    private fun hasLocalNetworkPermission(): Boolean =
        Build.VERSION.SDK_INT < 37 ||
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_LOCAL_NETWORK
            ) == PackageManager.PERMISSION_GRANTED
}

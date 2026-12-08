package com.sympsel.symcats.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.sympsel.symcats.ui.screen.auth.LoginScreen
import com.sympsel.symcats.viewmodel.LoginViewModel

class LoginActivity : AppCompatActivity() {
    private val loginViewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()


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
                onLoginClick = loginViewModel::login,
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

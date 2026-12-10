package com.sympsel.symcats.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.sympsel.symcats.ui.component.KeyboardDismissArea
import com.sympsel.symcats.ui.screen.auth.RegisterScreen
import com.sympsel.symcats.viewmodel.OnRegisterParamChange
import com.sympsel.symcats.viewmodel.RegisterViewModel

/**
 * 注册界面
 */
class RegisterActivity : AppCompatActivity() {
    /**
     * 创建/复用 RegisterViewModel
     */
    private val registerViewModel: RegisterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            KeyboardDismissArea {
                val uiState by registerViewModel.uiState.collectAsState()

                LaunchedEffect(uiState.registeredUser?.id) {
                    if (uiState.registeredUser != null) {
                        // 跳转登录界面
                        startActivity(
                            Intent(this@RegisterActivity, LoginActivity::class.java).apply {
                                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                            }
                        )
                        finish()
                    }
                }

                /**
                 * 注册界面 UI
                 */
                RegisterScreen(
                    uiState = uiState,
                    onRegisterParamChange = OnRegisterParamChange(
                        onUsernameChange = registerViewModel::onUsernameChange,
                        onNicknameChange = registerViewModel::onNicknameChange,
                        onPasswordChange = registerViewModel::onPasswordChange,
                        onEnsurePasswordChange = registerViewModel::onEnsurePasswordChange,
                        onPhoneChange = registerViewModel::onPhoneChange,
                        onEmailChange = registerViewModel::onEmailChange
                    ),
                    onRegisterClick = registerViewModel::register,
                    onBackClick = ::finish
                )
            }
        }
    }
}

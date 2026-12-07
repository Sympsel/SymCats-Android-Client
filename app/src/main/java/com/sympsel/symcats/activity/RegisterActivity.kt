package com.sympsel.symcats.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.component.SymBackButton
import com.sympsel.symcats.component.TextInputLine
import com.sympsel.symcats.ui.style.GlobalBackgroundColor
import com.sympsel.symcats.viewmodel.OnRegisterParamChange
import com.sympsel.symcats.viewmodel.RegisterUiState
import com.sympsel.symcats.viewmodel.RegisterViewModel

class RegisterActivity : AppCompatActivity() {
    private val registerViewModel: RegisterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val uiState by registerViewModel.uiState.collectAsState()

            LaunchedEffect(uiState.registeredUser?.id) {
                if (uiState.registeredUser != null) {
                    startActivity(
                        Intent(this@RegisterActivity, LoginActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        }
                    )
                    finish()
                }
            }

            RegisterPage(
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

@Composable
private fun RegisterPage(
    uiState: RegisterUiState,
    onRegisterParamChange: OnRegisterParamChange,
    onRegisterClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val accentColor = Color(0xff1ea39e)
    val titleColor = Color(0xff173a32)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SymBackButton(
                onClick = onBackClick,
                enabled = !uiState.isLoading
            )
            Text(
                text = "注册账号",
                color = titleColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(44.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Text(
                text = "创建你的爱宠账号",
                color = titleColor,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "填写基础信息后即可开始浏览待领养宠物。",
                color = titleColor.copy(alpha = 0.6f),
                fontSize = 14.sp,
                lineHeight = 22.sp
            )
        }

        InputGroup(
            username = uiState.username,
            nickname = uiState.nickname,
            password = uiState.password,
            ensurePassword = uiState.ensurePassword,
            phone = uiState.phone,
            email = uiState.email,
            usernameError = uiState.usernameError,
            nicknameError = uiState.nicknameError,
            passwordError = uiState.passwordError,
            ensurePasswordError = uiState.ensurePasswordError,
            phoneError = uiState.phoneError,
            emailError = uiState.emailError,
            onRegisterParamChange = onRegisterParamChange,
            enabled = !uiState.isLoading
        )

        uiState.errorMessage?.let { message ->
            Text(
                text = message,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 30.dp, vertical = 4.dp),
                color = Color(0xffb3261e),
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }

        Box(
            modifier = Modifier
                .padding(horizontal = 30.dp, vertical = 14.dp)
                .fillMaxWidth()
                .alpha(if (uiState.isLoading) 0.7f else 1f)
                .background(
                    color = accentColor,
                    shape = RoundedCornerShape(8.dp)
                )
                .clickable(
                    enabled = !uiState.isLoading,
                    onClick = onRegisterClick
                )
                .padding(horizontal = 16.dp, vertical = 13.dp),
            contentAlignment = Alignment.Center
        ) {
            if (uiState.isLoading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "注册中...",
                        color = Color.White,
                        fontSize = 18.sp
                    )
                }
            } else {
                Text(
                    text = "注册",
                    color = Color.White,
                    fontSize = 20.sp
                )
            }
        }

        Text(
            text = "已有账号？返回登录",
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    enabled = !uiState.isLoading,
                    onClick = onBackClick
                )
                .padding(vertical = 10.dp),
            color = accentColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun InputGroup(
    username: String,
    nickname: String,
    password: String,
    ensurePassword: String,
    phone: String,
    email: String,
    usernameError: String?,
    nicknameError: String?,
    passwordError: String?,
    ensurePasswordError: String?,
    phoneError: String?,
    emailError: String?,
    onRegisterParamChange: OnRegisterParamChange,
    enabled: Boolean
) {
    TextInputLine(
        label = "用户名",
        placeholder = "4-20位字母、数字或下划线",
        value = username,
        onValueChange = onRegisterParamChange.onUsernameChange,
        enabled = enabled,
        keyboardType = KeyboardType.Text,
        imeAction = ImeAction.Next,
        errorMessage = usernameError
    )
    TextInputLine(
        label = "昵称",
        placeholder = "1-30个字符",
        value = nickname,
        onValueChange = onRegisterParamChange.onNicknameChange,
        enabled = enabled,
        keyboardType = KeyboardType.Text,
        imeAction = ImeAction.Next,
        errorMessage = nicknameError
    )
    TextInputLine(
        label = "密码",
        placeholder = "8-32位，需包含字母和数字",
        value = password,
        onValueChange = onRegisterParamChange.onPasswordChange,
        enabled = enabled,
        keyboardType = KeyboardType.Password,
        imeAction = ImeAction.Next,
        visualTransformation = PasswordVisualTransformation(),
        errorMessage = passwordError
    )
    TextInputLine(
        label = "确认密码",
        placeholder = "请再次输入相同的密码",
        value = ensurePassword,
        onValueChange = onRegisterParamChange.onEnsurePasswordChange,
        enabled = enabled,
        keyboardType = KeyboardType.Password,
        imeAction = ImeAction.Next,
        visualTransformation = PasswordVisualTransformation(),
        errorMessage = ensurePasswordError
    )
    TextInputLine(
        label = "手机号",
        placeholder = "选填，如 13800138000",
        value = phone,
        onValueChange = onRegisterParamChange.onPhoneChange,
        enabled = enabled,
        keyboardType = KeyboardType.Phone,
        imeAction = ImeAction.Next,
        errorMessage = phoneError
    )
    TextInputLine(
        label = "邮箱",
        placeholder = "选填，如 name@example.com",
        value = email,
        onValueChange = onRegisterParamChange.onEmailChange,
        enabled = enabled,
        keyboardType = KeyboardType.Email,
        imeAction = ImeAction.Done,
        errorMessage = emailError
    )
}

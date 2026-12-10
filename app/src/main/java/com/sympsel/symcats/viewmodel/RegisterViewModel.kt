package com.sympsel.symcats.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sympsel.symcats.data.repository.AuthException
import com.sympsel.symcats.data.repository.AuthRepository
import com.sympsel.symcats.model.RegisterResponse
import com.sympsel.symcats.validation.RegisterValidator
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 注册页面表单、字段错误和提交状态。
 */
data class RegisterUiState(
    val username: String = "",
    val nickname: String = "",
    val password: String = "",
    val ensurePassword: String = "",
    val phone: String = "",
    val email: String = "",

    val usernameError: String? = null,
    val nicknameError: String? = null,
    val passwordError: String? = null,
    val ensurePasswordError: String? = null,
    val phoneError: String? = null,
    val emailError: String? = null,
    val registeredUser: RegisterResponse? = null,

    val errorMessage: String? = null,
    val isLoading: Boolean = false
)

/**
 * 将注册页各输入框回调聚合后传给 Composable，减少长参数列表。
 */
data class OnRegisterParamChange(
    val onUsernameChange: (String) -> Unit,
    val onNicknameChange: (String) -> Unit,
    val onPasswordChange: (String) -> Unit,
    val onEnsurePasswordChange: (String) -> Unit,
    val onPhoneChange: (String) -> Unit,
    val onEmailChange: (String) -> Unit,
)

/**
 * 管理注册表单校验和注册请求。
 */
class RegisterViewModel(application: Application) : AndroidViewModel(application) {
    private val authRepository = AuthRepository()
    private val _uiState = MutableStateFlow(RegisterUiState())

    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onUsernameChange(username: String) {
        _uiState.update {
            it.copy(
                username = username,
                usernameError = null,
                errorMessage = null
            )
        }
    }

    fun onNicknameChange(nickname: String) {
        _uiState.update {
            it.copy(
                nickname = nickname,
                nicknameError = null,
                errorMessage = null
            )
        }
    }

    fun onPasswordChange(password: String) {
        _uiState.update {
            it.copy(
                password = password,
                passwordError = null,
                ensurePasswordError = null,
                errorMessage = null
            )
        }
    }

    fun onEnsurePasswordChange(ensurePassword: String) {
        _uiState.update {
            it.copy(
                ensurePassword = ensurePassword,
                ensurePasswordError = null,
                errorMessage = null
            )
        }
    }

    fun onPhoneChange(phone: String) {
        _uiState.update {
            it.copy(
                phone = phone,
                phoneError = null,
                errorMessage = null
            )
        }
    }

    fun onEmailChange(email: String) {
        _uiState.update {
            it.copy(
                email = email,
                emailError = null,
                errorMessage = null
            )
        }
    }

    /**
     * 执行字段校验，校验通过后调用认证仓库创建账号。
     */
    fun register() {
        val state = _uiState.value
        if (state.isLoading) return
        val username = state.username.trim()
        val nickname = state.nickname.trim()
        val validation = RegisterValidator.validate(
            username = username,
            nickname = nickname,
            password = state.password,
            ensurePassword = state.ensurePassword,
            phone = state.phone,
            email = state.email
        )

        if (!validation.isValid) {
            _uiState.update {
                it.copy(
                    usernameError = validation.usernameError,
                    nicknameError = validation.nicknameError,
                    passwordError = validation.passwordError,
                    ensurePasswordError = validation.ensurePasswordError,
                    phoneError = validation.phoneError,
                    emailError = validation.emailError,
                    errorMessage = null,
                    isLoading = false
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                usernameError = null,
                nicknameError = null,
                passwordError = null,
                ensurePasswordError = null,
                phoneError = null,
                emailError = null,
                isLoading = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            authRepository.register(
                username = username,
                nickname = nickname,
                password = state.password,
                ensurePassword = state.ensurePassword,
                phone = state.phone,
                email = state.email
            ).onSuccess { registeredUser ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        registeredUser = registeredUser
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.toUserMessage()
                    )
                }
            }
        }
    }

    private fun Throwable.toUserMessage(): String {
        return when (this) {
            is AuthException -> message ?: "注册失败"
            is SocketTimeoutException -> "连接服务器超时，请稍后重试"
            is UnknownHostException, is ConnectException -> {
                "无法连接服务器，请确认后端服务已启动"
            }
            is IOException -> "网络连接失败，请检查网络后重试"
            else -> "注册失败，请稍后重试"
        }
    }
}


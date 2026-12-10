package com.sympsel.symcats.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sympsel.symcats.data.local.SessionManager
import com.sympsel.symcats.data.repository.AuthException
import com.sympsel.symcats.data.repository.AuthRepository
import com.sympsel.symcats.model.LoginUser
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
 * 登录页面 UI 状态。
 */
data class LoginUiState(
    val account: String = "",
    val password: String = "",
    val isAgreed: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val loggedInUser: LoginUser? = null
)

/**
 * 管理登录表单、请求状态和本地会话写入。
 */
class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val authRepository = AuthRepository()
    private val sessionManager = SessionManager(application)

    // 可变态
    private val _uiState = MutableStateFlow(LoginUiState())
    // 只读态，防止UI层直接修改
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onAccountChange(account: String) {
        // 使用update保证原子性
        _uiState.update {
            it.copy(account = account, errorMessage = null)
        }
    }

    fun onPasswordChange(password: String) {
        _uiState.update {
            it.copy(password = password, errorMessage = null)
        }
    }

    fun onAgreementChange(isAgreed: Boolean) {
        _uiState.update {
            it.copy(isAgreed = isAgreed, errorMessage = null)
        }
    }

    /**
     * 校验表单与协议状态，调用认证仓库并持久化成功登录结果。
     *
     * 请求期间会忽略重复点击；失败信息会转换为可直接展示的中文提示。
     */
    fun login() {
        val state = _uiState.value
        if (state.isLoading) return

        val account = state.account.trim()
        val validationMessage = when {
            account.isBlank() -> "请输入用户名、手机号或邮箱"
            state.password.isBlank() -> "请输入登录密码"
            !state.isAgreed -> "请先同意用户协议和隐私政策"
            else -> null
        }

        if (validationMessage != null) {
            _uiState.update {
                it.copy(errorMessage = validationMessage)
            }
            return
        }

        _uiState.update {
            it.copy(isLoading = true, errorMessage = null)
        }

        // 发送登录请求
        viewModelScope.launch {
            authRepository.login(account, state.password)
                .onSuccess { response ->
                    sessionManager.saveSession(response)
                    _uiState.update {
                        it.copy(
                            account = account,
                            isLoading = false,
                            errorMessage = null,
                            loggedInUser = response.user
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.toUserMessage()
                        )
                    }
                }
        }
    }

    /**
     * 在 Throwable 中追加 toUserMessage 方法
     */
    private fun Throwable.toUserMessage(): String {
        return when (this) {
            is AuthException -> message ?: "登录失败"
            is SocketTimeoutException -> "连接服务器超时，请稍后重试"
            is UnknownHostException, is ConnectException -> {
                "无法连接服务器，请确认后端服务已启动"
            }

            is IOException -> "网络连接失败，请检查网络后重试"
            else -> "登录失败，请稍后重试"
        }
    }
}

package com.sympsel.symcats.validation

/**
 * 注册表单各字段的校验结果。
 */
data class RegisterValidationResult(
    val usernameError: String? = null,
    val nicknameError: String? = null,
    val passwordError: String? = null,
    val ensurePasswordError: String? = null,
    val phoneError: String? = null,
    val emailError: String? = null
) {
    // 所有字段都校验通过
    val isValid: Boolean
        get() = listOf(
            usernameError,
            nicknameError,
            passwordError,
            ensurePasswordError,
            phoneError,
            emailError
        ).all { it == null }
}

/**
 * 客户端注册规则，提前向用户反馈明显无效的输入。
 *
 * 服务端仍会执行相同的约束校验，客户端校验不能替代后端安全校验。
 */
object RegisterValidator {
    // 4-20个数字、字母、下划线
    private val usernameRegex = Regex("^[A-Za-z0-9_]{4,20}$")
    // 中国大陆手机号格式
    private val chinaMobileRegex = Regex("^1[3-9]\\d{9}$")
    // 邮箱格式
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")

    /**
     * 标准化并校验全部注册字段；空值错误集中在返回对象中。
     */
    fun validate(
        username: String,
        nickname: String,
        password: String,
        ensurePassword: String,
        phone: String,
        email: String
    ): RegisterValidationResult {
        val normalizedUsername = username.trim()
        val normalizedNickname = nickname.trim()
        val normalizedPhone = phone.trim()
        val normalizedEmail = email.trim()

        return RegisterValidationResult(
            usernameError = when {
                normalizedUsername.isBlank() -> "请输入用户名"
                !usernameRegex.matches(normalizedUsername) ->
                    "用户名需为4-20位字母、数字或下划线"
                else -> null
            },
            nicknameError = when {
                normalizedNickname.isBlank() -> "请输入昵称"
                normalizedNickname.length > 30 -> "昵称不能超过30个字符"
                else -> null
            },
            passwordError = when {
                password.isBlank() -> "请输入密码"
                password.length !in 8..32 -> "密码长度需为8-32位"
                !password.any(Char::isLetter) -> "密码需包含字母"
                !password.any(Char::isDigit) -> "密码需包含数字"
                else -> null
            },
            ensurePasswordError = when {
                password != ensurePassword -> "两次输入密码不一致"
                else -> null
            },
            phoneError = when {
                normalizedPhone.isBlank() -> null
                !chinaMobileRegex.matches(normalizedPhone) -> "手机号格式不正确"
                else -> null
            },
            emailError = when {
                normalizedEmail.isBlank() -> null
                !emailRegex.matches(normalizedEmail) -> "邮箱格式不正确"
                else -> null
            }
        )
    }
}

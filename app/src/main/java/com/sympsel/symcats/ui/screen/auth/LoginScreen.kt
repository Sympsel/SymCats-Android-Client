package com.sympsel.symcats.ui.screen.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.R
import com.sympsel.symcats.ui.component.TextInputLine
import com.sympsel.symcats.ui.theme.GlobalBackgroundColor
import com.sympsel.symcats.viewmodel.LoginUiState

private val LOGIN_SUBTITLE = """
    找到彼此
    从第一次领养开始
""".trimIndent()

private const val LOGIN_DESCRIPTION =
    "在这里你可以浏览待领养的宠物、提交领养申请、随时查看审核进度与公告。"

/**
 * 登录的 UI 组件
 */
@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onAccountChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onAgreementChange: (Boolean) -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onGuestClick: () -> Unit
) {
    var legalDocument by rememberSaveable {
        mutableStateOf<LegalDocument?>(null)
    }
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = GlobalBackgroundColor,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            AppIcon()
            ContentArea()
            InputGroup(
                account = uiState.account,
                onAccountChange = onAccountChange,
                password = uiState.password,
                onPasswordChange = onPasswordChange,
                enabled = !uiState.isLoading
            )
            Spacer(modifier = Modifier.height(16.dp))
            ButtonGroup(
                isLoading = uiState.isLoading,
                errorMessage = uiState.errorMessage,
                onLoginClick = onLoginClick,
                onRegisterClick = onRegisterClick,
                onGuestClick = onGuestClick
            )
            RichAgreementCheckbox(
                isChecked = uiState.isAgreed,
                onCheckedChange = onAgreementChange,
                enabled = !uiState.isLoading,
                onUserAgreementClick = {
                    legalDocument = LegalDocument.USER_AGREEMENT
                },
                onPrivacyPolicyClick = {
                    legalDocument = LegalDocument.PRIVACY_POLICY
                }
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    legalDocument?.let { document ->
        AlertDialog(
            onDismissRequest = { legalDocument = null },
            title = {
                Text(
                    text = document.title,
                    color = Color(0xFF173A32),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = document.content,
                        color = Color(0xFF173A32).copy(alpha = 0.7f),
                        fontSize = 13.sp,
                        lineHeight = 21.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { legalDocument = null }) {
                    Text("我知道了", color = Color(0xFF1EA39E))
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(8.dp)
        )
    }
}

private enum class LegalDocument(
    val title: String,
    val content: String
) {
    USER_AGREEMENT(
        "用户协议",
        """
        1. 用户应提供真实、准确且可联系的账号与申请信息。

        2. 领养申请提交后，平台管理员会核验领养条件、居住环境和家庭成员意见。

        3. 用户不得利用平台发布违法、虚假、骚扰或侵犯他人权益的信息。

        4. 领养成功后应遵守领养承诺，不得遗弃、虐待宠物，并配合平台回访。

        5. 平台可根据违规情况限制账号功能，并保留依法追究责任的权利。

        6. 继续注册或使用本应用即表示你已阅读并同意本协议。
        """.trimIndent()
    ),
    PRIVACY_POLICY(
        "隐私政策",
        """
        1. 平台会收集账号、联系方式、领养申请和咨询内容，用于身份验证、申请审核与业务沟通。

        2. 用户上传的头像和宠物图片仅用于资料展示及相关业务处理。

        3. 私密咨询仅咨询发起人和平台管理员可见；公开咨询可能在回复后公开展示。

        4. 平台不会将手机号、邮箱等个人信息用于与领养服务无关的用途。

        5. 用户可在个人资料页查看和修改可编辑信息，并可退出登录清除本地会话。

        6. 如需删除账号或进一步处理个人信息，请联系平台管理员。
        """.trimIndent()
    )
}

@Composable
private fun AppIcon() {
    Column(
        modifier = Modifier
            .padding(20.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.app_icon),
            contentDescription = "应用图标",
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(10.dp)),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
private fun ContentArea() {
    val titleColor = Color(0xff173a32)
    val descColor = Color(0xff173a32).copy(alpha = 0.6f) // 透明度

    Column(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth(),
    ) {
        Text(
            text = LOGIN_SUBTITLE,
            fontSize = 32.sp,
            color = titleColor,
            fontWeight = FontWeight.Bold,
            lineHeight = 44.sp,
            letterSpacing = 1.sp // 字间距
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = LOGIN_DESCRIPTION,
            fontSize = 15.sp,
            color = descColor,
            lineHeight = 24.sp,
            textAlign = TextAlign.Start,
        )
    }
}

@Composable
private fun InputGroup(
    account: String,
    onAccountChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    // 等待服务器响应时阻止交互
    enabled: Boolean
) {
    TextInputLine(
        label = "账号",
        placeholder = "用户名、手机号或邮箱",
        value = account,
        onValueChange = onAccountChange,
        enabled = enabled,
        keyboardType = KeyboardType.Text,
        imeAction = ImeAction.Next
    )
    TextInputLine(
        label = "密码",
        placeholder = "请输入登录密码",
        value = password,
        onValueChange = onPasswordChange,
        enabled = enabled,
        keyboardType = KeyboardType.Password,
        imeAction = ImeAction.Done,
        visualTransformation = PasswordVisualTransformation()
    )
}

@Composable
private fun ButtonGroup(
    isLoading: Boolean,
    errorMessage: String?,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onGuestClick: () -> Unit
) {
    val bkColor = Color(0xff1ea39e)

    Column(
        modifier = Modifier
            .padding(20.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                color = Color(0xffb3261e),
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
        Box(
            modifier = Modifier
                .padding(10.dp)
                .fillMaxWidth()
                .alpha(if (isLoading) 0.7f else 1f)
                .background(
                    color = bkColor,
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .clickable(
                    enabled = !isLoading,
                    onClick = onLoginClick
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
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
                        text = "登录中...",
                        color = Color.White,
                        fontSize = 18.sp
                    )
                }
            } else {
                Text(
                    text = "登录",
                    color = Color.White,
                    fontSize = 20.sp
                )
            }
        }
        Box(
            modifier = Modifier
                .padding(10.dp)
                .fillMaxWidth()
                .clickable(
                    enabled = !isLoading,
                    onClick = onRegisterClick
                )
                .padding(horizontal = 16.dp, vertical = 3.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "注册账号",
                color = bkColor,
                fontSize = 20.sp
            )
        }
        Text(
            text = "游客浏览",
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .clickable(
                    enabled = !isLoading,
                    onClick = onGuestClick
                )
                .padding(horizontal = 12.dp, vertical = 7.dp),
            color = Color(0xff173a32).copy(alpha = 0.58f),
            fontSize = 13.sp
        )
    }
}

@Composable
private fun RichAgreementCheckbox(
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean,
    onUserAgreementClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit
) {
    val linkColor = Color(0xff1ea39e)
    val linkStyles = TextLinkStyles(
        style = SpanStyle(
            color = linkColor,
            fontWeight = FontWeight.Bold,
            textDecoration = TextDecoration.Underline
        )
    )

    val annotatedText = buildAnnotatedString {
        append("登录即表示同意")

        // 用户协议链接
        withLink(
            LinkAnnotation.Clickable(
                tag = "USER_AGREEMENT",
                styles = linkStyles
            ) {
                onUserAgreementClick()
            }
        ) {
            append("《用户协议》")
        }

        append("及")

        // 隐私政策链接
        withLink(
            LinkAnnotation.Clickable(
                tag = "PRIVACY_POLICY",
                styles = linkStyles
            ) {
                onPrivacyPolicyClick()
            }
        ) {
            append("《隐私政策》")
        }
        append("。")
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = isChecked,
                enabled = enabled,
                onValueChange = onCheckedChange,
                role = Role.Checkbox
            )
            .padding(start = 30.dp)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Checkbox(
            checked = isChecked,
            onCheckedChange = null,
            enabled = enabled
        )

        Text(
            text = annotatedText,
            style = TextStyle(fontSize = 14.sp, color = Color.Gray)
        )
    }
}

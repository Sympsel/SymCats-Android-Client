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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import com.sympsel.symcats.MainActivity
import com.sympsel.symcats.ui.style.GlobalBackgroundColor
import com.sympsel.symcats.viewmodel.LoginUiState
import com.sympsel.symcats.viewmodel.LoginViewModel



class LoginActivity : AppCompatActivity() {
    private val loginViewModel: LoginViewModel by viewModels()

    companion object {
//        val title = "登录与注册"
        val subtitle =
            """
               找到彼此
               从第一次领养开始
            """.trimIndent()
        val description =
            """
                在这里你可以浏览待领养的宠物、提交领养申请、随时查看审核进度与公告，并且与所领养的宠物互动。 
            """.trimIndent()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by loginViewModel.uiState.collectAsState()

            LaunchedEffect(uiState.loggedInUser?.username) {
                uiState.loggedInUser?.let {
                    startActivity(
                        Intent(this@LoginActivity, MainActivity::class.java)
                    )
                    finish()
                }
            }

            WholePage(
                uiState = uiState,
                onAccountChange = loginViewModel::onAccountChange,
                onPasswordChange = loginViewModel::onPasswordChange,
                onAgreementChange = loginViewModel::onAgreementChange,
                onLoginClick = loginViewModel::login
            )
        }

    }
}

@Composable
fun WholePage(
    uiState: LoginUiState,
    onAccountChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onAgreementChange: (Boolean) -> Unit,
    onLoginClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
            .imePadding()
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
        Spacer(modifier = Modifier.weight(1f))
        ButtonGroup(
            isLoading = uiState.isLoading,
            errorMessage = uiState.errorMessage,
            onLoginClick = onLoginClick
        )
        RichAgreementCheckbox(
            isChecked = uiState.isAgreed,
            onCheckedChange = onAgreementChange,
            enabled = !uiState.isLoading,
            onUserAgreementClick = { /* 跳转用户协议 */ },
            onPrivacyPolicyClick = { /* 跳转隐私政策 */ }
        )
        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
fun AppIcon() {
    Column(
        modifier = Modifier
            .padding(20.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SubcomposeAsyncImage(
            model = "https://picsum.photos/300",
            contentDescription = "领养主题插画",
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(10.dp)),
            loading = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            },
            error = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null)
                }
            },
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun ContentArea() {
    val titleColor = Color(0xff173a32)
    val descColor = Color(0xff173a32).copy(alpha = 0.6f) // 透明度

    Column(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth(),
    ) {
        Text(
            text = LoginActivity.subtitle,
            fontSize = 32.sp,
            color = titleColor,
            fontWeight = FontWeight.Bold,
            lineHeight = 44.sp,
            letterSpacing = 1.sp // 字间距
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = LoginActivity.description,
            fontSize = 15.sp,
            color = descColor,
            lineHeight = 24.sp,
            textAlign = TextAlign.Start,
        )
    }
}

@Composable
fun InputFrame(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 14.dp, start = 20.dp, end = 20.dp),
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = true,
        shape = RoundedCornerShape(8.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction
        ),
        visualTransformation = visualTransformation
    )
}

@Composable
fun InputGroup(
    account: String,
    onAccountChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    enabled: Boolean
) {
    InputFrame(
        label = "账号",
        placeholder = "请输入用户名/手机号",
        value = account,
        onValueChange = onAccountChange,
        enabled = enabled,
        keyboardType = KeyboardType.Text,
        imeAction = ImeAction.Next
    )
    InputFrame(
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
fun ButtonGroup(
    isLoading: Boolean,
    errorMessage: String?,
    onLoginClick: () -> Unit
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
                .background(Color.Transparent)
                .padding(horizontal = 16.dp, vertical = 3.dp),

            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "注册账号",
                color = bkColor,
                fontSize = 20.sp
            )
        }
    }
}

@Composable
fun RichAgreementCheckbox(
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
            .padding(start = 20.dp)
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

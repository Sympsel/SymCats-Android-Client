package com.sympsel.symcats.ui.screen.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.model.User
import com.sympsel.symcats.ui.component.SymPrimaryButton
import com.sympsel.symcats.ui.component.SymStatusPill
import com.sympsel.symcats.ui.component.SymTopBar
import com.sympsel.symcats.ui.component.trackKeyboardInputBounds
import com.sympsel.symcats.ui.theme.GlobalBackgroundColor
import com.sympsel.symcats.ui.theme.SymError
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary

/**
 * 账号安全页面，展示账号信息并提供密码修改入口。
 */
@Composable
fun AccountSecurityScreen(
    user: User,
    isSaving: Boolean,
    onBack: () -> Unit,
    onChangePassword: (String, String) -> Unit
) {
    var oldPassword by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var validationMessage by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
            .imePadding()
    ) {
        SymTopBar(
            title = "账号与安全",
            subtitle = "管理登录账号和密码",
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SymSurface, RoundedCornerShape(8.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "登录账号",
                        color = SymTextSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = user.username,
                        color = SymInk,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "账号状态",
                        color = SymTextSecondary,
                        fontSize = 12.sp
                    )
                    SymStatusPill(text = user.status.label)
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "修改登录密码",
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
                color = SymInk,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SymSurface, RoundedCornerShape(8.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                PasswordField(
                    label = "当前密码",
                    value = oldPassword,
                    onValueChange = { oldPassword = it },
                    enabled = !isSaving,
                    imeAction = ImeAction.Next
                )
                PasswordField(
                    label = "新密码",
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    enabled = !isSaving,
                    imeAction = ImeAction.Next
                )
                PasswordField(
                    label = "确认新密码",
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    enabled = !isSaving,
                    imeAction = ImeAction.Done
                )
                Text(
                    text = "8-32 位，需同时包含字母和数字",
                    modifier = Modifier.padding(bottom = 8.dp),
                    color = SymTextSecondary,
                    fontSize = 10.sp
                )
            }
            validationMessage?.let { message ->
                Text(
                    text = message,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 10.dp),
                    color = SymError,
                    fontSize = 11.sp
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            SymPrimaryButton(
                text = if (isSaving) "提交中..." else "确认修改密码",
                onClick = {
                    validationMessage = validatePasswordChange(
                        oldPassword = oldPassword,
                        newPassword = newPassword,
                        confirmPassword = confirmPassword
                    )
                    if (validationMessage == null) {
                        onChangePassword(oldPassword, newPassword)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    imeAction: ImeAction
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .trackKeyboardInputBounds(),
        label = { Text(label) },
        enabled = enabled,
        singleLine = true,
        shape = RoundedCornerShape(7.dp),
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = imeAction
        )
    )
}

private fun validatePasswordChange(
    oldPassword: String,
    newPassword: String,
    confirmPassword: String
): String? = when {
    oldPassword.isBlank() -> "请输入当前密码"
    !newPassword.matches(Regex("^(?=.*[A-Za-z])(?=.*\\d).{8,32}$")) ->
        "新密码必须为 8-32 位且同时包含字母和数字"
    newPassword == oldPassword -> "新密码不能与当前密码相同"
    newPassword != confirmPassword -> "两次输入的新密码不一致"
    else -> null
}

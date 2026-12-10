package com.sympsel.symcats.ui.screen.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.model.User
import com.sympsel.symcats.model.UserProfileUpdateRequest
import com.sympsel.symcats.model.enums.UserGender
import com.sympsel.symcats.ui.component.SymChoiceChip
import com.sympsel.symcats.ui.component.SymPrimaryButton
import com.sympsel.symcats.ui.component.SymTopBar
import com.sympsel.symcats.ui.component.UserAvatar
import com.sympsel.symcats.ui.component.trackKeyboardInputBounds
import com.sympsel.symcats.ui.theme.GlobalBackgroundColor
import com.sympsel.symcats.ui.theme.SymError
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymMintSoft
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary

/**
 * 编辑昵称、联系方式、头像、性别和个人简介。
 */
@Composable
fun EditProfileScreen(
    user: User,
    isSaving: Boolean,
    isUploadingImage: Boolean,
    onBack: () -> Unit,
    onUploadAvatar: (Uri, onSuccess: (String) -> Unit) -> Unit,
    onSave: (UserProfileUpdateRequest) -> Unit
) {
    var nickname by rememberSaveable(user.id, user.updatedAt) {
        mutableStateOf(user.nickname)
    }
    var phone by rememberSaveable(user.id, user.updatedAt) {
        mutableStateOf(user.phone.orEmpty())
    }
    var email by rememberSaveable(user.id, user.updatedAt) {
        mutableStateOf(user.email.orEmpty())
    }
    var genderName by rememberSaveable(user.id, user.updatedAt) {
        mutableStateOf(user.gender.name)
    }
    var bio by rememberSaveable(user.id, user.updatedAt) {
        mutableStateOf(user.bio.orEmpty())
    }
    var avatarUrl by rememberSaveable(user.id, user.updatedAt) {
        mutableStateOf(user.avatarUrl)
    }
    var validationMessage by rememberSaveable { mutableStateOf<String?>(null) }
    val gender = UserGender.valueOf(genderName)
    val avatarPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            onUploadAvatar(it) { uploadedUrl ->
                avatarUrl = uploadedUrl
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
            .imePadding()
    ) {
        SymTopBar(
            title = "个人资料",
            subtitle = "维护联系方式和公开介绍",
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SymSurface, RoundedCornerShape(8.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(82.dp),
                    contentAlignment = Alignment.Center
                ) {
                    UserAvatar(
                        avatarUrl = avatarUrl,
                        nickname = nickname,
                        modifier = Modifier.size(82.dp)
                    )
                    if (isUploadingImage) {
                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(15.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "头像",
                        color = SymInk,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "支持 JPG、PNG、WEBP，最大 5 MB",
                        color = SymTextSecondary,
                        fontSize = 9.sp
                    )
                    Spacer(modifier = Modifier.height(9.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(SymMintSoft)
                            .clickable(
                                enabled = !isSaving && !isUploadingImage
                            ) {
                                avatarPicker.launch("image/*")
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = when {
                                isUploadingImage -> "上传中..."
                                avatarUrl.isNullOrBlank() -> "上传头像"
                                else -> "更换头像"
                            },
                            color = SymPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SymSurface, RoundedCornerShape(8.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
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
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SymSurface, RoundedCornerShape(8.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .trackKeyboardInputBounds(),
                    label = { Text("昵称") },
                    placeholder = { Text("1-30 个字符") },
                    enabled = !isSaving,
                    singleLine = true,
                    shape = RoundedCornerShape(7.dp),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next
                    )
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .trackKeyboardInputBounds(),
                    label = { Text("手机号") },
                    placeholder = { Text("选填") },
                    enabled = !isSaving,
                    singleLine = true,
                    shape = RoundedCornerShape(7.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next
                    )
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .trackKeyboardInputBounds(),
                    label = { Text("邮箱") },
                    placeholder = { Text("选填") },
                    enabled = !isSaving,
                    singleLine = true,
                    shape = RoundedCornerShape(7.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )
                Text(
                    text = "性别",
                    modifier = Modifier.padding(top = 6.dp, bottom = 8.dp),
                    color = SymInk,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UserGender.entries.forEach { item ->
                        SymChoiceChip(
                            text = item.label,
                            selected = gender == item,
                            onClick = {
                                if (!isSaving) genderName = item.name
                            }
                        )
                    }
                }
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp, bottom = 8.dp)
                        .heightIn(min = 112.dp)
                        .trackKeyboardInputBounds(),
                    label = { Text("个人简介") },
                    placeholder = { Text("最多 255 个字符") },
                    enabled = !isSaving,
                    shape = RoundedCornerShape(7.dp),
                    minLines = 4,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done
                    )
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
                text = if (isSaving) "保存中..." else "保存资料",
                onClick = {
                    val trimmedNickname = nickname.trim()
                    val trimmedPhone = phone.trim()
                    val trimmedEmail = email.trim()
                    validationMessage = validateProfile(
                        nickname = trimmedNickname,
                        phone = trimmedPhone,
                        email = trimmedEmail,
                        bio = bio.trim()
                    )
                    if (validationMessage == null) {
                        onSave(
                            UserProfileUpdateRequest(
                                nickname = trimmedNickname,
                                phone = trimmedPhone.takeIf { it.isNotEmpty() },
                                email = trimmedEmail
                                    .takeIf { it.isNotEmpty() }
                                    ?.lowercase(),
                                avatarUrl = avatarUrl,
                                gender = gender,
                                bio = bio.trim().takeIf { it.isNotEmpty() }
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving && !isUploadingImage
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

private fun validateProfile(
    nickname: String,
    phone: String,
    email: String,
    bio: String
): String? = when {
    nickname.isBlank() || nickname.length > 30 -> "昵称长度必须为 1-30 个字符"
    phone.isNotEmpty() && !phone.matches(Regex("^1[3-9]\\d{9}$")) ->
        "手机号格式不正确"
    email.isNotEmpty() &&
        !email.matches(Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) ->
        "邮箱格式不正确"
    bio.length > 255 -> "个人简介最多 255 个字符"
    else -> null
}

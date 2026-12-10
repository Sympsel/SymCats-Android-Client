package com.sympsel.symcats.ui.screen.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.ui.component.SymSectionHeader
import com.sympsel.symcats.data.local.NotificationPreferences
import com.sympsel.symcats.model.User
import com.sympsel.symcats.model.UserOverview
import com.sympsel.symcats.model.enums.UserRole
import com.sympsel.symcats.ui.theme.SymBorder
import com.sympsel.symcats.ui.theme.SymError
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymMintSoft
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary
import com.sympsel.symcats.ui.theme.SymWarm


/**
 * 用户个人信息页
 */
@Composable
fun ProfileScreen(
    user: User?,
    overview: UserOverview?,
    notificationPreferences: NotificationPreferences,
    announcementCount: Int,
    onApplicationsClick: () -> Unit,
    onConsultationClick: () -> Unit,
    onAnnouncementsClick: () -> Unit,
    onAdminClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onAccountSecurityClick: () -> Unit,
    onNotificationSettingsClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    val nickname = user?.nickname ?: "未登录用户"
    val account = user?.username ?: "游客"
    val roleLabel = user?.role?.label ?: "普通用户"
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }
    val pendingApplicationCount = overview?.pendingApplicationCount ?: 0
    val replyCount = overview?.replyCount ?: 0
    val showApplicationReminder =
        notificationPreferences.applicationUpdates && pendingApplicationCount > 0
    val showConsultationReminder =
        notificationPreferences.consultationReplies && replyCount > 0
    val showAnnouncementReminder =
        notificationPreferences.announcements && announcementCount > 0
    val hasReminder = showApplicationReminder ||
            showConsultationReminder ||
            showAnnouncementReminder

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SymInk)
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .background(SymWarm, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = nickname.firstOrNull()?.toString() ?: "用",
                            color = SymInk,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(13.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = nickname,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = "$account · $roleLabel",
                            color = Color.White.copy(alpha = 0.62f),
                            fontSize = 10.sp
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(
                                Color.White.copy(alpha = 0.12f),
                                RoundedCornerShape(5.dp)
                            )
                            .clickable(
                                enabled = user != null,
                                onClick = onEditProfileClick
                            )
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (user != null) {
                            Text(
                                text = "编辑资料",
                                color = Color.White.copy(alpha = 0.82f),
                                fontSize = 10.sp
                            )
                            // 编辑资料右边的小箭头
                            Icon(
                                imageVector =
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.62f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                ProfileStat(
                    pendingApplicationCount.toString(),
                    "待审申请",
                    Modifier.weight(1f),
                    onClick = onApplicationsClick
                )
                ProfileStat(
                    (overview?.approvedApplicationCount ?: 0).toString(),
                    "已通过",
                    Modifier.weight(1f),
                    onClick = onApplicationsClick
                )
                ProfileStat(
                    replyCount.toString(),
                    "平台回复",
                    Modifier.weight(1f),
                    onClick = onConsultationClick
                )
            }
        }
        if (hasReminder) {
            item {
                Column(
                    modifier = Modifier.padding(
                        horizontal = 20.dp,
                        vertical = 16.dp
                    )
                ) {
                    SymSectionHeader(title = "待处理提醒")
                    Spacer(modifier = Modifier.height(8.dp))
                    if (showApplicationReminder) {
                        ProfileMenuRow(
                            icon = Icons.AutoMirrored.Filled.List,
                            title = "$pendingApplicationCount 条申请正在等待审核",
                            note = "查看进度",
                            onClick = onApplicationsClick
                        )
                    }
                    if (showConsultationReminder) {
                        ProfileMenuRow(
                            icon = Icons.Default.Email,
                            title = "平台累计回复 $replyCount 次",
                            note = "查看咨询",
                            onClick = onConsultationClick
                        )
                    }
                    if (showAnnouncementReminder) {
                        ProfileMenuRow(
                            icon = Icons.Default.Notifications,
                            title = "平台已发布 $announcementCount 条公告",
                            note = "查看公告",
                            onClick = onAnnouncementsClick
                        )
                    }
                }
            }
        }
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                SymSectionHeader(title = "我的服务")
                Spacer(modifier = Modifier.height(8.dp))
                ProfileMenuRow(
                    icon = Icons.AutoMirrored.Filled.List,
                    title = "我的领养申请",
                    note = "$pendingApplicationCount 条待审核",
                    onClick = onApplicationsClick
                )
                ProfileMenuRow(
                    icon = Icons.Default.Email,
                    title = "在线留言咨询",
                    note = "${overview?.openConsultationCount ?: 0} 个进行中",
                    onClick = onConsultationClick
                )
                ProfileMenuRow(
                    icon = Icons.Default.Notifications,
                    title = "公告与动态",
                    note = "查看平台消息",
                    onClick = onAnnouncementsClick
                )
                if (user?.role == UserRole.ADMIN) {
                    ProfileMenuRow(
                        icon = Icons.Default.Build,
                        title = "管理工作台",
                        note = "管理员入口",
                        onClick = onAdminClick
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                SymSectionHeader(title = "账号与设置")
                Spacer(modifier = Modifier.height(8.dp))
                ProfileMenuRow(
                    icon = Icons.Default.AccountCircle,
                    title = "个人资料",
                    note = "昵称、联系方式",
                    onClick = onEditProfileClick
                )
                ProfileMenuRow(
                    icon = Icons.Default.Lock,
                    title = "账号与安全",
                    note = "登录密码",
                    onClick = onAccountSecurityClick
                )
                ProfileMenuRow(
                    icon = Icons.Default.Settings,
                    title = "通知与设置",
                    note = "提醒偏好",
                    onClick = onNotificationSettingsClick
                )
                Spacer(modifier = Modifier.height(18.dp))
                OutlinedButton(
                    onClick = {
                        // 只有非游客登录时才会显示窗口
                        if (user == null) {
                            showLogoutDialog = false
                            onLogoutClick()
                        } else {
                            showLogoutDialog = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(7.dp),
                    border = BorderStroke(1.dp, SymError.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = SymError
                    )
                ) {
                    Text(
                        text = if (user == null) "去登录/注册" else "退出登录",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text(
                    text = "退出登录",
                    color = SymInk,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "退出后需要重新输入账号和密码。",
                    color = SymTextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogoutClick()
                    }
                ) {
                    Text(
                        text = "确认退出",
                        color = SymError,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(text = "取消", color = SymTextSecondary)
                }
            },
            containerColor = SymSurface,
            shape = RoundedCornerShape(8.dp)
        )
    }
}

@Composable
private fun ProfileStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(7.dp))
            .background(SymSurface)
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = SymInk,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            color = SymTextSecondary,
            fontSize = 9.sp
        )
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    note: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(SymMintSoft, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SymPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(11.dp))
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            color = SymInk,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        if (note.isNotBlank()) {
            Text(
                text = note,
                color = SymTextSecondary,
                fontSize = 9.sp
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = SymBorder,
            modifier = Modifier.size(16.dp)
        )
    }
}

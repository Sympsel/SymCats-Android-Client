package com.sympsel.symcats.ui.screen.admin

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.model.User
import com.sympsel.symcats.model.enums.UserRole
import com.sympsel.symcats.model.enums.UserStatus
import com.sympsel.symcats.ui.component.StatusTone
import com.sympsel.symcats.ui.component.SymChoiceChip
import com.sympsel.symcats.ui.component.SymStatusPill
import com.sympsel.symcats.ui.component.SymTopBar
import com.sympsel.symcats.ui.theme.GlobalBackgroundColor
import com.sympsel.symcats.ui.theme.SymBlueSoft
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymMintSoft
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary

@Composable
fun AdminUserManagementScreen(
    users: List<User>,
    currentUserId: String?,
    isLoading: Boolean,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onStatusChange: (String, UserStatus) -> Unit
) {
    var selectedFilter by rememberSaveable { mutableStateOf("全部") }
    val visibleUsers = when (selectedFilter) {
        "正常" -> users.filter { it.status == UserStatus.ACTIVE }
        "已禁用" -> users.filter { it.status == UserStatus.DISABLED }
        "管理员" -> users.filter { it.role == UserRole.ADMIN }
        else -> users
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
    ) {
        SymTopBar(
            title = "用户管理",
            subtitle = "查看账号并控制登录状态",
            onBack = onBack,
            trailing = {
                SymStatusPill(
                    text = "共 ${users.size} 人",
                    tone = StatusTone.PRIMARY
                )
            }
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val filters = listOf("全部", "正常", "已禁用", "管理员")
                items(filters) { filter ->
                    val count = when (filter) {
                        "正常" -> users.count { it.status == UserStatus.ACTIVE }
                        "已禁用" -> users.count {
                            it.status == UserStatus.DISABLED
                        }
                        "管理员" -> users.count { it.role == UserRole.ADMIN }
                        else -> users.size
                    }
                    SymChoiceChip(
                        text = "$filter $count",
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            when {
                isLoading && users.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = SymPrimary)
                    }
                }

                visibleUsers.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "当前筛选下没有用户",
                            color = SymTextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(
                            items = visibleUsers,
                            key = { it.id }
                        ) { user ->
                            AdminUserCard(
                                user = user,
                                canManage = user.id != currentUserId &&
                                    user.role != UserRole.ADMIN,
                                isSubmitting = isSubmitting,
                                onStatusChange = onStatusChange
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUserCard(
    user: User,
    canManage: Boolean,
    isSubmitting: Boolean,
    onStatusChange: (String, UserStatus) -> Unit
) {
    val nextStatus = if (user.status == UserStatus.ACTIVE) {
        UserStatus.DISABLED
    } else {
        UserStatus.ACTIVE
    }
    val actionText = if (nextStatus == UserStatus.DISABLED) "禁用" else "启用"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SymSurface, RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .background(SymBlueSoft, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = user.nickname.firstOrNull()?.toString() ?: "用",
                color = SymInk,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = user.nickname,
                    modifier = Modifier.weight(1f),
                    color = SymInk,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                SymStatusPill(
                    text = user.status.label,
                    tone = if (user.status == UserStatus.ACTIVE) {
                        StatusTone.PRIMARY
                    } else {
                        StatusTone.DANGER
                    }
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "@${user.username} · ${user.role.label}",
                color = SymTextSecondary,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = user.phone ?: user.email ?: "未绑定联系方式",
                color = SymTextSecondary,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (canManage) {
            Spacer(modifier = Modifier.width(9.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(SymMintSoft)
                    .clickable(enabled = !isSubmitting) {
                        onStatusChange(user.id, nextStatus)
                    }
                    .padding(horizontal = 11.dp, vertical = 7.dp)
            ) {
                Text(
                    text = actionText,
                    color = SymPrimary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

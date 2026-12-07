package com.sympsel.symcats.ui.screen.profile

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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.ui.component.SymSectionHeader
import com.sympsel.symcats.ui.mock.MockData
import com.sympsel.symcats.ui.theme.SymBorder
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymMintSoft
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary
import com.sympsel.symcats.ui.theme.SymWarm


@Composable
fun ProfileScreen(
    onApplicationsClick: () -> Unit,
    onConsultationClick: () -> Unit,
    onAnnouncementsClick: () -> Unit,
    onAdminClick: () -> Unit
) {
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
                            text = "爱",
                            color = SymInk,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(13.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = MockData.profileName,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = "${MockData.profileAccount} · 普通用户",
                            color = Color.White.copy(alpha = 0.62f),
                            fontSize = 10.sp
                        )
                    }
                    Text(
                        text = "编辑资料",
                        modifier = Modifier
                            .background(
                                Color.White.copy(alpha = 0.12f),
                                RoundedCornerShape(5.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        color = Color.White.copy(alpha = 0.82f),
                        fontSize = 10.sp
                    )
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
                ProfileStat("3", "领养申请", Modifier.weight(1f))
                ProfileStat("2", "我的咨询", Modifier.weight(1f))
                ProfileStat("5", "宠物收藏", Modifier.weight(1f))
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
                    note = "1 条待审核",
                    onClick = onApplicationsClick
                )
                ProfileMenuRow(
                    icon = Icons.Default.Email,
                    title = "在线留言咨询",
                    note = "1 条已回复",
                    onClick = onConsultationClick
                )
                ProfileMenuRow(
                    icon = Icons.Default.Notifications,
                    title = "公告与动态",
                    note = "查看平台消息",
                    onClick = onAnnouncementsClick
                )
                ProfileMenuRow(
                    icon = Icons.Default.Build,
                    title = "管理工作台",
                    note = "管理员入口",
                    onClick = onAdminClick
                )
                Spacer(modifier = Modifier.height(18.dp))
                SymSectionHeader(title = "账号与设置")
                Spacer(modifier = Modifier.height(8.dp))
                ProfileMenuRow(
                    icon = Icons.Default.AccountCircle,
                    title = "个人资料",
                    note = "",
                    onClick = {}
                )
                ProfileMenuRow(
                    icon = Icons.Default.Lock,
                    title = "账号与安全",
                    note = "密码",
                    onClick = {}
                )
                ProfileMenuRow(
                    icon = Icons.Default.Settings,
                    title = "通知与设置",
                    note = "",
                    onClick = {}
                )
            }
        }
    }
}

@Composable
private fun ProfileStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(SymSurface, RoundedCornerShape(7.dp))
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

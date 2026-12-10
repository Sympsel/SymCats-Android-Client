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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.ui.component.StatusTone
import com.sympsel.symcats.ui.component.SymSectionHeader
import com.sympsel.symcats.ui.component.SymStatusPill
import com.sympsel.symcats.ui.component.SymTopBar
import com.sympsel.symcats.model.AdminDashboardSummary
import com.sympsel.symcats.model.AdoptionApplication
import com.sympsel.symcats.ui.presentation.displayDateTime
import com.sympsel.symcats.ui.theme.GlobalBackgroundColor
import com.sympsel.symcats.ui.theme.SymBlueSoft
import com.sympsel.symcats.ui.theme.SymBorder
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymMintSoft
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary


/**
 * 管理员工作台，展示运营统计和各管理入口。
 */
@Composable
fun AdminDashboardScreen(
    summary: AdminDashboardSummary?,
    pendingApplications: List<AdoptionApplication>,
    onBack: () -> Unit,
    onReviewClick: (String) -> Unit,
    onReviewListClick: () -> Unit,
    onPetManagementClick: () -> Unit,
    onAnnouncementManagementClick: () -> Unit,
    onConsultationManagementClick: () -> Unit,
    onUserManagementClick: () -> Unit,
    onCategoryManagementClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
    ) {
        SymTopBar(
            title = "管理工作台",
            subtitle = "实时数据",
            onBack = onBack,
            trailing = {
                SymStatusPill(
                    text = "ADMIN",
                    tone = StatusTone.WARM
                )
            }
        )
        LazyColumn(
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    AdminMetricCard(
                        value = (summary?.availablePetCount ?: 0).toString(),
                        label = "待领养宠物",
                        modifier = Modifier.weight(1f)
                    )
                    AdminMetricCard(
                        value = (summary?.pendingApplicationCount ?: 0).toString(),
                        label = "待审核申请",
                        modifier = Modifier.weight(1f)
                    )
                    AdminMetricCard(
                        value = (summary?.pendingConsultationCount ?: 0).toString(),
                        label = "待回复咨询",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                SymSectionHeader(title = "快捷管理")
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    AdminActionCard(
                        icon = Icons.Default.Build,
                        title = "宠物管理",
                        subtitle = "${summary?.availablePetCount ?: 0} 条待领养",
                        modifier = Modifier.weight(1f),
                        onClick = onPetManagementClick
                    )
                    AdminActionCard(
                        icon = Icons.Default.CheckCircle,
                        title = "领养审核",
                        subtitle = "${summary?.pendingApplicationCount ?: 0} 条待处理",
                        modifier = Modifier.weight(1f),
                        onClick = onReviewListClick
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    AdminActionCard(
                        icon = Icons.Default.Notifications,
                        title = "公告发布",
                        subtitle = "公告管理",
                        modifier = Modifier.weight(1f),
                        onClick = onAnnouncementManagementClick
                    )
                    AdminActionCard(
                        icon = Icons.Default.Email,
                        title = "咨询回复",
                        subtitle = "${summary?.pendingConsultationCount ?: 0} 条待回复",
                        modifier = Modifier.weight(1f),
                        onClick = onConsultationManagementClick
                    )
                }
            }
            item {
                AdminActionCard(
                    icon = Icons.AutoMirrored.Filled.List,
                    title = "分类管理",
                    subtitle = "维护宠物分类与排序",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onCategoryManagementClick
                )
            }
            item {
                AdminActionCard(
                    icon = Icons.Default.Person,
                    title = "用户管理",
                    subtitle = "${summary?.activeUserCount ?: 0} 个活跃账号",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onUserManagementClick
                )
            }
            item {
                SymSectionHeader(
                    title = "待处理事项",
                    actionText = "按时间排序"
                )
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SymSurface, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp)
                ) {
                    if (pendingApplications.isEmpty()) {
                        Text(
                            text = "暂无待处理申请",
                            modifier = Modifier.padding(vertical = 18.dp),
                            color = SymTextSecondary,
                            fontSize = 11.sp
                        )
                    } else {
                        pendingApplications.take(3).forEachIndexed { index, application ->
                            if (index > 0) {
                                HorizontalDivider(color = SymBorder)
                            }
                            ReviewRequestRow(
                                avatarText = application.applicant.nickname.firstOrNull()
                                    ?.toString()
                                    ?: "用",
                                title = "${application.applicant.nickname}申请领养“${application.pet.name}”",
                                subtitle = "待审核 · ${application.createdAt.displayDateTime()}",
                                tag = "审核",
                                onClick = { onReviewClick(application.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMetricCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(SymSurface, RoundedCornerShape(7.dp))
            .padding(horizontal = 11.dp, vertical = 14.dp)
    ) {
        Text(
            text = value,
            color = SymInk,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = SymTextSecondary,
            fontSize = 9.sp
        )
    }
}

@Composable
private fun AdminActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .background(SymSurface, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(SymMintSoft, RoundedCornerShape(7.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SymPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                color = SymInk,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                color = SymTextSecondary,
                fontSize = 9.sp
            )
        }
    }
}

/**
 * 审核申请行
 */
@Composable
private fun ReviewRequestRow(
    avatarText: String,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(SymBlueSoft, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = avatarText,
                color = SymInk,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = SymInk,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = SymTextSecondary,
                fontSize = 9.sp
            )
        }
        SymStatusPill(
            text = tag,
            tone = StatusTone.NEUTRAL
        )
    }
}

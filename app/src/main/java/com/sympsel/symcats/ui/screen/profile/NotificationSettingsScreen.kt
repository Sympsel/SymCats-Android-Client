package com.sympsel.symcats.ui.screen.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.data.local.NotificationPreferences
import com.sympsel.symcats.ui.component.SymTopBar
import com.sympsel.symcats.ui.theme.GlobalBackgroundColor
import com.sympsel.symcats.ui.theme.SymBorder
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary

/**
 * 通知偏好设置页面。
 */
@Composable
fun NotificationSettingsScreen(
    preferences: NotificationPreferences,
    onPreferencesChange: (NotificationPreferences) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
    ) {
        SymTopBar(
            title = "通知与设置",
            subtitle = "选择需要接收的站内提醒",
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
                    .padding(horizontal = 14.dp)
            ) {
                NotificationRow(
                    title = "领养进度",
                    subtitle = "申请状态和处理结果变化时提醒",
                    checked = preferences.applicationUpdates,
                    onCheckedChange = {
                        onPreferencesChange(
                            preferences.copy(applicationUpdates = it)
                        )
                    }
                )
                HorizontalDivider(color = SymBorder)
                NotificationRow(
                    title = "咨询回复",
                    subtitle = "平台回复在线咨询时提醒",
                    checked = preferences.consultationReplies,
                    onCheckedChange = {
                        onPreferencesChange(
                            preferences.copy(consultationReplies = it)
                        )
                    }
                )
                HorizontalDivider(color = SymBorder)
                NotificationRow(
                    title = "公告动态",
                    subtitle = "平台发布新公告时提醒",
                    checked = preferences.announcements,
                    onCheckedChange = {
                        onPreferencesChange(
                            preferences.copy(announcements = it)
                        )
                    }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "通知偏好保存在当前设备，重新登录后仍会保留。",
                modifier = Modifier.padding(horizontal = 4.dp),
                color = SymTextSecondary,
                fontSize = 10.sp,
                lineHeight = 16.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun NotificationRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = SymInk,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                color = SymTextSecondary,
                fontSize = 10.sp
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SymPrimary,
                checkedBorderColor = SymPrimary,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFD7E1DC),
                uncheckedBorderColor = SymBorder
            )
        )
    }
}

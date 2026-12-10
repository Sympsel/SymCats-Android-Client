package com.sympsel.symcats.ui.screen.announcement

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.model.Announcement
import com.sympsel.symcats.ui.component.StatusTone
import com.sympsel.symcats.ui.component.SymStatusPill
import com.sympsel.symcats.ui.component.SymTopBar
import com.sympsel.symcats.ui.presentation.displayDateTime
import com.sympsel.symcats.ui.theme.GlobalBackgroundColor
import com.sympsel.symcats.ui.theme.SymBorder
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymMintSoft
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymTextSecondary

/**
 * 展示公告正文、封面和发布时间。
 */
@Composable
fun AnnouncementDetailScreen(
    announcement: Announcement,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
    ) {
        SymTopBar(
            title = "公告详情",
            subtitle = "平台公告与动态",
            onBack = onBack
        )
        LazyColumn(
            contentPadding = PaddingValues(
                start = 20.dp,
                top = 6.dp,
                end = 20.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(4.dp)
                        .background(SymPrimary, RoundedCornerShape(2.dp))
                )
            }
            item {
                Column {
                    if (announcement.pinned) {
                        SymStatusPill(
                            text = "置顶公告",
                            tone = StatusTone.WARM
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    Text(
                        text = announcement.title,
                        color = SymInk,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 35.sp
                    )
                    Spacer(modifier = Modifier.height(9.dp))
                    Text(
                        text = (
                            announcement.publishedAt
                                ?: announcement.createdAt
                            ).displayDateTime().let {
                                if (it.isBlank()) "发布时间未知" else "发布于 $it"
                            },
                        color = SymTextSecondary,
                        fontSize = 10.sp
                    )
                }
            }
            if (!announcement.summary.isNullOrBlank()) {
                item {
                    Text(
                        text = announcement.summary.orEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = SymMintSoft,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 15.dp, vertical = 13.dp),
                        color = SymInk,
                        fontSize = 13.sp,
                        lineHeight = 21.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            item {
                HorizontalDivider(color = SymBorder)
            }
            item {
                Text(
                    text = announcement.content,
                    color = SymInk,
                    fontSize = 14.sp,
                    lineHeight = 25.sp
                )
            }
        }
    }
}

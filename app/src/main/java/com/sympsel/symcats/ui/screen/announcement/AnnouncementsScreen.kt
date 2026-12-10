package com.sympsel.symcats.ui.screen.announcement

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.ui.component.StatusTone
import com.sympsel.symcats.ui.component.SymChoiceChip
import com.sympsel.symcats.ui.component.SymStatusPill
import com.sympsel.symcats.model.Announcement
import com.sympsel.symcats.ui.presentation.displayDate
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymMintSoft
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary


/**
 * 展示平台已发布公告列表。
 */
@Composable
fun AnnouncementsScreen(
    announcements: List<Announcement>,
    onAnnouncementClick: (Announcement) -> Unit
) {
    var selectedCategory by rememberSaveable { mutableStateOf("全部") }
    val categories = listOf("全部", "置顶", "普通")
    val visibleAnnouncements = when (selectedCategory) {
        "全部" -> announcements
        "置顶" -> announcements.filter { it.pinned }
        else -> announcements.filterNot { it.pinned }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "公告与动态",
            color = SymInk,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "获取领养须知、平台活动和回访安排",
            color = SymTextSecondary,
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEach { category ->
                SymChoiceChip(
                    text = category,
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category }
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            val pinned = visibleAnnouncements.firstOrNull { it.pinned }
            if (pinned != null) {
                item {
                    PinnedAnnouncementCard(
                        announcement = pinned,
                        onClick = { onAnnouncementClick(pinned) }
                    )
                }
            }
            items(visibleAnnouncements.filterNot { it.pinned }) { announcement ->
                AnnouncementRow(
                    announcement = announcement,
                    onClick = { onAnnouncementClick(announcement) }
                )
            }
        }
    }
}

@Composable
private fun PinnedAnnouncementCard(
    announcement: Announcement,
    onClick: () -> Unit
) {
    val date = (announcement.publishedAt ?: announcement.createdAt).displayDate()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SymInk, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(17.dp)
    ) {
        SymStatusPill(
            text = "置顶公告",
            tone = StatusTone.WARM
        )
        Spacer(modifier = Modifier.height(13.dp))
        Text(
            text = announcement.title,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 26.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = announcement.summary.orEmpty(),
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 11.sp,
            lineHeight = 17.sp
        )
        Spacer(modifier = Modifier.height(11.dp))
        Text(
            text = date,
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 10.sp
        )
    }
}

@Composable
private fun AnnouncementRow(
    announcement: Announcement,
    onClick: () -> Unit
) {
    val date = (announcement.publishedAt ?: announcement.createdAt).displayDate()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SymSurface, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .size(46.dp)
                .background(SymMintSoft, RoundedCornerShape(7.dp)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = date.takeLast(2),
                color = SymPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = date.drop(5).take(2) + "月",
                color = SymTextSecondary,
                fontSize = 8.sp
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = announcement.title,
                color = SymInk,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "平台公告 · ${announcement.summary.orEmpty()}",
                color = SymTextSecondary,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}


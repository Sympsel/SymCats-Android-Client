package com.sympsel.symcats.ui.screen.admin

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.model.Announcement
import com.sympsel.symcats.model.CreateAnnouncementRequest
import com.sympsel.symcats.model.enums.AnnouncementStatus
import com.sympsel.symcats.ui.component.StatusTone
import com.sympsel.symcats.ui.component.SymChoiceChip
import com.sympsel.symcats.ui.component.SymPrimaryButton
import com.sympsel.symcats.ui.component.SymStatusPill
import com.sympsel.symcats.ui.component.SymTopBar
import com.sympsel.symcats.ui.component.trackKeyboardInputBounds
import com.sympsel.symcats.ui.presentation.displayDateTime
import com.sympsel.symcats.ui.theme.GlobalBackgroundColor
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymMintSoft
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary

/**
 * 管理员操作界面
 */
@Composable
fun AdminAnnouncementManagementScreen(
    announcements: List<Announcement>,
    isLoading: Boolean,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onCreateAnnouncement: (
        CreateAnnouncementRequest,
        onSuccess: () -> Unit
    ) -> Unit,
    onStatusChange: (String, AnnouncementStatus) -> Unit
) {
    var isEditorOpen by rememberSaveable { mutableStateOf(false) }
    var selectedFilter by rememberSaveable { mutableStateOf("全部") }
    val visibleAnnouncements = when (selectedFilter) {
        "已发布" -> announcements.filter {
            it.status == AnnouncementStatus.PUBLISHED
        }
        "草稿" -> announcements.filter {
            it.status == AnnouncementStatus.DRAFT
        }
        "已下线" -> announcements.filter {
            it.status == AnnouncementStatus.OFFLINE
        }
        else -> announcements
    }

    BackHandler(enabled = isEditorOpen) {
        isEditorOpen = false
    }

    if (isEditorOpen) {
        AnnouncementEditor(
            isSubmitting = isSubmitting,
            onBack = { isEditorOpen = false },
            onCreateAnnouncement = { request, onSuccess ->
                onCreateAnnouncement(request) {
                    isEditorOpen = false
                    onSuccess()
                }
            }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
    ) {
        SymTopBar(
            title = "公告管理",
            subtitle = "创建草稿、发布或下线公告",
            onBack = onBack,
            trailing = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(SymPrimary)
                        .clickable { isEditorOpen = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "新建",
                        color = SymSurface,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val filters = listOf("全部", "已发布", "草稿", "已下线")
                items(filters) { filter ->
                    val count = when (filter) {
                        "已发布" -> announcements.count {
                            it.status == AnnouncementStatus.PUBLISHED
                        }
                        "草稿" -> announcements.count {
                            it.status == AnnouncementStatus.DRAFT
                        }
                        "已下线" -> announcements.count {
                            it.status == AnnouncementStatus.OFFLINE
                        }
                        else -> announcements.size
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
                isLoading && announcements.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = SymPrimary)
                    }
                }

                visibleAnnouncements.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 42.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "当前筛选下没有公告",
                            color = SymInk,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = "可以点击右上角“新建”创建公告。",
                            color = SymTextSecondary,
                            fontSize = 10.sp
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(
                            items = visibleAnnouncements,
                            key = { it.id }
                        ) { announcement ->
                            AdminAnnouncementCard(
                                announcement = announcement,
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
private fun AdminAnnouncementCard(
    announcement: Announcement,
    isSubmitting: Boolean,
    onStatusChange: (String, AnnouncementStatus) -> Unit
) {
    val tone = when (announcement.status) {
        AnnouncementStatus.PUBLISHED -> StatusTone.PRIMARY
        AnnouncementStatus.DRAFT -> StatusTone.NEUTRAL
        AnnouncementStatus.OFFLINE -> StatusTone.DANGER
    }
    val nextStatus = when (announcement.status) {
        AnnouncementStatus.PUBLISHED -> AnnouncementStatus.OFFLINE
        AnnouncementStatus.DRAFT,
        AnnouncementStatus.OFFLINE -> AnnouncementStatus.PUBLISHED
    }
    val actionText =
        if (nextStatus == AnnouncementStatus.PUBLISHED) "发布" else "下线"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SymSurface, RoundedCornerShape(8.dp))
            .padding(13.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = announcement.title,
                modifier = Modifier.weight(1f),
                color = SymInk,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (announcement.pinned) {
                SymStatusPill(
                    text = "置顶",
                    tone = StatusTone.WARM
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            SymStatusPill(
                text = announcement.status.label,
                tone = tone
            )
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = announcement.summary ?: announcement.content,
            color = SymTextSecondary,
            fontSize = 10.sp,
            lineHeight = 16.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = announcement.publishedAt?.displayDateTime()
                    ?: announcement.createdAt?.displayDateTime().orEmpty(),
                color = SymTextSecondary,
                fontSize = 9.sp
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(SymMintSoft)
                    .clickable(enabled = !isSubmitting) {
                        onStatusChange(announcement.id, nextStatus)
                    }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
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

@Composable
private fun AnnouncementEditor(
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onCreateAnnouncement: (
        CreateAnnouncementRequest,
        onSuccess: () -> Unit
    ) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var summary by rememberSaveable { mutableStateOf("") }
    var content by rememberSaveable { mutableStateOf("") }
    var pinned by rememberSaveable { mutableStateOf(false) }
    val canSubmit = title.isNotBlank() && content.isNotBlank() && !isSubmitting

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
    ) {
        SymTopBar(
            title = "发布公告",
            subtitle = "支持保存草稿或直接发布",
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 18.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .trackKeyboardInputBounds(),
                label = { Text("公告标题") },
                placeholder = { Text("例如：冬季宠物照护提示") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = summary,
                onValueChange = { summary = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .trackKeyboardInputBounds(),
                label = { Text("摘要") },
                placeholder = { Text("用于列表和首页展示的简短说明") },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .trackKeyboardInputBounds(),
                label = { Text("公告正文") },
                placeholder = { Text("填写需要向用户发布的内容") },
                minLines = 6,
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(SymSurface)
                    .clickable { pinned = !pinned }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = pinned,
                    onCheckedChange = { pinned = it }
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "设为置顶公告",
                    color = SymInk,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SymPrimaryButton(
                    text = if (isSubmitting) "保存中..." else "保存草稿",
                    onClick = {
                        onCreateAnnouncement(
                            CreateAnnouncementRequest(
                                title = title.trim(),
                                summary = summary.trim().takeIf {
                                    it.isNotBlank()
                                },
                                content = content.trim(),
                                pinned = pinned,
                                status = AnnouncementStatus.DRAFT
                            )
                        ) {}
                    },
                    modifier = Modifier.weight(1f),
                    enabled = canSubmit
                )
                SymPrimaryButton(
                    text = if (isSubmitting) "发布中..." else "立即发布",
                    onClick = {
                        onCreateAnnouncement(
                            CreateAnnouncementRequest(
                                title = title.trim(),
                                summary = summary.trim().takeIf {
                                    it.isNotBlank()
                                },
                                content = content.trim(),
                                pinned = pinned,
                                status = AnnouncementStatus.PUBLISHED
                            )
                        ) {}
                    },
                    modifier = Modifier.weight(1f),
                    enabled = canSubmit
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

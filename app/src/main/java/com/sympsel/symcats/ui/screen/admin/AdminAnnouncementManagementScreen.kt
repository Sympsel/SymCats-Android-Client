package com.sympsel.symcats.ui.screen.admin

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import com.sympsel.symcats.model.Announcement
import com.sympsel.symcats.model.CreateAnnouncementRequest
import com.sympsel.symcats.model.enums.AnnouncementStatus
import com.sympsel.symcats.model.UpdateAnnouncementRequest
import com.sympsel.symcats.ui.component.StatusTone
import com.sympsel.symcats.ui.component.SymChoiceChip
import com.sympsel.symcats.ui.component.SymPrimaryButton
import com.sympsel.symcats.ui.component.SymStatusPill
import com.sympsel.symcats.ui.component.SymTopBar
import com.sympsel.symcats.ui.component.trackKeyboardInputBounds
import com.sympsel.symcats.ui.presentation.displayDateTime
import com.sympsel.symcats.ui.presentation.resolveMediaUrl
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
    isUploadingImage: Boolean,
    onBack: () -> Unit,
    onUploadImage: (Uri, onSuccess: (String) -> Unit) -> Unit,
    onCreateAnnouncement: (
        CreateAnnouncementRequest,
        onSuccess: () -> Unit
    ) -> Unit,
    onUpdateAnnouncement: (
        String,
        UpdateAnnouncementRequest,
        onSuccess: () -> Unit
    ) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    onStatusChange: (String, AnnouncementStatus) -> Unit
) {
    var isEditorOpen by rememberSaveable { mutableStateOf(false) }
    var selectedFilter by rememberSaveable { mutableStateOf("全部") }
    var editingAnnouncementId by rememberSaveable {
        mutableStateOf<String?>(null)
    }
    var deletingAnnouncementId by rememberSaveable {
        mutableStateOf<String?>(null)
    }
    val editingAnnouncement = announcements.firstOrNull {
        it.id == editingAnnouncementId
    }
    val deletingAnnouncement = announcements.firstOrNull {
        it.id == deletingAnnouncementId
    }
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

    BackHandler(enabled = isEditorOpen || editingAnnouncement != null) {
        isEditorOpen = false
        editingAnnouncementId = null
    }

    if (editingAnnouncement != null) {
        AnnouncementEditor(
            initialAnnouncement = editingAnnouncement,
            isSubmitting = isSubmitting,
            isUploadingImage = isUploadingImage,
            onBack = { editingAnnouncementId = null },
            onUploadImage = onUploadImage,
            onCreateAnnouncement = { _, _ -> },
            onUpdateAnnouncement = { request, onSuccess ->
                onUpdateAnnouncement(
                    editingAnnouncement.id,
                    request
                ) {
                    editingAnnouncementId = null
                    onSuccess()
                }
            }
        )
        return
    }

    if (isEditorOpen) {
        AnnouncementEditor(
            initialAnnouncement = null,
            isSubmitting = isSubmitting,
            isUploadingImage = isUploadingImage,
            onBack = { isEditorOpen = false },
            onUploadImage = onUploadImage,
            onCreateAnnouncement = { request, onSuccess ->
                onCreateAnnouncement(request) {
                    isEditorOpen = false
                    onSuccess()
                }
            },
            onUpdateAnnouncement = { _, _ -> }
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
                                onStatusChange = onStatusChange,
                                onEdit = {
                                    editingAnnouncementId = announcement.id
                                },
                                onDelete = {
                                    deletingAnnouncementId = announcement.id
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (deletingAnnouncement != null) {
        AlertDialog(
            onDismissRequest = { deletingAnnouncementId = null },
            title = {
                Text(
                    text = "删除公告",
                    color = SymInk,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "确认删除“${deletingAnnouncement.title}”吗？",
                    color = SymTextSecondary,
                    fontSize = 12.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteAnnouncement(deletingAnnouncement.id)
                        deletingAnnouncementId = null
                    }
                ) {
                    Text(
                        text = "确认删除",
                        color = Color(0xFFA94F3E),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingAnnouncementId = null }) {
                    Text("取消", color = SymTextSecondary)
                }
            },
            containerColor = SymSurface,
            shape = RoundedCornerShape(8.dp)
        )
    }
}

@Composable
private fun AdminAnnouncementCard(
    announcement: Announcement,
    isSubmitting: Boolean,
    onStatusChange: (String, AnnouncementStatus) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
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
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ActionChip(
                    text = "编辑",
                    enabled = !isSubmitting,
                    onClick = onEdit
                )
                ActionChip(
                    text = "删除",
                    enabled = !isSubmitting,
                    color = Color(0xFFA94F3E),
                    onClick = onDelete
                )
                ActionChip(
                    text = actionText,
                    enabled = !isSubmitting,
                    onClick = {
                        onStatusChange(announcement.id, nextStatus)
                    }
                )
            }
        }
    }
}

@Composable
private fun ActionChip(
    text: String,
    enabled: Boolean,
    color: Color = SymPrimary,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(SymMintSoft)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun AnnouncementEditor(
    initialAnnouncement: Announcement?,
    isSubmitting: Boolean,
    isUploadingImage: Boolean,
    onBack: () -> Unit,
    onUploadImage: (Uri, onSuccess: (String) -> Unit) -> Unit,
    onCreateAnnouncement: (
        CreateAnnouncementRequest,
        onSuccess: () -> Unit
    ) -> Unit,
    onUpdateAnnouncement: (
        UpdateAnnouncementRequest,
        onSuccess: () -> Unit
    ) -> Unit
) {
    var title by rememberSaveable(initialAnnouncement?.id) {
        mutableStateOf(initialAnnouncement?.title.orEmpty())
    }
    var summary by rememberSaveable(initialAnnouncement?.id) {
        mutableStateOf(initialAnnouncement?.summary.orEmpty())
    }
    var content by rememberSaveable(initialAnnouncement?.id) {
        mutableStateOf(initialAnnouncement?.content.orEmpty())
    }
    var pinned by rememberSaveable(initialAnnouncement?.id) {
        mutableStateOf(initialAnnouncement?.pinned ?: false)
    }
    var coverUrl by rememberSaveable(initialAnnouncement?.id) {
        mutableStateOf(initialAnnouncement?.coverUrl)
    }
    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            onUploadImage(it) { uploadedUrl ->
                coverUrl = uploadedUrl
            }
        }
    }
    val canSubmit = title.isNotBlank() &&
        content.isNotBlank() &&
        !isSubmitting &&
        !isUploadingImage

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
    ) {
        SymTopBar(
            title = if (initialAnnouncement == null) "发布公告" else "编辑公告",
            subtitle = if (initialAnnouncement == null) {
                "支持保存草稿或直接发布"
            } else {
                "修改内容、封面和置顶状态"
            },
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 18.dp)
        ) {
            Text(
                text = "公告封面（选填）",
                color = SymInk,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SymMintSoft)
                    .clickable(
                        enabled = !isUploadingImage && !isSubmitting
                    ) {
                        imagePicker.launch("image/*")
                    },
                contentAlignment = Alignment.Center
            ) {
                val resolvedCoverUrl = resolveMediaUrl(coverUrl)
                if (resolvedCoverUrl == null) {
                    Text(
                        text = "点击上传公告封面",
                        color = SymTextSecondary,
                        fontSize = 12.sp
                    )
                } else {
                    SubcomposeAsyncImage(
                        model = resolvedCoverUrl,
                        contentDescription = "公告封面",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        loading = {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = SymPrimary,
                                strokeWidth = 2.dp
                            )
                        },
                        error = {
                            Text(
                                text = "封面加载失败，点击重新上传",
                                color = SymTextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    )
                }
                if (isUploadingImage) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(26.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    }
                }
            }
            if (coverUrl != null && !isUploadingImage) {
                Text(
                    text = "移除封面",
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { coverUrl = null }
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                    color = SymPrimary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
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
            if (initialAnnouncement == null) {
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
                                    coverUrl = coverUrl,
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
                                    coverUrl = coverUrl,
                                    pinned = pinned,
                                    status = AnnouncementStatus.PUBLISHED
                                )
                            ) {}
                        },
                        modifier = Modifier.weight(1f),
                        enabled = canSubmit
                    )
                }
            } else {
                SymPrimaryButton(
                    text = if (isSubmitting) "保存中..." else "保存修改",
                    onClick = {
                        onUpdateAnnouncement(
                            UpdateAnnouncementRequest(
                                title = title.trim(),
                                summary = summary.trim().takeIf {
                                    it.isNotBlank()
                                },
                                content = content.trim(),
                                coverUrl = coverUrl,
                                pinned = pinned,
                            )
                        ) {}
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = canSubmit
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

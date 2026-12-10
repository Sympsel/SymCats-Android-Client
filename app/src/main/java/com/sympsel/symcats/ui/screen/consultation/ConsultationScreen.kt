package com.sympsel.symcats.ui.screen.consultation

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.ui.component.StatusTone
import com.sympsel.symcats.ui.component.SymStatusPill
import com.sympsel.symcats.ui.component.SymTopBar
import com.sympsel.symcats.ui.component.trackKeyboardInputBounds
import com.sympsel.symcats.model.Consultation
import com.sympsel.symcats.model.enums.ConsultStatus
import com.sympsel.symcats.model.enums.UserRole
import com.sympsel.symcats.ui.presentation.displayTime
import com.sympsel.symcats.ui.theme.GlobalBackgroundColor
import com.sympsel.symcats.ui.theme.SymBlueSoft
import com.sympsel.symcats.ui.theme.SymBorder
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymMintSoft
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary
import com.sympsel.symcats.ui.theme.SymWarmSoft


/**
 * 咨询信息
 */
private data class ConsultationMessage(
    val sender: String,
    val content: String,
    val time: String,
    val isAdmin: Boolean
)

/**
 * 咨询界面 UI
 */
@Composable
fun ConsultationScreen(
    consultation: Consultation?,
    isSending: Boolean,
    onBack: () -> Unit,
    onSendReply: (String) -> Unit,
    onClose: (() -> Unit)? = null,
    readOnly: Boolean = false
) {
    var draft by rememberSaveable { mutableStateOf("") }
    val messages = consultation?.let { item ->
        buildList {
            add(
                ConsultationMessage(
                    sender = item.user.nickname,
                    content = item.content,
                    time = item.createdAt.displayTime(),
                    isAdmin = false
                )
            )
            item.replies.forEach { reply ->
                add(
                    ConsultationMessage(
                        sender = reply.sender.nickname,
                        content = reply.content,
                        time = reply.createdAt.displayTime(),
                        isAdmin = reply.sender.role == UserRole.ADMIN
                    )
                )
            }
        }
    }.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
    ) {
        SymTopBar(
            title = "在线咨询",
            subtitle = consultation?.subject ?: "暂无咨询记录",
            onBack = onBack,
            trailing = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SymStatusPill(
                        text = consultation?.status?.label
                            ?: ConsultStatus.PENDING.label,
                        tone = when (consultation?.status) {
                            ConsultStatus.PENDING -> StatusTone.WARM
                            ConsultStatus.ANSWERED -> StatusTone.PRIMARY
                            ConsultStatus.CLOSED -> StatusTone.NEUTRAL
                            null -> StatusTone.PRIMARY
                        }
                    )
                    if (
                        onClose != null &&
                        consultation?.status != ConsultStatus.CLOSED
                    ) {
                        IconButton(
                            onClick = onClose,
                            enabled = !isSending,
                            modifier = Modifier
                                .size(34.dp)
                                .background(SymMintSoft, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "关闭咨询",
                                tint = SymPrimary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SymSurface, RoundedCornerShape(8.dp))
                    .padding(13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(SymWarmSoft, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        tint = Color(0xFF9B4A22),
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = consultation?.subject ?: "暂无咨询记录",
                        color = SymInk,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = consultation?.let {
                            "${it.visibility.label}咨询 · ${it.replies.size} 条回复"
                        } ?: "暂时没有可展示的咨询",
                        color = SymTextSecondary,
                        fontSize = 9.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(13.dp))
            // 展示咨询消息
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(messages) { message ->
                    ConsultationBubble(
                        sender = message.sender,
                        content = message.content,
                        time = message.time,
                        isAdmin = message.isAdmin
                    )
                }
            }
        }
        if (!readOnly) {
            HorizontalDivider(color = SymBorder)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SymSurface)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    enabled = consultation?.status != ConsultStatus.CLOSED,
                    modifier = Modifier
                        .weight(1f)
                        .trackKeyboardInputBounds(),
                    placeholder = {
                        Text(
                            if (consultation?.status == ConsultStatus.CLOSED) {
                                "咨询已关闭"
                            } else {
                                "继续输入你的问题"
                            }
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(7.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        onSendReply(draft.trim())
                        draft = ""
                    },
                    enabled = draft.isNotBlank() &&
                        consultation != null &&
                        consultation.status != ConsultStatus.CLOSED &&
                        !isSending,
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            if (
                                draft.isNotBlank() &&
                                consultation != null &&
                                consultation.status != ConsultStatus.CLOSED &&
                                !isSending
                            ) {
                                SymPrimary
                            } else {
                                SymBlueSoft
                            },
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "发送",
                        tint =
                            if (
                                draft.isNotBlank() &&
                                consultation != null &&
                                consultation.status != ConsultStatus.CLOSED &&
                                !isSending
                            ) {
                                Color.White
                            } else {
                                SymTextSecondary
                            }
                    )
                }
            }
        }
    }
}

@Composable
private fun ConsultationBubble(
    sender: String,
    content: String,
    time: String,
    isAdmin: Boolean
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isAdmin) Alignment.Start else Alignment.End
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (isAdmin) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(SymInk, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "管",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                text = "$sender · $time",
                color = SymTextSecondary,
                fontSize = 9.sp
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = content,
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .background(
                    color = if (isAdmin) SymSurface else SymMintSoft,
                    shape = RoundedCornerShape(
                        topStart = if (isAdmin) 3.dp else 9.dp,
                        topEnd = if (isAdmin) 9.dp else 3.dp,
                        bottomStart = 9.dp,
                        bottomEnd = 9.dp
                    )
                )
                .padding(horizontal = 13.dp, vertical = 11.dp),
            color = if (isAdmin) SymTextSecondary else SymInk,
            fontSize = 12.sp,
            lineHeight = 19.sp
        )
    }
}

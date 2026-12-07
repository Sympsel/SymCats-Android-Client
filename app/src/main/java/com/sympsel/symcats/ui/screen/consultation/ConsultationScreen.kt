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
import com.sympsel.symcats.model.enums.ConsultStatus
import com.sympsel.symcats.ui.mock.MockData
import com.sympsel.symcats.ui.theme.GlobalBackgroundColor
import com.sympsel.symcats.ui.theme.SymBlueSoft
import com.sympsel.symcats.ui.theme.SymBorder
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymMintSoft
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary
import com.sympsel.symcats.ui.theme.SymWarm
import com.sympsel.symcats.ui.theme.SymWarmSoft
import com.sympsel.symcats.ui.theme.SymBlue


@Composable
fun ConsultationScreen(onBack: () -> Unit) {
    var draft by rememberSaveable { mutableStateOf("") }
    val messages = MockData.consultationMessages

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
    ) {
        SymTopBar(
            title = "在线咨询",
            subtitle = "领养后需要准备什么？",
            onBack = onBack,
            trailing = {
                SymStatusPill(
                    text = ConsultStatus.ANSWERED.label,
                    tone = StatusTone.PRIMARY
                )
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
                        text = "第一次领养需要准备什么？",
                        color = SymInk,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "公开咨询 · 3 条回复",
                        color = SymTextSecondary,
                        fontSize = 9.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(13.dp))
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
                modifier = Modifier.weight(1f),
                placeholder = { Text("继续输入你的问题") },
                singleLine = true,
                shape = RoundedCornerShape(7.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = { draft = "" },
                enabled = draft.isNotBlank(),
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        if (draft.isNotBlank()) SymPrimary else SymBlueSoft,
                        CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "发送",
                    tint = if (draft.isNotBlank()) Color.White else SymTextSecondary
                )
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


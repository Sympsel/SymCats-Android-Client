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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.model.Consultation
import com.sympsel.symcats.model.enums.ConsultStatus
import com.sympsel.symcats.ui.component.StatusTone
import com.sympsel.symcats.ui.component.SymChoiceChip
import com.sympsel.symcats.ui.component.SymStatusPill
import com.sympsel.symcats.ui.component.SymTopBar
import com.sympsel.symcats.ui.presentation.displayDateTime
import com.sympsel.symcats.ui.theme.GlobalBackgroundColor
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymTextSecondary

/**
 * 当前用户的咨询列表。
 */
@Composable
fun ConsultationListScreen(
    consultations: List<Consultation>,
    onBack: () -> Unit,
    onCreateClick: () -> Unit,
    onConsultationClick: (String) -> Unit
) {
    var selectedFilter by rememberSaveable { mutableStateOf("全部") }
    val filters = listOf("全部", "待回复", "已回复")
    val visibleConsultations = when (selectedFilter) {
        "待回复" -> consultations.filter { it.status == ConsultStatus.PENDING }
        "已回复" -> consultations.filter { it.status == ConsultStatus.ANSWERED }
        else -> consultations
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
    ) {
        SymTopBar(
            title = "我的咨询",
            subtitle = "查看平台回复和咨询进度",
            onBack = onBack,
            trailing = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(SymPrimary)
                        .clickable(onClick = onCreateClick)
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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                filters.forEach { filter ->
                    SymChoiceChip(
                        text = when (filter) {
                            "全部" -> "全部 ${consultations.size}"
                            "待回复" -> "待回复 ${
                                consultations.count {
                                    it.status == ConsultStatus.PENDING
                                }
                            }"
                            else -> "已回复 ${
                                consultations.count {
                                    it.status == ConsultStatus.ANSWERED
                                }
                            }"
                        },
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (visibleConsultations.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "暂无咨询记录",
                        color = SymInk,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "提交咨询后可在这里查看处理进度。",
                        color = SymTextSecondary,
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "发起咨询",
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(SymPrimary)
                            .clickable(onClick = onCreateClick)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        color = SymSurface,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(
                        items = visibleConsultations,
                        key = { it.id }
                    ) { consultation ->
                        ConsultationCard(
                            consultation = consultation,
                            onClick = {
                                onConsultationClick(consultation.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConsultationCard(
    consultation: Consultation,
    onClick: () -> Unit
) {
    val tone = when (consultation.status) {
        ConsultStatus.PENDING -> StatusTone.WARM
        ConsultStatus.ANSWERED -> StatusTone.PRIMARY
        ConsultStatus.CLOSED -> StatusTone.NEUTRAL
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SymSurface, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(13.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = consultation.subject,
                modifier = Modifier.weight(1f),
                color = SymInk,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            SymStatusPill(
                text = consultation.status.label,
                tone = tone
            )
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = consultation.content,
            color = SymTextSecondary,
            fontSize = 11.sp,
            lineHeight = 17.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${consultation.category.label} · ${consultation.replies.size} 条回复",
                color = SymTextSecondary,
                fontSize = 9.sp
            )
            Text(
                text = consultation.updatedAt.displayDateTime(),
                color = SymTextSecondary,
                fontSize = 9.sp
            )
        }
    }
}

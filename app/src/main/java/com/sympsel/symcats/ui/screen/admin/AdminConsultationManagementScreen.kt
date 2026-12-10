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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.sympsel.symcats.ui.theme.SymBlueSoft
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary

/**
 * 管理员咨询列表，可进入详情进行回复或关闭。
 */
@Composable
fun AdminConsultationManagementScreen(
    consultations: List<Consultation>,
    isLoading: Boolean,
    onBack: () -> Unit,
    onConsultationClick: (String) -> Unit
) {
    var selectedFilter by rememberSaveable { mutableStateOf("全部") }
    val visibleConsultations = when (selectedFilter) {
        "待回复" -> consultations.filter { it.status == ConsultStatus.PENDING }
        "已回复" -> consultations.filter { it.status == ConsultStatus.ANSWERED }
        "已关闭" -> consultations.filter { it.status == ConsultStatus.CLOSED }
        else -> consultations
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
    ) {
        SymTopBar(
            title = "咨询处理",
            subtitle = "回复用户问题并关闭已完成的咨询",
            onBack = onBack,
            trailing = {
                SymStatusPill(
                    text = "${consultations.count {
                        it.status == ConsultStatus.PENDING
                    }} 条待回复",
                    tone = StatusTone.WARM
                )
            }
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val filters = listOf("全部", "待回复", "已回复", "已关闭")
                items(filters) { filter ->
                    val count = when (filter) {
                        "待回复" -> consultations.count {
                            it.status == ConsultStatus.PENDING
                        }
                        "已回复" -> consultations.count {
                            it.status == ConsultStatus.ANSWERED
                        }
                        "已关闭" -> consultations.count {
                            it.status == ConsultStatus.CLOSED
                        }
                        else -> consultations.size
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
                isLoading && consultations.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = SymPrimary)
                    }
                }

                visibleConsultations.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 42.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "当前筛选下没有咨询",
                            color = SymInk,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = "新的咨询会出现在待回复列表中。",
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
                            items = visibleConsultations,
                            key = { it.id }
                        ) { consultation ->
                            AdminConsultationCard(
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
}

/**
 * 管理员回复卡片
 */
@Composable
private fun AdminConsultationCard(
    consultation: Consultation,
    onClick: () -> Unit
) {
    val statusTone = when (consultation.status) {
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
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(SymBlueSoft, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = consultation.user.nickname.firstOrNull()?.toString()
                        ?: "用",
                    color = SymInk,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(9.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = consultation.user.nickname,
                    color = SymInk,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${consultation.category.label} · ${consultation.visibility.label}",
                    color = SymTextSecondary,
                    fontSize = 9.sp
                )
            }
            SymStatusPill(
                text = consultation.status.label,
                tone = statusTone
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = consultation.subject,
            color = SymInk,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = consultation.content,
            color = SymTextSecondary,
            fontSize = 10.sp,
            lineHeight = 16.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(9.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${consultation.replyCount} 条回复",
                color = SymTextSecondary,
                fontSize = 9.sp
            )
            Text(
                text = consultation.createdAt.displayDateTime(),
                color = SymTextSecondary,
                fontSize = 9.sp
            )
        }
    }
}

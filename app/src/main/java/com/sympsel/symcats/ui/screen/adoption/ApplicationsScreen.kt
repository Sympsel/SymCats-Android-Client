package com.sympsel.symcats.ui.screen.adoption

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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
import com.sympsel.symcats.ui.component.PetPortrait
import com.sympsel.symcats.ui.component.StatusTone
import com.sympsel.symcats.ui.component.SymChoiceChip
import com.sympsel.symcats.ui.component.SymStatusPill
import com.sympsel.symcats.model.AdoptionApplication
import com.sympsel.symcats.model.enums.AdoptionStatus
import com.sympsel.symcats.ui.presentation.applicationNumber
import com.sympsel.symcats.ui.presentation.displayDateTime
import com.sympsel.symcats.ui.presentation.displayNote
import com.sympsel.symcats.ui.presentation.displayProgress
import com.sympsel.symcats.ui.presentation.palette
import com.sympsel.symcats.ui.presentation.species
import com.sympsel.symcats.ui.theme.SymBorder
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary


/**
 * 展示当前用户的领养申请和处理进度。
 */
@Composable
fun ApplicationsScreen(
    applications: List<AdoptionApplication>,
    onApplicationClick: (String) -> Unit
) {
    var selectedFilter by rememberSaveable { mutableStateOf("全部") }
    val filters = listOf("全部", "待审核", "已通过")
    val visibleApplications = when (selectedFilter) {
        "待审核" -> applications.filter {
            it.status == AdoptionStatus.PENDING
        }
        "已通过" -> applications.filter {
            it.status == AdoptionStatus.APPROVED
        }
        else -> applications
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "我的申请",
            color = SymInk,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "查看领养审核进度和平台反馈",
            color = SymTextSecondary,
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            filters.forEach { filter ->
                SymChoiceChip(
                    text = when (filter) {
                        "全部" -> "全部 ${applications.size}"
                        "待审核" -> "待审核 ${applications.count { it.status == AdoptionStatus.PENDING }}"
                        else -> "已通过 ${applications.count { it.status == AdoptionStatus.APPROVED }}"
                    },
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter }
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(11.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(visibleApplications) { application ->
                ApplicationCard(
                    application = application,
                    onClick = {
                        onApplicationClick(application.id)
                    }
                )
            }
        }
    }
}

@Composable
private fun ApplicationCard(
    application: AdoptionApplication,
    onClick: () -> Unit
) {
    val tone = when (application.status) {
        AdoptionStatus.PENDING -> StatusTone.WARM
        AdoptionStatus.APPROVED -> StatusTone.PRIMARY
        AdoptionStatus.REJECTED -> StatusTone.DANGER
        AdoptionStatus.CANCELLED,
        AdoptionStatus.EXPIRED -> StatusTone.NEUTRAL
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SymSurface, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PetPortrait(
                species = application.pet.species,
                palette = application.pet.palette,
                imageUrl = application.pet.coverUrl,
                modifier = Modifier
                    .width(58.dp)
                    .height(58.dp)
            )
            Spacer(modifier = Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = application.pet.name,
                    color = SymInk,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = application.applicationNumber,
                    color = SymTextSecondary,
                    fontSize = 9.sp
                )
            }
            SymStatusPill(
                text = application.status.label,
                tone = tone
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = application.displayNote,
            color = SymTextSecondary,
            fontSize = 11.sp,
            lineHeight = 17.sp
        )
        Spacer(modifier = Modifier.height(11.dp))
        ProgressIndicator(
            progress = application.displayProgress,
            status = application.status
        )
        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = SymBorder)
        Spacer(modifier = Modifier.height(9.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "提交时间 ${application.createdAt.displayDateTime()}",
                color = SymTextSecondary,
                fontSize = 9.sp
            )
            Text(
                text = "查看详情",
                color = SymPrimary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ProgressIndicator(
    progress: Int,
    status: AdoptionStatus
) {
    val labels = listOf("已提交", "材料核验", "审核中", "完成")
    Row(modifier = Modifier.fillMaxWidth()) {
        labels.forEachIndexed { index, label ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(
                            color = if (index < progress) {
                                when (status) {
                                    AdoptionStatus.REJECTED -> Color(0xFFD35E4D)
                                    AdoptionStatus.CANCELLED -> Color(0xFFA6B2AC)
                                    else -> SymPrimary
                                }
                            } else {
                                Color(0xFFD7E1DC)
                            },
                            shape = CircleShape
                        )
                )
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = label,
                    color = if (index < progress) SymInk else SymTextSecondary,
                    fontSize = 8.sp
                )
            }
        }
    }
}


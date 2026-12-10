package com.sympsel.symcats.ui.screen.adoption

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.model.AdoptionApplication
import com.sympsel.symcats.model.enums.AdoptionStatus
import com.sympsel.symcats.ui.component.PetPortrait
import com.sympsel.symcats.ui.component.StatusTone
import com.sympsel.symcats.ui.component.SymStatusPill
import com.sympsel.symcats.ui.component.SymTopBar
import com.sympsel.symcats.ui.presentation.applicationNumber
import com.sympsel.symcats.ui.presentation.displayDateTime
import com.sympsel.symcats.ui.presentation.palette
import com.sympsel.symcats.ui.presentation.species
import com.sympsel.symcats.ui.theme.GlobalBackgroundColor
import com.sympsel.symcats.ui.theme.SymBorder
import com.sympsel.symcats.ui.theme.SymError
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary

@Composable
fun ApplicationDetailScreen(
    application: AdoptionApplication,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onCancel: () -> Unit
) {
    var showCancelDialog by rememberSaveable { mutableStateOf(false) }
    val statusTone = when (application.status) {
        AdoptionStatus.PENDING -> StatusTone.WARM
        AdoptionStatus.APPROVED -> StatusTone.PRIMARY
        AdoptionStatus.REJECTED -> StatusTone.DANGER
        AdoptionStatus.CANCELLED,
        AdoptionStatus.EXPIRED -> StatusTone.NEUTRAL
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
    ) {
        SymTopBar(
            title = "申请详情",
            subtitle = application.applicationNumber,
            onBack = onBack,
            trailing = {
                SymStatusPill(
                    text = application.status.label,
                    tone = statusTone
                )
            }
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SymSurface, RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PetPortrait(
                        species = application.pet.species,
                        palette = application.pet.palette,
                        imageUrl = application.pet.coverUrl,
                        modifier = Modifier
                            .size(64.dp)
                    )
                    Spacer(modifier = Modifier.width(11.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = application.pet.name,
                            color = SymInk,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "提交于 ${application.createdAt.displayDateTime()}",
                            color = SymTextSecondary,
                            fontSize = 9.sp
                        )
                    }
                }
            }
            item {
                DetailSection(title = "联系方式") {
                    DetailRow("联系电话", application.contactPhone)
                    DetailRow("职业", application.occupation ?: "未填写")
                    DetailRow("居住情况", application.housingType.label)
                }
            }
            item {
                DetailSection(title = "养宠与家庭情况") {
                    DetailRow(
                        "家庭成员同意",
                        if (application.familyAgreed) "是" else "否"
                    )
                    DetailRow(
                        "养宠经验",
                        if (application.hasPetExperience) "有" else "无"
                    )
                    if (application.hasPetExperience) {
                        DetailRow(
                            "现有宠物",
                            application.currentPetDescription ?: "未填写"
                        )
                    }
                }
            }
            item {
                DetailSection(title = "照护计划") {
                    DetailParagraph(
                        label = "日常照护",
                        value = application.dailyCarePlan
                    )
                    DetailParagraph(
                        label = "紧急预案",
                        value = application.emergencyPlan
                    )
                }
            }
            item {
                DetailSection(title = "配合事项") {
                    DetailRow(
                        "首次家访",
                        if (application.acceptHomeVisit) "接受" else "不接受"
                    )
                    DetailRow(
                        "后续回访",
                        if (application.acceptFollowUp) "接受" else "不接受"
                    )
                }
            }
            if (
                application.reviewRemark != null ||
                application.reviewedAt != null
            ) {
                item {
                    DetailSection(title = "审核反馈") {
                        if (application.reviewRemark != null) {
                            DetailParagraph(
                                label = "审核备注",
                                value = application.reviewRemark.orEmpty()
                            )
                        }
                        if (application.reviewedAt != null) {
                            DetailRow(
                                "审核时间",
                                application.reviewedAt.displayDateTime()
                            )
                        }
                        if (application.reviewer != null) {
                            DetailRow(
                                "审核人",
                                application.reviewer.nickname
                            )
                        }
                    }
                }
            }
            if (application.status == AdoptionStatus.PENDING) {
                item {
                    OutlinedButton(
                        onClick = { showCancelDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(8.dp),
                        enabled = !isSubmitting
                    ) {
                        Text(
                            text = if (isSubmitting) {
                                "取消中..."
                            } else {
                                "取消这次申请"
                            },
                            color = SymError,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = {
                Text(
                    text = "取消领养申请",
                    color = SymInk,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "取消后该申请将保留在历史记录中，不能恢复。",
                    color = SymTextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancelDialog = false
                        onCancel()
                    }
                ) {
                    Text(
                        text = "确认取消",
                        color = SymError,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text("暂不取消", color = SymTextSecondary)
                }
            },
            containerColor = SymSurface,
            shape = RoundedCornerShape(8.dp)
        )
    }
}

@Composable
private fun DetailSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SymSurface, RoundedCornerShape(8.dp))
            .padding(14.dp)
    ) {
        Text(
            text = title,
            color = SymInk,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = SymTextSecondary,
            fontSize = 11.sp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            color = SymInk,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun DetailParagraph(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 5.dp)) {
        Text(
            text = label,
            color = SymTextSecondary,
            fontSize = 10.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            color = SymInk,
            fontSize = 11.sp,
            lineHeight = 18.sp
        )
    }
}

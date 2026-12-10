package com.sympsel.symcats.ui.screen.admin

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.ui.component.PetPortrait
import com.sympsel.symcats.ui.component.StatusTone
import com.sympsel.symcats.ui.component.SymPrimaryButton
import com.sympsel.symcats.ui.component.SymSectionHeader
import com.sympsel.symcats.ui.component.SymStatusPill
import com.sympsel.symcats.ui.component.SymTopBar
import com.sympsel.symcats.model.AdoptionApplication
import com.sympsel.symcats.model.Pet
import com.sympsel.symcats.ui.presentation.applicationNumber
import com.sympsel.symcats.ui.presentation.displayDateTime
import com.sympsel.symcats.ui.presentation.palette
import com.sympsel.symcats.ui.presentation.species
import com.sympsel.symcats.ui.theme.GlobalBackgroundColor
import com.sympsel.symcats.ui.theme.SymBlueSoft
import com.sympsel.symcats.ui.theme.SymBorder
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymMintSoft
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary
import com.sympsel.symcats.ui.theme.SymWarm


@Composable
fun ReviewDetailScreen(
    application: AdoptionApplication,
    pet: Pet?,
    onBack: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val species = pet?.species ?: application.pet.species
    val palette = pet?.palette ?: application.pet.palette
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
    ) {
        SymTopBar(
            title = "领养审核",
            onBack = onBack,
            trailing = {
                SymStatusPill(
                    text = application.status.label,
                    tone = StatusTone.WARM
                )
            }
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                bottom = 18.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SymSurface, RoundedCornerShape(8.dp))
                        .padding(13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(SymBlueSoft, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = application.applicant.nickname.firstOrNull()
                                ?.toString()
                                ?: "用",
                            color = SymInk,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(11.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = application.applicant.nickname,
                            color = SymInk,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "用户 ${application.applicant.id.takeLast(8)}",
                            color = SymTextSecondary,
                            fontSize = 10.sp
                        )
                    }
                    SymStatusPill(
                        text = "材料完整",
                        tone = StatusTone.PRIMARY
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SymMintSoft, RoundedCornerShape(7.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PetPortrait(
                        species = species,
                        palette = palette,
                        modifier = Modifier
                            .width(62.dp)
                            .height(56.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "申请领养“${application.pet.name}”",
                            color = SymInk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${application.applicationNumber} · ${application.createdAt.displayDateTime()}",
                            color = SymTextSecondary,
                            fontSize = 9.sp
                        )
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReviewInfoCell(
                        "居住情况",
                        application.housingType.label,
                        Modifier.weight(1f)
                    )
                    ReviewInfoCell(
                        "家庭意见",
                        if (application.familyAgreed) "全家同意" else "尚未确认",
                        Modifier.weight(1f)
                    )
                    ReviewInfoCell(
                        "养宠经验",
                        if (application.hasPetExperience) "有经验" else "无经验",
                        Modifier.weight(1f)
                    )
                }
            }
            item {
                ReviewCopyBlock("日常照护计划", application.dailyCarePlan)
            }
            item {
                ReviewCopyBlock("紧急情况预案", application.emergencyPlan)
            }
            item {
                Column {
                    SymSectionHeader(title = "审核流程")
                    Spacer(modifier = Modifier.height(13.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("已提交", "材料核验", "审核中", "已通知")
                            .forEachIndexed { index, label ->
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(11.dp)
                                            .background(
                                                if (index < 3) SymPrimary else Color(0xFFD5E0DA),
                                                CircleShape
                                            )
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = label,
                                        color = if (index < 3) SymInk else SymTextSecondary,
                                        fontSize = 9.sp
                                    )
                                }
                            }
                    }
                }
            }
        }
        HorizontalDivider(color = SymBorder)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SymSurface)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onReject,
                modifier = Modifier
                    .width(112.dp)
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color(0xFFE6C0B9))
            ) {
                Text(
                    text = "拒绝申请",
                    color = Color(0xFFA94F3E),
                    fontSize = 13.sp
                )
            }
            SymPrimaryButton(
                text = "审核通过",
                onClick = onApprove,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ReviewInfoCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(SymSurface, RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 11.dp)
    ) {
        Text(
            text = label,
            color = SymTextSecondary,
            fontSize = 8.sp
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = value,
            color = SymInk,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ReviewCopyBlock(
    title: String,
    content: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SymSurface, RoundedCornerShape(7.dp))
            .padding(13.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(4.dp, 18.dp)
                    .background(SymWarm, RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                color = SymInk,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = content,
            color = SymTextSecondary,
            fontSize = 11.sp,
            lineHeight = 18.sp
        )
    }
}

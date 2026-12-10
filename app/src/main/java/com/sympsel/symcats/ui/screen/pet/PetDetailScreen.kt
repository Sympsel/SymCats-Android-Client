package com.sympsel.symcats.ui.screen.pet

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.ui.component.PetPortrait
import com.sympsel.symcats.ui.component.StatusTone
import com.sympsel.symcats.ui.component.SymPrimaryButton
import com.sympsel.symcats.ui.component.SymStatusPill
import com.sympsel.symcats.ui.component.SymTopBar
import com.sympsel.symcats.model.Pet
import com.sympsel.symcats.ui.presentation.displayAge
import com.sympsel.symcats.ui.presentation.displayBreed
import com.sympsel.symcats.ui.presentation.displayColor
import com.sympsel.symcats.ui.presentation.displayDescription
import com.sympsel.symcats.ui.presentation.displayGender
import com.sympsel.symcats.ui.presentation.displayHealth
import com.sympsel.symcats.ui.presentation.displayRequirements
import com.sympsel.symcats.ui.presentation.displayTags
import com.sympsel.symcats.ui.presentation.displayWeight
import com.sympsel.symcats.ui.presentation.palette
import com.sympsel.symcats.ui.presentation.species
import com.sympsel.symcats.ui.theme.SymBorder
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary


/**
 * 宠物详情页
 */
@Composable
fun PetDetailScreen(
    pet: Pet,
    onBack: () -> Unit,
    onApply: () -> Unit,
    onConsult: () -> Unit
) {
    var favorite by rememberSaveable { mutableStateOf(false) }
    val species = pet.species
    val palette = pet.palette

    Column(modifier = Modifier.fillMaxSize()) {
        SymTopBar(
            title = "宠物详情",
            onBack = onBack,
            trailing = {
                IconButton(onClick = { favorite = !favorite }) {
                    Icon(
                        imageVector = if (favorite) {
                            Icons.Default.Favorite
                        } else {
                            Icons.Default.FavoriteBorder
                        },
                        contentDescription = if (favorite) "取消收藏" else "收藏",
                        tint = if (favorite) SymPrimary else SymInk
                    )
                }
            }
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 20.dp,
                end = 20.dp,
                bottom = 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                PetPortrait(
                    species = species,
                    palette = palette,
                    imageUrl = pet.coverUrl,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(238.dp)
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = pet.name,
                            color = SymInk,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${pet.displayBreed} · ${pet.displayAge} · ${pet.displayGender}",
                            color = SymTextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    SymStatusPill(text = pet.status.label)
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    FactTile("体重", pet.displayWeight, Modifier.weight(1f))
                    FactTile("健康", pet.displayHealth, Modifier.weight(1f))
                    FactTile("毛色", pet.displayColor, Modifier.weight(1f))
                }
            }
            item {
                DetailCopyBlock("关于 ${pet.name}", pet.displayDescription)
            }
            item {
                DetailCopyBlock("领养要求", pet.displayRequirements)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    pet.displayTags.forEach { tag ->
                        SymStatusPill(
                            text = tag,
                            tone = StatusTone.NEUTRAL
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = SymBorder)
        // 按钮组
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SymSurface)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onConsult,
                modifier = Modifier
                    .width(110.dp)
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, SymBorder)
            ) {
                Text("先咨询", color = SymInk)
            }
            SymPrimaryButton(
                text = "申请领养",
                onClick = onApply,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun FactTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(7.dp))
            .background(SymSurface)
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Text(
            text = value,
            color = SymInk,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = SymTextSecondary,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun DetailCopyBlock(
    title: String,
    content: String
) {
    Column {
        Text(
            text = title,
            color = SymInk,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = content,
            color = SymTextSecondary,
            fontSize = 13.sp,
            lineHeight = 21.sp
        )
    }
}


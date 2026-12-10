package com.sympsel.symcats.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import com.sympsel.symcats.ui.component.PetPortrait
import com.sympsel.symcats.ui.component.SymChoiceChip
import com.sympsel.symcats.ui.component.SymSectionHeader
import com.sympsel.symcats.ui.component.SymStatusPill
import com.sympsel.symcats.model.Announcement
import com.sympsel.symcats.model.Pet
import com.sympsel.symcats.model.PetCategory
import com.sympsel.symcats.ui.presentation.displayAge
import com.sympsel.symcats.ui.presentation.displayBreed
import com.sympsel.symcats.ui.presentation.displayDescription
import com.sympsel.symcats.ui.presentation.displayGender
import com.sympsel.symcats.ui.presentation.displayTags
import com.sympsel.symcats.ui.presentation.palette
import com.sympsel.symcats.ui.presentation.species
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymMintSoft
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary


/**
 * 首页，聚合推荐宠物、分类和最新公告。
 */
@Composable
fun HomeScreen(
    pets: List<Pet>,
    categories: List<PetCategory>,
    announcements: List<Announcement>,
    onPetClick: (Pet) -> Unit,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onAnnouncementClick: (Announcement) -> Unit
) {
    var selectedCategory by rememberSaveable { mutableStateOf("全部") }
    val categoryNames = listOf("全部") + categories.map { it.name }.distinct()
    val visiblePets = when (selectedCategory) {
        "全部" -> pets
        else -> {
            val categoryId = categories.firstOrNull { it.name == selectedCategory }?.id
            pets.filter { it.category.id == categoryId }
        }
    }
    val featuredPet = visiblePets.firstOrNull()
    /**
     * 第一个通知，如果有置顶，是置顶通知，
     */
    val notice = announcements.firstOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 20.dp,
            top = 18.dp,
            end = 20.dp,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "发现新家人",
                        color = SymInk,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "今天有 ${pets.size} 位伙伴在等待",
                        color = SymTextSecondary,
                        fontSize = 12.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(SymSurface)
                        .clickable(onClick = onNotificationsClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "通知",
                        tint = SymInk,
                        modifier = Modifier.size(21.dp)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 8.dp, end = 8.dp)
                            .size(7.dp)
                            .background(SymPrimary, CircleShape)
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(SymSurface)
                    .clickable(onClick = onSearchClick)
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = SymTextSecondary,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(9.dp))
                Text(
                    text = "搜索宠物名称、品种",
                    color = SymTextSecondary,
                    fontSize = 13.sp
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categoryNames) { category ->
                    SymChoiceChip(
                        text = category,
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category }
                    )
                }
            }
        }

        if (featuredPet != null) {
            item {
                FeaturedPetCard(
                    pet = featuredPet,
                    onClick = { onPetClick(featuredPet) }
                )
            }
        } else {
            item {
                Text(
                    text = "暂时没有符合条件的待领养宠物",
                    color = SymTextSecondary,
                    fontSize = 13.sp
                )
            }
        }

        item {
            SymSectionHeader(
                title = "等待领养",
                actionText = "查看全部",
                onActionClick = onSearchClick
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(visiblePets.drop(1)) { pet ->
                    MiniPetCard(
                        pet = pet,
                        onClick = { onPetClick(pet) }
                    )
                }
            }
        }


        // 底部平台动态，如果置顶通知存在才显示
        if (notice != null) {
            item {
                SymSectionHeader(
                    title = "平台动态",
                    actionText = "更多公告",
                    onActionClick = onNotificationsClick
                )
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(SymMintSoft)
                        .clickable { onAnnouncementClick(notice) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(SymPrimary.copy(alpha = 0.14f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = SymPrimary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = notice.title,
                            color = SymInk,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = notice.summary.orEmpty(),
                            color = SymTextSecondary,
                            fontSize = 11.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedPetCard(
    pet: Pet,
    onClick: () -> Unit
) {
    val species = pet.species
    val palette = pet.palette
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = SymSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(modifier = Modifier.padding(10.dp)) {
            PetPortrait(
                species = species,
                palette = palette,
                imageUrl = pet.coverUrl,
                modifier = Modifier
                    .width(142.dp)
                    .height(178.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 178.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = pet.name,
                        color = SymInk,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )
                    SymStatusPill(text = pet.status.label)
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = "${pet.displayBreed} · ${pet.displayAge} · ${pet.displayGender}",
                    color = SymTextSecondary,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = pet.displayDescription,
                    color = SymTextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 19.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    pet.displayTags.take(2).forEach { tag ->
                        Text(
                            text = tag,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFF0F4F1))
                                .padding(horizontal = 7.dp, vertical = 5.dp),
                            color = SymTextSecondary,
                            fontSize = 9.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(SymPrimary)
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "查看详情",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniPetCard(
    pet: Pet,
    onClick: () -> Unit
) {
    val species = pet.species
    val palette = pet.palette
    Card(
        modifier = Modifier
            .width(164.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = SymSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        PetPortrait(
            species = species,
            palette = palette,
            imageUrl = pet.coverUrl,
            modifier = Modifier
                .fillMaxWidth()
                .height(108.dp)
        )
        Column(modifier = Modifier.padding(11.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = pet.name,
                    color = SymInk,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = pet.displayAge,
                    color = SymTextSecondary,
                    fontSize = 9.sp
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "${pet.displayBreed} · ${pet.displayGender}",
                color = SymTextSecondary,
                fontSize = 10.sp
            )
        }
    }
}


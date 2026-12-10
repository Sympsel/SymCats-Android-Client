package com.sympsel.symcats.ui.screen.pet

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.ui.component.PetPortrait
import com.sympsel.symcats.ui.component.StatusTone
import com.sympsel.symcats.ui.component.SymChoiceChip
import com.sympsel.symcats.ui.component.SymStatusPill
import com.sympsel.symcats.ui.component.trackKeyboardInputBounds
import com.sympsel.symcats.model.Pet
import com.sympsel.symcats.model.PetCategory
import com.sympsel.symcats.model.enums.PetPublishStatus
import com.sympsel.symcats.ui.presentation.displayAge
import com.sympsel.symcats.ui.presentation.displayBreed
import com.sympsel.symcats.ui.presentation.displayDescription
import com.sympsel.symcats.ui.presentation.displayGender
import com.sympsel.symcats.ui.presentation.palette
import com.sympsel.symcats.ui.presentation.species
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary
import kotlinx.coroutines.delay


/**
 * 宠物搜索、分类筛选和列表页面。
 */
@Composable
fun PetListScreen(
    pets: List<Pet>,
    categories: List<PetCategory>,
    onPetClick: (Pet) -> Unit,
    isLoading: Boolean,
    hasMore: Boolean,
    onSearch: (keyword: String, categoryId: String?) -> Unit,
    onLoadMore: (keyword: String, categoryId: String?) -> Unit,
    autoFocusSearch: Boolean = false,
    onAutoFocusHandled: () -> Unit = {}
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("全部") }
    val searchFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val categoryNames = listOf("全部") + categories.map { it.name }.distinct()
    val selectedCategoryId = categories.firstOrNull { it.name == selectedCategory }?.id

    LaunchedEffect(autoFocusSearch) {
        if (autoFocusSearch) {
            searchFocusRequester.requestFocus()
            keyboardController?.show()
            onAutoFocusHandled()
        }
    }

    LaunchedEffect(query, selectedCategoryId) {
        delay(350)
        onSearch(query, selectedCategoryId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "寻找伙伴",
            color = SymInk,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "按品种和关键词筛选待领养宠物",
            color = SymTextSecondary,
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(14.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .trackKeyboardInputBounds()
                .focusRequester(searchFocusRequester),
            placeholder = { Text("搜索名称或品种") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Search
            )
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categoryNames) { category ->
                SymChoiceChip(
                    text = category,
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category }
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        if (isLoading && pets.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = SymPrimary)
            }
        } else if (pets.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "没有找到符合条件的宠物",
                    color = SymTextSecondary,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(11.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp)
            ) {
                items(pets) { pet ->
                    PetListCard(
                        pet = pet,
                        onClick = { onPetClick(pet) }
                    )
                }
                if (hasMore) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(7.dp))
                                .background(SymSurface)
                                .clickable(enabled = !isLoading) {
                                    onLoadMore(query, selectedCategoryId)
                                }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = SymPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = "加载更多",
                                    color = SymPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PetListCard(
    pet: Pet,
    onClick: () -> Unit
) {
    val species = pet.species
    val palette = pet.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(SymSurface)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PetPortrait(
            species = species,
            palette = palette,
            imageUrl = pet.coverUrl,
            modifier = Modifier
                .width(102.dp)
                .height(112.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = pet.name,
                    color = SymInk,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                SymStatusPill(
                    text = pet.status.label,
                    tone = if (pet.status == PetPublishStatus.ADOPTED) {
                        StatusTone.NEUTRAL
                    } else {
                        StatusTone.PRIMARY
                    }
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "${pet.displayBreed} · ${pet.displayAge} · ${pet.displayGender}",
                color = SymTextSecondary,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = pet.displayDescription,
                color = SymTextSecondary,
                fontSize = 11.sp,
                lineHeight = 17.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}


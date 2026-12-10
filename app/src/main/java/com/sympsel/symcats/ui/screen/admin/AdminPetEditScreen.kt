package com.sympsel.symcats.ui.screen.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.model.Pet
import com.sympsel.symcats.model.PetCategory
import com.sympsel.symcats.model.UpdatePetRequest
import com.sympsel.symcats.model.enums.PetGender
import com.sympsel.symcats.model.enums.PetHealthStatus
import com.sympsel.symcats.ui.component.PetPortrait
import com.sympsel.symcats.ui.component.SymChoiceChip
import com.sympsel.symcats.ui.component.SymPrimaryButton
import com.sympsel.symcats.ui.component.SymTopBar
import com.sympsel.symcats.ui.component.trackKeyboardInputBounds
import com.sympsel.symcats.ui.presentation.palette
import com.sympsel.symcats.ui.presentation.species
import com.sympsel.symcats.ui.theme.GlobalBackgroundColor
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary

/**
 * 管理员宠物编辑界面
 */
@Composable
fun AdminPetEditScreen(
    pet: Pet,
    categories: List<PetCategory>,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onSave: (UpdatePetRequest, onSuccess: () -> Unit) -> Unit
) {
    var name by rememberSaveable(pet.id) { mutableStateOf(pet.name) }
    var categoryId by rememberSaveable(pet.id, pet.category.id) {
        mutableStateOf(pet.category.id)
    }
    var breed by rememberSaveable(pet.id) {
        mutableStateOf(pet.breed.orEmpty())
    }
    var ageMonths by rememberSaveable(pet.id) {
        mutableStateOf(pet.ageMonths.toString())
    }
    var weightKg by rememberSaveable(pet.id) {
        mutableStateOf(pet.weightKg?.toString().orEmpty())
    }
    var color by rememberSaveable(pet.id) {
        mutableStateOf(pet.color.orEmpty())
    }
    var genderName by rememberSaveable(pet.id) {
        mutableStateOf(pet.gender.name)
    }
    var healthName by rememberSaveable(pet.id) {
        mutableStateOf(pet.healthStatus.name)
    }
    var vaccinated by rememberSaveable(pet.id) {
        mutableStateOf(pet.vaccinated)
    }
    var sterilized by rememberSaveable(pet.id) {
        mutableStateOf(pet.sterilized)
    }
    var description by rememberSaveable(pet.id) {
        mutableStateOf(pet.description.orEmpty())
    }
    var adoptionRequirements by rememberSaveable(pet.id) {
        mutableStateOf(pet.adoptionRequirements.orEmpty())
    }
    val gender = PetGender.valueOf(genderName)
    val healthStatus = PetHealthStatus.valueOf(healthName)
    val canSave = name.isNotBlank() &&
        categoryId.isNotBlank() &&
        ageMonths.toIntOrNull() != null &&
        !isSubmitting

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
    ) {
        SymTopBar(
            title = "编辑宠物",
            subtitle = pet.name,
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 18.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SymSurface, RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PetPortrait(
                    species = pet.species,
                    palette = pet.palette,
                    imageUrl = pet.coverUrl,
                    modifier = Modifier
                        .width(74.dp)
                        .height(74.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "图片可在宠物列表中使用“更换图片”单独更新",
                        color = SymTextSecondary,
                        fontSize = 10.sp,
                        lineHeight = 16.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .trackKeyboardInputBounds(),
                label = { Text("宠物名称") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "分类",
                color = SymInk,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(7.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories, key = { it.id }) { category ->
                    SymChoiceChip(
                        text = category.name,
                        selected = categoryId == category.id,
                        onClick = { categoryId = category.id }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = breed,
                onValueChange = { breed = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .trackKeyboardInputBounds(),
                label = { Text("品种") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = ageMonths,
                    onValueChange = { ageMonths = it.filter(Char::isDigit) },
                    modifier = Modifier
                        .weight(1f)
                        .trackKeyboardInputBounds(),
                    label = { Text("月龄") },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    )
                )
                OutlinedTextField(
                    value = weightKg,
                    onValueChange = { input ->
                        weightKg = input.filter {
                            it.isDigit() || it == '.'
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .trackKeyboardInputBounds(),
                    label = { Text("体重 kg") },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    )
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = color,
                onValueChange = { color = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .trackKeyboardInputBounds(),
                label = { Text("毛色") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "性别",
                color = SymInk,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(7.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PetGender.entries) { item ->
                    SymChoiceChip(
                        text = item.label,
                        selected = genderName == item.name,
                        onClick = { genderName = item.name }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "健康状态",
                color = SymInk,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(7.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PetHealthStatus.entries) { item ->
                    SymChoiceChip(
                        text = item.label,
                        selected = healthName == item.name,
                        onClick = { healthName = item.name }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SymSurface, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { vaccinated = !vaccinated },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = vaccinated,
                        onCheckedChange = { vaccinated = it }
                    )
                    Text("已免疫", color = SymInk, fontSize = 11.sp)
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { sterilized = !sterilized },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = sterilized,
                        onCheckedChange = { sterilized = it }
                    )
                    Text("已绝育", color = SymInk, fontSize = 11.sp)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .trackKeyboardInputBounds(),
                label = { Text("宠物介绍") },
                minLines = 4,
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = adoptionRequirements,
                onValueChange = { adoptionRequirements = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .trackKeyboardInputBounds(),
                label = { Text("领养要求") },
                minLines = 3,
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
            )
            Spacer(modifier = Modifier.height(16.dp))
            SymPrimaryButton(
                text = if (isSubmitting) "保存中..." else "保存修改",
                onClick = {
                    onSave(
                        UpdatePetRequest(
                            name = name.trim(),
                            categoryId = categoryId,
                            breed = breed.trim().takeIf { it.isNotBlank() },
                            gender = gender,
                            ageMonths = ageMonths.toIntOrNull() ?: 0,
                            weightKg = weightKg.toDoubleOrNull(),
                            color = color.trim().takeIf { it.isNotBlank() },
                            healthStatus = healthStatus,
                            vaccinated = vaccinated,
                            sterilized = sterilized,
                            description = description.trim().takeIf {
                                it.isNotBlank()
                            },
                            adoptionRequirements =
                                adoptionRequirements.trim().takeIf {
                                    it.isNotBlank()
                                },
                            coverUrl = pet.coverUrl,
                            imageUrls = pet.imageUrls
                        )
                    ) {}
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = canSave
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

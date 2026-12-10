package com.sympsel.symcats.ui.screen.admin

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.model.Pet
import com.sympsel.symcats.model.CreatePetRequest
import com.sympsel.symcats.model.PetCategory
import com.sympsel.symcats.model.UpdatePetRequest
import com.sympsel.symcats.model.enums.PetGender
import com.sympsel.symcats.model.enums.PetHealthStatus
import com.sympsel.symcats.model.enums.PetPublishStatus
import com.sympsel.symcats.ui.component.PetPortrait
import com.sympsel.symcats.ui.component.PetPalette
import com.sympsel.symcats.ui.component.PetSpecies
import com.sympsel.symcats.ui.component.StatusTone
import com.sympsel.symcats.ui.component.SymChoiceChip
import com.sympsel.symcats.ui.component.SymPrimaryButton
import com.sympsel.symcats.ui.component.SymStatusPill
import com.sympsel.symcats.ui.component.SymTopBar
import com.sympsel.symcats.ui.component.trackKeyboardInputBounds
import com.sympsel.symcats.ui.presentation.displayAge
import com.sympsel.symcats.ui.presentation.palette
import com.sympsel.symcats.ui.presentation.petSpeciesFromName
import com.sympsel.symcats.ui.presentation.species
import com.sympsel.symcats.ui.theme.GlobalBackgroundColor
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymError
import com.sympsel.symcats.ui.theme.SymMintSoft
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary

/**
 * 管理员宠物列表，支持创建、更新状态、换图和上传详情图。
 */
@Composable
fun AdminPetManagementScreen(
    pets: List<Pet>,
    categories: List<PetCategory>,
    isLoading: Boolean,
    isSubmitting: Boolean,
    isUploadingImage: Boolean,
    onBack: () -> Unit,
    onUploadImage: (Uri, onSuccess: (String) -> Unit) -> Unit,
    onUpdatePetImage: (Pet, String) -> Unit,
    onCreatePet: (CreatePetRequest, onSuccess: () -> Unit) -> Unit,
    onUpdatePet: (
        String,
        UpdatePetRequest,
        onSuccess: () -> Unit
    ) -> Unit,
    onDeletePet: (String) -> Unit,
    onStatusChange: (String, PetPublishStatus) -> Unit
) {
    var isEditorOpen by rememberSaveable { mutableStateOf(false) }
    var selectedFilter by rememberSaveable { mutableStateOf("全部") }
    var imageTargetPetId by rememberSaveable {
        mutableStateOf<String?>(null)
    }
    var editingPetId by rememberSaveable {
        mutableStateOf<String?>(null)
    }
    var deletingPetId by rememberSaveable {
        mutableStateOf<String?>(null)
    }
    val editingPet = pets.firstOrNull { it.id == editingPetId }
    val deletingPet = pets.firstOrNull { it.id == deletingPetId }
    val imageTargetPet = pets.firstOrNull { it.id == imageTargetPetId }
    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        val pet = imageTargetPet
        if (uri != null && pet != null) {
            onUploadImage(uri) { uploadedUrl ->
                onUpdatePetImage(pet, uploadedUrl)
            }
        }
        imageTargetPetId = null
    }
    val visiblePets = when (selectedFilter) {
        "待领养" -> pets.filter { it.status == PetPublishStatus.AVAILABLE }
        "草稿" -> pets.filter { it.status == PetPublishStatus.DRAFT }
        "已下线" -> pets.filter { it.status == PetPublishStatus.OFFLINE }
        "已领养" -> pets.filter { it.status == PetPublishStatus.ADOPTED }
        else -> pets
    }

    BackHandler(enabled = isEditorOpen || editingPet != null) {
        isEditorOpen = false
        editingPetId = null
    }

    if (editingPet != null) {
        AdminPetEditScreen(
            pet = editingPet,
            categories = categories,
            isSubmitting = isSubmitting,
            onBack = { editingPetId = null },
            onSave = { request, onSuccess ->
                onUpdatePet(editingPet.id, request) {
                    editingPetId = null
                    onSuccess()
                }
            }
        )
        return
    }

    if (isEditorOpen) {
        AdminPetEditor(
            categories = categories,
            isSubmitting = isSubmitting,
            isUploadingImage = isUploadingImage,
            onBack = { isEditorOpen = false },
            onUploadImage = onUploadImage,
            onCreatePet = { request, onSuccess ->
                onCreatePet(request) {
                    isEditorOpen = false
                    onSuccess()
                }
            }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
    ) {
        SymTopBar(
            title = "宠物管理",
            subtitle = "发布、下线并查看领养状态",
            onBack = onBack,
            trailing = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(SymPrimary)
                        .clickable { isEditorOpen = true }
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
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val filters = listOf("全部", "待领养", "草稿", "已下线", "已领养")
                items(filters) { filter ->
                    SymChoiceChip(
                        text = "$filter ${
                            when (filter) {
                                "待领养" -> pets.count {
                                    it.status == PetPublishStatus.AVAILABLE
                                }
                                "草稿" -> pets.count {
                                    it.status == PetPublishStatus.DRAFT
                                }
                                "已下线" -> pets.count {
                                    it.status == PetPublishStatus.OFFLINE
                                }
                                "已领养" -> pets.count {
                                    it.status == PetPublishStatus.ADOPTED
                                }
                                else -> pets.size
                            }
                        }",
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            when {
                isLoading && pets.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = SymPrimary)
                    }
                }

                visiblePets.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 42.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "当前筛选下没有宠物",
                            color = SymInk,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = "切换状态筛选查看其他记录。",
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
                            items = visiblePets,
                            key = { it.id }
                        ) { pet ->
                            AdminPetCard(
                                pet = pet,
                                isSubmitting = isSubmitting,
                                isUploadingImage = isUploadingImage,
                                onStatusChange = onStatusChange,
                                onChangeImage = {
                                    imageTargetPetId = pet.id
                                    imagePicker.launch("image/*")
                                },
                                onEdit = { editingPetId = pet.id },
                                onDelete = { deletingPetId = pet.id }
                            )
                        }
                    }
                }
            }
        }
    }

    if (deletingPet != null) {
        AlertDialog(
            onDismissRequest = { deletingPetId = null },
            title = {
                Text(
                    text = "删除宠物",
                    color = SymInk,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "确认删除“${deletingPet.name}”吗？存在待审核或已通过申请时后端会拒绝删除。",
                    color = SymTextSecondary,
                    fontSize = 12.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePet(deletingPet.id)
                        deletingPetId = null
                    }
                ) {
                    Text(
                        text = "确认删除",
                        color = Color(0xFFA94F3E),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingPetId = null }) {
                    Text("取消", color = SymTextSecondary)
                }
            },
            containerColor = SymSurface,
            shape = RoundedCornerShape(8.dp)
        )
    }
}

@Composable
private fun AdminPetEditor(
    categories: List<PetCategory>,
    isSubmitting: Boolean,
    isUploadingImage: Boolean,
    onBack: () -> Unit,
    onUploadImage: (Uri, onSuccess: (String) -> Unit) -> Unit,
    onCreatePet: (CreatePetRequest, onSuccess: () -> Unit) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var categoryId by rememberSaveable(categories) {
        mutableStateOf(categories.firstOrNull()?.id.orEmpty())
    }
    var breed by rememberSaveable { mutableStateOf("") }
    var ageMonths by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var adoptionRequirements by rememberSaveable { mutableStateOf("") }
    var genderName by rememberSaveable {
        mutableStateOf(PetGender.UNKNOWN.name)
    }
    var healthName by rememberSaveable {
        mutableStateOf(PetHealthStatus.HEALTHY.name)
    }
    var statusName by rememberSaveable {
        mutableStateOf(PetPublishStatus.DRAFT.name)
    }
    var vaccinated by rememberSaveable { mutableStateOf(false) }
    var sterilized by rememberSaveable { mutableStateOf(false) }
    var coverUrl by rememberSaveable { mutableStateOf<String?>(null) }
    val gender = PetGender.valueOf(genderName)
    val healthStatus = PetHealthStatus.valueOf(healthName)
    val status = PetPublishStatus.valueOf(statusName)
    val selectedCategoryName = categories.firstOrNull {
        it.id == categoryId
    }?.name.orEmpty()
    val species = petSpeciesFromName(selectedCategoryName)
    val palette = when (species) {
        PetSpecies.CAT -> PetPalette.GOLD
        PetSpecies.DOG -> PetPalette.ORANGE
        PetSpecies.RABBIT -> PetPalette.ROSE
    }
    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            onUploadImage(it) { uploadedUrl ->
                coverUrl = uploadedUrl
            }
        }
    }
    val canSubmit = name.isNotBlank() &&
        categoryId.isNotBlank() &&
        !isSubmitting &&
        !isUploadingImage

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
    ) {
        SymTopBar(
            title = "新建宠物",
            subtitle = "填写基础资料并选择发布状态",
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 18.dp)
        ) {
            Text(
                text = "宠物图片",
                color = SymInk,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(
                        enabled = !isUploadingImage && !isSubmitting
                    ) {
                        imagePicker.launch("image/*")
                    }
            ) {
                PetPortrait(
                    species = species,
                    palette = palette,
                    imageUrl = coverUrl,
                    modifier = Modifier.fillMaxSize()
                )
                if (isUploadingImage) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                androidx.compose.ui.graphics.Color.Black.copy(
                                    alpha = 0.45f
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            color = SymSurface,
                            strokeWidth = 2.dp
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(SymSurface.copy(alpha = 0.92f))
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = when {
                            isUploadingImage -> "上传中..."
                            coverUrl == null -> "上传图片"
                            else -> "更换图片"
                        },
                        color = SymPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "未上传时使用代码绘制的默认插画",
                    color = SymTextSecondary,
                    fontSize = 9.sp
                )
                if (coverUrl != null && !isUploadingImage) {
                    Text(
                        text = "恢复默认",
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .clickable { coverUrl = null }
                            .padding(horizontal = 7.dp, vertical = 4.dp),
                        color = SymPrimary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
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
                placeholder = { Text("例如：团子") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            Spacer(modifier = Modifier.height(12.dp))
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
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = breed,
                onValueChange = { breed = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .trackKeyboardInputBounds(),
                label = { Text("品种") },
                placeholder = { Text("选填") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = ageMonths,
                onValueChange = { input ->
                    ageMonths = input.filter(Char::isDigit)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .trackKeyboardInputBounds(),
                label = { Text("月龄") },
                placeholder = { Text("例如：10") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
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
            Spacer(modifier = Modifier.height(12.dp))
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
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SymSurface, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                    Text(
                        text = "已免疫",
                        color = SymInk,
                        fontSize = 11.sp
                    )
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
                    Text(
                        text = "已绝育",
                        color = SymInk,
                        fontSize = 11.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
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
            Spacer(modifier = Modifier.height(12.dp))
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
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "保存状态",
                color = SymInk,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(7.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    PetPublishStatus.DRAFT,
                    PetPublishStatus.AVAILABLE
                ).forEach { item ->
                    SymChoiceChip(
                        text = item.label,
                        selected = statusName == item.name,
                        onClick = { statusName = item.name }
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            SymPrimaryButton(
                text = when {
                    isSubmitting -> "保存中..."
                    status == PetPublishStatus.AVAILABLE -> "发布宠物"
                    else -> "保存草稿"
                },
                onClick = {
                    onCreatePet(
                        CreatePetRequest(
                            name = name.trim(),
                            categoryId = categoryId,
                            breed = breed.trim().takeIf { it.isNotBlank() },
                            gender = gender,
                            ageMonths = ageMonths.toIntOrNull() ?: 0,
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
                            coverUrl = coverUrl,
                            imageUrls = coverUrl?.let { listOf(it) }.orEmpty(),
                            status = status
                        )
                    ) {}
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = canSubmit
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AdminPetCard(
    pet: Pet,
    isSubmitting: Boolean,
    isUploadingImage: Boolean,
    onStatusChange: (String, PetPublishStatus) -> Unit,
    onChangeImage: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val statusTone = when (pet.status) {
        PetPublishStatus.AVAILABLE -> StatusTone.PRIMARY
        PetPublishStatus.DRAFT -> StatusTone.NEUTRAL
        PetPublishStatus.ADOPTED -> StatusTone.WARM
        PetPublishStatus.OFFLINE -> StatusTone.DANGER
    }
    val action = when (pet.status) {
        PetPublishStatus.DRAFT,
        PetPublishStatus.OFFLINE -> "发布" to PetPublishStatus.AVAILABLE
        PetPublishStatus.AVAILABLE -> "下线" to PetPublishStatus.OFFLINE
        PetPublishStatus.ADOPTED -> null
    }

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
                .width(84.dp)
                .height(92.dp)
        )
        Spacer(modifier = Modifier.width(11.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = pet.name,
                    modifier = Modifier.weight(1f),
                    color = SymInk,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                SymStatusPill(
                    text = pet.status.label,
                    tone = statusTone
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${pet.category.name} · ${pet.breed ?: "未填写品种"} · ${pet.displayAge}",
                color = SymTextSecondary,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = pet.description ?: "暂无宠物描述",
                color = SymTextSecondary,
                fontSize = 10.sp,
                lineHeight = 15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(9.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (pet.status != PetPublishStatus.ADOPTED) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(SymMintSoft)
                            .clickable(
                                enabled = !isSubmitting && !isUploadingImage
                            ) {
                                onChangeImage()
                            }
                            .padding(horizontal = 11.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isUploadingImage) {
                                "上传中..."
                            } else {
                                "更换图片"
                            },
                            color = SymPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (action != null) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(SymMintSoft)
                            .clickable(enabled = !isSubmitting) {
                                onStatusChange(pet.id, action.second)
                            }
                            .padding(horizontal = 11.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = action.first,
                            color = SymPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (pet.status != PetPublishStatus.ADOPTED) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(SymMintSoft)
                            .clickable(enabled = !isSubmitting) {
                                onEdit()
                            }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "编辑",
                            color = SymPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(SymMintSoft)
                        .clickable(enabled = !isSubmitting) {
                            onDelete()
                        }
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "删除",
                        color = SymError,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.size(2.dp))
    }
}

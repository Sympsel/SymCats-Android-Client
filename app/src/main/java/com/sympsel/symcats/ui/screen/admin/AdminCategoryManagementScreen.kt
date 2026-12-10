package com.sympsel.symcats.ui.screen.admin

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.model.PetCategory
import com.sympsel.symcats.model.PetCategoryRequest
import com.sympsel.symcats.ui.component.StatusTone
import com.sympsel.symcats.ui.component.SymPrimaryButton
import com.sympsel.symcats.ui.component.SymStatusPill
import com.sympsel.symcats.ui.component.SymTopBar
import com.sympsel.symcats.ui.component.trackKeyboardInputBounds
import com.sympsel.symcats.ui.theme.GlobalBackgroundColor
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymMintSoft
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary

/**
 * 宠物分类管理界面
 */
@Composable
fun AdminCategoryManagementScreen(
    categories: List<PetCategory>,
    isLoading: Boolean,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onCreate: (PetCategoryRequest, onSuccess: () -> Unit) -> Unit,
    onUpdate: (
        String,
        PetCategoryRequest,
        onSuccess: () -> Unit
    ) -> Unit,
    onDelete: (String) -> Unit
) {
    var editorCategoryId by rememberSaveable {
        mutableStateOf<String?>(null)
    }
    var isCreating by rememberSaveable { mutableStateOf(false) }
    var deletingCategoryId by rememberSaveable {
        mutableStateOf<String?>(null)
    }
    val editingCategory = categories.firstOrNull {
        it.id == editorCategoryId
    }
    val deletingCategory = categories.firstOrNull {
        it.id == deletingCategoryId
    }

    BackHandler(enabled = isCreating || editingCategory != null) {
        isCreating = false
        editorCategoryId = null
    }

    if (isCreating || editingCategory != null) {
        CategoryEditor(
            category = editingCategory,
            isSubmitting = isSubmitting,
            onBack = {
                isCreating = false
                editorCategoryId = null
            },
            onSave = { request, onSuccess ->
                if (editingCategory == null) {
                    onCreate(request) {
                        isCreating = false
                        onSuccess()
                    }
                } else {
                    onUpdate(editingCategory.id, request) {
                        editorCategoryId = null
                        onSuccess()
                    }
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
            title = "分类管理",
            subtitle = "维护宠物分类与前台展示顺序",
            onBack = onBack,
            trailing = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(SymPrimary)
                        .clickable { isCreating = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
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
        when {
            isLoading && categories.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = SymPrimary)
                }
            }

            categories.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "尚未创建宠物分类",
                        color = SymTextSecondary,
                        fontSize = 13.sp
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = categories,
                        key = { it.id }
                    ) { category ->
                        CategoryCard(
                            category = category,
                            isSubmitting = isSubmitting,
                            onEdit = { editorCategoryId = category.id },
                            onToggle = {
                                onUpdate(
                                    category.id,
                                    category.toRequest(
                                        enabled = !category.enabled
                                    )
                                ) {}
                            },
                            onDelete = { deletingCategoryId = category.id }
                        )
                    }
                }
            }
        }
    }

    if (deletingCategory != null) {
        AlertDialog(
            onDismissRequest = { deletingCategoryId = null },
            title = {
                Text(
                    text = "删除分类",
                    color = SymInk,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "确认删除“${deletingCategory.name}”吗？仍有宠物使用该分类时后端会拒绝删除。",
                    color = SymTextSecondary,
                    fontSize = 12.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(deletingCategory.id)
                        deletingCategoryId = null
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
                TextButton(onClick = { deletingCategoryId = null }) {
                    Text("取消", color = SymTextSecondary)
                }
            },
            containerColor = SymSurface,
            shape = RoundedCornerShape(8.dp)
        )
    }
}

@Composable
private fun CategoryCard(
    category: PetCategory,
    isSubmitting: Boolean,
    onEdit: () -> Unit,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SymSurface, RoundedCornerShape(8.dp))
            .padding(13.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = category.name,
                modifier = Modifier.weight(1f),
                color = SymInk,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            SymStatusPill(
                text = if (category.enabled) "启用" else "停用",
                tone = if (category.enabled) {
                    StatusTone.PRIMARY
                } else {
                    StatusTone.NEUTRAL
                }
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = category.description ?: "暂无分类描述",
            color = SymTextSecondary,
            fontSize = 10.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${category.petCount} 只宠物 · 排序 ${category.sortOrder}",
            color = SymTextSecondary,
            fontSize = 9.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CategoryAction(
                text = "编辑",
                enabled = !isSubmitting,
                onClick = onEdit
            )
            CategoryAction(
                text = if (category.enabled) "停用" else "启用",
                enabled = !isSubmitting,
                onClick = onToggle
            )
            CategoryAction(
                text = "删除",
                enabled = !isSubmitting,
                color = Color(0xFFA94F3E),
                onClick = onDelete
            )
        }
    }
}

@Composable
private fun CategoryAction(
    text: String,
    enabled: Boolean,
    color: Color = SymPrimary,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(SymMintSoft)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 7.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun CategoryEditor(
    category: PetCategory?,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onSave: (PetCategoryRequest, onSuccess: () -> Unit) -> Unit
) {
    var name by rememberSaveable(category?.id) {
        mutableStateOf(category?.name.orEmpty())
    }
    var description by rememberSaveable(category?.id) {
        mutableStateOf(category?.description.orEmpty())
    }
    var sortOrder by rememberSaveable(category?.id) {
        mutableStateOf((category?.sortOrder ?: 0).toString())
    }
    var enabled by rememberSaveable(category?.id) {
        mutableStateOf(category?.enabled ?: true)
    }
    val canSave = name.isNotBlank() && !isSubmitting

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
    ) {
        SymTopBar(
            title = if (category == null) "新建分类" else "编辑分类",
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 18.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .trackKeyboardInputBounds(),
                label = { Text("分类名称") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .trackKeyboardInputBounds(),
                label = { Text("分类描述") },
                minLines = 3,
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = sortOrder,
                onValueChange = { sortOrder = it.filter(Char::isDigit) },
                modifier = Modifier
                    .fillMaxWidth()
                    .trackKeyboardInputBounds(),
                label = { Text("排序值") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(SymSurface)
                    .clickable { enabled = !enabled }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = enabled,
                    onCheckedChange = { enabled = it }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "启用该分类",
                    color = SymInk,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            SymPrimaryButton(
                text = if (isSubmitting) "保存中..." else "保存分类",
                onClick = {
                    onSave(
                        PetCategoryRequest(
                            name = name.trim(),
                            description = description.trim().takeIf {
                                it.isNotBlank()
                            },
                            iconUrl = category?.iconUrl,
                            sortOrder = sortOrder.toIntOrNull() ?: 0,
                            enabled = enabled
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

private fun PetCategory.toRequest(enabled: Boolean) =
    PetCategoryRequest(
        name = name,
        description = description,
        iconUrl = iconUrl,
        sortOrder = sortOrder,
        enabled = enabled
    )

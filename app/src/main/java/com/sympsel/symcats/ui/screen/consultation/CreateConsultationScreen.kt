package com.sympsel.symcats.ui.screen.consultation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.model.CreateConsultationRequest
import com.sympsel.symcats.model.enums.ConsultCategory
import com.sympsel.symcats.model.enums.ConsultVisibility
import com.sympsel.symcats.ui.component.SymChoiceChip
import com.sympsel.symcats.ui.component.SymPrimaryButton
import com.sympsel.symcats.ui.component.SymTopBar
import com.sympsel.symcats.ui.component.trackKeyboardInputBounds
import com.sympsel.symcats.ui.theme.GlobalBackgroundColor
import com.sympsel.symcats.ui.theme.SymError
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymTextSecondary

@Composable
fun CreateConsultationScreen(
    initialSubject: String,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onSubmit: (CreateConsultationRequest) -> Unit
) {
    var subject by rememberSaveable(initialSubject) {
        mutableStateOf(initialSubject)
    }
    var content by rememberSaveable { mutableStateOf("") }
    var categoryName by rememberSaveable {
        mutableStateOf(ConsultCategory.ADOPTION.name)
    }
    var visibilityName by rememberSaveable {
        mutableStateOf(ConsultVisibility.PUBLIC.name)
    }
    var validationMessage by rememberSaveable {
        mutableStateOf<String?>(null)
    }
    val category = ConsultCategory.valueOf(categoryName)
    val visibility = ConsultVisibility.valueOf(visibilityName)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
    ) {
        SymTopBar(
            title = "发起咨询",
            subtitle = "提交后可在“我的咨询”中继续追问",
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
                text = "咨询分类",
                color = SymInk,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ConsultCategory.entries.chunked(2).forEach { rowItems ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowItems.forEach { item ->
                            SymChoiceChip(
                                text = item.label,
                                selected = categoryName == item.name,
                                onClick = { categoryName = item.name }
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "可见范围",
                color = SymInk,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ConsultVisibility.entries.forEach { item ->
                    SymChoiceChip(
                        text = item.label,
                        selected = visibilityName == item.name,
                        onClick = { visibilityName = item.name }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = subject,
                onValueChange = {
                    subject = it
                    validationMessage = null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .trackKeyboardInputBounds(),
                label = { Text("咨询主题") },
                placeholder = { Text("一句话概括需要咨询的问题") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = content,
                onValueChange = {
                    content = it
                    validationMessage = null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .trackKeyboardInputBounds(),
                label = { Text("咨询内容") },
                placeholder = { Text("请详细描述问题、背景和希望获得的帮助") },
                minLines = 7,
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
            )
            validationMessage?.let { message ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = message,
                    color = SymError,
                    fontSize = 11.sp
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            SymPrimaryButton(
                text = if (isSubmitting) "提交中..." else "提交咨询",
                onClick = {
                    val trimmedSubject = subject.trim()
                    val trimmedContent = content.trim()
                    validationMessage = when {
                        trimmedSubject.isBlank() -> "请输入咨询主题"
                        trimmedSubject.length > 100 -> "咨询主题不能超过 100 个字符"
                        trimmedContent.isBlank() -> "请输入咨询内容"
                        trimmedContent.length > 2000 ->
                            "咨询内容不能超过 2000 个字符"
                        else -> null
                    }
                    if (validationMessage == null) {
                        onSubmit(
                            CreateConsultationRequest(
                                category = category,
                                subject = trimmedSubject,
                                content = trimmedContent,
                                visibility = visibility
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSubmitting
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (visibility == ConsultVisibility.PUBLIC) {
                    "公开咨询在回复后可能展示在公开问答中。"
                } else {
                    "私密咨询仅你和平台管理员可见。"
                },
                color = SymTextSecondary,
                fontSize = 9.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

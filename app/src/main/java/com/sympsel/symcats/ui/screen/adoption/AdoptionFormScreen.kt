package com.sympsel.symcats.ui.screen.adoption

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.ui.component.PetPortrait
import com.sympsel.symcats.ui.component.SymChoiceChip
import com.sympsel.symcats.ui.component.SymPrimaryButton
import com.sympsel.symcats.ui.component.SymStatusPill
import com.sympsel.symcats.ui.component.SymTopBar
import com.sympsel.symcats.ui.component.trackKeyboardInputBounds
import com.sympsel.symcats.model.CreateAdoptionApplicationRequest
import com.sympsel.symcats.model.Pet
import com.sympsel.symcats.model.enums.HousingType
import com.sympsel.symcats.ui.presentation.displayAge
import com.sympsel.symcats.ui.presentation.displayBreed
import com.sympsel.symcats.ui.presentation.palette
import com.sympsel.symcats.ui.presentation.species
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary


/**
 * 收养信息表单
 */
@Composable
fun AdoptionFormScreen(
    pet: Pet,
    initialContactPhone: String,
    onBack: () -> Unit,
    onSubmit: (CreateAdoptionApplicationRequest) -> Unit
) {
    var housingIndex by rememberSaveable { mutableIntStateOf(1) }
    var acceptedHomeVisit by rememberSaveable { mutableStateOf(true) }
    var acceptedFollowUp by rememberSaveable { mutableStateOf(true) }
    var contactPhone by rememberSaveable(pet.id) {
        mutableStateOf(initialContactPhone)
    }
    var carePlan by rememberSaveable {
        mutableStateOf("工作日早晚喂食和互动，周末清洁环境；家人可在出差时协助照护。")
    }
    val species = pet.species
    val palette = pet.palette

    Column(modifier = Modifier.fillMaxSize()) {
        SymTopBar(
            title = "领养申请",
            subtitle = "请真实填写以下信息",
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(SymSurface)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PetPortrait(
                    species = species,
                    palette = palette,
                    imageUrl = pet.coverUrl,
                    modifier = Modifier
                        .width(72.dp)
                        .height(64.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pet.name,
                        color = SymInk,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${pet.displayBreed} · ${pet.displayAge}",
                        color = SymTextSecondary,
                        fontSize = 11.sp
                    )
                }
                SymStatusPill(text = pet.status.label)
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "联系方式",
                color = SymInk,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(7.dp))
            OutlinedTextField(
                value = contactPhone,
                onValueChange = { contactPhone = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .trackKeyboardInputBounds(),
                singleLine = true,
                shape = RoundedCornerShape(7.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next
                )
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "居住情况",
                color = SymInk,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("自有住房", "租赁住房", "其他").forEachIndexed { index, text ->
                    SymChoiceChip(
                        text = text,
                        selected = housingIndex == index,
                        onClick = { housingIndex = index }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "日常照护计划",
                color = SymInk,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(7.dp))
            OutlinedTextField(
                value = carePlan,
                onValueChange = { carePlan = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 112.dp)
                    .trackKeyboardInputBounds(),
                shape = RoundedCornerShape(7.dp),
                minLines = 4
            )

            Spacer(modifier = Modifier.height(14.dp))
            AgreementRow(
                checked = acceptedHomeVisit,
                text = "接受平台进行首次家访",
                onCheckedChange = { acceptedHomeVisit = it }
            )
            AgreementRow(
                checked = acceptedFollowUp,
                text = "接受后续线上回访",
                onCheckedChange = { acceptedFollowUp = it }
            )
            Spacer(modifier = Modifier.height(18.dp))
            SymPrimaryButton(
                text = "提交领养申请",
                onClick = {
                    onSubmit(
                        CreateAdoptionApplicationRequest(
                            petId = pet.id,
                            contactPhone = contactPhone.trim(),
                            housingType = when (housingIndex) {
                                0 -> HousingType.OWNED
                                1 -> HousingType.RENTED
                                else -> HousingType.OTHER
                            },
                            familyAgreed = true,
                            hasPetExperience = true,
                            dailyCarePlan = carePlan.trim(),
                            emergencyPlan = "出现异常时由同住家人协助，并送往附近宠物医院。",
                            acceptHomeVisit = acceptedHomeVisit,
                            acceptFollowUp = acceptedFollowUp
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = acceptedHomeVisit && acceptedFollowUp
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AgreementRow(
    checked: Boolean,
    text: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            color = SymTextSecondary,
            fontSize = 12.sp
        )
        if (checked) {
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = SymPrimary,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

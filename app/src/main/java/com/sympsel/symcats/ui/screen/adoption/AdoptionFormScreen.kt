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
import com.sympsel.symcats.ui.theme.SymError
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary
import com.sympsel.symcats.validation.validateAdoptionForm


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
    var occupation by rememberSaveable { mutableStateOf("") }
    var familyAgreed by rememberSaveable { mutableStateOf(false) }
    var hasPetExperience by rememberSaveable { mutableStateOf(false) }
    var currentPetDescription by rememberSaveable { mutableStateOf("") }
    var emergencyPlan by rememberSaveable { mutableStateOf("") }
    var validationMessage by rememberSaveable {
        mutableStateOf<String?>(null)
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
                onValueChange = {
                    contactPhone = it
                    validationMessage = null
                },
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
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = occupation,
                onValueChange = { occupation = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .trackKeyboardInputBounds(),
                label = { Text("职业（选填）") },
                singleLine = true,
                shape = RoundedCornerShape(7.dp),
                keyboardOptions = KeyboardOptions(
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

            Spacer(modifier = Modifier.height(12.dp))
            AgreementRow(
                checked = familyAgreed,
                text = "家庭成员均同意领养",
                onCheckedChange = {
                    familyAgreed = it
                    validationMessage = null
                }
            )
            AgreementRow(
                checked = hasPetExperience,
                text = "我有养宠经验",
                onCheckedChange = { hasPetExperience = it }
            )
            if (hasPetExperience) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = currentPetDescription,
                    onValueChange = { currentPetDescription = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .trackKeyboardInputBounds(),
                    label = { Text("现有宠物情况") },
                    placeholder = { Text("例如：目前有一只 2 岁的猫") },
                    minLines = 2,
                    shape = RoundedCornerShape(7.dp),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next
                    )
                )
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
                onValueChange = {
                    carePlan = it
                    validationMessage = null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 112.dp)
                    .trackKeyboardInputBounds(),
                shape = RoundedCornerShape(7.dp),
                minLines = 4
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "紧急情况预案",
                color = SymInk,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(7.dp))
            OutlinedTextField(
                value = emergencyPlan,
                onValueChange = {
                    emergencyPlan = it
                    validationMessage = null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 92.dp)
                    .trackKeyboardInputBounds(),
                placeholder = {
                    Text("说明出差、疾病或突发情况下由谁协助照护")
                },
                minLines = 3,
                shape = RoundedCornerShape(7.dp),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Done
                )
            )

            validationMessage?.let { message ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = message,
                    color = SymError,
                    fontSize = 11.sp
                )
            }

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
                    val phone = contactPhone.trim()
                    validationMessage = validateAdoptionForm(
                        contactPhone = phone,
                        familyAgreed = familyAgreed,
                        dailyCarePlan = carePlan,
                        emergencyPlan = emergencyPlan
                    )
                    if (validationMessage == null) {
                        onSubmit(
                            CreateAdoptionApplicationRequest(
                                petId = pet.id,
                                contactPhone = phone,
                                occupation = occupation.trim().takeIf {
                                    it.isNotEmpty()
                                },
                                housingType = when (housingIndex) {
                                    0 -> HousingType.OWNED
                                    1 -> HousingType.RENTED
                                    else -> HousingType.OTHER
                                },
                                familyAgreed = familyAgreed,
                                hasPetExperience = hasPetExperience,
                                currentPetDescription =
                                    currentPetDescription.trim().takeIf {
                                        hasPetExperience && it.isNotEmpty()
                                    },
                                dailyCarePlan = carePlan.trim(),
                                emergencyPlan = emergencyPlan.trim(),
                                acceptHomeVisit = acceptedHomeVisit,
                                acceptFollowUp = acceptedFollowUp
                            )
                        )
                    }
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

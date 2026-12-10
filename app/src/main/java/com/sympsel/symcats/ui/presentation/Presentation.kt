package com.sympsel.symcats.ui.presentation

import com.sympsel.symcats.model.AdoptionApplication
import com.sympsel.symcats.model.Pet
import com.sympsel.symcats.model.PetBrief
import com.sympsel.symcats.model.enums.AdoptionStatus
import com.sympsel.symcats.model.enums.PetGender
import com.sympsel.symcats.model.enums.PetHealthStatus
import com.sympsel.symcats.model.enums.PetPublishStatus
import com.sympsel.symcats.ui.component.PetPalette
import com.sympsel.symcats.ui.component.PetSpecies

val Pet.displayBreed: String
    get() = breed?.takeIf { it.isNotBlank() } ?: category.name

val Pet.displayAge: String
    get() = when {
        ageMonths <= 0 -> "月龄未知"
        ageMonths < 12 -> "$ageMonths 个月"
        ageMonths % 12 == 0 -> "${ageMonths / 12} 岁"
        else -> "${ageMonths / 12} 岁 ${ageMonths % 12} 个月"
    }

val Pet.displayGender: String
    get() = gender.label

val Pet.displayHealth: String
    get() = healthStatus.label

val Pet.displayWeight: String
    get() = weightKg?.let { "$it kg" } ?: "未记录"

val Pet.displayColor: String
    get() = color?.takeIf { it.isNotBlank() } ?: "未记录"

val Pet.displayDescription: String
    get() = description?.takeIf { it.isNotBlank() } ?: "这只伙伴还没有补充介绍。"

val Pet.displayRequirements: String
    get() = adoptionRequirements?.takeIf { it.isNotBlank() } ?: "请与平台联系确认领养要求。"

val Pet.displayTags: List<String>
    get() = buildList {
        add(healthStatus.label)
        if (vaccinated) add("已免疫")
        if (sterilized) add("已绝育")
        if (isEmpty()) add(category.name)
    }

val Pet.species: PetSpecies
    get() {
        val text = "${category.name} ${breed.orEmpty()}"
        return when {
            text.contains("兔") -> PetSpecies.RABBIT
            text.contains("狗") || text.contains("犬") || text.contains("柯基") ->
                PetSpecies.DOG
            else -> PetSpecies.CAT
        }
    }

val Pet.palette: PetPalette
    get() = when (species) {
        PetSpecies.CAT -> PetPalette.GOLD
        PetSpecies.DOG -> PetPalette.ORANGE
        PetSpecies.RABBIT -> PetPalette.ROSE
    }

val PetBrief.species: PetSpecies
    get() = petSpeciesFromName(name)

val PetBrief.palette: PetPalette
    get() = when (species) {
        PetSpecies.CAT -> PetPalette.GOLD
        PetSpecies.DOG -> PetPalette.ORANGE
        PetSpecies.RABBIT -> PetPalette.ROSE
    }

/**
 * 展示收养信息
 */
val AdoptionApplication.displayNote: String
    get() = reviewRemark?.takeIf { it.isNotBlank() } ?: when (status) {
        AdoptionStatus.PENDING -> "资料已提交，平台正在核验居住与家庭成员信息。"
        AdoptionStatus.APPROVED -> "审核已通过，请保持联系方式畅通，等待平台安排交接。"
        AdoptionStatus.REJECTED -> "申请未通过，请根据审核备注调整后重新选择。"
        AdoptionStatus.CANCELLED -> "申请已取消，可重新选择其他宠物。"
        AdoptionStatus.EXPIRED -> "申请已失效，请查看其他待领养宠物。"
    }

val AdoptionApplication.displayProgress: Int
    get() = when (status) {
        AdoptionStatus.PENDING -> 2
        AdoptionStatus.APPROVED -> 4
        AdoptionStatus.REJECTED,
        AdoptionStatus.CANCELLED,
        AdoptionStatus.EXPIRED -> 1
    }

val AdoptionApplication.applicationNumber: String
    get() = "AP${id.takeLast(10)}"

fun String?.displayDate(): String =
    this?.takeIf { it.isNotBlank() }?.take(10).orEmpty()

fun String?.displayDateTime(): String =
    this?.takeIf { it.isNotBlank() }?.take(16).orEmpty()

fun String?.displayTime(): String =
    this?.takeIf { it.contains(' ') }
        ?.substringAfter(' ')
        ?.take(5)
        ?: "刚刚"

fun petSpeciesFromName(name: String): PetSpecies {
    return when {
        name.contains("兔") -> PetSpecies.RABBIT
        name.contains("狗") || name.contains("犬") || name.contains("柯基") ->
            PetSpecies.DOG
        else -> PetSpecies.CAT
    }
}

fun PetGender.displayLabel(): String = label

fun PetHealthStatus.displayLabel(): String = label

fun PetPublishStatus.displayLabel(): String = label

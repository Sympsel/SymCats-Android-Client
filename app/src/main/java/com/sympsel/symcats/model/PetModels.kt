package com.sympsel.symcats.model

import com.sympsel.symcats.model.enums.PetGender
import com.sympsel.symcats.model.enums.PetHealthStatus
import com.sympsel.symcats.model.enums.PetPublishStatus

data class PetCategoryBrief(
    val id: String,
    val name: String
)

data class PetCategory(
    val id: String,
    val name: String,
    val description: String? = null,
    val iconUrl: String? = null,
    val sortOrder: Int = 0,
    val enabled: Boolean = true,
    val petCount: Int = 0,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class PetCategoryRequest(
    val name: String,
    val description: String? = null,
    val iconUrl: String? = null,
    val sortOrder: Int = 0,
    val enabled: Boolean = true
)

data class Pet(
    val id: String,
    val name: String,
    val category: PetCategoryBrief,
    val breed: String? = null,
    val gender: PetGender = PetGender.UNKNOWN,
    val ageMonths: Int = 0,
    val weightKg: Double? = null,
    val color: String? = null,
    val healthStatus: PetHealthStatus = PetHealthStatus.HEALTHY,
    val vaccinated: Boolean = false,
    val sterilized: Boolean = false,
    val description: String? = null,
    val adoptionRequirements: String? = null,
    val coverUrl: String? = null,
    val imageUrls: List<String> = emptyList(),
    val status: PetPublishStatus = PetPublishStatus.DRAFT,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class CreatePetRequest(
    val name: String,
    val categoryId: String,
    val breed: String? = null,
    val gender: PetGender,
    val ageMonths: Int,
    val weightKg: Double? = null,
    val color: String? = null,
    val healthStatus: PetHealthStatus,
    val vaccinated: Boolean = false,
    val sterilized: Boolean = false,
    val description: String? = null,
    val adoptionRequirements: String? = null,
    val coverUrl: String? = null,
    val imageUrls: List<String> = emptyList(),
    val status: PetPublishStatus = PetPublishStatus.DRAFT
)

data class UpdatePetRequest(
    val name: String,
    val categoryId: String,
    val breed: String? = null,
    val gender: PetGender,
    val ageMonths: Int,
    val weightKg: Double? = null,
    val color: String? = null,
    val healthStatus: PetHealthStatus,
    val vaccinated: Boolean = false,
    val sterilized: Boolean = false,
    val description: String? = null,
    val adoptionRequirements: String? = null,
    val coverUrl: String? = null,
    val imageUrls: List<String> = emptyList()
)

data class PetStatusUpdateRequest(
    val status: PetPublishStatus
)

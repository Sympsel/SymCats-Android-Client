package com.sympsel.symcats.model

import com.sympsel.symcats.model.enums.PetGender
import com.sympsel.symcats.model.enums.PetHealthStatus
import com.sympsel.symcats.model.enums.PetPublishStatus

/**
 * 宠物响应中使用的分类摘要。
 */
data class PetCategoryBrief(
    val id: String,
    val name: String
)

/**
 * 宠物分类详情及分类下宠物数量。
 */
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

/**
 * 创建或更新宠物分类的请求。
 */
data class PetCategoryRequest(
    val name: String,
    val description: String? = null,
    val iconUrl: String? = null,
    val sortOrder: Int = 0,
    val enabled: Boolean = true
)

/**
 * 宠物详情。
 */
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

/**
 * 创建宠物的请求。
 */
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

/**
 * 更新宠物基础资料的请求。
 */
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

/**
 * 切换宠物发布状态的请求。
 */
data class PetStatusUpdateRequest(
    val status: PetPublishStatus
)

package com.sympsel.symcats.model

import com.sympsel.symcats.model.enums.AdoptionStatus
import com.sympsel.symcats.model.enums.HousingType

/**
 * 领养申请详情及处理结果。
 */
data class AdoptionApplication(
    val id: String,
    val pet: PetBrief,
    val applicant: UserBrief,
    val contactPhone: String,
    val occupation: String? = null,
    val housingType: HousingType,
    val familyAgreed: Boolean,
    val hasPetExperience: Boolean,
    val currentPetDescription: String? = null,
    val dailyCarePlan: String,
    val emergencyPlan: String,
    val acceptHomeVisit: Boolean,
    val acceptFollowUp: Boolean,
    val status: AdoptionStatus,
    val reviewRemark: String? = null,
    val reviewer: UserBrief? = null,
    val reviewedAt: String? = null,
    val createdAt: String,
    val updatedAt: String
)

/**
 * 提交领养申请的请求。
 */
data class CreateAdoptionApplicationRequest(
    val petId: String,
    val contactPhone: String,
    val occupation: String? = null,
    val housingType: HousingType,
    val familyAgreed: Boolean,
    val hasPetExperience: Boolean,
    val currentPetDescription: String? = null,
    val dailyCarePlan: String,
    val emergencyPlan: String,
    val acceptHomeVisit: Boolean,
    val acceptFollowUp: Boolean
)

/**
 * 管理员审核领养申请的请求。
 */
data class ReviewAdoptionApplicationRequest(
    val status: AdoptionStatus,
    val reviewRemark: String? = null
)

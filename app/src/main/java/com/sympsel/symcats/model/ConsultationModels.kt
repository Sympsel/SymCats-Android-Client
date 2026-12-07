package com.sympsel.symcats.model

import com.sympsel.symcats.model.enums.ConsultCategory
import com.sympsel.symcats.model.enums.ConsultStatus
import com.sympsel.symcats.model.enums.ConsultVisibility

data class ConsultationReply(
    val id: String,
    val content: String,
    val sender: UserBrief,
    val createdAt: String
)

data class Consultation(
    val id: String,
    val category: ConsultCategory,
    val subject: String,
    val content: String,
    val visibility: ConsultVisibility,
    val status: ConsultStatus,
    val user: UserBrief,
    val replyCount: Int = 0,
    val replies: List<ConsultationReply> = emptyList(),
    val lastReplyAt: String? = null,
    val createdAt: String,
    val updatedAt: String
)

data class CreateConsultationRequest(
    val category: ConsultCategory,
    val subject: String,
    val content: String,
    val visibility: ConsultVisibility = ConsultVisibility.PUBLIC
)

data class CreateConsultationReplyRequest(
    val content: String
)

data class ConsultationStatusUpdateRequest(
    val status: ConsultStatus
)

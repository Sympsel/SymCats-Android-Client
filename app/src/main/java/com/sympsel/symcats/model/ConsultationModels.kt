package com.sympsel.symcats.model

import com.sympsel.symcats.model.enums.ConsultCategory
import com.sympsel.symcats.model.enums.ConsultStatus
import com.sympsel.symcats.model.enums.ConsultVisibility

/**
 * 咨询回复及发送者摘要。
 */
data class ConsultationReply(
    val id: String,
    val content: String,
    val sender: UserBrief,
    val createdAt: String
)

/**
 * 咨询主题、状态和回复列表。
 */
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

/**
 * 创建咨询的请求。
 */
data class CreateConsultationRequest(
    val category: ConsultCategory,
    val subject: String,
    val content: String,
    val visibility: ConsultVisibility = ConsultVisibility.PUBLIC
)

/**
 * 追加咨询回复的请求。
 */
data class CreateConsultationReplyRequest(
    val content: String
)

/**
 * 修改咨询状态的请求。
 */
data class ConsultationStatusUpdateRequest(
    val status: ConsultStatus
)

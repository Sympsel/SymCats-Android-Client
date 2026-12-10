package com.sympsel.symcats.model

import com.sympsel.symcats.model.enums.AnnouncementStatus

/**
 * 公告详情。
 */
data class Announcement(
    val id: String,
    val title: String,
    val summary: String? = null,
    val content: String,
    val coverUrl: String? = null,
    val pinned: Boolean = false,
    val status: AnnouncementStatus,
    val publishedAt: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

/**
 * 创建公告的请求。
 */
data class CreateAnnouncementRequest(
    val title: String,
    val summary: String? = null,
    val content: String,
    val coverUrl: String? = null,
    val pinned: Boolean = false,
    val status: AnnouncementStatus = AnnouncementStatus.DRAFT
)

/**
 * 更新公告内容的请求。
 */
data class UpdateAnnouncementRequest(
    val title: String,
    val summary: String? = null,
    val content: String,
    val coverUrl: String? = null,
    val pinned: Boolean = false
)

/**
 * 切换公告发布状态的请求。
 */
data class AnnouncementStatusUpdateRequest(
    val status: AnnouncementStatus
)

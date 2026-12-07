package com.sympsel.symcats.model

import com.sympsel.symcats.model.enums.AnnouncementStatus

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

data class CreateAnnouncementRequest(
    val title: String,
    val summary: String? = null,
    val content: String,
    val coverUrl: String? = null,
    val pinned: Boolean = false,
    val status: AnnouncementStatus = AnnouncementStatus.DRAFT
)

data class UpdateAnnouncementRequest(
    val title: String,
    val summary: String? = null,
    val content: String,
    val coverUrl: String? = null,
    val pinned: Boolean = false
)

data class AnnouncementStatusUpdateRequest(
    val status: AnnouncementStatus
)

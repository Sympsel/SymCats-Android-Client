package com.sympsel.symcats.model

/**
 * 管理员仪表盘核心运营指标。
 */
data class AdminDashboardSummary(
    val availablePetCount: Long = 0,
    val adoptedPetCount: Long = 0,
    val pendingApplicationCount: Long = 0,
    val pendingConsultationCount: Long = 0,
    val activeUserCount: Long = 0
)

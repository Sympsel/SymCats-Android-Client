package com.sympsel.symcats.model

data class AdminDashboardSummary(
    val availablePetCount: Long = 0,
    val adoptedPetCount: Long = 0,
    val pendingApplicationCount: Long = 0,
    val pendingConsultationCount: Long = 0,
    val activeUserCount: Long = 0
)

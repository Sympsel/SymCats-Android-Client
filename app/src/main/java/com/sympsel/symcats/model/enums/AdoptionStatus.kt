package com.sympsel.symcats.model.enums

enum class AdoptionStatus(
    override val dbValue: String,
    override val label: String
) : DbEnum {
    PENDING("PENDING", "待审核"),
    APPROVED("APPROVED", "已通过"),
    REJECTED("REJECTED", "已拒绝"),
    CANCELLED("CANCELLED", "已取消"),
    EXPIRED("EXPIRED", "已失效")
}

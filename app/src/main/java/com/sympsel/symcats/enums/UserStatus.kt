package com.sympsel.symcats.enums

enum class UserStatus(
    override val dbValue: String,
    override val label: String
) : DbEnum {
    ACTIVE("ACTIVE", "正常"),
    DISABLED("DISABLED", "已禁用")
}

package com.sympsel.symcats.model.enums

/**
 * 用户账号可用状态。
 */
enum class UserStatus(
    override val dbValue: String,
    override val label: String
) : DbEnum {
    ACTIVE("ACTIVE", "正常"),
    DISABLED("DISABLED", "已禁用")
}

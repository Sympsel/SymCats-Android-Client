package com.sympsel.symcats.model.enums

/**
 * 应用访问角色。
 */
enum class UserRole(
    override val dbValue: String,
    override val label: String
) : DbEnum {
    USER("USER", "普通用户"),
    ADMIN("ADMIN", "管理员")
}

package com.sympsel.symcats.model.enums

/**
 * 用户可展示和编辑的性别分类。
 */
enum class UserGender(
    override val dbValue: String,
    override val label: String
) : DbEnum {
    MALE("MALE", "男"),
    FEMALE("FEMALE", "女"),
    UNKNOWN("UNKNOWN", "未设置")
}

package com.sympsel.symcats.model.enums

enum class UserGender(
    override val dbValue: String,
    override val label: String
) : DbEnum {
    MALE("MALE", "男"),
    FEMALE("FEMALE", "女"),
    UNKNOWN("UNKNOWN", "未设置")
}

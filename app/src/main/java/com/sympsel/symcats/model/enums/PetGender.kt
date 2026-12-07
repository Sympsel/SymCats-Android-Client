package com.sympsel.symcats.model.enums

enum class PetGender(
    override val dbValue: String,
    override val label: String
) : DbEnum {
    MALE("MALE", "雄性"),
    FEMALE("FEMALE", "雌性"),
    UNKNOWN("UNKNOWN", "未知")
}

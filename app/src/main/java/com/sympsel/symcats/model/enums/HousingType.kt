package com.sympsel.symcats.model.enums

enum class HousingType(
    override val dbValue: String,
    override val label: String
) : DbEnum {
    OWNED("OWNED", "自有住房"),
    RENTED("RENTED", "租赁住房"),
    OTHER("OTHER", "其他")
}

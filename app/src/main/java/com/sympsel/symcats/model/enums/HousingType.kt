package com.sympsel.symcats.model.enums

/**
 * 领养申请人的住房所有权类型。
 */
enum class HousingType(
    override val dbValue: String,
    override val label: String
) : DbEnum {
    OWNED("OWNED", "自有住房"),
    RENTED("RENTED", "租赁住房"),
    OTHER("OTHER", "其他")
}

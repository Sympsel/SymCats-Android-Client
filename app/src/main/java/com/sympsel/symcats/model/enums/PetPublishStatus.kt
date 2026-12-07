package com.sympsel.symcats.model.enums

enum class PetPublishStatus(
    override val dbValue: String,
    override val label: String
) : DbEnum {
    DRAFT("DRAFT", "草稿"),
    AVAILABLE("AVAILABLE", "待领养"),
    ADOPTED("ADOPTED", "已领养"),
    OFFLINE("OFFLINE", "已下线")
}

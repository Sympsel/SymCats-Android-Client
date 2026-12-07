package com.sympsel.symcats.model.enums

enum class AnnouncementStatus(
    override val dbValue: String,
    override val label: String
) : DbEnum {
    DRAFT("DRAFT", "草稿"),
    PUBLISHED("PUBLISHED", "已发布"),
    OFFLINE("OFFLINE", "已下线")
}

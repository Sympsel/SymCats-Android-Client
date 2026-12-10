package com.sympsel.symcats.model.enums

/**
 * 咨询内容是否允许公开浏览。
 */
enum class ConsultVisibility(
    override val dbValue: String,
    override val label: String
) : DbEnum {
    PUBLIC("PUBLIC", "公开"),
    PRIVATE("PRIVATE", "私密")
}

package com.sympsel.symcats.model.enums

enum class ConsultVisibility(
    override val dbValue: String,
    override val label: String
) : DbEnum {
    PUBLIC("PUBLIC", "公开"),
    PRIVATE("PRIVATE", "私密")
}

package com.sympsel.symcats.model.enums

enum class PetHealthStatus(
    override val dbValue: String,
    override val label: String
) : DbEnum {
    HEALTHY("HEALTHY", "健康"),
    OBSERVATION("OBSERVATION", "观察中"),
    TREATMENT("TREATMENT", "治疗中")
}

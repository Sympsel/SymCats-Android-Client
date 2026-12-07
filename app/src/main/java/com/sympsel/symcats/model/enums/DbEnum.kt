package com.sympsel.symcats.model.enums

interface DbEnum {
    val dbValue: String
    val label: String
}

inline fun <reified T> enumFromDbValue(value: String?): T?
        where T : Enum<T>, T : DbEnum {
    if (value.isNullOrBlank()) return null
    return enumValues<T>().firstOrNull { it.dbValue == value }
}

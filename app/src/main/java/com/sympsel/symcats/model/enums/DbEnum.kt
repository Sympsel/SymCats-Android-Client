package com.sympsel.symcats.model.enums

/**
 * 可同时映射数据库值和中文展示文本的枚举协议。
 */
interface DbEnum {
    val dbValue: String
    val label: String
}

/**
 * 按稳定数据库值反查枚举项。
 */
inline fun <reified T> enumFromDbValue(value: String?): T?
        where T : Enum<T>, T : DbEnum {
    if (value.isNullOrBlank()) return null
    return enumValues<T>().firstOrNull { it.dbValue == value }
}

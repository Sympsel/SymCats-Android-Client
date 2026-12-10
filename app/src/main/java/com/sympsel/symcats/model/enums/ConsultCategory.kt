package com.sympsel.symcats.model.enums

/**
 * 在线咨询主题分类。
 */
enum class ConsultCategory(
    override val dbValue: String,
    override val label: String
) : DbEnum {
    ADOPTION("ADOPTION", "领养咨询"),
    PET_CARE("PET_CARE", "宠物养护"),
    ACCOUNT("ACCOUNT", "账号问题"),
    OTHER("OTHER", "其他")
}

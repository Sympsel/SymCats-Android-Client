package com.sympsel.symcats.model.enums

/**
 * 上传文件的业务使用场景。
 */
enum class FilePurpose(
    override val dbValue: String,
    override val label: String
) : DbEnum {
    AVATAR("AVATAR", "头像"),
    PET("PET", "宠物"),
    ANNOUNCEMENT("ANNOUNCEMENT", "公告"),
    CONSULTATION("CONSULTATION", "咨询"),
    OTHER("OTHER", "其他")
}

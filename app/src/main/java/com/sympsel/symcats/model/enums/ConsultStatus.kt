package com.sympsel.symcats.model.enums

/**
 * 在线咨询处理状态。
 */
enum class ConsultStatus(
    override val dbValue: String,
    override val label: String
) : DbEnum {
    PENDING("PENDING", "待回复"),
    ANSWERED("ANSWERED", "已回复"),
    CLOSED("CLOSED", "已关闭")
}

package com.sympsel.symcats.validation

/**
 * 领养申请表单校验
 */
fun validateAdoptionForm(
    contactPhone: String,
    familyAgreed: Boolean,
    dailyCarePlan: String,
    emergencyPlan: String
): String? = when {
    !contactPhone.matches(Regex("^1[3-9]\\d{9}$")) ->
        "请输入正确的 11 位手机号"
    !familyAgreed -> "请确认家庭成员同意领养"
    dailyCarePlan.isBlank() -> "请填写日常照护计划"
    emergencyPlan.isBlank() -> "请填写紧急情况预案"
    else -> null
}

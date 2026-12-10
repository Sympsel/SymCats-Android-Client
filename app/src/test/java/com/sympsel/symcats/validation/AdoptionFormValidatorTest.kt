package com.sympsel.symcats.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AdoptionFormValidatorTest {
    @Test
    fun validFormPasses() {
        assertNull(
            validateAdoptionForm(
                contactPhone = "13800138000",
                familyAgreed = true,
                dailyCarePlan = "每日喂食和互动",
                emergencyPlan = "联系家人并送医"
            )
        )
    }

    @Test
    fun invalidPhoneIsRejected() {
        assertEquals(
            "请输入正确的 11 位手机号",
            validateAdoptionForm(
                contactPhone = "123",
                familyAgreed = true,
                dailyCarePlan = "每日喂食和互动",
                emergencyPlan = "联系家人并送医"
            )
        )
    }

    @Test
    fun missingAgreementAndPlansAreRejected() {
        assertEquals(
            "请确认家庭成员同意领养",
            validateAdoptionForm(
                "13800138000",
                false,
                "",
                ""
            )
        )
        assertEquals(
            "请填写日常照护计划",
            validateAdoptionForm("13800138000", true, "", "")
        )
        assertEquals(
            "请填写紧急情况预案",
            validateAdoptionForm("13800138000", true, "日常照护", "")
        )
    }
}

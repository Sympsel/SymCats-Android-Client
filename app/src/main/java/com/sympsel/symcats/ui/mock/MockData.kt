package com.sympsel.symcats.ui.mock

import com.sympsel.symcats.ui.component.PetPalette
import com.sympsel.symcats.ui.component.PetSpecies
import com.sympsel.symcats.model.enums.AdoptionStatus
import com.sympsel.symcats.model.enums.PetPublishStatus

data class MockPet(
    val id: String,
    val name: String,
    val category: String,
    val breed: String,
    val ageText: String,
    val genderText: String,
    val healthText: String,
    val weightText: String,
    val colorText: String,
    val description: String,
    val requirements: String,
    val tags: List<String>,
    val status: PetPublishStatus,
    val species: PetSpecies,
    val palette: PetPalette
)

data class MockApplication(
    val id: String,
    val petName: String,
    val applicationNo: String,
    val status: AdoptionStatus,
    val submittedAt: String,
    val note: String,
    val species: PetSpecies,
    val palette: PetPalette,
    val progress: Int
)

data class MockAnnouncement(
    val id: String,
    val title: String,
    val date: String,
    val category: String,
    val summary: String,
    val pinned: Boolean = false
)

data class MockConsultationMessage(
    val id: String,
    val sender: String,
    val content: String,
    val time: String,
    val isAdmin: Boolean
)

data class MockReview(
    val id: String,
    val applicantName: String,
    val applicantAccount: String,
    val petName: String,
    val applicationNo: String,
    val submittedAt: String,
    val housing: String,
    val familyAgreement: String,
    val experience: String,
    val carePlan: String,
    val emergencyPlan: String
)

object MockData {
    val pets = listOf(
        MockPet(
            id = "pet-tuanzi",
            name = "团子",
            category = "猫咪",
            breed = "中华田园猫",
            ageText = "10 个月",
            genderText = "雌性",
            healthText = "健康",
            weightText = "3.6 kg",
            colorText = "橘白",
            description = "亲人、活泼，已经适应室内生活。喜欢晒太阳，也愿意主动靠近人。",
            requirements = "有稳定住所，全家同意领养；接受首次家访和后续线上回访，不散养、不弃养。",
            tags = listOf("亲人", "已免疫", "适合家庭"),
            status = PetPublishStatus.AVAILABLE,
            species = PetSpecies.CAT,
            palette = PetPalette.GOLD
        ),
        MockPet(
            id = "pet-doubao",
            name = "豆包",
            category = "狗狗",
            breed = "柯基",
            ageText = "2 岁",
            genderText = "雄性",
            healthText = "健康",
            weightText = "10.2 kg",
            colorText = "黄白",
            description = "性格热情，喜欢散步和玩球，对陌生人也很友好。",
            requirements = "每天至少两次户外活动，有稳定时间陪伴，不接受长期笼养。",
            tags = listOf("活泼", "会握手", "亲人"),
            status = PetPublishStatus.AVAILABLE,
            species = PetSpecies.DOG,
            palette = PetPalette.ORANGE
        ),
        MockPet(
            id = "pet-naixi",
            name = "奶昔",
            category = "猫咪",
            breed = "布偶猫",
            ageText = "8 个月",
            genderText = "雌性",
            healthText = "观察中",
            weightText = "2.8 kg",
            colorText = "海双",
            description = "安静慢热，熟悉环境后会主动撒娇，适合有耐心的领养人。",
            requirements = "环境安静，有独立生活空间；需继续跟进皮肤观察情况。",
            tags = listOf("安静", "慢热", "室内猫"),
            status = PetPublishStatus.AVAILABLE,
            species = PetSpecies.CAT,
            palette = PetPalette.BLUE
        ),
        MockPet(
            id = "pet-xueqiu",
            name = "雪球",
            category = "其他",
            breed = "垂耳兔",
            ageText = "1 岁",
            genderText = "雄性",
            healthText = "健康",
            weightText = "1.9 kg",
            colorText = "奶油白",
            description = "安静亲人，饮食规律，喜欢在固定区域活动。",
            requirements = "需要安全围栏和每日新鲜牧草，不接受散放于无人看管区域。",
            tags = listOf("安静", "亲人", "规律"),
            status = PetPublishStatus.AVAILABLE,
            species = PetSpecies.RABBIT,
            palette = PetPalette.ROSE
        )
    )

    val applications = listOf(
        MockApplication(
            id = "application-1",
            petName = "豆包",
            applicationNo = "AP20261205001",
            status = AdoptionStatus.PENDING,
            submittedAt = "2026-12-05 10:30",
            note = "资料已提交，平台正在核验居住与家庭成员信息。",
            species = PetSpecies.DOG,
            palette = PetPalette.ORANGE,
            progress = 2
        ),
        MockApplication(
            id = "application-2",
            petName = "米粒",
            applicationNo = "AP20261128008",
            status = AdoptionStatus.APPROVED,
            submittedAt = "2026-11-28 14:20",
            note = "审核已通过，请保持联系方式畅通，等待平台安排交接。",
            species = PetSpecies.CAT,
            palette = PetPalette.GOLD,
            progress = 3
        ),
        MockApplication(
            id = "application-3",
            petName = "雪球",
            applicationNo = "AP20261119003",
            status = AdoptionStatus.CANCELLED,
            submittedAt = "2026-11-19 09:10",
            note = "申请已由本人取消，可重新选择其他宠物。",
            species = PetSpecies.RABBIT,
            palette = PetPalette.ROSE,
            progress = 1
        )
    )

    val announcements = listOf(
        MockAnnouncement(
            id = "notice-1",
            title = "冬季宠物照护提示",
            date = "2026-12-05",
            category = "置顶公告",
            summary = "降温期间请留意宠物保暖、饮水和室内通风。",
            pinned = true
        ),
        MockAnnouncement(
            id = "notice-2",
            title = "周末线下领养见面会报名",
            date = "2026-12-05",
            category = "平台活动",
            summary = "本周六 14:00 在市民中心举办，可提前预约。"
        ),
        MockAnnouncement(
            id = "notice-3",
            title = "领养申请材料填写指南",
            date = "2026-12-02",
            category = "领养须知",
            summary = "居住情况、家庭成员意见和照护计划需要真实填写。"
        ),
        MockAnnouncement(
            id = "notice-4",
            title = "关于近期回访安排的说明",
            date = "2026-11-28",
            category = "公告",
            summary = "回访将通过电话和线上视频进行，请提前确认时间。"
        )
    )

    val consultationMessages = listOf(
        MockConsultationMessage(
            id = "message-1",
            sender = "平台管理员",
            content = "建议先准备猫砂盆、猫粮、饮水碗和航空箱。刚到家的前三天尽量保持环境安静。",
            time = "11:00",
            isAdmin = true
        ),
        MockConsultationMessage(
            id = "message-2",
            sender = "我",
            content = "猫砂盆放阳台还是卫生间更合适？家里白天没有人。",
            time = "11:06",
            isAdmin = false
        ),
        MockConsultationMessage(
            id = "message-3",
            sender = "平台管理员",
            content = "优先选择安静、通风、远离食盆的位置。卫生间潮湿时要保持干燥，并留出固定动线。",
            time = "11:10",
            isAdmin = true
        )
    )

    val pendingReview = MockReview(
        id = "review-1",
        applicantName = "林晓",
        applicantAccount = "lindaxiao",
        petName = "团子",
        applicationNo = "AP20261206001",
        submittedAt = "今天 10:30",
        housing = "稳定租房",
        familyAgreement = "全家同意",
        experience = "有经验",
        carePlan = "工作日早晚喂食和互动，周末清洁环境。出差时由同住家人照护，并已确认附近宠物医院。",
        emergencyPlan = "出现异常时先联系平台，再由同住家人送往附近宠物医院。"
    )

    const val profileName = "小爱同学"
    const val profileAccount = "petlover"
    const val availablePetCount = 18
    const val adoptedPetCount = 42
    const val pendingApplicationCount = 6
    const val pendingConsultationCount = 3
    const val activeUserCount = 126
}

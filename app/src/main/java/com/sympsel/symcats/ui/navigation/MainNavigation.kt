package com.sympsel.symcats.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.sympsel.symcats.model.enums.AdoptionStatus
import com.sympsel.symcats.model.enums.ConsultStatus
import com.sympsel.symcats.model.enums.FilePurpose
import com.sympsel.symcats.model.enums.UserRole
import com.sympsel.symcats.ui.screen.admin.AdminAnnouncementManagementScreen
import com.sympsel.symcats.ui.screen.admin.AdminCategoryManagementScreen
import com.sympsel.symcats.ui.screen.admin.AdminConsultationManagementScreen
import com.sympsel.symcats.ui.screen.admin.AdminDashboardScreen
import com.sympsel.symcats.ui.screen.admin.AdminPetManagementScreen
import com.sympsel.symcats.ui.screen.admin.AdminReviewListScreen
import com.sympsel.symcats.ui.screen.admin.AdminUserManagementScreen
import com.sympsel.symcats.ui.screen.admin.ReviewDetailScreen
import com.sympsel.symcats.ui.screen.adoption.AdoptionFormScreen
import com.sympsel.symcats.ui.screen.adoption.ApplicationDetailScreen
import com.sympsel.symcats.ui.screen.adoption.ApplicationsScreen
import com.sympsel.symcats.ui.screen.announcement.AnnouncementDetailScreen
import com.sympsel.symcats.ui.screen.announcement.AnnouncementsScreen
import com.sympsel.symcats.ui.screen.consultation.ConsultationScreen
import com.sympsel.symcats.ui.screen.consultation.CreateConsultationScreen
import com.sympsel.symcats.ui.screen.consultation.PublicConsultationListScreen
import com.sympsel.symcats.ui.screen.home.HomeScreen
import com.sympsel.symcats.ui.screen.pet.PetDetailScreen
import com.sympsel.symcats.ui.screen.pet.PetListScreen
import com.sympsel.symcats.ui.screen.profile.AccountSecurityScreen
import com.sympsel.symcats.ui.screen.profile.ConsultationListScreen
import com.sympsel.symcats.ui.screen.profile.EditProfileScreen
import com.sympsel.symcats.ui.screen.profile.NotificationSettingsScreen
import com.sympsel.symcats.ui.screen.profile.ProfileScreen
import com.sympsel.symcats.ui.theme.GlobalBackgroundColor
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary
import com.sympsel.symcats.viewmodel.MainViewModel

/**
 * 应用导航栏标签
 */
private enum class MainTab(
    val title: String,
    val icon: ImageVector
) {
    HOME("首页", Icons.Default.Home),
    PETS("宠物", Icons.Default.Favorite),
    APPLICATIONS("申请", Icons.AutoMirrored.Filled.List),
    ANNOUNCEMENTS("公告", Icons.Default.Notifications),
    PROFILE("我的", Icons.Default.Person)
}

/**
 * 二级页面枚举，伪注册表
 */
private enum class OverlayScreen {
    PET_DETAIL,
    ANNOUNCEMENT_DETAIL,
    ADOPTION_FORM,
    APPLICATION_DETAIL,
    CONSULTATION_LIST,
    CONSULTATION_CREATE,
    CONSULTATION,
    PUBLIC_CONSULTATION_LIST,
    PUBLIC_CONSULTATION_DETAIL,
    ADMIN_DASHBOARD,
    ADMIN_REVIEW_LIST,
    ADMIN_PET_MANAGEMENT,
    ADMIN_ANNOUNCEMENT_MANAGEMENT,
    ADMIN_CATEGORY_MANAGEMENT,
    ADMIN_CONSULTATION_MANAGEMENT,
    ADMIN_CONSULTATION_DETAIL,
    ADMIN_USER_MANAGEMENT,
    REVIEW_DETAIL,
    PROFILE_EDIT,
    ACCOUNT_SECURITY,
    NOTIFICATION_SETTINGS
}

/**
 * 应用主界面路由容器。
 *
 * 使用底部标签切换一级页面，并使用可保存的 overlay 状态承载详情和管理页面，
 * 从而在 Compose 中保持轻量、可恢复的单 Activity 导航。
 */
@Composable
fun MainScreenWithBottomNav(
    viewModel: MainViewModel,
    onLoggedOut: () -> Unit,
    onLoginRequired: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTabName by rememberSaveable {
        mutableStateOf(MainTab.HOME.name)
    }
    // 上级页面名称
    var overlayName by rememberSaveable {
        mutableStateOf<String?>(null)
    }
    var selectedPetId by rememberSaveable {
        mutableStateOf<String?>(null)
    }
    var selectedApplicationId by rememberSaveable {
        mutableStateOf<String?>(null)
    }
    var selectedAnnouncementId by rememberSaveable {
        mutableStateOf<String?>(null)
    }
    var selectedConsultationId by rememberSaveable {
        mutableStateOf<String?>(null)
    }
    var consultationCreateBackTarget by rememberSaveable {
        mutableStateOf<String?>(null)
    }
    var selectedPublicConsultationId by rememberSaveable {
        mutableStateOf<String?>(null)
    }
    var autoFocusPetSearch by rememberSaveable {
        mutableStateOf(false)
    }

    val selectedTab = MainTab.valueOf(selectedTabName)
    // 上级页面
    val overlay = overlayName?.let(OverlayScreen::valueOf)
    val selectedPet = uiState.pets.firstOrNull { it.id == selectedPetId }
        ?: uiState.pets.firstOrNull()
    // 加载申请
    val selectedApplication =
        (uiState.pendingApplications + uiState.applications)
            .firstOrNull { it.id == selectedApplicationId }
    val selectedAnnouncement =
        (uiState.announcements + uiState.adminAnnouncements)
            .firstOrNull { it.id == selectedAnnouncementId }
    val activeConsultation = if (overlay == OverlayScreen.ADMIN_CONSULTATION_DETAIL) {
        uiState.adminConsultations.firstOrNull {
            it.id == selectedConsultationId
        }
    } else {
        uiState.consultations.firstOrNull { it.id == selectedConsultationId }
            ?: uiState.consultations.firstOrNull {
                it.status != ConsultStatus.CLOSED
            }
            ?: uiState.consultations.firstOrNull()
    }
    val activePublicConsultation = uiState.publicConsultations.firstOrNull {
        it.id == selectedPublicConsultationId
    }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        val message = uiState.errorMessage ?: uiState.successMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.consumeMessage()
        }
    }

    LaunchedEffect(uiState.sessionExpired) {
        if (uiState.sessionExpired) {
            viewModel.consumeSessionExpired()
            onLoginRequired()
        }
    }

    LaunchedEffect(selectedTab, overlay) {
        when (selectedTab) {
            MainTab.APPLICATIONS -> viewModel.refreshApplications()
            MainTab.PROFILE -> viewModel.refreshProfile()
            else -> Unit
        }
        when (overlay) {
            OverlayScreen.CONSULTATION_LIST,
            OverlayScreen.CONSULTATION -> viewModel.refreshConsultations()
            OverlayScreen.PUBLIC_CONSULTATION_LIST,
            OverlayScreen.PUBLIC_CONSULTATION_DETAIL ->
                viewModel.refreshPublicConsultations()
            OverlayScreen.ADMIN_DASHBOARD,
            OverlayScreen.ADMIN_REVIEW_LIST,
            OverlayScreen.REVIEW_DETAIL -> viewModel.refreshAdmin()
            OverlayScreen.ADMIN_PET_MANAGEMENT -> {
                viewModel.refreshAdminPets()
                viewModel.refreshAdminCategories()
            }
            OverlayScreen.ADMIN_CATEGORY_MANAGEMENT ->
                viewModel.refreshAdminCategories()
            OverlayScreen.ADMIN_ANNOUNCEMENT_MANAGEMENT ->
                viewModel.refreshAdminAnnouncements()
            OverlayScreen.ADMIN_CONSULTATION_MANAGEMENT,
            OverlayScreen.ADMIN_CONSULTATION_DETAIL -> {
                viewModel.refreshAdminConsultations()
                viewModel.refreshPublicConsultations()
            }
            OverlayScreen.ADMIN_USER_MANAGEMENT ->
                viewModel.refreshAdminUsers()
            else -> Unit
        }
    }

    fun closeOverlay() {
        overlayName = null
        selectedApplicationId = null
        selectedAnnouncementId = null
        selectedConsultationId = null
        selectedPublicConsultationId = null
        consultationCreateBackTarget = null
    }

    fun requireLogin(action: () -> Unit) {
        if (uiState.currentUser == null) {
            onLoginRequired()
        } else {
            action()
        }
    }

    // 返回按键处理，做到“从哪来，到哪去”
    BackHandler(enabled = overlay != null) {
        when (overlay) {
            OverlayScreen.ADOPTION_FORM ->
                overlayName = OverlayScreen.PET_DETAIL.name
            OverlayScreen.APPLICATION_DETAIL -> {
                selectedApplicationId = null
                overlayName = null
            }
            OverlayScreen.CONSULTATION_CREATE -> {
                overlayName = consultationCreateBackTarget
                consultationCreateBackTarget = null
            }
            OverlayScreen.ANNOUNCEMENT_DETAIL -> {
                selectedAnnouncementId = null
                overlayName = null
            }
            OverlayScreen.REVIEW_DETAIL -> {
                selectedApplicationId = null
                overlayName = OverlayScreen.ADMIN_REVIEW_LIST.name
            }
            OverlayScreen.ADMIN_REVIEW_LIST,
            OverlayScreen.ADMIN_PET_MANAGEMENT,
            OverlayScreen.ADMIN_ANNOUNCEMENT_MANAGEMENT,
            OverlayScreen.ADMIN_CATEGORY_MANAGEMENT,
            OverlayScreen.ADMIN_CONSULTATION_MANAGEMENT,
            OverlayScreen.ADMIN_USER_MANAGEMENT ->
                overlayName = OverlayScreen.ADMIN_DASHBOARD.name
            OverlayScreen.ADMIN_CONSULTATION_DETAIL -> {
                selectedConsultationId = null
                overlayName =
                    OverlayScreen.ADMIN_CONSULTATION_MANAGEMENT.name
            }
            OverlayScreen.PUBLIC_CONSULTATION_DETAIL -> {
                selectedPublicConsultationId = null
                overlayName =
                    OverlayScreen.PUBLIC_CONSULTATION_LIST.name
            }
            OverlayScreen.PUBLIC_CONSULTATION_LIST ->
                overlayName = null
            OverlayScreen.CONSULTATION -> {
                if (selectedConsultationId == null) {
                    overlayName = null
                } else {
                    selectedConsultationId = null
                    overlayName = OverlayScreen.CONSULTATION_LIST.name
                }
            }
            else -> overlayName = null
        }
    }

    Scaffold(
        containerColor = GlobalBackgroundColor,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (overlay == null) {
                NavigationBar(
                    containerColor = SymSurface,
                    tonalElevation = 0.dp
                ) {
                    MainTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = {
                                if (
                                    tab == MainTab.APPLICATIONS &&
                                    uiState.currentUser == null
                                ) {
                                    onLoginRequired()
                                } else {
                                    autoFocusPetSearch = false
                                    selectedTabName = tab.name
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.title
                                )
                            },
                            label = {
                                Text(
                                    text = tab.title,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SymPrimary,
                                selectedTextColor = SymPrimary,
                                indicatorColor = SymPrimary.copy(alpha = 0.1f),
                                unselectedIconColor = Color(0xFF88968F),
                                unselectedTextColor = Color(0xFF88968F)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isLoading && uiState.pets.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = SymPrimary)
                }
            } else {
                when (overlay) {
                    OverlayScreen.PET_DETAIL -> {
                        val pet = selectedPet
                        if (pet == null) {
                            EmptyScreen("宠物数据暂不可用")
                        } else {
                            PetDetailScreen(
                                pet = pet,
                                onBack = { closeOverlay() },
                                onApply = {
                                    requireLogin {
                                        selectedPetId = pet.id
                                        overlayName =
                                            OverlayScreen.ADOPTION_FORM.name
                                    }
                                },
                                onConsult = {
                                    requireLogin {
                                        consultationCreateBackTarget =
                                            OverlayScreen.PET_DETAIL.name
                                        overlayName =
                                            OverlayScreen.CONSULTATION_CREATE.name
                                    }
                                }
                            )
                        }
                    }

                    OverlayScreen.ADOPTION_FORM -> {
                        val pet = selectedPet
                        if (pet == null) {
                            EmptyScreen("宠物数据暂不可用")
                        } else {
                            AdoptionFormScreen(
                                pet = pet,
                                initialContactPhone =
                                    uiState.currentUser?.phone
                                        ?.takeIf { it.isNotBlank() }
                                        ?: "13800138000",
                                onBack = {
                                    overlayName = OverlayScreen.PET_DETAIL.name
                                },
                                onSubmit = { request ->
                                    viewModel.createAdoptionApplication(request) {
                                        selectedTabName = MainTab.APPLICATIONS.name
                                        closeOverlay()
                                    }
                                }
                            )
                        }
                    }

                    OverlayScreen.APPLICATION_DETAIL -> {
                        val application = selectedApplication
                        if (application == null) {
                            EmptyScreen("申请记录暂不可用")
                        } else {
                            ApplicationDetailScreen(
                                application = application,
                                isSubmitting = uiState.isSubmitting,
                                onBack = {
                                    selectedApplicationId = null
                                    overlayName = null
                                },
                                onCancel = {
                                    viewModel.cancelApplication(
                                        applicationId = application.id,
                                        onSuccess = {}
                                    )
                                }
                            )
                        }
                    }

                    OverlayScreen.ANNOUNCEMENT_DETAIL -> {
                        val announcement = selectedAnnouncement
                        if (announcement == null) {
                            EmptyScreen("公告内容暂不可用")
                        } else {
                            AnnouncementDetailScreen(
                                announcement = announcement,
                                onBack = {
                                    selectedAnnouncementId = null
                                    overlayName = null
                                }
                            )
                        }
                    }

                    OverlayScreen.CONSULTATION_LIST ->
                        ConsultationListScreen(
                            consultations = uiState.consultations,
                            onBack = { closeOverlay() },
                            onCreateClick = {
                                consultationCreateBackTarget =
                                    OverlayScreen.CONSULTATION_LIST.name
                                overlayName =
                                    OverlayScreen.CONSULTATION_CREATE.name
                            },
                            onConsultationClick = { consultationId ->
                                selectedConsultationId = consultationId
                                overlayName =
                                    OverlayScreen.CONSULTATION.name
                            }
                        )

                    OverlayScreen.CONSULTATION_CREATE -> {
                        val petName = selectedPet?.name
                        val initialSubject =
                            if (
                                consultationCreateBackTarget ==
                                OverlayScreen.PET_DETAIL.name &&
                                petName != null
                            ) {
                                "关于$petName 的领养咨询"
                            } else {
                                ""
                            }
                        CreateConsultationScreen(
                            initialSubject = initialSubject,
                            isSubmitting = uiState.isSubmitting,
                            onBack = {
                                overlayName = consultationCreateBackTarget
                                consultationCreateBackTarget = null
                            },
                            onSubmit = { request ->
                                viewModel.createConsultation(request) { consultationId ->
                                    consultationCreateBackTarget = null
                                    selectedConsultationId = consultationId
                                    overlayName =
                                        OverlayScreen.CONSULTATION.name
                                }
                            }
                        )
                    }

                    OverlayScreen.CONSULTATION -> ConsultationScreen(
                        consultation = activeConsultation,
                        isSending = uiState.isSubmitting,
                        onBack = {
                            if (selectedConsultationId != null) {
                                selectedConsultationId = null
                                overlayName =
                                    OverlayScreen.CONSULTATION_LIST.name
                            } else {
                                closeOverlay()
                            }
                        },
                        onSendReply = { content ->
                            activeConsultation?.let { consultation ->
                                viewModel.sendConsultationReply(
                                    consultationId = consultation.id,
                                    content = content,
                                    onSuccess = {}
                                )
                            }
                        }
                    )

                    OverlayScreen.PUBLIC_CONSULTATION_LIST ->
                        PublicConsultationListScreen(
                            consultations = uiState.publicConsultations,
                            onBack = { closeOverlay() },
                            onConsultationClick = { consultationId ->
                                selectedPublicConsultationId = consultationId
                                overlayName =
                                    OverlayScreen.PUBLIC_CONSULTATION_DETAIL.name
                            }
                        )

                    OverlayScreen.PUBLIC_CONSULTATION_DETAIL ->
                        ConsultationScreen(
                            consultation = activePublicConsultation,
                            isSending = false,
                            onBack = {
                                selectedPublicConsultationId = null
                                overlayName =
                                    OverlayScreen.PUBLIC_CONSULTATION_LIST.name
                            },
                            onSendReply = {},
                            readOnly = true
                        )

                    OverlayScreen.ADMIN_DASHBOARD -> AdminDashboardScreen(
                        summary = uiState.dashboard,
                        pendingApplications = uiState.pendingApplications,
                        onBack = { closeOverlay() },
                        onReviewClick = { applicationId ->
                            selectedApplicationId = applicationId
                            overlayName = OverlayScreen.REVIEW_DETAIL.name
                        },
                        onReviewListClick = {
                            overlayName =
                                OverlayScreen.ADMIN_REVIEW_LIST.name
                        },
                        onPetManagementClick = {
                            overlayName =
                                OverlayScreen.ADMIN_PET_MANAGEMENT.name
                        },
                        onAnnouncementManagementClick = {
                            overlayName =
                                OverlayScreen.ADMIN_ANNOUNCEMENT_MANAGEMENT.name
                        },
                        onConsultationManagementClick = {
                            overlayName =
                                OverlayScreen.ADMIN_CONSULTATION_MANAGEMENT.name
                        },
                        onUserManagementClick = {
                            overlayName =
                                OverlayScreen.ADMIN_USER_MANAGEMENT.name
                        },
                        onCategoryManagementClick = {
                            overlayName =
                                OverlayScreen.ADMIN_CATEGORY_MANAGEMENT.name
                        }
                    )

                    OverlayScreen.ADMIN_REVIEW_LIST ->
                        AdminReviewListScreen(
                            applications = uiState.pendingApplications,
                            isLoading = uiState.isLoading,
                            onBack = {
                                overlayName =
                                    OverlayScreen.ADMIN_DASHBOARD.name
                            },
                            onApplicationClick = { applicationId ->
                                selectedApplicationId = applicationId
                                overlayName =
                                    OverlayScreen.REVIEW_DETAIL.name
                            }
                        )

                    OverlayScreen.ADMIN_PET_MANAGEMENT ->
                        AdminPetManagementScreen(
                            pets = uiState.adminPets,
                            categories = (
                                uiState.adminCategories + uiState.categories
                                ).distinctBy { it.id },
                            isLoading = uiState.isLoading,
                            isSubmitting = uiState.isSubmitting,
                            isUploadingImage = uiState.isUploadingImage,
                            onBack = {
                                overlayName =
                                    OverlayScreen.ADMIN_DASHBOARD.name
                            },
                            onUploadImage = { uri, onSuccess ->
                                viewModel.uploadImage(
                                    uri = uri,
                                    purpose = FilePurpose.PET,
                                    onSuccess = onSuccess
                                )
                            },
                            onUpdatePetImage =
                                viewModel::updateAdminPetImage,
                            onCreatePet = viewModel::createAdminPet,
                            onUpdatePet = viewModel::updateAdminPet,
                            onDeletePet = viewModel::deleteAdminPet,
                            onStatusChange = viewModel::updateAdminPetStatus
                        )

                    OverlayScreen.ADMIN_ANNOUNCEMENT_MANAGEMENT ->
                        AdminAnnouncementManagementScreen(
                            announcements = (
                                uiState.adminAnnouncements +
                                    uiState.announcements
                                ).distinctBy { it.id },
                            isLoading = uiState.isLoading,
                            isSubmitting = uiState.isSubmitting,
                            isUploadingImage = uiState.isUploadingImage,
                            onBack = {
                                overlayName =
                                    OverlayScreen.ADMIN_DASHBOARD.name
                            },
                            onUploadImage = { uri, onSuccess ->
                                viewModel.uploadImage(
                                    uri = uri,
                                    purpose = FilePurpose.ANNOUNCEMENT,
                                    onSuccess = onSuccess
                                )
                            },
                            onCreateAnnouncement =
                                viewModel::createAdminAnnouncement,
                            onUpdateAnnouncement =
                                viewModel::updateAdminAnnouncement,
                            onDeleteAnnouncement =
                                viewModel::deleteAdminAnnouncement,
                            onStatusChange =
                                viewModel::updateAdminAnnouncementStatus
                        )

                    OverlayScreen.ADMIN_CATEGORY_MANAGEMENT ->
                        AdminCategoryManagementScreen(
                            categories = (
                                uiState.adminCategories + uiState.categories
                                ).distinctBy { it.id }.sortedBy { it.sortOrder },
                            isLoading = uiState.isLoading,
                            isSubmitting = uiState.isSubmitting,
                            onBack = {
                                overlayName =
                                    OverlayScreen.ADMIN_DASHBOARD.name
                            },
                            onCreate = viewModel::createAdminCategory,
                            onUpdate = viewModel::updateAdminCategory,
                            onDelete = viewModel::deleteAdminCategory
                        )

                    OverlayScreen.ADMIN_CONSULTATION_MANAGEMENT ->
                        AdminConsultationManagementScreen(
                            consultations = (
                                uiState.adminConsultations +
                                    uiState.publicConsultations
                                ).distinctBy { it.id },
                            isLoading = uiState.isLoading,
                            onBack = {
                                overlayName =
                                    OverlayScreen.ADMIN_DASHBOARD.name
                            },
                            onConsultationClick = { consultationId ->
                                selectedConsultationId = consultationId
                                overlayName =
                                    OverlayScreen.ADMIN_CONSULTATION_DETAIL.name
                            }
                        )

                    OverlayScreen.ADMIN_CONSULTATION_DETAIL ->
                        ConsultationScreen(
                            consultation = activeConsultation,
                            isSending = uiState.isSubmitting,
                            onBack = {
                                selectedConsultationId = null
                                overlayName =
                                    OverlayScreen.ADMIN_CONSULTATION_MANAGEMENT.name
                            },
                            onSendReply = { content ->
                                activeConsultation?.let { consultation ->
                                    viewModel.sendAdminConsultationReply(
                                        consultationId = consultation.id,
                                        content = content,
                                        onSuccess = {}
                                    )
                                }
                            },
                            onClose = {
                                activeConsultation?.let { consultation ->
                                    viewModel.closeAdminConsultation(
                                        consultationId = consultation.id,
                                        onSuccess = {}
                                    )
                                }
                            }
                        )

                    OverlayScreen.ADMIN_USER_MANAGEMENT ->
                        AdminUserManagementScreen(
                            users = uiState.adminUsers,
                            currentUserId = uiState.currentUser?.id,
                            isLoading = uiState.isLoading,
                            isSubmitting = uiState.isSubmitting,
                            onBack = {
                                overlayName =
                                    OverlayScreen.ADMIN_DASHBOARD.name
                            },
                            onStatusChange =
                                viewModel::updateAdminUserStatus
                        )

                    OverlayScreen.REVIEW_DETAIL -> {
                        val application = selectedApplication
                        if (application == null) {
                            EmptyScreen("待审核申请已不存在")
                        } else {
                            val pet = uiState.pets.firstOrNull {
                                it.id == application.pet.id
                            }
                            ReviewDetailScreen(
                                application = application,
                                pet = pet,
                                onBack = {
                                    selectedApplicationId = null
                                    overlayName =
                                        OverlayScreen.ADMIN_REVIEW_LIST.name
                                },
                                onApprove = {
                                    viewModel.reviewApplication(
                                        applicationId = application.id,
                                        status = AdoptionStatus.APPROVED,
                                        reviewRemark = null
                                    ) {
                                        overlayName =
                                            OverlayScreen.ADMIN_REVIEW_LIST.name
                                        selectedApplicationId = null
                                    }
                                },
                                onReject = { remark ->
                                    viewModel.reviewApplication(
                                        applicationId = application.id,
                                        status = AdoptionStatus.REJECTED,
                                        reviewRemark = remark
                                    ) {
                                        overlayName =
                                            OverlayScreen.ADMIN_REVIEW_LIST.name
                                        selectedApplicationId = null
                                    }
                                }
                            )
                        }
                    }

                    OverlayScreen.PROFILE_EDIT -> {
                        val user = uiState.currentUser
                        if (user == null) {
                            EmptyScreen("个人资料暂不可用")
                        } else {
                            EditProfileScreen(
                                user = user,
                                isSaving = uiState.isSubmitting,
                                isUploadingImage = uiState.isUploadingImage,
                                onBack = { closeOverlay() },
                                onUploadAvatar = { uri, onSuccess ->
                                    viewModel.uploadImage(
                                        uri = uri,
                                        purpose = FilePurpose.AVATAR,
                                        onSuccess = onSuccess
                                    )
                                },
                                onSave = { request ->
                                    viewModel.updateProfile(request) {
                                        closeOverlay()
                                    }
                                }
                            )
                        }
                    }

                    OverlayScreen.ACCOUNT_SECURITY -> {
                        val user = uiState.currentUser
                        if (user == null) {
                            EmptyScreen("账号信息暂不可用")
                        } else {
                            AccountSecurityScreen(
                                user = user,
                                isSaving = uiState.isSubmitting,
                                onBack = { closeOverlay() },
                                // 修改账号密码回调
                                onChangePassword = { oldPassword, newPassword ->
                                    viewModel.updatePassword(
                                        oldPassword = oldPassword,
                                        newPassword = newPassword
                                    ) {
                                        closeOverlay()
                                    }
                                }
                            )
                        }
                    }

                    OverlayScreen.NOTIFICATION_SETTINGS ->
                        NotificationSettingsScreen(
                            preferences = uiState.notificationPreferences,
                            onPreferencesChange =
                                viewModel::updateNotificationPreferences,
                            onBack = { closeOverlay() }
                        )

                    null -> when (selectedTab) {
                        MainTab.HOME -> HomeScreen(
                            pets = uiState.pets,
                            categories = uiState.categories,
                            announcements = uiState.announcements,
                            onPetClick = { pet ->
                                selectedPetId = pet.id
                                overlayName = OverlayScreen.PET_DETAIL.name
                            },
                            onSearchClick = {
                                autoFocusPetSearch = true
                                selectedTabName = MainTab.PETS.name
                            },
                            onNotificationsClick = {
                                selectedTabName = MainTab.ANNOUNCEMENTS.name
                            },
                            onAnnouncementClick = { announcement ->
                                selectedAnnouncementId = announcement.id
                                overlayName =
                                    OverlayScreen.ANNOUNCEMENT_DETAIL.name
                            }
                        )

                        MainTab.PETS -> PetListScreen(
                            pets = uiState.petSearchResults,
                            categories = uiState.categories,
                            onPetClick = { pet ->
                                selectedPetId = pet.id
                                overlayName = OverlayScreen.PET_DETAIL.name
                            },
                            isLoading = uiState.isLoadingPetPage ||
                                uiState.petSearchPage == 0,
                            hasMore = uiState.petSearchHasMore,
                            onSearch = { keyword, categoryId ->
                                viewModel.searchPets(
                                    keyword = keyword,
                                    categoryId = categoryId
                                )
                            },
                            onLoadMore = { keyword, categoryId ->
                                viewModel.searchPets(
                                    keyword = keyword,
                                    categoryId = categoryId,
                                    loadMore = true
                                )
                            },
                            autoFocusSearch = autoFocusPetSearch,
                            onAutoFocusHandled = {
                                autoFocusPetSearch = false
                            }
                        )

                        MainTab.APPLICATIONS -> ApplicationsScreen(
                            applications = uiState.applications,
                            onApplicationClick = { applicationId ->
                                selectedApplicationId = applicationId
                                overlayName =
                                    OverlayScreen.APPLICATION_DETAIL.name
                            }
                        )

                        MainTab.ANNOUNCEMENTS -> AnnouncementsScreen(
                            announcements = uiState.announcements,
                            onAnnouncementClick = { announcement ->
                                selectedAnnouncementId = announcement.id
                                overlayName =
                                    OverlayScreen.ANNOUNCEMENT_DETAIL.name
                            }
                        )

                        MainTab.PROFILE -> ProfileScreen(
                            user = uiState.currentUser,
                            overview = uiState.overview,
                            notificationPreferences =
                                uiState.notificationPreferences,
                            announcementCount = uiState.announcements.size,
                            onApplicationsClick = {
                                requireLogin {
                                    selectedTabName =
                                        MainTab.APPLICATIONS.name
                                }
                            },
                            onConsultationClick = {
                                requireLogin {
                                    overlayName =
                                        OverlayScreen.CONSULTATION_LIST.name
                                }
                            },
                            onPublicConsultationsClick = {
                                overlayName =
                                    OverlayScreen.PUBLIC_CONSULTATION_LIST.name
                            },
                            onAnnouncementsClick = {
                                selectedTabName = MainTab.ANNOUNCEMENTS.name
                            },
                            onAdminClick = {
                                if (uiState.currentUser?.role == UserRole.ADMIN) {
                                    overlayName =
                                        OverlayScreen.ADMIN_DASHBOARD.name
                                }
                            },
                            onEditProfileClick = {
                                requireLogin {
                                    overlayName =
                                        OverlayScreen.PROFILE_EDIT.name
                                }
                            },
                            onAccountSecurityClick = {
                                requireLogin {
                                    overlayName =
                                        OverlayScreen.ACCOUNT_SECURITY.name
                                }
                            },
                            onNotificationSettingsClick = {
                                overlayName =
                                    OverlayScreen.NOTIFICATION_SETTINGS.name
                            },
                            onLogoutClick = {
                                viewModel.logout(onComplete = onLoggedOut)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyScreen(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            color = SymTextSecondary
        )
    }
}

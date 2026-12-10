package com.sympsel.symcats.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sympsel.symcats.data.local.NotificationPreferences
import com.sympsel.symcats.data.local.NotificationPreferencesManager
import com.sympsel.symcats.data.local.SessionManager
import com.sympsel.symcats.data.repository.SymcatsRepository
import com.sympsel.symcats.model.AdminDashboardSummary
import com.sympsel.symcats.model.AdoptionApplication
import com.sympsel.symcats.model.Announcement
import com.sympsel.symcats.model.Consultation
import com.sympsel.symcats.model.CreateAdoptionApplicationRequest
import com.sympsel.symcats.model.CreateAnnouncementRequest
import com.sympsel.symcats.model.CreatePetRequest
import com.sympsel.symcats.model.LoginUser
import com.sympsel.symcats.model.Pet
import com.sympsel.symcats.model.PetCategory
import com.sympsel.symcats.model.User
import com.sympsel.symcats.model.UserOverview
import com.sympsel.symcats.model.UserProfileUpdateRequest
import com.sympsel.symcats.model.enums.AdoptionStatus
import com.sympsel.symcats.model.enums.AnnouncementStatus
import com.sympsel.symcats.model.enums.ConsultStatus
import com.sympsel.symcats.model.enums.PetPublishStatus
import com.sympsel.symcats.model.enums.UserStatus
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI 状态
 */
data class MainUiState(
    val pets: List<Pet> = emptyList(),
    val categories: List<PetCategory> = emptyList(),
    val announcements: List<Announcement> = emptyList(),
    val applications: List<AdoptionApplication> = emptyList(),
    val consultations: List<Consultation> = emptyList(),
    val currentUser: User? = null,
    val overview: UserOverview? = null,
    val dashboard: AdminDashboardSummary? = null,
    val pendingApplications: List<AdoptionApplication> = emptyList(),
    val adminPets: List<Pet> = emptyList(),
    val adminAnnouncements: List<Announcement> = emptyList(),
    val adminConsultations: List<Consultation> = emptyList(),
    val adminUsers: List<User> = emptyList(),
    val notificationPreferences: NotificationPreferences =
        NotificationPreferences(),
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

private data class MainLoadResults(
    val pets: Result<List<Pet>>,
    val categories: Result<List<PetCategory>>,
    val announcements: Result<List<Announcement>>,
    val applications: Result<List<AdoptionApplication>>,
    val consultations: Result<List<Consultation>>,
    val currentUser: Result<User>,
    val overview: Result<UserOverview>
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SymcatsRepository()
    private val sessionManager = SessionManager(application)
    private val notificationPreferencesManager =
        NotificationPreferencesManager(application)

    // 存放页面数据的盒子，响应式更新 UI 状态
    private val _uiState = MutableStateFlow(
        MainUiState(
            currentUser = sessionManager.currentUser()?.toUser(),
            notificationPreferences = notificationPreferencesManager.load()
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        refreshAll()
    }

    fun refreshAll() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val results = coroutineScope {
                val pets = async { repository.getAvailablePets() }
                val categories = async { repository.getCategories() }
                val announcements = async { repository.getPublishedAnnouncements() }
                val applications = async { repository.getMyApplications() }
                val consultations = async { repository.getMyConsultations() }
                val currentUser = async { repository.getCurrentUser() }
                val overview = async { repository.getOverview() }

                MainLoadResults(
                    pets = pets.await(),
                    categories = categories.await(),
                    announcements = announcements.await(),
                    applications = applications.await(),
                    consultations = consultations.await(),
                    currentUser = currentUser.await(),
                    overview = overview.await()
                )
            }

            val errors = listOfNotNull(
                results.pets.exceptionOrNull()?.message,
                results.categories.exceptionOrNull()?.message,
                results.announcements.exceptionOrNull()?.message,
                results.applications.exceptionOrNull()?.message,
                results.consultations.exceptionOrNull()?.message,
                results.currentUser.exceptionOrNull()?.message,
                results.overview.exceptionOrNull()?.message
            )
            _uiState.update {
                it.copy(
                    pets = results.pets.getOrNull() ?: it.pets,
                    categories = results.categories.getOrNull() ?: it.categories,
                    announcements =
                        results.announcements.getOrNull() ?: it.announcements,
                    applications =
                        results.applications.getOrNull() ?: it.applications,
                    consultations =
                        results.consultations.getOrNull() ?: it.consultations,
                    currentUser = resolveCurrentUser(
                        remote = results.currentUser.getOrNull(),
                        fallback = it.currentUser
                    ),
                    overview = if (sessionManager.currentUser() == null) {
                        null
                    } else {
                        results.overview.getOrNull() ?: it.overview
                    },
                    isLoading = false,
                    errorMessage = errors.firstOrNull()
                )
            }
        }
    }

    fun refreshApplications() {
        viewModelScope.launch {
            repository.getMyApplications()
                .onSuccess { applications ->
                    _uiState.update { it.copy(applications = applications) }
                }
                .onFailure(::showError)
        }
    }

    fun refreshProfile() {
        if (sessionManager.currentUser() == null) {
            _uiState.update {
                it.copy(currentUser = null, overview = null)
            }
            return
        }
        viewModelScope.launch {
            val user = repository.getCurrentUser()
            val overview = repository.getOverview()
            _uiState.update {
                it.copy(
                    currentUser = resolveCurrentUser(
                        remote = user.getOrNull(),
                        fallback = it.currentUser
                    ),
                    overview = overview.getOrNull() ?: it.overview,
                    errorMessage = user.exceptionOrNull()?.message
                        ?: overview.exceptionOrNull()?.message
                )
            }
        }
    }

    fun refreshConsultations() {
        viewModelScope.launch {
            repository.getMyConsultations()
                .onSuccess { consultations ->
                    _uiState.update { it.copy(consultations = consultations) }
                }
                .onFailure(::showError)
        }
    }

    fun refreshAdmin() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val summary = repository.getAdminSummary()
            val applications = repository.getPendingApplications()
            _uiState.update {
                it.copy(
                    dashboard = summary.getOrNull() ?: it.dashboard,
                    pendingApplications =
                        applications.getOrNull() ?: it.pendingApplications,
                    isLoading = false,
                    errorMessage = summary.exceptionOrNull()?.message
                        ?: applications.exceptionOrNull()?.message
                )
            }
        }
    }

    fun refreshAdminPets() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getAdminPets()
            _uiState.update {
                it.copy(
                    adminPets = result.getOrNull() ?: it.adminPets,
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun refreshAdminAnnouncements() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getAdminAnnouncements()
            _uiState.update {
                it.copy(
                    adminAnnouncements =
                        result.getOrNull() ?: it.adminAnnouncements,
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun refreshAdminConsultations() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getAdminConsultations()
            _uiState.update {
                it.copy(
                    adminConsultations =
                        result.getOrNull() ?: it.adminConsultations,
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun refreshAdminUsers() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getAdminUsers()
            _uiState.update {
                it.copy(
                    adminUsers = result.getOrNull() ?: it.adminUsers,
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun updateAdminPetStatus(
        petId: String,
        status: PetPublishStatus
    ) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.updatePetStatus(petId, status)
                .onSuccess { updatedPet ->
                    val summary = repository.getAdminSummary().getOrNull()
                    _uiState.update { current ->
                        val adminPets = current.adminPets.map { pet ->
                            if (pet.id == updatedPet.id) updatedPet else pet
                        }
                        val publicPets =
                            if (updatedPet.status == PetPublishStatus.AVAILABLE) {
                                current.pets.filterNot {
                                    it.id == updatedPet.id
                                } + updatedPet
                            } else {
                                current.pets.filterNot {
                                    it.id == updatedPet.id
                                }
                            }
                        current.copy(
                            adminPets = adminPets,
                            pets = publicPets,
                            dashboard = summary ?: current.dashboard,
                            isSubmitting = false,
                            successMessage =
                                "${updatedPet.name}状态已更新为${status.label}"
                        )
                    }
                }
                .onFailure(::showSubmitError)
        }
    }

    fun createAdminPet(
        request: CreatePetRequest,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.createPet(request)
                .onSuccess { pet ->
                    val summary = repository.getAdminSummary().getOrNull()
                    _uiState.update { current ->
                        current.copy(
                            adminPets = listOf(pet) + current.adminPets,
                            pets = if (pet.status == PetPublishStatus.AVAILABLE) {
                                listOf(pet) + current.pets
                            } else {
                                current.pets
                            },
                            dashboard = summary ?: current.dashboard,
                            isSubmitting = false,
                            successMessage = "宠物信息已创建"
                        )
                    }
                    onSuccess()
                }
                .onFailure(::showSubmitError)
        }
    }

    fun createAdminAnnouncement(
        request: CreateAnnouncementRequest,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.createAnnouncement(request)
                .onSuccess { announcement ->
                    _uiState.update { current ->
                        val visibleAnnouncements =
                            if (announcement.status ==
                                AnnouncementStatus.PUBLISHED
                            ) {
                                (
                                    listOf(announcement) +
                                        current.announcements
                                ).sortedWith(
                                    compareByDescending<Announcement> { it.pinned }
                                        .thenByDescending {
                                            it.publishedAt ?: it.createdAt.orEmpty()
                                        }
                                )
                            } else {
                                current.announcements
                            }
                        current.copy(
                            adminAnnouncements =
                                listOf(announcement) + current.adminAnnouncements,
                            announcements = visibleAnnouncements,
                            isSubmitting = false,
                            successMessage =
                                if (announcement.status ==
                                    AnnouncementStatus.PUBLISHED
                                ) {
                                    "公告已发布"
                                } else {
                                    "公告草稿已保存"
                                }
                        )
                    }
                    onSuccess()
                }
                .onFailure(::showSubmitError)
        }
    }

    fun updateAdminAnnouncementStatus(
        announcementId: String,
        status: AnnouncementStatus
    ) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.updateAnnouncementStatus(announcementId, status)
                .onSuccess { updatedAnnouncement ->
                    _uiState.update { current ->
                        val adminAnnouncements = current.adminAnnouncements.map {
                            if (it.id == updatedAnnouncement.id) {
                                updatedAnnouncement
                            } else {
                                it
                            }
                        }
                        val visibleAnnouncements =
                            if (status == AnnouncementStatus.PUBLISHED) {
                                (
                                    current.announcements.filterNot {
                                        it.id == updatedAnnouncement.id
                                    } + updatedAnnouncement
                                ).sortedWith(
                                    compareByDescending<Announcement> { it.pinned }
                                        .thenByDescending {
                                            it.publishedAt ?: it.createdAt.orEmpty()
                                        }
                                )
                            } else {
                                current.announcements.filterNot {
                                    it.id == updatedAnnouncement.id
                                }
                            }
                        current.copy(
                            adminAnnouncements = adminAnnouncements,
                            announcements = visibleAnnouncements,
                            isSubmitting = false,
                            successMessage =
                                if (status == AnnouncementStatus.PUBLISHED) {
                                    "公告已发布"
                                } else {
                                    "公告已下线"
                                }
                        )
                    }
                }
                .onFailure(::showSubmitError)
        }
    }

    fun sendAdminConsultationReply(
        consultationId: String,
        content: String,
        onSuccess: () -> Unit
    ) {
        if (content.isBlank() || _uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.addAdminConsultationReply(consultationId, content.trim())
                .onSuccess {
                    val consultations =
                        repository.getAdminConsultations().getOrNull()
                    val summary = repository.getAdminSummary().getOrNull()
                    _uiState.update {
                        it.copy(
                            adminConsultations =
                                consultations ?: it.adminConsultations,
                            dashboard = summary ?: it.dashboard,
                            isSubmitting = false,
                            successMessage = "管理员回复已发送"
                        )
                    }
                    onSuccess()
                }
                .onFailure(::showSubmitError)
        }
    }

    fun closeAdminConsultation(
        consultationId: String,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.updateConsultationStatus(
                consultationId = consultationId,
                status = ConsultStatus.CLOSED
            ).onSuccess { updatedConsultation ->
                val summary = repository.getAdminSummary().getOrNull()
                _uiState.update {
                    it.copy(
                        adminConsultations = it.adminConsultations.map {
                            consultation ->
                            if (consultation.id == updatedConsultation.id) {
                                updatedConsultation
                            } else {
                                consultation
                            }
                        },
                        dashboard = summary ?: it.dashboard,
                        isSubmitting = false,
                        successMessage = "咨询已关闭"
                    )
                }
                onSuccess()
            }.onFailure(::showSubmitError)
        }
    }

    fun updateAdminUserStatus(
        userId: String,
        status: UserStatus
    ) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.updateUserStatus(userId, status)
                .onSuccess { updatedUser ->
                    val summary = repository.getAdminSummary().getOrNull()
                    _uiState.update {
                        it.copy(
                            adminUsers = it.adminUsers.map { user ->
                                if (user.id == updatedUser.id) updatedUser else user
                            },
                            dashboard = summary ?: it.dashboard,
                            isSubmitting = false,
                            successMessage = if (
                                status == UserStatus.ACTIVE
                            ) {
                                "${updatedUser.nickname}账号已启用"
                            } else {
                                "${updatedUser.nickname}账号已禁用"
                            }
                        )
                    }
                }
                .onFailure(::showSubmitError)
        }
    }

    fun createAdoptionApplication(
        request: CreateAdoptionApplicationRequest,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.createApplication(request)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = "领养申请提交成功"
                        )
                    }
                    refreshAll()
                    onSuccess()
                }
                .onFailure {
                    _uiState.update { current ->
                        current.copy(isSubmitting = false, errorMessage = it.message)
                    }
                }
        }
    }

    fun cancelApplication(applicationId: String) {
        viewModelScope.launch {
            repository.cancelApplication(applicationId)
                .onSuccess {
                    _uiState.update { it.copy(successMessage = "申请已取消") }
                    refreshAll()
                }
                .onFailure(::showError)
        }
    }

    fun sendConsultationReply(
        consultationId: String,
        content: String,
        onSuccess: () -> Unit
    ) {
        if (content.isBlank() || _uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.addConsultationReply(consultationId, content.trim())
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = "回复已发送"
                        )
                    }
                    refreshAll()
                    onSuccess()
                }
                .onFailure {
                    _uiState.update { current ->
                        current.copy(isSubmitting = false, errorMessage = it.message)
                    }
                }
        }
    }

    fun reviewApplication(
        applicationId: String,
        status: AdoptionStatus,
        reviewRemark: String?,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.reviewApplication(applicationId, status, reviewRemark)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = if (status == AdoptionStatus.APPROVED) {
                                "申请已审核通过"
                            } else {
                                "申请已拒绝"
                            }
                        )
                    }
                    refreshAll()
                    onSuccess()
                }
                .onFailure {
                    _uiState.update { current ->
                        current.copy(isSubmitting = false, errorMessage = it.message)
                    }
                }
        }
    }

    fun updateProfile(
        request: UserProfileUpdateRequest,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.updateCurrentUser(request)
                .onSuccess { user ->
                    val sessionUser = sessionManager.currentUser()
                    if (sessionUser != null && sessionUser.id != user.id) {
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                errorMessage =
                                    "服务器返回的用户与当前登录账号不一致，请重新登录"
                            )
                        }
                    } else {
                        sessionManager.updateCachedUser(user)
                        _uiState.update {
                            it.copy(
                                currentUser = user,
                                isSubmitting = false,
                                successMessage = "个人资料已更新"
                            )
                        }
                        refreshProfile()
                        onSuccess()
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = error.message ?: "个人资料更新失败"
                        )
                    }
                }
        }
    }

    fun updatePassword(
        oldPassword: String,
        newPassword: String,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.updatePassword(oldPassword, newPassword)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = "密码修改成功"
                        )
                    }
                    onSuccess()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = error.message ?: "密码修改失败"
                        )
                    }
                }
        }
    }

    fun updateNotificationPreferences(value: NotificationPreferences) {
        notificationPreferencesManager.save(value)
        _uiState.update { it.copy(notificationPreferences = value) }
    }

    fun logout(onComplete: () -> Unit) {
        sessionManager.clearSession()
        _uiState.value = MainUiState(
            notificationPreferences = notificationPreferencesManager.load()
        )
        onComplete()
    }

    fun consumeMessage() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    private fun showError(error: Throwable) {
        _uiState.update { it.copy(errorMessage = error.message ?: "请求失败") }
    }

    private fun showSubmitError(error: Throwable) {
        _uiState.update {
            it.copy(
                isSubmitting = false,
                errorMessage = error.message ?: "操作失败"
            )
        }
    }

    private fun resolveCurrentUser(
        remote: User?,
        fallback: User?
    ): User? {
        val sessionUser = sessionManager.currentUser() ?: return fallback
        if (remote != null && remote.id == sessionUser.id) {
            sessionManager.updateCachedUser(remote)
            return remote
        }
        return fallback ?: sessionUser.toUser()
    }

    private fun LoginUser.toUser(): User =
        User(
            id = id,
            username = username,
            nickname = nickname,
            avatarUrl = avatarUrl,
            role = role
        )
}

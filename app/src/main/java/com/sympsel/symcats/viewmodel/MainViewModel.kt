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
import com.sympsel.symcats.model.LoginUser
import com.sympsel.symcats.model.Pet
import com.sympsel.symcats.model.PetCategory
import com.sympsel.symcats.model.User
import com.sympsel.symcats.model.UserOverview
import com.sympsel.symcats.model.UserProfileUpdateRequest
import com.sympsel.symcats.model.enums.AdoptionStatus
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

package com.sympsel.symcats.viewmodel

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sympsel.symcats.data.local.NotificationPreferences
import com.sympsel.symcats.data.local.NotificationPreferencesManager
import com.sympsel.symcats.data.local.SessionEvents
import com.sympsel.symcats.data.local.SessionManager
import com.sympsel.symcats.data.repository.SymcatsRepository
import com.sympsel.symcats.model.AdminDashboardSummary
import com.sympsel.symcats.model.AdoptionApplication
import com.sympsel.symcats.model.Announcement
import com.sympsel.symcats.model.Consultation
import com.sympsel.symcats.model.CreateAdoptionApplicationRequest
import com.sympsel.symcats.model.CreateAnnouncementRequest
import com.sympsel.symcats.model.CreateConsultationRequest
import com.sympsel.symcats.model.CreatePetRequest
import com.sympsel.symcats.model.LoginUser
import com.sympsel.symcats.model.Pet
import com.sympsel.symcats.model.PetCategory
import com.sympsel.symcats.model.PetCategoryRequest
import com.sympsel.symcats.model.User
import com.sympsel.symcats.model.UserOverview
import com.sympsel.symcats.model.UserProfileUpdateRequest
import com.sympsel.symcats.model.UpdatePetRequest
import com.sympsel.symcats.model.UpdateAnnouncementRequest
import com.sympsel.symcats.model.enums.AdoptionStatus
import com.sympsel.symcats.model.enums.AnnouncementStatus
import com.sympsel.symcats.model.enums.ConsultStatus
import com.sympsel.symcats.model.enums.FilePurpose
import com.sympsel.symcats.model.enums.PetPublishStatus
import com.sympsel.symcats.model.enums.UserStatus
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 主界面的统一 UI 状态。
 *
 * - 同时承载普通用户、管理员、当前用户和一次性消息，减少跨页面状态分散，即状态提升;
 * - 保证该状态及时从数据库更新作为数据唯一真源。
 */
data class MainUiState(
    val pets: List<Pet> = emptyList(),
    val petSearchResults: List<Pet> = emptyList(),
    val petSearchPage: Int = 0,
    val petSearchHasMore: Boolean = false,
    val isLoadingPetPage: Boolean = false,
    val categories: List<PetCategory> = emptyList(),
    val announcements: List<Announcement> = emptyList(),
    val applications: List<AdoptionApplication> = emptyList(),
    val consultations: List<Consultation> = emptyList(),
    val publicConsultations: List<Consultation> = emptyList(),
    val currentUser: User? = null,
    val overview: UserOverview? = null,
    val dashboard: AdminDashboardSummary? = null,
    val pendingApplications: List<AdoptionApplication> = emptyList(),
    val adminPets: List<Pet> = emptyList(),
    val adminCategories: List<PetCategory> = emptyList(),
    val adminAnnouncements: List<Announcement> = emptyList(),
    val adminConsultations: List<Consultation> = emptyList(),
    val adminUsers: List<User> = emptyList(),
    val notificationPreferences: NotificationPreferences =
        NotificationPreferences(),
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isUploadingImage: Boolean = false,
    val sessionExpired: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

/**
 * 加载各页面所需数据的响应结果
 */
private data class MainLoadResults(
    val pets: Result<List<Pet>>,
    val categories: Result<List<PetCategory>>,
    val announcements: Result<List<Announcement>>,
    val applications: Result<List<AdoptionApplication>>,
    val consultations: Result<List<Consultation>>,
    val currentUser: Result<User>,
    val overview: Result<UserOverview>
)

private data class ImageUploadPayload(
    val bytes: ByteArray,
    val fileName: String,
    val contentType: String
)

/**
 * 主界面业务协调器。
 *
 * 负责聚合首页数据、执行用户与管理员操作、维护提交状态，并同步本地会话中的用户摘要。
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SymcatsRepository()
    private val sessionManager = SessionManager(application)
    private val notificationPreferencesManager =
        NotificationPreferencesManager(application)
    private var petSearchGeneration = 0

    // 存放页面数据的盒子，响应式更新 UI 状态
    private val _uiState = MutableStateFlow(
        MainUiState(
            currentUser = sessionManager.currentUser()?.toUser(),
            notificationPreferences = notificationPreferencesManager.load()
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            SessionEvents.expired.collect {
                _uiState.update {
                    it.copy(
                        currentUser = null,
                        overview = null,
                        applications = emptyList(),
                        consultations = emptyList(),
                        sessionExpired = true
                    )
                }
            }
        }
        refreshAll()
    }

    /**
     * 并行刷新首页、个人中心和管理端共享的基础数据。
     */
    fun refreshAll() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            if (sessionManager.currentUser() == null) {
                val publicResults = coroutineScope {
                    val pets = async { repository.getAvailablePets() }
                    val categories = async { repository.getCategories() }
                    val announcements = async {
                        repository.getPublishedAnnouncements()
                    }
                    Triple(
                        pets.await(),
                        categories.await(),
                        announcements.await()
                    )
                }
                _uiState.update {
                    it.copy(
                        pets = publicResults.first.getOrNull() ?: it.pets,
                        categories = publicResults.second.getOrNull()
                            ?: it.categories,
                        announcements = publicResults.third.getOrNull()
                            ?: it.announcements,
                        applications = emptyList(),
                        consultations = emptyList(),
                        currentUser = null,
                        overview = null,
                        isLoading = false,
                        errorMessage = publicResults.first.exceptionOrNull()?.message
                            ?: publicResults.second.exceptionOrNull()?.message
                            ?: publicResults.third.exceptionOrNull()?.message
                    )
                }
                return@launch
            }

            /**
             * 创建一个协程异步从数据仓库中获取状态
             */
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

            // 更新 UI 界面的信息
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

    /**
     * 读取、校验并上传图片，成功后把服务端 URL 交给调用方。
     */
    fun uploadImage(
        uri: Uri,
        purpose: FilePurpose,
        onSuccess: (String) -> Unit
    ) {
        if (_uiState.value.isUploadingImage) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(isUploadingImage = true, errorMessage = null)
            }
            val payload = try {
                withContext(Dispatchers.IO) {
                    prepareImageUpload(uri)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isUploadingImage = false,
                        errorMessage = error.message ?: "读取图片失败"
                    )
                }
                return@launch
            }

            repository.uploadImage(
                fileName = payload.fileName,
                contentType = payload.contentType,
                bytes = payload.bytes,
                purpose = purpose
            ).onSuccess { uploadedFile ->
                _uiState.update { it.copy(isUploadingImage = false) }
                onSuccess(uploadedFile.url)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isUploadingImage = false,
                        errorMessage = error.message ?: "图片上传失败"
                    )
                }
            }
        }
    }

    fun searchPets(
        keyword: String,
        categoryId: String?,
        loadMore: Boolean = false
    ) {
        val state = _uiState.value
        if (loadMore && (state.isLoadingPetPage || !state.petSearchHasMore)) {
            return
        }
        if (!loadMore) {
            petSearchGeneration += 1
        }
        val generation = petSearchGeneration
        val page = if (loadMore) state.petSearchPage + 1 else 1
        _uiState.update { it.copy(isLoadingPetPage = true) }
        viewModelScope.launch {
            repository.getAvailablePetPage(
                keyword = keyword,
                categoryId = categoryId,
                page = page,
                size = PET_PAGE_SIZE
            ).onSuccess { response ->
                if (generation != petSearchGeneration) return@onSuccess
                _uiState.update { current ->
                    val combined = if (loadMore) {
                        (current.petSearchResults + response.records)
                            .distinctBy { it.id }
                    } else {
                        response.records
                    }
                    current.copy(
                        petSearchResults = combined,
                        petSearchPage = response.page,
                        petSearchHasMore = response.page < response.pages,
                        isLoadingPetPage = false,
                        errorMessage = null
                    )
                }
            }.onFailure { error ->
                if (generation == petSearchGeneration) {
                    _uiState.update {
                        it.copy(
                            isLoadingPetPage = false,
                            errorMessage = error.message ?: "搜索宠物失败"
                        )
                    }
                }
            }
        }
    }

    /**
     * 刷新当前用户的领养申请。
     */
    fun refreshApplications() {
        if (sessionManager.currentUser() == null) {
            _uiState.update { it.copy(applications = emptyList()) }
            return
        }
        viewModelScope.launch {
            repository.getMyApplications()
                .onSuccess { applications ->
                    _uiState.update { it.copy(applications = applications) }
                }
                .onFailure(::showError)
        }
    }

    /**
     * 刷新当前用户资料和个人统计，并更新本地用户缓存。
     */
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

    /**
     * 刷新当前用户的咨询列表。
     */
    fun refreshConsultations() {
        if (sessionManager.currentUser() == null) {
            _uiState.update { it.copy(consultations = emptyList()) }
            return
        }
        viewModelScope.launch {
            repository.getMyConsultations()
                .onSuccess { consultations ->
                    _uiState.update { it.copy(consultations = consultations) }
                }
                .onFailure(::showError)
        }
    }

    fun refreshPublicConsultations() {
        viewModelScope.launch {
            repository.getPublicConsultations()
                .onSuccess { consultations ->
                    _uiState.update {
                        it.copy(publicConsultations = consultations)
                    }
                }
                .onFailure(::showError)
        }
    }

    /**
     * 并行刷新管理员仪表盘所需的全部数据。
     */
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

    /**
     * 刷新管理员宠物列表。
     */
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

    fun refreshAdminCategories() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getAdminCategories()
            _uiState.update {
                it.copy(
                    adminCategories =
                        result.getOrNull() ?: it.adminCategories,
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    /**
     * 刷新管理员公告列表。
     */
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

    /**
     * 刷新管理员咨询列表。
     */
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

    /**
     * 刷新管理员用户列表。
     */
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

    /**
     * 修改管理员宠物列表中的发布状态并同步列表。
     */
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

    /**
     * 创建宠物，成功后刷新公开与管理员宠物列表。
     */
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

    fun updateAdminPet(
        petId: String,
        request: UpdatePetRequest,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.updatePet(petId, request)
                .onSuccess { updatedPet ->
                    _uiState.update { current ->
                        current.copy(
                            adminPets = current.adminPets.map {
                                if (it.id == updatedPet.id) updatedPet else it
                            },
                            pets = current.pets.map {
                                if (it.id == updatedPet.id) updatedPet else it
                            },
                            isSubmitting = false,
                            successMessage = "宠物资料已更新"
                        )
                    }
                    onSuccess()
                }
                .onFailure(::showSubmitError)
        }
    }

    fun deleteAdminPet(petId: String) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.deletePet(petId)
                .onSuccess {
                    _uiState.update { current ->
                        current.copy(
                            adminPets = current.adminPets.filterNot {
                                it.id == petId
                            },
                            pets = current.pets.filterNot { it.id == petId },
                            isSubmitting = false,
                            successMessage = "宠物已删除"
                        )
                    }
                }
                .onFailure(::showSubmitError)
        }
    }

    /**
     * 替换宠物封面并保留最多 6 张详情图。
     */
    fun updateAdminPetImage(
        pet: Pet,
        imageUrl: String
    ) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.updatePet(
                petId = pet.id,
                request = UpdatePetRequest(
                    name = pet.name,
                    categoryId = pet.category.id,
                    breed = pet.breed,
                    gender = pet.gender,
                    ageMonths = pet.ageMonths,
                    weightKg = pet.weightKg,
                    color = pet.color,
                    healthStatus = pet.healthStatus,
                    vaccinated = pet.vaccinated,
                    sterilized = pet.sterilized,
                    description = pet.description,
                    adoptionRequirements = pet.adoptionRequirements,
                    coverUrl = imageUrl,
                    imageUrls = (
                        listOf(imageUrl) +
                            pet.imageUrls.filterNot { it == imageUrl }
                        ).take(6)
                )
            ).onSuccess { updatedPet ->
                _uiState.update { current ->
                    current.copy(
                        adminPets = current.adminPets.map {
                            if (it.id == updatedPet.id) updatedPet else it
                        },
                        pets = current.pets.map {
                            if (it.id == updatedPet.id) updatedPet else it
                        },
                        isSubmitting = false,
                        successMessage = "${updatedPet.name}的图片已更新"
                    )
                }
            }.onFailure(::showSubmitError)
        }
    }

    /**
     * 创建公告并刷新管理员公告列表。
     */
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

    /**
     * 发布、下线或切换公告状态。
     */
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

    fun updateAdminAnnouncement(
        announcementId: String,
        request: UpdateAnnouncementRequest,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.updateAnnouncement(announcementId, request)
                .onSuccess { updated ->
                    _uiState.update { current ->
                        current.copy(
                            adminAnnouncements =
                                current.adminAnnouncements.map {
                                    if (it.id == updated.id) updated else it
                                },
                            announcements =
                                if (updated.status ==
                                    AnnouncementStatus.PUBLISHED
                                ) {
                                    (
                                        current.announcements.filterNot {
                                            it.id == updated.id
                                        } + updated
                                    ).sortedWith(
                                        compareByDescending<Announcement> {
                                            it.pinned
                                        }.thenByDescending {
                                            it.publishedAt
                                                ?: it.createdAt.orEmpty()
                                        }
                                    )
                                } else {
                                    current.announcements.filterNot {
                                        it.id == updated.id
                                    }
                                },
                            isSubmitting = false,
                            successMessage = "公告内容已更新"
                        )
                    }
                    onSuccess()
                }
                .onFailure(::showSubmitError)
        }
    }

    fun deleteAdminAnnouncement(announcementId: String) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.deleteAnnouncement(announcementId)
                .onSuccess {
                    _uiState.update { current ->
                        current.copy(
                            adminAnnouncements =
                                current.adminAnnouncements.filterNot {
                                    it.id == announcementId
                                },
                            announcements =
                                current.announcements.filterNot {
                                    it.id == announcementId
                                },
                            isSubmitting = false,
                            successMessage = "公告已删除"
                        )
                    }
                }
                .onFailure(::showSubmitError)
        }
    }

    /**
     * 发送管理员回复并刷新相关咨询数据。
     */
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

    /**
     * 将咨询标记为关闭。
     */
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

    /**
     * 启用或禁用用户，并刷新管理员用户列表。
     */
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

    fun createAdminCategory(
        request: PetCategoryRequest,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.createCategory(request)
                .onSuccess { category ->
                    _uiState.update { current ->
                        current.copy(
                            adminCategories =
                                (current.adminCategories + category)
                                    .sortedBy { it.sortOrder },
                            categories = if (category.enabled) {
                                (
                                    current.categories.filterNot {
                                        it.id == category.id
                                    } + category
                                    ).sortedBy { it.sortOrder }
                            } else {
                                current.categories
                            },
                            isSubmitting = false,
                            successMessage = "分类已创建"
                        )
                    }
                    onSuccess()
                }
                .onFailure(::showSubmitError)
        }
    }

    fun updateAdminCategory(
        categoryId: String,
        request: PetCategoryRequest,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.updateCategory(categoryId, request)
                .onSuccess { category ->
                    _uiState.update { current ->
                        current.copy(
                            adminCategories = current.adminCategories.map {
                                if (it.id == category.id) category else it
                            }.sortedBy { it.sortOrder },
                            categories = if (category.enabled) {
                                (current.categories.filterNot {
                                    it.id == category.id
                                } + category).sortedBy { it.sortOrder }
                            } else {
                                current.categories.filterNot {
                                    it.id == category.id
                                }
                            },
                            isSubmitting = false,
                            successMessage = "分类已更新"
                        )
                    }
                    onSuccess()
                }
                .onFailure(::showSubmitError)
        }
    }

    fun deleteAdminCategory(categoryId: String) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.deleteCategory(categoryId)
                .onSuccess {
                    _uiState.update { current ->
                        current.copy(
                            adminCategories =
                                current.adminCategories.filterNot {
                                    it.id == categoryId
                                },
                            categories = current.categories.filterNot {
                                it.id == categoryId
                            },
                            isSubmitting = false,
                            successMessage = "分类已删除"
                        )
                    }
                }
                .onFailure(::showSubmitError)
        }
    }

    /**
     * 提交领养申请，并在成功后刷新用户申请列表。
     */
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

    /**
     * 取消当前用户自己的待审核申请。
     */
    fun cancelApplication(
        applicationId: String,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmitting = true, errorMessage = null)
            }
            repository.cancelApplication(applicationId)
                .onSuccess {
                    _uiState.update { current ->
                        current.copy(
                            applications = current.applications.map {
                                application ->
                                if (application.id == applicationId) {
                                    application.copy(
                                        status = AdoptionStatus.CANCELLED
                                    )
                                } else {
                                    application
                                }
                            },
                            isSubmitting = false,
                            successMessage = "申请已取消"
                        )
                    }
                    onSuccess()
                }
                .onFailure(::showSubmitError)
        }
    }

    /**
     * 发送当前用户咨询回复并刷新咨询详情。
     */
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

    fun createConsultation(
        request: CreateConsultationRequest,
        onSuccess: (String) -> Unit
    ) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.createConsultation(request)
                .onSuccess { consultation ->
                    _uiState.update { current ->
                        current.copy(
                            consultations =
                                listOf(consultation) + current.consultations,
                            isSubmitting = false,
                            successMessage = "咨询提交成功"
                        )
                    }
                    onSuccess(consultation.id)
                }
                .onFailure(::showSubmitError)
        }
    }

    /**
     * 管理员审核领养申请，成功后刷新待审核和宠物数据。
     */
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

    /**
     * 更新个人资料，并把最新用户摘要同步到本地会话缓存。
     */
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

    /**
     * 修改当前用户密码。
     */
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

    /**
     * 保存通知开关并立即更新 UI 状态。
     */
    fun updateNotificationPreferences(value: NotificationPreferences) {
        notificationPreferencesManager.save(value)
        _uiState.update { it.copy(notificationPreferences = value) }
    }

    /**
     * 清除本地会话、重置内存状态，并回调宿主执行登录页跳转。
     */
    fun logout(onComplete: () -> Unit) {
        sessionManager.clearSession()
        _uiState.value = MainUiState(
            notificationPreferences = notificationPreferencesManager.load(),
            sessionExpired = false
        )
        onComplete()
    }

    fun consumeSessionExpired() {
        _uiState.update { it.copy(sessionExpired = false) }
    }

    /**
     * 消费一次性的成功或错误提示，避免重组时重复展示。
     */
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

    private fun prepareImageUpload(uri: Uri): ImageUploadPayload {
        val resolver = getApplication<Application>().contentResolver
        val originalName = resolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                cursor.getString(0)
            } else {
                null
            }
        }
        val originalExtension = originalName
            ?.substringAfterLast('.', "")
            ?.lowercase()
            .orEmpty()
        val contentType = normalizeImageContentType(resolver.getType(uri))
            ?: normalizeImageContentType(
                MimeTypeMap.getSingleton()
                    .getMimeTypeFromExtension(originalExtension)
            )
            ?: throw IllegalArgumentException(
                "仅支持 JPG、PNG、WEBP 图片"
            )
        val allowedExtensions = when (contentType) {
            "image/jpeg" -> setOf("jpg", "jpeg")
            "image/png" -> setOf("png")
            "image/webp" -> setOf("webp")
            else -> emptySet()
        }
        if (allowedExtensions.isEmpty()) {
            throw IllegalArgumentException("仅支持 JPG、PNG、WEBP 图片")
        }
        val defaultExtension = allowedExtensions.first()
        val fileName = if (originalExtension in allowedExtensions) {
            originalName!!
        } else {
            "symcats_${System.currentTimeMillis()}.$defaultExtension"
        }
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalArgumentException("无法读取所选图片")
        if (bytes.isEmpty()) {
            throw IllegalArgumentException("所选图片内容为空")
        }
        if (bytes.size > MAX_IMAGE_SIZE_BYTES) {
            throw IllegalArgumentException("图片大小不能超过 5 MB")
        }
        return ImageUploadPayload(
            bytes = bytes,
            fileName = fileName,
            contentType = contentType
        )
    }

    private fun normalizeImageContentType(value: String?): String? =
        when (value?.lowercase()) {
            "image/jpg", "image/jpeg" -> "image/jpeg"
            "image/png" -> "image/png"
            "image/webp" -> "image/webp"
            else -> null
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

    private companion object {
        const val MAX_IMAGE_SIZE_BYTES = 5 * 1024 * 1024
        const val PET_PAGE_SIZE = 20
    }
}

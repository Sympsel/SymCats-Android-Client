package com.sympsel.symcats.data.repository

import com.google.gson.JsonParser
import com.sympsel.symcats.data.remote.AdoptionApplicationApi
import com.sympsel.symcats.data.remote.AnnouncementApi
import com.sympsel.symcats.data.remote.ApiClient
import com.sympsel.symcats.data.remote.ConsultationApi
import com.sympsel.symcats.data.remote.DashboardApi
import com.sympsel.symcats.data.remote.FileApi
import com.sympsel.symcats.data.remote.PetApi
import com.sympsel.symcats.data.remote.PetCategoryApi
import com.sympsel.symcats.data.remote.UserApi
import com.sympsel.symcats.model.AdminDashboardSummary
import com.sympsel.symcats.model.AdoptionApplication
import com.sympsel.symcats.model.Announcement
import com.sympsel.symcats.model.AnnouncementStatusUpdateRequest
import com.sympsel.symcats.model.ApiResponse
import com.sympsel.symcats.model.Consultation
import com.sympsel.symcats.model.ConsultationReply
import com.sympsel.symcats.model.ConsultationStatusUpdateRequest
import com.sympsel.symcats.model.CreateAdoptionApplicationRequest
import com.sympsel.symcats.model.CreateAnnouncementRequest
import com.sympsel.symcats.model.CreateConsultationReplyRequest
import com.sympsel.symcats.model.CreateConsultationRequest
import com.sympsel.symcats.model.CreatePetRequest
import com.sympsel.symcats.model.Pet
import com.sympsel.symcats.model.PetCategory
import com.sympsel.symcats.model.PetStatusUpdateRequest
import com.sympsel.symcats.model.PasswordUpdateRequest
import com.sympsel.symcats.model.ReviewAdoptionApplicationRequest
import com.sympsel.symcats.model.User
import com.sympsel.symcats.model.UserOverview
import com.sympsel.symcats.model.UserProfileUpdateRequest
import com.sympsel.symcats.model.UserStatusUpdateRequest
import com.sympsel.symcats.model.UploadedFile
import com.sympsel.symcats.model.UpdatePetRequest
import com.sympsel.symcats.model.UpdateAnnouncementRequest
import com.sympsel.symcats.model.PetCategoryRequest
import com.sympsel.symcats.model.PageResponse
import com.sympsel.symcats.model.enums.AdoptionStatus
import com.sympsel.symcats.model.enums.AnnouncementStatus
import com.sympsel.symcats.model.enums.ConsultStatus
import com.sympsel.symcats.model.enums.FilePurpose
import com.sympsel.symcats.model.enums.PetPublishStatus
import com.sympsel.symcats.model.enums.UserStatus
import kotlinx.coroutines.CancellationException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response

/**
 * 应用主要业务数据仓库。
 *
 * 统一封装 Retrofit 请求、后端业务码检查、错误信息和 [Result] 转换，
 * ViewModel 无需直接处理 HTTP 响应结构。
 */
class SymcatsRepository(
    private val petApi: PetApi = ApiClient.petApi,
    private val fileApi: FileApi = ApiClient.fileApi,
    private val petCategoryApi: PetCategoryApi = ApiClient.petCategoryApi,
    private val userApi: UserApi = ApiClient.userApi,
    private val adoptionApplicationApi: AdoptionApplicationApi =
        ApiClient.adoptionApplicationApi,
    private val announcementApi: AnnouncementApi = ApiClient.announcementApi,
    private val consultationApi: ConsultationApi = ApiClient.consultationApi,
    private val dashboardApi: DashboardApi = ApiClient.dashboardApi
) {
    /**
     * 加载最多 100 条待领养宠物，按创建时间倒序排列。
     */
    suspend fun getAvailablePets(): Result<List<Pet>> =
        apiRequest("加载宠物") {
            petApi.listPublicPets(
                keyword = null,
                categoryId = null,
                gender = null,
                healthStatus = null,
                status = PetPublishStatus.AVAILABLE,
                page = 1,
                size = 100,
                sortBy = "createdAt",
                sortOrder = "desc"
            )
        }.map { it.records }

    /**
     * 获取非下线的宠物
     */
    suspend fun getAvailablePetPage(
        keyword: String?,
        categoryId: String?,
        page: Int,
        size: Int
    ): Result<PageResponse<Pet>> =
        apiRequest("搜索宠物") {
            petApi.listPublicPets(
                keyword = keyword?.trim()?.takeIf { it.isNotBlank() },
                categoryId = categoryId,
                gender = null,
                healthStatus = null,
                status = PetPublishStatus.AVAILABLE,
                page = page,
                size = size,
                sortBy = "createdAt",
                sortOrder = "desc"
            )
        }

    suspend fun getPet(petId: String): Result<Pet> =
        apiRequest("加载宠物详情") { petApi.getPublicPet(petId) }

    suspend fun getCategories(): Result<List<PetCategory>> =
        apiRequest("加载宠物分类") { petCategoryApi.listCategories() }

    suspend fun getAdminCategories(): Result<List<PetCategory>> =
        apiRequest("加载分类管理数据") {
            petCategoryApi.listAdminCategories()
        }

    suspend fun createCategory(
        request: PetCategoryRequest
    ): Result<PetCategory> =
        apiRequest("创建宠物分类") {
            petCategoryApi.createCategory(request)
        }

    suspend fun updateCategory(
        categoryId: String,
        request: PetCategoryRequest
    ): Result<PetCategory> =
        apiRequest("更新宠物分类") {
            petCategoryApi.updateCategory(categoryId, request)
        }

    suspend fun deleteCategory(categoryId: String): Result<Unit> =
        apiUnitRequest("删除宠物分类") {
            petCategoryApi.deleteCategory(categoryId)
        }

    /**
     * 加载当前 Token 对应的用户资料
     */
    suspend fun getCurrentUser(): Result<User> =
        apiRequest("加载个人资料") { userApi.getCurrentUser() }

    /**
     * 将内存中的图片编码为 multipart 请求并上传
     */
    suspend fun uploadImage(
        fileName: String,
        contentType: String,
        bytes: ByteArray,
        purpose: FilePurpose
    ): Result<UploadedFile> =
        apiRequest("上传图片") {
            val filePart = MultipartBody.Part.createFormData(
                name = "file",
                filename = fileName,
                body = bytes.toRequestBody(contentType.toMediaType())
            )
            fileApi.uploadImage(
                file = filePart,
                purpose = purpose.dbValue.toRequestBody(
                    "text/plain".toMediaType()
                )
            )
        }

    /**
     * 更新当前用户允许自行修改的资料字段。
     */
    suspend fun updateCurrentUser(
        request: UserProfileUpdateRequest
    ): Result<User> =
        apiRequest("更新个人资料") { userApi.updateCurrentUser(request) }

    /**
     * 校验旧密码并修改当前用户密码。
     */
    suspend fun updatePassword(
        oldPassword: String,
        newPassword: String
    ): Result<Unit> =
        apiActionRequest("修改密码") {
            userApi.updatePassword(
                PasswordUpdateRequest(
                    oldPassword = oldPassword,
                    newPassword = newPassword
                )
            )
        }

    /**
     * 加载“我的”页面的申请和咨询统计。
     */
    suspend fun getOverview(): Result<UserOverview> =
        apiRequest("加载个人统计") { userApi.getOverview() }

    /**
     * 加载当前用户全部领养申请。
     */
    suspend fun getMyApplications(): Result<List<AdoptionApplication>> =
        apiRequest("加载领养申请") {
            adoptionApplicationApi.listMyApplications(
                status = null,
                page = 1,
                size = 100,
                sortBy = "createdAt",
                sortOrder = "desc"
            )
        }.map { it.records }

    /**
     * 提交领养申请。
     */
    suspend fun createApplication(
        request: CreateAdoptionApplicationRequest
    ): Result<AdoptionApplication> =
        apiRequest("提交领养申请") {
            adoptionApplicationApi.createApplication(request)
        }

    /**
     * 取消当前用户自己的待审核领养申请。
     */
    suspend fun cancelApplication(applicationId: String): Result<Unit> =
        apiUnitRequest("取消领养申请") {
            adoptionApplicationApi.cancelApplication(applicationId)
        }

    /**
     * 加载已发布公告，按发布时间倒序排列。
     */
    suspend fun getPublishedAnnouncements(): Result<List<Announcement>> =
        apiRequest("加载公告") {
            announcementApi.listPublishedAnnouncements(
                keyword = null,
                page = 1,
                size = 100,
                sortBy = "publishedAt",
                sortOrder = "desc"
            )
        }.map { it.records }

    /**
     * 加载当前用户自己的咨询列表。
     */
    suspend fun getMyConsultations(): Result<List<Consultation>> =
        apiRequest("加载咨询") {
            consultationApi.listMyConsultations(
                status = null,
                page = 1,
                size = 100,
                sortBy = "createdAt",
                sortOrder = "desc"
            )
        }.map { it.records }

    suspend fun getPublicConsultations(): Result<List<Consultation>> =
        apiRequest("加载公开问答") {
            consultationApi.listPublicConsultations(
                category = null,
                keyword = null,
                page = 1,
                size = 100,
                sortBy = "lastReplyAt",
                sortOrder = "desc"
            )
        }.map { it.records }

    suspend fun createConsultation(
        request: CreateConsultationRequest
    ): Result<Consultation> =
        apiRequest("提交咨询") {
            consultationApi.createConsultation(request)
        }

    /**
     * 用户为自己的咨询追加回复。
     */
    suspend fun addConsultationReply(
        consultationId: String,
        content: String
    ): Result<ConsultationReply> =
        apiRequest("发送咨询回复") {
            consultationApi.addUserReply(
                consultationId,
                CreateConsultationReplyRequest(content)
            )
        }

    /**
     * 加载管理员仪表盘统计数据。
     */
    suspend fun getAdminSummary(): Result<AdminDashboardSummary> =
        apiRequest("加载后台统计") { dashboardApi.getSummary() }

    /**
     * 加载管理员可见的全部宠物。
     */
    suspend fun getAdminPets(): Result<List<Pet>> =
        apiRequest("加载宠物管理数据") {
            petApi.listAdminPets(
                keyword = null,
                categoryId = null,
                gender = null,
                healthStatus = null,
                status = null,
                page = 1,
                size = 100,
                sortBy = "createdAt",
                sortOrder = "desc"
            )
        }.map { it.records }

    /**
     * 切换宠物发布状态。
     */
    suspend fun updatePetStatus(
        petId: String,
        status: PetPublishStatus
    ): Result<Pet> =
        apiRequest("更新宠物状态") {
            petApi.updatePetStatus(
                petId = petId,
                request = PetStatusUpdateRequest(status)
            )
        }

    /**
     * 创建宠物及其图片记录。
     */
    suspend fun createPet(request: CreatePetRequest): Result<Pet> =
        apiRequest("创建宠物") {
            petApi.createPet(request)
        }

    /**
     * 更新宠物详情和图片集合。
     */
    suspend fun updatePet(
        petId: String,
        request: UpdatePetRequest
    ): Result<Pet> =
        apiRequest("更新宠物") {
            petApi.updatePet(petId, request)
        }

    suspend fun deletePet(petId: String): Result<Unit> =
        apiUnitRequest("删除宠物") {
            petApi.deletePet(petId)
        }

    /**
     * 加载包含草稿和下线内容的管理员公告列表。
     */
    suspend fun getAdminAnnouncements(): Result<List<Announcement>> =
        apiRequest("加载公告管理数据") {
            announcementApi.listAdminAnnouncements(
                keyword = null,
                status = null,
                pinned = null,
                page = 1,
                size = 100,
                sortBy = "createdAt",
                sortOrder = "desc"
            )
        }.map { it.records }

    /**
     * 创建公告草稿或已发布公告。
     */
    suspend fun createAnnouncement(
        request: CreateAnnouncementRequest
    ): Result<Announcement> =
        apiRequest("创建公告") {
            announcementApi.createAnnouncement(request)
        }

    /**
     * 发布、下线或重新切换公告状态。
     */
    suspend fun updateAnnouncementStatus(
        announcementId: String,
        status: AnnouncementStatus
    ): Result<Announcement> =
        apiRequest("更新公告状态") {
            announcementApi.updateAnnouncementStatus(
                announcementId = announcementId,
                request = AnnouncementStatusUpdateRequest(status)
            )
        }

    suspend fun updateAnnouncement(
        announcementId: String,
        request: UpdateAnnouncementRequest
    ): Result<Announcement> =
        apiRequest("更新公告") {
            announcementApi.updateAnnouncement(announcementId, request)
        }

    suspend fun deleteAnnouncement(announcementId: String): Result<Unit> =
        apiUnitRequest("删除公告") {
            announcementApi.deleteAnnouncement(announcementId)
        }

    /**
     * 加载管理员可见的全部咨询。
     */
    suspend fun getAdminConsultations(): Result<List<Consultation>> =
        apiRequest("加载咨询管理数据") {
            consultationApi.listAllConsultations(
                status = null,
                visibility = null,
                category = null,
                keyword = null,
                page = 1,
                size = 100,
                sortBy = "createdAt",
                sortOrder = "desc"
            )
        }.map { it.records }

    /**
     * 管理员回复指定咨询。
     */
    suspend fun addAdminConsultationReply(
        consultationId: String,
        content: String
    ): Result<ConsultationReply> =
        apiRequest("发送管理员回复") {
            consultationApi.addAdminReply(
                consultationId = consultationId,
                request = CreateConsultationReplyRequest(content)
            )
        }

    /**
     * 修改咨询处理状态。
     */
    suspend fun updateConsultationStatus(
        consultationId: String,
        status: ConsultStatus
    ): Result<Consultation> =
        apiRequest("更新咨询状态") {
            consultationApi.updateConsultationStatus(
                consultationId = consultationId,
                request = ConsultationStatusUpdateRequest(status)
            )
        }

    /**
     * 加载管理员用户列表。
     */
    suspend fun getAdminUsers(): Result<List<User>> =
        apiRequest("加载用户管理数据") {
            userApi.listUsers(
                keyword = null,
                role = null,
                status = null,
                page = 1,
                size = 100,
                sortBy = "createdAt",
                sortOrder = "desc"
            )
        }.map { it.records }

    /**
     * 启用或禁用指定用户。
     */
    suspend fun updateUserStatus(
        userId: String,
        status: UserStatus
    ): Result<User> =
        apiRequest("更新用户状态") {
            userApi.updateUserStatus(
                userId = userId,
                request = UserStatusUpdateRequest(status)
            )
        }

    /**
     * 加载待审核领养申请，按创建时间升序排列以保持处理顺序。
     */
    suspend fun getPendingApplications(): Result<List<AdoptionApplication>> =
        apiRequest("加载待审核申请") {
            adoptionApplicationApi.listAllApplications(
                status = AdoptionStatus.PENDING,
                petId = null,
                applicantKeyword = null,
                createdFrom = null,
                createdTo = null,
                page = 1,
                size = 100,
                sortBy = "createdAt",
                sortOrder = "asc"
            )
        }.map { it.records }

    /**
     * 通过或拒绝指定领养申请。
     */
    suspend fun reviewApplication(
        applicationId: String,
        status: AdoptionStatus,
        reviewRemark: String?
    ): Result<AdoptionApplication> =
        apiRequest("审核领养申请") {
            adoptionApplicationApi.reviewApplication(
                applicationId,
                ReviewAdoptionApplicationRequest(
                    status = status,
                    reviewRemark = reviewRemark
                )
            )
        }

    /**
     * 请求的封装
     *
     * @param operation 操作的中文名称
     * @param call 具体请求操作
     */
    private suspend fun <T> apiRequest(
        operation: String,
        call: suspend () -> Response<ApiResponse<T>>
    ): Result<T> = try {
        val response = call()
        if (!response.isSuccessful) {
            Result.failure(ApiException(response.resolveErrorMessage(operation)))
        } else {
            val body = response.body()
                ?: return Result.failure(ApiException("${operation}失败：服务器未返回结果"))
            if (!body.isSuccess) {
                Result.failure(ApiException(body.message.ifBlank { "${operation}失败" }))
            } else {
                val data = body.data
                    ?: return Result.failure(ApiException("${operation}失败：服务器未返回数据"))
                Result.success(data)
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    private suspend fun apiUnitRequest(
        operation: String,
        call: suspend () -> Response<Unit>
    ): Result<Unit> = try {
        val response = call()
        if (response.isSuccessful) {
            Result.success(Unit)
        } else {
            Result.failure(ApiException(response.resolveErrorMessage(operation)))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    private suspend fun apiActionRequest(
        operation: String,
        call: suspend () -> Response<ApiResponse<Any?>>
    ): Result<Unit> = try {
        val response = call()
        if (!response.isSuccessful) {
            Result.failure(ApiException(response.resolveErrorMessage(operation)))
        } else {
            val body = response.body()
            if (body == null || body.isSuccess) {
                Result.success(Unit)
            } else {
                Result.failure(
                    ApiException(body.message.ifBlank { "${operation}失败" })
                )
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}

/**
 * 可向用户展示的业务或网络请求异常。
 */
class ApiException(message: String) : Exception(message)

private fun Response<*>.resolveErrorMessage(operation: String): String {
    val serverMessage = runCatching {
        errorBody()?.string()
            ?.takeIf { it.isNotBlank() }
            ?.let {
                JsonParser.parseString(it)
                    .asJsonObject
                    .get("message")
                    ?.asString
            }
    }.getOrNull()

    return serverMessage?.takeIf { it.isNotBlank() }
        ?: when (code()) {
            400 -> "${operation}参数不正确"
            401 -> "登录状态已失效"
            403 -> "当前操作没有权限"
            404 -> "请求的数据不存在"
            409 -> "当前数据状态不允许执行此操作"
            in 500..599 -> "服务暂时不可用"
            else -> "${operation}失败（HTTP ${code()}）"
        }
}

package com.sympsel.symcats.data.repository

import com.google.gson.JsonParser
import com.sympsel.symcats.data.remote.AdoptionApplicationApi
import com.sympsel.symcats.data.remote.AnnouncementApi
import com.sympsel.symcats.data.remote.ApiClient
import com.sympsel.symcats.data.remote.ConsultationApi
import com.sympsel.symcats.data.remote.DashboardApi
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
import com.sympsel.symcats.model.enums.AdoptionStatus
import com.sympsel.symcats.model.enums.AnnouncementStatus
import com.sympsel.symcats.model.enums.ConsultStatus
import com.sympsel.symcats.model.enums.PetPublishStatus
import com.sympsel.symcats.model.enums.UserStatus
import kotlinx.coroutines.CancellationException
import retrofit2.Response

class SymcatsRepository(
    private val petApi: PetApi = ApiClient.petApi,
    private val petCategoryApi: PetCategoryApi = ApiClient.petCategoryApi,
    private val userApi: UserApi = ApiClient.userApi,
    private val adoptionApplicationApi: AdoptionApplicationApi =
        ApiClient.adoptionApplicationApi,
    private val announcementApi: AnnouncementApi = ApiClient.announcementApi,
    private val consultationApi: ConsultationApi = ApiClient.consultationApi,
    private val dashboardApi: DashboardApi = ApiClient.dashboardApi
) {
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

    suspend fun getPet(petId: String): Result<Pet> =
        apiRequest("加载宠物详情") { petApi.getPublicPet(petId) }

    suspend fun getCategories(): Result<List<PetCategory>> =
        apiRequest("加载宠物分类") { petCategoryApi.listCategories() }

    suspend fun getCurrentUser(): Result<User> =
        apiRequest("加载个人资料") { userApi.getCurrentUser() }

    suspend fun updateCurrentUser(
        request: UserProfileUpdateRequest
    ): Result<User> =
        apiRequest("更新个人资料") { userApi.updateCurrentUser(request) }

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

    suspend fun getOverview(): Result<UserOverview> =
        apiRequest("加载个人统计") { userApi.getOverview() }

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

    suspend fun createApplication(
        request: CreateAdoptionApplicationRequest
    ): Result<AdoptionApplication> =
        apiRequest("提交领养申请") {
            adoptionApplicationApi.createApplication(request)
        }

    suspend fun cancelApplication(applicationId: String): Result<Unit> =
        apiUnitRequest("取消领养申请") {
            adoptionApplicationApi.cancelApplication(applicationId)
        }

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

    suspend fun getAdminSummary(): Result<AdminDashboardSummary> =
        apiRequest("加载后台统计") { dashboardApi.getSummary() }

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

    suspend fun createPet(request: CreatePetRequest): Result<Pet> =
        apiRequest("创建宠物") {
            petApi.createPet(request)
        }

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

    suspend fun createAnnouncement(
        request: CreateAnnouncementRequest
    ): Result<Announcement> =
        apiRequest("创建公告") {
            announcementApi.createAnnouncement(request)
        }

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

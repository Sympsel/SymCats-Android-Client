package com.sympsel.symcats.data.remote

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
import com.sympsel.symcats.model.UploadedFile
import com.sympsel.symcats.model.UpdatePetRequest
import com.sympsel.symcats.model.UpdateAnnouncementRequest
import com.sympsel.symcats.model.PageResponse
import com.sympsel.symcats.model.PasswordUpdateRequest
import com.sympsel.symcats.model.Pet
import com.sympsel.symcats.model.PetCategory
import com.sympsel.symcats.model.PetCategoryRequest
import com.sympsel.symcats.model.PetStatusUpdateRequest
import com.sympsel.symcats.model.ReviewAdoptionApplicationRequest
import com.sympsel.symcats.model.User
import com.sympsel.symcats.model.UserOverview
import com.sympsel.symcats.model.UserProfileUpdateRequest
import com.sympsel.symcats.model.UserStatusUpdateRequest
import com.sympsel.symcats.model.enums.AdoptionStatus
import com.sympsel.symcats.model.enums.ConsultCategory
import com.sympsel.symcats.model.enums.ConsultStatus
import com.sympsel.symcats.model.enums.ConsultVisibility
import com.sympsel.symcats.model.enums.FilePurpose
import com.sympsel.symcats.model.enums.PetGender
import com.sympsel.symcats.model.enums.PetHealthStatus
import com.sympsel.symcats.model.enums.PetPublishStatus
import retrofit2.Response
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * 宠物公开查询和管理员维护接口。
 */
interface PetApi {
    @GET("pets")
    suspend fun listPublicPets(
        @Query("keyword") keyword: String?,
        @Query("categoryId") categoryId: String?,
        @Query("gender") gender: PetGender?,
        @Query("healthStatus") healthStatus: PetHealthStatus?,
        @Query("status") status: PetPublishStatus?,
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("sortBy") sortBy: String,
        @Query("sortOrder") sortOrder: String
    ): Response<ApiResponse<PageResponse<Pet>>>

    @GET("pets/{petId}")
    suspend fun getPublicPet(
        @Path("petId") petId: String
    ): Response<ApiResponse<Pet>>

    @GET("admin/pets")
    suspend fun listAdminPets(
        @Query("keyword") keyword: String?,
        @Query("categoryId") categoryId: String?,
        @Query("gender") gender: PetGender?,
        @Query("healthStatus") healthStatus: PetHealthStatus?,
        @Query("status") status: PetPublishStatus?,
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("sortBy") sortBy: String,
        @Query("sortOrder") sortOrder: String
    ): Response<ApiResponse<PageResponse<Pet>>>

    @PATCH("admin/pets/{petId}")
    suspend fun updatePetStatus(
        @Path("petId") petId: String,
        @Body request: PetStatusUpdateRequest
    ): Response<ApiResponse<Pet>>

    @POST("admin/pets")
    suspend fun createPet(
        @Body request: CreatePetRequest
    ): Response<ApiResponse<Pet>>

    @PUT("admin/pets/{petId}")
    suspend fun updatePet(
        @Path("petId") petId: String,
        @Body request: UpdatePetRequest
    ): Response<ApiResponse<Pet>>

    @DELETE("admin/pets/{petId}")
    suspend fun deletePet(
        @Path("petId") petId: String
    ): Response<Unit>
}

/**
 * 图片上传接口。
 */
interface FileApi {
    @Multipart
    @POST("files/images")
    suspend fun uploadImage(
        @Part file: MultipartBody.Part,
        @Part("purpose") purpose: RequestBody
    ): Response<ApiResponse<UploadedFile>>
}

/**
 * 宠物分类公开查询接口。
 */
interface PetCategoryApi {
    @GET("pet-categories")
    suspend fun listCategories(): Response<ApiResponse<List<PetCategory>>>

    @GET("admin/pet-categories")
    suspend fun listAdminCategories(): Response<ApiResponse<List<PetCategory>>>

    @POST("admin/pet-categories")
    suspend fun createCategory(
        @Body request: PetCategoryRequest
    ): Response<ApiResponse<PetCategory>>

    @PUT("admin/pet-categories/{categoryId}")
    suspend fun updateCategory(
        @Path("categoryId") categoryId: String,
        @Body request: PetCategoryRequest
    ): Response<ApiResponse<PetCategory>>

    @DELETE("admin/pet-categories/{categoryId}")
    suspend fun deleteCategory(
        @Path("categoryId") categoryId: String
    ): Response<Unit>
}

/**
 * 当前用户资料、安全设置和管理员用户管理接口。
 */
interface UserApi {
    @GET("users/me")
    suspend fun getCurrentUser(): Response<ApiResponse<User>>

    @PATCH("users/me")
    suspend fun updateCurrentUser(
        @Body request: UserProfileUpdateRequest
    ): Response<ApiResponse<User>>

    @PUT("users/me/password")
    suspend fun updatePassword(
        @Body request: PasswordUpdateRequest
    ): Response<ApiResponse<Any?>>

    @GET("users/me/overview")
    suspend fun getOverview(): Response<ApiResponse<UserOverview>>

    @GET("admin/users")
    suspend fun listUsers(
        @Query("keyword") keyword: String?,
        @Query("role") role: String?,
        @Query("status") status: String?,
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("sortBy") sortBy: String,
        @Query("sortOrder") sortOrder: String
    ): Response<ApiResponse<PageResponse<User>>>

    @PATCH("admin/users/{userId}")
    suspend fun updateUserStatus(
        @Path("userId") userId: String,
        @Body request: UserStatusUpdateRequest
    ): Response<ApiResponse<User>>
}

/**
 * 领养申请和审核接口。
 */
interface AdoptionApplicationApi {
    @POST("adoption-applications")
    suspend fun createApplication(
        @Body request: CreateAdoptionApplicationRequest
    ): Response<ApiResponse<AdoptionApplication>>

    @GET("users/me/adoption-applications")
    suspend fun listMyApplications(
        @Query("status") status: AdoptionStatus?,
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("sortBy") sortBy: String,
        @Query("sortOrder") sortOrder: String
    ): Response<ApiResponse<PageResponse<AdoptionApplication>>>

    @GET("adoption-applications/{applicationId}")
    suspend fun getApplication(
        @Path("applicationId") applicationId: String
    ): Response<ApiResponse<AdoptionApplication>>

    @DELETE("adoption-applications/{applicationId}")
    suspend fun cancelApplication(
        @Path("applicationId") applicationId: String
    ): Response<Unit>

    @GET("admin/adoption-applications")
    suspend fun listAllApplications(
        @Query("status") status: AdoptionStatus?,
        @Query("petId") petId: String?,
        @Query("applicantKeyword") applicantKeyword: String?,
        @Query("createdFrom") createdFrom: String?,
        @Query("createdTo") createdTo: String?,
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("sortBy") sortBy: String,
        @Query("sortOrder") sortOrder: String
    ): Response<ApiResponse<PageResponse<AdoptionApplication>>>

    @PATCH("admin/adoption-applications/{applicationId}")
    suspend fun reviewApplication(
        @Path("applicationId") applicationId: String,
        @Body request: ReviewAdoptionApplicationRequest
    ): Response<ApiResponse<AdoptionApplication>>
}

/**
 * 公告公开查询和管理员维护接口。
 */
interface AnnouncementApi {
    @GET("announcements")
    suspend fun listPublishedAnnouncements(
        @Query("keyword") keyword: String?,
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("sortBy") sortBy: String,
        @Query("sortOrder") sortOrder: String
    ): Response<ApiResponse<PageResponse<Announcement>>>

    @GET("announcements/{announcementId}")
    suspend fun getAnnouncement(
        @Path("announcementId") announcementId: String
    ): Response<ApiResponse<Announcement>>

    @GET("admin/announcements")
    suspend fun listAdminAnnouncements(
        @Query("keyword") keyword: String?,
        @Query("status") status: String?,
        @Query("pinned") pinned: Boolean?,
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("sortBy") sortBy: String,
        @Query("sortOrder") sortOrder: String
    ): Response<ApiResponse<PageResponse<Announcement>>>

    @POST("admin/announcements")
    suspend fun createAnnouncement(
        @Body request: CreateAnnouncementRequest
    ): Response<ApiResponse<Announcement>>

    @PATCH("admin/announcements/{announcementId}")
    suspend fun updateAnnouncementStatus(
        @Path("announcementId") announcementId: String,
        @Body request: AnnouncementStatusUpdateRequest
    ): Response<ApiResponse<Announcement>>

    @PUT("admin/announcements/{announcementId}")
    suspend fun updateAnnouncement(
        @Path("announcementId") announcementId: String,
        @Body request: UpdateAnnouncementRequest
    ): Response<ApiResponse<Announcement>>

    @DELETE("admin/announcements/{announcementId}")
    suspend fun deleteAnnouncement(
        @Path("announcementId") announcementId: String
    ): Response<Unit>
}

/**
 * 公开咨询、当前用户咨询和管理员回复接口。
 */
interface ConsultationApi {
    @GET("consultations")
    suspend fun listPublicConsultations(
        @Query("category") category: ConsultCategory?,
        @Query("keyword") keyword: String?,
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("sortBy") sortBy: String,
        @Query("sortOrder") sortOrder: String
    ): Response<ApiResponse<PageResponse<Consultation>>>

    @POST("consultations")
    suspend fun createConsultation(
        @Body request: CreateConsultationRequest
    ): Response<ApiResponse<Consultation>>

    @GET("users/me/consultations")
    suspend fun listMyConsultations(
        @Query("status") status: ConsultStatus?,
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("sortBy") sortBy: String,
        @Query("sortOrder") sortOrder: String
    ): Response<ApiResponse<PageResponse<Consultation>>>

    @GET("consultations/{consultationId}")
    suspend fun getConsultation(
        @Path("consultationId") consultationId: String
    ): Response<ApiResponse<Consultation>>

    @POST("consultations/{consultationId}/replies")
    suspend fun addUserReply(
        @Path("consultationId") consultationId: String,
        @Body request: CreateConsultationReplyRequest
    ): Response<ApiResponse<ConsultationReply>>

    @GET("admin/consultations")
    suspend fun listAllConsultations(
        @Query("status") status: ConsultStatus?,
        @Query("visibility") visibility: ConsultVisibility?,
        @Query("category") category: ConsultCategory?,
        @Query("keyword") keyword: String?,
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("sortBy") sortBy: String,
        @Query("sortOrder") sortOrder: String
    ): Response<ApiResponse<PageResponse<Consultation>>>

    @POST("admin/consultations/{consultationId}/replies")
    suspend fun addAdminReply(
        @Path("consultationId") consultationId: String,
        @Body request: CreateConsultationReplyRequest
    ): Response<ApiResponse<ConsultationReply>>

    @PATCH("admin/consultations/{consultationId}")
    suspend fun updateConsultationStatus(
        @Path("consultationId") consultationId: String,
        @Body request: ConsultationStatusUpdateRequest
    ): Response<ApiResponse<Consultation>>
}

/**
 * 管理员仪表盘接口。
 */
interface DashboardApi {
    @GET("admin/dashboard/summary")
    suspend fun getSummary(): Response<ApiResponse<AdminDashboardSummary>>
}

package com.gas.questify.apiservice

import com.gas.questify.modeldata.ApiListResponse
import com.gas.questify.modeldata.ApiResponse
import com.gas.questify.modeldata.BaseResponse
import com.gas.questify.modeldata.ChallengeRequest
import com.gas.questify.modeldata.DataChallenge
import com.gas.questify.modeldata.DataModul
import com.gas.questify.modeldata.DataProgressKelas
import com.gas.questify.modeldata.DataProgressMahasiswa
import com.gas.questify.modeldata.DataUser
import com.gas.questify.modeldata.HasilImportChallengeCsv
import com.gas.questify.modeldata.HasilImportUserCsv
import com.gas.questify.modeldata.HasilSubmitChallenge
import com.gas.questify.modeldata.LoginData
import com.gas.questify.modeldata.LoginRequest
import com.gas.questify.modeldata.RefreshTokenData
import com.gas.questify.modeldata.RefreshTokenRequest
import com.gas.questify.modeldata.SubmitChallengeRequest
import com.gas.questify.modeldata.UserAuthData
import com.gas.questify.modeldata.UserRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

interface ServiceApiQuestify {

    // ================= AUTH =================
    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): ApiResponse<LoginData>

    @POST("api/auth/refresh")
    fun refreshToken(
        @Body request: RefreshTokenRequest
    ): Call<ApiResponse<RefreshTokenData>>

    @POST("api/auth/logout")
    suspend fun logout(
        @Body request: RefreshTokenRequest
    ): BaseResponse

    @GET("api/auth/me")
    suspend fun getMe(): ApiResponse<UserAuthData>

    // ================= USERS (ADMIN) =================
    @GET("api/users")
    suspend fun getAllUsers(
        @Query("search") search: String? = null,
        @Query("role") role: String? = null
    ): ApiListResponse<DataUser>

    @GET("api/users/{id}")
    suspend fun getUserById(
        @Path("id") id: Int
    ): ApiResponse<DataUser>

    @POST("api/users")
    suspend fun createUser(
        @Body request: UserRequest
    ): ApiResponse<DataUser>

    @PUT("api/users/{id}")
    suspend fun updateUser(
        @Path("id") id: Int,
        @Body request: UserRequest
    ): ApiResponse<DataUser>

    @DELETE("api/users/{id}")
    suspend fun deleteUser(
        @Path("id") id: Int
    ): BaseResponse

    @Multipart
    @POST("api/users/import-csv")
    suspend fun importUsersCsv(
        @Part file: MultipartBody.Part
    ): ApiResponse<HasilImportUserCsv>

    // ================= MODULS =================
    @GET("api/moduls")
    suspend fun getAllModuls(
        @Query("search") search: String? = null,
        @Query("nidn") nidn: String? = null
    ): ApiListResponse<DataModul>

    @GET("api/moduls/{id}")
    suspend fun getModulById(
        @Path("id") id: Int
    ): ApiResponse<DataModul>

    @Streaming
    @GET("api/moduls/{id}/download")
    suspend fun downloadModulPdf(
        @Path("id") id: Int
    ): Response<ResponseBody>

    @Multipart
    @POST("api/moduls")
    suspend fun createModul(
        @Part("judul_modul") judulModul: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part fileModul: MultipartBody.Part
    ): ApiResponse<DataModul>

    @Multipart
    @PUT("api/moduls/{id}")
    suspend fun updateModul(
        @Path("id") id: Int,
        @Part("judul_modul") judulModul: RequestBody? = null,
        @Part("deskripsi") deskripsi: RequestBody? = null,
        @Part fileModul: MultipartBody.Part? = null
    ): ApiResponse<DataModul>

    @DELETE("api/moduls/{id}")
    suspend fun deleteModul(
        @Path("id") id: Int
    ): BaseResponse

    // ================= CHALLENGES =================
    @GET("api/challenges")
    suspend fun getAllChallenges(
        @Query("id_modul") idModul: Int? = null,
        @Query("search") search: String? = null,
        @Query("nidn") nidn: String? = null
    ): ApiListResponse<DataChallenge>

    @GET("api/challenges/{id}")
    suspend fun getChallengeById(
        @Path("id") id: Int
    ): ApiResponse<DataChallenge>

    @POST("api/challenges")
    suspend fun createChallenge(
        @Body request: ChallengeRequest
    ): ApiResponse<DataChallenge>

    @PUT("api/challenges/{id}")
    suspend fun updateChallenge(
        @Path("id") id: Int,
        @Body request: ChallengeRequest
    ): ApiResponse<DataChallenge>

    @DELETE("api/challenges/{id}")
    suspend fun deleteChallenge(
        @Path("id") id: Int
    ): BaseResponse

    @POST("api/challenges/{id}/submit")
    suspend fun submitChallenge(
        @Path("id") id: Int,
        @Body request: SubmitChallengeRequest
    ): ApiResponse<HasilSubmitChallenge>

    @Multipart
    @POST("api/challenges/import-csv")
    suspend fun importChallengeCsv(
        @Part("id_modul") idModul: RequestBody,
        @Part("judul_challenge") judulChallenge: RequestBody,
        @Part file: MultipartBody.Part
    ): ApiResponse<HasilImportChallengeCsv>

    // ================= ANALYTICS =================
    @GET("api/analytics/progress")
    suspend fun getClassProgress(
        @Query("id_challenge") idChallenge: Int? = null,
        @Query("id_modul") idModul: Int? = null,
        @Query("kelas") kelas: String? = null,
        @Query("predikat") predikat: String? = null,
        @Query("search") search: String? = null
    ): ApiResponse<DataProgressKelas>

    @GET("api/analytics/my-progress")
    suspend fun getMyProgress(
        @Query("id_challenge") idChallenge: Int? = null,
        @Query("id_modul") idModul: Int? = null,
        @Query("search") search: String? = null
    ): ApiResponse<DataProgressMahasiswa>
}
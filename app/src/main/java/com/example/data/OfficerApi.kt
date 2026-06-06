package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

// ─── API Service Interface ───────────────────────────────────────

interface OfficerApiService {

    @POST("api/auth/login")
    suspend fun login(@Body request: OfficerLoginRequest): Response<OfficerApiResponse<OfficerAuthData>>

    @GET("api/auth/profile")
    suspend fun getProfile(): Response<OfficerApiResponse<OfficerProfileData>>

    @GET("api/officers/{id}/tasks")
    suspend fun getTasks(@Path("id") officerId: Int): Response<OfficerApiResponse<List<OfficerTaskData>>>

    @PUT("api/reports/{id}/status")
    suspend fun updateReportStatus(
        @Path("id") reportId: Int,
        @Body request: OfficerStatusUpdate
    ): Response<OfficerApiResponse<Any>>

    @PUT("api/officers/{id}/status")
    suspend fun updateAvailability(
        @Path("id") officerId: Int,
        @Body request: OfficerAvailabilityUpdate
    ): Response<OfficerApiResponse<Any>>

    @POST("api/officers/{id}/location")
    suspend fun pushLocation(
        @Path("id") officerId: Int,
        @Body request: OfficerLocationPush
    ): Response<OfficerApiResponse<Any>>

    @GET("api/notifications")
    suspend fun getNotifications(
        @Query("page") page: Int = 1
    ): Response<OfficerApiResponse<OfficerPaginatedData<OfficerNotifData>>>

    @PUT("api/notifications/read-all")
    suspend fun markAllNotificationsRead(): Response<OfficerApiResponse<Any>>
}

// ─── Request Models ──────────────────────────────────────────────

@JsonClass(generateAdapter = true)
data class OfficerLoginRequest(val email: String, val password: String)

@JsonClass(generateAdapter = true)
data class OfficerStatusUpdate(val status: String, val notes: String? = null)

@JsonClass(generateAdapter = true)
data class OfficerAvailabilityUpdate(
    @Json(name = "availability_status") val availabilityStatus: String
)

@JsonClass(generateAdapter = true)
data class OfficerLocationPush(
    val latitude: Double,
    val longitude: Double,
    @Json(name = "accuracy_meters") val accuracyMeters: Double? = null,
    val heading: Double? = null,
    @Json(name = "speed_kmh") val speedKmh: Double? = null
)

// ─── Response Models ─────────────────────────────────────────────

@JsonClass(generateAdapter = true)
data class OfficerApiResponse<T>(
    val status: String,
    val message: String,
    val data: T?
)

@JsonClass(generateAdapter = true)
data class OfficerPaginatedData<T>(
    val data: List<T>,
    val total: Int,
    @Json(name = "unread_count") val unreadCount: Int? = null
)

@JsonClass(generateAdapter = true)
data class OfficerAuthData(
    val token: String,
    val user: OfficerUserData,
    val role: String
)

@JsonClass(generateAdapter = true)
data class OfficerUserData(
    val id: Int,
    @Json(name = "full_name") val fullName: String,
    val email: String,
    val phone: String? = null,
    @Json(name = "avatar_url") val avatarUrl: String? = null
)

@JsonClass(generateAdapter = true)
data class OfficerProfileData(
    val id: Int,
    @Json(name = "full_name") val fullName: String,
    val email: String,
    val role: String? = null,
    @Json(name = "officer_profile") val officerProfile: OfficerDetailData? = null
)

@JsonClass(generateAdapter = true)
data class OfficerDetailData(
    val id: Int,
    @Json(name = "badge_number") val badgeNumber: String? = null,
    val department: String? = null,
    @Json(name = "availability_status") val availabilityStatus: String? = null,
    @Json(name = "efficiency_score") val efficiencyScore: Double? = null
)

@JsonClass(generateAdapter = true)
data class OfficerTaskData(
    val id: Int,
    val title: String,
    val description: String? = null,
    val address: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val status: String? = null,
    val priority: String? = null,
    @Json(name = "category_name") val categoryName: String? = null,
    @Json(name = "district_name") val districtName: String? = null,
    @Json(name = "report_number") val reportNumber: String? = null
)

@JsonClass(generateAdapter = true)
data class OfficerNotifData(
    val id: Int,
    val title: String,
    val message: String,
    val type: String? = null,
    val priority: String? = null,
    @Json(name = "read_at") val readAt: String? = null,
    @Json(name = "created_at") val createdAt: String? = null
)

// ─── API Client Singleton ────────────────────────────────────────

object OfficerApiClient {
    private const val BASE_URL = "http://10.0.2.2:8080/"

    private var token: String? = null
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        prefs = context.getSharedPreferences("officer_auth", Context.MODE_PRIVATE)
        token = prefs?.getString("jwt_token", null)
    }

    fun setToken(newToken: String?) {
        token = newToken
        prefs?.edit()?.apply {
            if (newToken != null) putString("jwt_token", newToken) else remove("jwt_token")
            apply()
        }
    }

    fun getToken(): String? = token
    fun isLoggedIn(): Boolean = !token.isNullOrBlank()

    fun clearAuth() {
        token = null
        prefs?.edit()?.clear()?.apply()
    }

    fun saveOfficerInfo(user: OfficerUserData, role: String) {
        prefs?.edit()?.apply {
            putInt("officer_user_id", user.id)
            putString("officer_name", user.fullName)
            putString("officer_email", user.email)
            putString("officer_role", role)
            apply()
        }
    }

    fun getOfficerId(): Int = prefs?.getInt("officer_profile_id", 0) ?: 0
    fun setOfficerProfileId(id: Int) { prefs?.edit()?.putInt("officer_profile_id", id)?.apply() }
    fun getOfficerName(): String = prefs?.getString("officer_name", "") ?: ""

    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val authInterceptor = Interceptor { chain ->
        val requestBuilder = chain.request().newBuilder()
        token?.let { requestBuilder.addHeader("Authorization", "Bearer $it") }
        requestBuilder.addHeader("Accept", "application/json")
        requestBuilder.addHeader("Content-Type", "application/json")
        chain.proceed(requestBuilder.build())
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val api: OfficerApiService = retrofit.create(OfficerApiService::class.java)
}

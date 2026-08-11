package com.vocabapp.data.api

import com.vocabapp.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // ===== 认证 =====

    @POST("api/auth/register")
    suspend fun register(
        @Body request: RegisterRequest,
    ): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest,
    ): Response<AuthResponse>

    @POST("api/auth/send-code")
    suspend fun sendCode(
        @Body request: SendCodeRequest,
    ): Response<SendCodeResponse>

    @POST("api/auth/phone-login")
    suspend fun phoneLogin(
        @Body request: PhoneLoginRequest,
    ): Response<AuthResponse>

    @GET("api/auth/profile")
    suspend fun getProfile(): Response<UserResponse>

    // ===== 单词 =====

    @GET("api/words")
    suspend fun getWords(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("category") category: String? = null,
        @Query("difficulty") difficulty: Int? = null,
        @Query("search") search: String? = null,
    ): Response<WordListResponse>

    @GET("api/words/daily")
    suspend fun getDailyWords(
        @Query("limit") limit: Int = 20,
        @Query("type") type: String = "all",
    ): Response<DailyWordsResponse>

    @GET("api/words/{id}")
    suspend fun getWordById(
        @Path("id") id: Int,
    ): Response<WordResponse>

    // ===== 学习进度 =====

    @POST("api/progress/review")
    suspend fun submitReview(
        @Body request: ReviewRequest,
    ): Response<ReviewResponse>

    @GET("api/progress/status")
    suspend fun getProgressStatus(): Response<ProgressStatusResponse>

    @GET("api/progress/today")
    suspend fun getTodayProgress(): Response<TodayProgressResponse>

    // ===== 统计 =====

    @GET("api/stats/summary")
    suspend fun getStatsSummary(): Response<StatsSummaryResponse>

    @GET("api/stats/weekly")
    suspend fun getWeeklyStats(): Response<WeeklyStatsResponse>

    @GET("api/stats/streak")
    suspend fun getStreak(): Response<StreakResponse>
}

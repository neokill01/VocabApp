package com.vocabapp.data.model

import com.google.gson.annotations.SerializedName

// ===== 请求模型 =====

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
)

data class LoginRequest(
    val email: String,
    val password: String,
)

data class ReviewRequest(
    @SerializedName("word_id") val wordId: Int,
    // 0-5
    val quality: Int,
)

data class SendCodeRequest(
    val phone: String,
)

data class PhoneLoginRequest(
    val phone: String,
    val code: String,
)

// ===== 响应模型 =====

data class AuthResponse(
    val message: String,
    val user: User,
    val token: String,
)

data class SendCodeResponse(
    val message: String,
    val expiresIn: Int,
)

data class UserResponse(
    val user: User,
)

data class User(
    val id: Int,
    val username: String,
    val email: String?,
)

data class Word(
    val id: Int,
    val word: String,
    val phonetic: String?,
    @SerializedName("meaning_cn") val meaningCn: String,
    @SerializedName("example_en") val exampleEn: String?,
    @SerializedName("example_cn") val exampleCn: String?,
    val difficulty: Int,
    val category: String?,
    @SerializedName("user_word") val userWord: UserWordInfo? = null,
)

data class UserWordInfo(
    val status: String,
    @SerializedName("ease_factor") val easeFactor: Double? = null,
    @SerializedName("interval_days") val intervalDays: Int? = null,
    @SerializedName("review_count") val reviewCount: Int? = null,
)

data class WordListResponse(
    val words: List<Word>,
    val pagination: Pagination,
)

data class Pagination(
    val total: Int,
    val page: Int,
    val limit: Int,
    @SerializedName("total_pages") val totalPages: Int,
)

data class WordResponse(
    val word: Word,
)

data class DailyWordsResponse(
    val words: List<Word>,
    val total: Int,
)

data class ReviewResponse(
    val message: String,
    @SerializedName("user_word") val userWord: UserWordUpdate,
)

data class UserWordUpdate(
    val status: String,
    @SerializedName("ease_factor") val easeFactor: Double,
    @SerializedName("interval_days") val intervalDays: Int,
    @SerializedName("next_review_at") val nextReviewAt: String,
    @SerializedName("review_count") val reviewCount: Int,
)

data class ProgressStatusResponse(
    @SerializedName("total_words") val totalWords: Int,
    val learned: Int,
    val mastered: Int,
    val learning: Int,
    val review: Int,
    val new: Int,
    val progress: Int,
)

data class TodayProgressResponse(
    val today: TodayRecord,
    @SerializedName("pending_review") val pendingReview: Int,
)

data class TodayRecord(
    @SerializedName("new_words") val newWords: Int,
    @SerializedName("reviewed_words") val reviewedWords: Int,
    @SerializedName("correct_rate") val correctRate: Double?,
    @SerializedName("study_seconds") val studySeconds: Int,
)

data class StatsSummaryResponse(
    @SerializedName("total_words") val totalWords: Int,
    val mastered: Int,
    @SerializedName("mastery_rate") val masteryRate: Int,
    @SerializedName("total_reviews") val totalReviews: Int,
    val accuracy: Int,
    @SerializedName("study_days") val studyDays: Int,
    @SerializedName("study_hours") val studyHours: Double,
)

data class WeeklyStatsResponse(
    val weekly: List<DailyStats>,
)

data class DailyStats(
    val date: String,
    @SerializedName("new_words") val newWords: Int,
    @SerializedName("reviewed_words") val reviewedWords: Int,
    @SerializedName("correct_rate") val correctRate: Double,
    @SerializedName("study_seconds") val studySeconds: Int,
)

data class StreakResponse(
    val streak: Int,
    @SerializedName("max_streak") val maxStreak: Int,
)

package com.vocabapp.data.repository

import com.vocabapp.data.api.RetrofitClient
import com.vocabapp.data.model.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StatsRepository
    @Inject
    constructor(
        private val retrofitClient: RetrofitClient,
    ) {
        suspend fun getProgressStatus(): Result<ProgressStatusResponse> {
            return try {
                val response = retrofitClient.api.getProgressStatus()
                if (response.isSuccessful) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("获取进度失败"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        suspend fun getTodayProgress(): Result<TodayProgressResponse> {
            return try {
                val response = retrofitClient.api.getTodayProgress()
                if (response.isSuccessful) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("获取今日进度失败"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        suspend fun getStatsSummary(): Result<StatsSummaryResponse> {
            return try {
                val response = retrofitClient.api.getStatsSummary()
                if (response.isSuccessful) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("获取统计失败"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        suspend fun getWeeklyStats(): Result<WeeklyStatsResponse> {
            return try {
                val response = retrofitClient.api.getWeeklyStats()
                if (response.isSuccessful) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("获取周统计失败"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        suspend fun getStreak(): Result<StreakResponse> {
            return try {
                val response = retrofitClient.api.getStreak()
                if (response.isSuccessful) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("获取连续天数失败"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

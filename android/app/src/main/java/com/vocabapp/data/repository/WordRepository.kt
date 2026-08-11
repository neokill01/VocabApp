package com.vocabapp.data.repository

import com.vocabapp.data.api.RetrofitClient
import com.vocabapp.data.model.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WordRepository
    @Inject
    constructor(
        private val retrofitClient: RetrofitClient,
    ) {
        suspend fun getWords(
            page: Int = 1,
            limit: Int = 20,
            category: String? = null,
            difficulty: Int? = null,
            search: String? = null,
        ): Result<WordListResponse> {
            return try {
                val response = retrofitClient.api.getWords(page, limit, category, difficulty, search)
                if (response.isSuccessful) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("获取单词列表失败"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        suspend fun getDailyWords(
            limit: Int = 20,
            type: String = "all",
        ): Result<DailyWordsResponse> {
            return try {
                val response = retrofitClient.api.getDailyWords(limit, type)
                if (response.isSuccessful) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("获取每日单词失败"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        suspend fun getWordById(id: Int): Result<Word> {
            return try {
                val response = retrofitClient.api.getWordById(id)
                if (response.isSuccessful) {
                    Result.success(response.body()!!.word)
                } else {
                    Result.failure(Exception("获取单词详情失败"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        suspend fun submitReview(
            wordId: Int,
            quality: Int,
        ): Result<ReviewResponse> {
            return try {
                val response = retrofitClient.api.submitReview(ReviewRequest(wordId, quality))
                if (response.isSuccessful) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("提交复习结果失败"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

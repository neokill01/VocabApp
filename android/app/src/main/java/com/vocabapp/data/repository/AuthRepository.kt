package com.vocabapp.data.repository

import com.vocabapp.data.api.RetrofitClient
import com.vocabapp.data.local.PasswordHasher
import com.vocabapp.data.local.TokenManager
import com.vocabapp.data.model.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository
    @Inject
    constructor(
        private val retrofitClient: RetrofitClient,
        private val tokenManager: TokenManager,
    ) {
        suspend fun register(
            username: String,
            email: String,
            password: String,
        ): Result<AuthResponse> {
            return try {
                val hashedPassword = PasswordHasher.sha256(password)
                val response =
                    retrofitClient.api.register(
                        RegisterRequest(username, email, hashedPassword),
                    )
                if (response.isSuccessful) {
                    val body = response.body()!!
                    tokenManager.saveToken(body.token)
                    tokenManager.saveUserInfo(body.user.username, body.user.email)
                    Result.success(body)
                } else {
                    val error = response.errorBody()?.string() ?: "注册失败"
                    Result.failure(Exception(error))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        suspend fun login(
            email: String,
            password: String,
        ): Result<AuthResponse> {
            return try {
                val hashedPassword = PasswordHasher.sha256(password)
                val response =
                    retrofitClient.api.login(
                        LoginRequest(email, hashedPassword),
                    )
                if (response.isSuccessful) {
                    val body = response.body()!!
                    tokenManager.saveToken(body.token)
                    tokenManager.saveUserInfo(body.user.username, body.user.email)
                    Result.success(body)
                } else {
                    val error = response.errorBody()?.string() ?: "登录失败"
                    Result.failure(Exception(error))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        suspend fun sendCode(phone: String): Result<SendCodeResponse> {
            return try {
                val response = retrofitClient.api.sendCode(SendCodeRequest(phone))
                if (response.isSuccessful) {
                    Result.success(response.body()!!)
                } else {
                    val error = response.errorBody()?.string() ?: "发送验证码失败"
                    Result.failure(Exception(error))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        suspend fun phoneLogin(
            phone: String,
            code: String,
        ): Result<AuthResponse> {
            return try {
                val response = retrofitClient.api.phoneLogin(PhoneLoginRequest(phone, code))
                if (response.isSuccessful) {
                    val body = response.body()!!
                    tokenManager.saveToken(body.token)
                    tokenManager.saveUserInfo(body.user.username, body.user.email ?: "")
                    Result.success(body)
                } else {
                    val error = response.errorBody()?.string() ?: "登录失败"
                    Result.failure(Exception(error))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        suspend fun logout() {
            tokenManager.clearAll()
        }

        suspend fun isLoggedIn(): Boolean {
            var loggedIn = false
            tokenManager.isLoggedIn.collect { loggedIn = it }
            return loggedIn
        }
    }

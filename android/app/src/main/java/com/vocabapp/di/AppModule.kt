package com.vocabapp.di

import android.content.Context
import com.vocabapp.data.api.RetrofitClient
import com.vocabapp.data.local.TTSManager
import com.vocabapp.data.local.TokenManager
import com.vocabapp.data.repository.AuthRepository
import com.vocabapp.data.repository.StatsRepository
import com.vocabapp.data.repository.WordRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideTokenManager(
        @ApplicationContext context: Context,
    ): TokenManager {
        return TokenManager(context)
    }

    @Provides
    @Singleton
    fun provideRetrofitClient(tokenManager: TokenManager): RetrofitClient {
        return RetrofitClient(tokenManager)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(
        retrofitClient: RetrofitClient,
        tokenManager: TokenManager,
    ): AuthRepository {
        return AuthRepository(retrofitClient, tokenManager)
    }

    @Provides
    @Singleton
    fun provideWordRepository(retrofitClient: RetrofitClient): WordRepository {
        return WordRepository(retrofitClient)
    }

    @Provides
    @Singleton
    fun provideStatsRepository(retrofitClient: RetrofitClient): StatsRepository {
        return StatsRepository(retrofitClient)
    }

    @Provides
    @Singleton
    fun provideTTSManager(): TTSManager {
        return TTSManager()
    }
}

package com.vocabapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vocabapp.data.local.TokenManager
import com.vocabapp.data.model.*
import com.vocabapp.data.repository.StatsRepository
import com.vocabapp.data.repository.WordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = false,
    val todayWords: List<Word> = emptyList(),
    val progress: ProgressStatusResponse? = null,
    val todayProgress: TodayProgressResponse? = null,
    val streak: StreakResponse? = null,
    val error: String? = null,
)

@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        private val wordRepository: WordRepository,
        private val statsRepository: StatsRepository,
        private val tokenManager: TokenManager,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(HomeUiState())
        val uiState: StateFlow<HomeUiState> = _uiState

        init {
            loadData()
        }

        fun loadData() {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true)

                // 并行加载数据
                val dailyResult = wordRepository.getDailyWords(limit = 10)
                val progressResult = statsRepository.getProgressStatus()
                val todayResult = statsRepository.getTodayProgress()
                val streakResult = statsRepository.getStreak()

                _uiState.value =
                    _uiState.value.copy(
                        isLoading = false,
                        todayWords = dailyResult.getOrNull()?.words ?: emptyList(),
                        progress = progressResult.getOrNull(),
                        todayProgress = todayResult.getOrNull(),
                        streak = streakResult.getOrNull(),
                    )
            }
        }

        fun refresh() {
            loadData()
        }

        fun logout() {
            runBlocking {
                tokenManager.clearAll()
            }
            _uiState.value = HomeUiState()
        }
    }

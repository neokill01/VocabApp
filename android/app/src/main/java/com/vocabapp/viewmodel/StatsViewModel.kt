package com.vocabapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vocabapp.data.model.StatsSummaryResponse
import com.vocabapp.data.model.StreakResponse
import com.vocabapp.data.model.WeeklyStatsResponse
import com.vocabapp.data.repository.StatsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StatsUiState(
    val isLoading: Boolean = false,
    val summary: StatsSummaryResponse? = null,
    val weeklyStats: WeeklyStatsResponse? = null,
    val streak: StreakResponse? = null,
    val error: String? = null,
)

@HiltViewModel
class StatsViewModel
    @Inject
    constructor(
        private val statsRepository: StatsRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(StatsUiState())
        val uiState: StateFlow<StatsUiState> = _uiState

        init {
            loadStats()
        }

        fun loadStats() {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true)

                val summaryResult = statsRepository.getStatsSummary()
                val weeklyResult = statsRepository.getWeeklyStats()
                val streakResult = statsRepository.getStreak()

                _uiState.value =
                    _uiState.value.copy(
                        isLoading = false,
                        summary = summaryResult.getOrNull(),
                        weeklyStats = weeklyResult.getOrNull(),
                        streak = streakResult.getOrNull(),
                    )
            }
        }

        fun refresh() {
            loadStats()
        }
    }

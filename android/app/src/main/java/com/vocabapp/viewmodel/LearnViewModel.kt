package com.vocabapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vocabapp.data.model.Word
import com.vocabapp.data.repository.WordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LearnUiState(
    val isLoading: Boolean = false,
    val words: List<Word> = emptyList(),
    val currentIndex: Int = 0,
    val isFlipped: Boolean = false,
    val isSubmitting: Boolean = false,
    val completedCount: Int = 0,
    val isSessionComplete: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class LearnViewModel
    @Inject
    constructor(
        private val wordRepository: WordRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(LearnUiState())
        val uiState: StateFlow<LearnUiState> = _uiState

        init {
            loadWords()
        }

        fun loadWords() {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true)
                val result = wordRepository.getDailyWords(limit = 20)
                result.fold(
                    onSuccess = { response ->
                        _uiState.value =
                            _uiState.value.copy(
                                isLoading = false,
                                words = response.words,
                                currentIndex = 0,
                                isFlipped = false,
                                completedCount = 0,
                                isSessionComplete = false,
                            )
                    },
                    onFailure = { e ->
                        _uiState.value =
                            _uiState.value.copy(
                                isLoading = false,
                                error = e.message,
                            )
                    },
                )
            }
        }

        fun flipCard() {
            _uiState.value =
                _uiState.value.copy(
                    isFlipped = !_uiState.value.isFlipped,
                )
        }

        fun submitReview(quality: Int) {
            val state = _uiState.value
            if (state.words.isEmpty() || state.currentIndex >= state.words.size) return

            val currentWord = state.words[state.currentIndex]

            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isSubmitting = true)
                wordRepository.submitReview(currentWord.id, quality)
                _uiState.value = _uiState.value.copy(isSubmitting = false)

                // 移到下一个单词
                val nextIndex = state.currentIndex + 1
                val isComplete = nextIndex >= state.words.size

                _uiState.value =
                    _uiState.value.copy(
                        currentIndex = if (isComplete) state.currentIndex else nextIndex,
                        isFlipped = false,
                        completedCount = state.completedCount + 1,
                        isSessionComplete = isComplete,
                    )
            }
        }

        fun getCurrentWord(): Word? {
            val state = _uiState.value
            return if (state.words.isNotEmpty() && state.currentIndex < state.words.size) {
                state.words[state.currentIndex]
            } else {
                null
            }
        }

        fun getProgress(): Float {
            val state = _uiState.value
            return if (state.words.isEmpty()) {
                0f
            } else {
                state.completedCount.toFloat() / state.words.size
            }
        }

        fun resetSession() {
            loadWords()
        }
    }

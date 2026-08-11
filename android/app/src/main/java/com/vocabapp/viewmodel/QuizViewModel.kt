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

enum class QuizType {
    CHOOSE_MEANING, // 选词义
    SPELLING, // 拼写填空
}

data class QuizQuestion(
    val word: Word,
    // 选项（CHOOSE_MEANING 模式）
    val options: List<String>,
    // 正确答案索引
    val correctIndex: Int,
    // 用户输入（SPELLING 模式）
    val userInput: String = "",
)

data class QuizUiState(
    val isLoading: Boolean = false,
    val quizType: QuizType = QuizType.CHOOSE_MEANING,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val isAnswered: Boolean = false,
    val isCorrect: Boolean = false,
    val correctCount: Int = 0,
    val isComplete: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class QuizViewModel
    @Inject
    constructor(
        private val wordRepository: WordRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(QuizUiState())
        val uiState: StateFlow<QuizUiState> = _uiState

        private var allWords: List<Word> = emptyList()

        init {
            loadWords()
        }

        private fun loadWords() {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true)
                val result = wordRepository.getDailyWords(limit = 50)
                result.fold(
                    onSuccess = { response ->
                        allWords = response.words
                        generateQuiz(_uiState.value.quizType)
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

        fun setQuizType(type: QuizType) {
            generateQuiz(type)
        }

        private fun generateQuiz(type: QuizType) {
            val shuffled = allWords.shuffled().take(10)
            if (shuffled.isEmpty()) {
                _uiState.value = _uiState.value.copy(isLoading = false)
                return
            }

            val questions =
                when (type) {
                    QuizType.CHOOSE_MEANING -> generateChooseMeaningQuestions(shuffled)
                    QuizType.SPELLING -> generateSpellingQuestions(shuffled)
                }

            _uiState.value =
                QuizUiState(
                    isLoading = false,
                    quizType = type,
                    questions = questions,
                    currentIndex = 0,
                )
        }

        private fun generateChooseMeaningQuestions(words: List<Word>): List<QuizQuestion> {
            val allMeanings = allWords.map { it.meaningCn }

            return words.map { word ->
                // 生成 4 个选项：1 个正确 + 3 个干扰项
                val wrongOptions =
                    allMeanings
                        .filter { it != word.meaningCn }
                        .shuffled()
                        .take(3)

                val options = (wrongOptions + word.meaningCn).shuffled()
                val correctIndex = options.indexOf(word.meaningCn)

                QuizQuestion(
                    word = word,
                    options = options,
                    correctIndex = correctIndex,
                )
            }
        }

        private fun generateSpellingQuestions(words: List<Word>): List<QuizQuestion> {
            return words.map { word ->
                QuizQuestion(
                    word = word,
                    options = emptyList(),
                    correctIndex = -1,
                    userInput = "",
                )
            }
        }

        fun selectOption(index: Int) {
            val state = _uiState.value
            if (state.isAnswered || state.questions.isEmpty()) return

            val question = state.questions[state.currentIndex]
            val isCorrect = index == question.correctIndex

            _uiState.value =
                state.copy(
                    selectedOption = index,
                    isAnswered = true,
                    isCorrect = isCorrect,
                    correctCount = if (isCorrect) state.correctCount + 1 else state.correctCount,
                )

            // 提交复习结果
            submitReview(question.word.id, if (isCorrect) 4 else 1)
        }

        fun checkSpelling(input: String) {
            val state = _uiState.value
            if (state.isAnswered || state.questions.isEmpty()) return

            val question = state.questions[state.currentIndex]
            val isCorrect = input.trim().lowercase() == question.word.word.lowercase()

            _uiState.value =
                state.copy(
                    isAnswered = true,
                    isCorrect = isCorrect,
                    correctCount = if (isCorrect) state.correctCount + 1 else state.correctCount,
                )

            submitReview(question.word.id, if (isCorrect) 4 else 1)
        }

        private fun submitReview(
            wordId: Int,
            quality: Int,
        ) {
            viewModelScope.launch {
                wordRepository.submitReview(wordId, quality)
            }
        }

        fun nextQuestion() {
            val state = _uiState.value
            val nextIndex = state.currentIndex + 1
            val isComplete = nextIndex >= state.questions.size

            _uiState.value =
                state.copy(
                    currentIndex = if (isComplete) state.currentIndex else nextIndex,
                    selectedOption = null,
                    isAnswered = false,
                    isCorrect = false,
                    isComplete = isComplete,
                )
        }

        fun resetQuiz() {
            generateQuiz(_uiState.value.quizType)
        }

        fun getProgress(): Float {
            val state = _uiState.value
            return if (state.questions.isEmpty()) {
                0f
            } else {
                (state.currentIndex + 1).toFloat() / state.questions.size
            }
        }
    }

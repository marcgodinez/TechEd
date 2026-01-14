package com.teched.quiz.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teched.quiz.domain.model.Question
import com.teched.quiz.domain.repository.QuizRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuizUiState(
    val isLoading: Boolean = false,
    val questions: List<Question> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val score: Int = 0,
    val isQuizComplete: Boolean = false,
    val selectedOptionIndex: Int? = null,
    val isAnswerCorrect: Boolean? = null
)

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val repository: QuizRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedDatabaseIfNeeded()
        }
    }

    fun startQuiz() {
        viewModelScope.launch {
            _uiState.value = QuizUiState(isLoading = true)
            // Fetch 10 random questions
            val questions = repository.getRandomQuestions(10)
            _uiState.value = QuizUiState(questions = questions)
        }
    }

    fun submitAnswer(optionIndex: Int) {
        val currentState = _uiState.value
        if (currentState.selectedOptionIndex != null) return // Already answered

        val currentQuestion = currentState.questions[currentState.currentQuestionIndex]
        val isCorrect = optionIndex == currentQuestion.correctOptionIndex
        
        _uiState.value = currentState.copy(
            selectedOptionIndex = optionIndex,
            isAnswerCorrect = isCorrect,
            score = if (isCorrect) currentState.score + 1 else currentState.score
        )
    }

    fun nextQuestion() {
        val currentState = _uiState.value
        if (currentState.currentQuestionIndex < currentState.questions.lastIndex) {
            _uiState.value = currentState.copy(
                currentQuestionIndex = currentState.currentQuestionIndex + 1,
                selectedOptionIndex = null,
                isAnswerCorrect = null
            )
        } else {
            _uiState.value = currentState.copy(isQuizComplete = true)
        }
    }
}

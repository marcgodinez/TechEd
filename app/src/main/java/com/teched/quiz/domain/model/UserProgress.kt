package com.teched.quiz.domain.model

data class UserProgress(
    val questionId: String,
    val timesCorrect: Int = 0,
    val timesIncorrect: Int = 0,
    val nextReviewDate: Long = 0 // Timestamp
)

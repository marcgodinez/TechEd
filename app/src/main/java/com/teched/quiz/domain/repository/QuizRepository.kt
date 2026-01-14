package com.teched.quiz.domain.repository

import com.teched.quiz.domain.model.Question
import kotlinx.coroutines.flow.Flow

interface QuizRepository {
    fun getQuestions(): Flow<List<Question>>
    suspend fun getQuestionCount(): Int
    suspend fun getRandomQuestions(limit: Int): List<Question>
    suspend fun seedDatabaseIfNeeded()
}

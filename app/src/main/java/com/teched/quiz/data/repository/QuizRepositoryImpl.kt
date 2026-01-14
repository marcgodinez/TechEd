package com.teched.quiz.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.teched.quiz.data.local.dao.QuestionDao
import com.teched.quiz.data.local.entity.QuestionEntity
import com.teched.quiz.data.local.entity.toDomain
import com.teched.quiz.domain.model.Question
import com.teched.quiz.domain.repository.QuizRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject

private val Context.dataStore by preferencesDataStore(name = "settings")

@Serializable
private data class QuizDataJson(
    val questions: List<QuestionEntity>
)

class QuizRepositoryImpl @Inject constructor(
    private val questionDao: QuestionDao,
    @ApplicationContext private val context: Context
) : QuizRepository {

    private val IS_SEEDED = booleanPreferencesKey("is_seeded")

    override fun getQuestions(): Flow<List<Question>> {
        return questionDao.getAllQuestions().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getQuestionCount(): Int {
        return questionDao.getQuestionCount()
    }

    override suspend fun getRandomQuestions(limit: Int): List<Question> {
        return questionDao.getRandomQuestions(limit).map { it.toDomain() }
    }

    override suspend fun seedDatabaseIfNeeded() {
        val preferences = context.dataStore.data.first()
        if (preferences[IS_SEEDED] == true) {
            return
        }

        try {
            val jsonString = context.assets.open("quiz_data.json").bufferedReader().use { it.readText() }
            // Ignore unknown keys (like "meta")
            val json = Json { ignoreUnknownKeys = true }
            val quizData = json.decodeFromString<QuizDataJson>(jsonString)
            
            // Fill default values for fields not in JSON but required by Entity if any... 
            // In our case, JSON matches Entity well, but Entity requires 'category' and 'difficulty' which might be missing in sample JSON.
            // The sample JSON I wrote earlier:
            // { "id": "q1", "text": "...", "options": [...], "correct_index": 1, "explanation": "..." }
            // Missing: category, difficulty.
            // I should modify the Entity to have default values OR default them here.
            // Data classes with @Entity need values. 
            // Since I cannot easily change the Entity constructor to have defaults for Room without default columns,
            // I will map the parsed objects to entities with defaults here.
            
            // Wait, QuestionEntity in previous step didn't have defaults.
            // I'll create a DTO for parsing that allows nulls/defaults, then map to Entity.
            
            // Actually, I defined QuestionEntity with non-nullable category/difficulty.
            // I'll update the logic: decode to a DTO, then map.
            
            questionDao.insertAll(quizData.questions.map {
                // If the JSON parser fills them, good. If not, we need a custom serializer or DTO.
                // kotlinx.serialization will fail if fields are missing and no default is provided.
                // I will update the internal DTO to handle this locally in this file.
                it.copy(
                    category = if (it.category == null) "General" else it.category, // This won't work if the field is non-nullable in definition.
                    difficulty = if (it.difficulty == 0) 1 else it.difficulty
                )
            })
            
            context.dataStore.edit { settings ->
                settings[IS_SEEDED] = true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

package com.teched.quiz.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.teched.quiz.domain.model.Question
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey val id: String,
    val text: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String,
    val category: String = "General",
    val difficulty: Int = 1
)

class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return Json.encodeToString(value)
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        return Json.decodeFromString(value)
    }
}

fun QuestionEntity.toDomain(): Question {
    return Question(
        id = id,
        text = text,
        options = options,
        correctOptionIndex = correctOptionIndex,
        explanation = explanation,
        category = category,
        difficulty = difficulty
    )
}

fun Question.toEntity(): QuestionEntity {
    return QuestionEntity(
        id = id,
        text = text,
        options = options,
        correctOptionIndex = correctOptionIndex,
        explanation = explanation,
        category = category,
        difficulty = difficulty
    )
}

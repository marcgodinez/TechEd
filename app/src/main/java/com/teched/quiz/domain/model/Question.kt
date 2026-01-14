package com.teched.quiz.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Question(
    val id: String,
    val text: String,
    val options: List<String>, // Kept simple to match JSON exactly for now, mapping in UI if needed, or adhering to prompt
    val correctOptionIndex: Int,
    val explanation: String,
    val category: String = "General",
    val difficulty: Int = 1
)

// Prompt asked for Option model with ID and Text.
// Ideally, we should parse the Strings from JSON into this.
data class Option(
    val id: Int,
    val text: String
)

package com.teched.quiz.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.teched.quiz.ui.viewmodel.QuizUiState

@Composable
fun QuizScreen(
    uiState: QuizUiState,
    onOptionSelected: (Int) -> Unit,
    onNextClicked: () -> Unit
) {
    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Loading...")
        }
        return
    }

    if (uiState.questions.isEmpty()) {
         Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No questions found. Please check database seeding.")
        }
        return
    }

    val question = uiState.questions[uiState.currentQuestionIndex]
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Progress
        Text(
            text = "Question ${uiState.currentQuestionIndex + 1} / ${uiState.questions.size}",
            style = MaterialTheme.typography.labelLarge
        )

        // Question Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Text(
                text = question.text,
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.titleMedium
            )
        }

        // Options
        question.options.forEachIndexed { index, optionText ->
            val isSelected = uiState.selectedOptionIndex == index
            val isCorrect = index == question.correctOptionIndex
            val showResult = uiState.selectedOptionIndex != null

            var containerColor = MaterialTheme.colorScheme.primaryContainer
            
            if (showResult) {
                if (isSelected) {
                    containerColor = if (isCorrect) Color.Green else Color.Red
                } else if (isCorrect) {
                     // Highlight correct answer if user picked wrong
                     containerColor = Color.Green.copy(alpha = 0.5f)
                }
            }

            Button(
                onClick = { onOptionSelected(index) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = containerColor),
                enabled = !showResult // Disable clicks after answering
            ) {
                Text(
                    text = optionText,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        
        // Feedback & Next
        if (uiState.selectedOptionIndex != null) {
            if (uiState.isAnswerCorrect == false) {
                 Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Incorrect!", // Could be better
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                         Text(
                            text = question.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            } else {
                 Text(
                    text = "Correct!",
                    color = Color.Green,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Button(
                onClick = onNextClicked,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Next Question")
            }
        }
    }
}

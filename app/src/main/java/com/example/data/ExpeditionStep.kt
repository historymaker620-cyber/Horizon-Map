package com.example.data

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class ExpeditionStep(
    val id: Int,
    val title: String,
    val description: String,
    val status: String, // "Locked", "Unlocked", "Completed"
    val quizQuestion: QuizQuestion
)

package com.example.play_6sem.model

enum class GameModule(val title: String) {
    WORD("Словоман"),
    MATH("Math Marathon"),
    DETECTIVE("Детектив"),
    DAILY("Daily Challenge")
}

data class ModuleRating(
    val module: GameModule,
    val points: Int
)

data class AppRating(
    val moduleRatings: List<ModuleRating>,
    val totalPoints: Int
)

data class PlayerProgress(
    val wordLevel: Int = 1,
    val mathLevel: Int = 1,
    val detectiveCase: Int = 1,
    val bonusSeconds: Int = 0
)

data class WordLevelConfig(
    val id: Int,
    val mainWord: String,
    val words: List<String>,
    val targetCount: Int,
    val timeLimitSec: Int?,
    val scorePerWord: Int,
    val completionBonus: Int,
    val minLength: Int = 0,
    val requiredLetter: Char? = null,
    val reverseInput: Boolean = false,
    val penalizeRepeat: Boolean = false
)

data class MathTask(
    val expression: String,
    val answer: Int
)

data class MathLevelConfig(
    val id: Int,
    val title: String,
    val tasks: List<MathTask>,
    val perTaskTimeSec: Int,
    val lives: Int,
    val manualInput: Boolean,
    val requiredCorrect: Int,
    val scoreOnPass: Int
)

data class DetectiveCase(
    val id: Int,
    val title: String,
    val story: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val scoreOnPass: Int
)

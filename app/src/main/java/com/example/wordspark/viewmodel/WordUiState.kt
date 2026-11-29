package com.example.wordspark.viewmodel

import com.example.wordspark.data.WordProgressEntity

/**
 * Immutable UI state representing all screen data, quiz feedback, and accessibility preferences.
 */
data class WordUiState(
    val isLoading: Boolean = false,
    val allWords: List<WordProgressEntity> = emptyList(),
    val weakWords: List<WordProgressEntity> = emptyList(),
    val currentWordIndex: Int = 0,
    val selectedDifficulty: String = "All",
    val isLargeTextEnabled: Boolean = false,
    val isTextOnlyModeEnabled: Boolean = false,
    val quizOptions: List<String> = emptyList(),
    val selectedOption: String? = null,
    val isAnswerSubmitted: Boolean = false,
    val isLastAnswerCorrect: Boolean? = null,
    val statusMessage: String? = null
) {
    val filteredWords: List<WordProgressEntity>
        get() = if (selectedDifficulty == "All") {
            allWords
        } else {
            allWords.filter { it.difficulty.equals(selectedDifficulty, ignoreCase = true) }
        }

    val currentWord: WordProgressEntity?
        get() = filteredWords.getOrNull(currentWordIndex)

    val totalCorrectCount: Int
        get() = allWords.sumOf { it.correctCount }

    val totalIncorrectCount: Int
        get() = allWords.sumOf { it.incorrectCount }

    val masteredWordsCount: Int
        get() = allWords.count { it.isMastered }

    val accuracyPercentage: Int
        get() {
            val totalAttempts = totalCorrectCount + totalIncorrectCount
            return if (totalAttempts == 0) 0 else ((totalCorrectCount * 100.0) / totalAttempts).toInt()
        }
}
package com.example.wordspark.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Local Room entity storing minimal vocabulary practice metrics on the device.
 * Follows data minimisation principles by storing only word mastery counts without PII.
 */
@Entity(tableName = "word_progress")
data class WordProgressEntity(
    @PrimaryKey
    val word: String,
    val meaning: String,
    val example: String,
    val phonetic: String,
    val audioUrl: String,
    val difficulty: String,
    val correctCount: Int = 0,
    val incorrectCount: Int = 0,
    val isMastered: Boolean = false
)

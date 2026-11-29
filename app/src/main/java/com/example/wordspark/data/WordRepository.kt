package com.example.wordspark.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository interface abstracting remote dictionary API calls and local Room storage.
 */
interface WordRepository {
    fun getAllWordProgress(): Flow<List<WordProgressEntity>>
    fun getWordsNeedingPractice(): Flow<List<WordProgressEntity>>
    suspend fun ensureSeedWordsInitialized()
    suspend fun syncWordFromApi(word: String, difficulty: String): NetworkResult<WordProgressEntity>
    suspend fun recordQuizAnswer(word: String, isCorrect: Boolean)
    suspend fun resetAllLearningRecords()
}
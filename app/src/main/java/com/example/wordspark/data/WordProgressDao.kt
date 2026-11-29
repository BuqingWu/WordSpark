package com.example.wordspark.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for querying, updating, and clearing local learning records.
 */
@Dao
interface WordProgressDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWord(wordProgress: WordProgressEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllWords(words: List<WordProgressEntity>)

    @Update
    suspend fun updateWord(wordProgress: WordProgressEntity)

    @Query("SELECT * FROM word_progress ORDER BY word ASC")
    fun getAllProgress(): Flow<List<WordProgressEntity>>

    @Query("SELECT * FROM word_progress WHERE incorrectCount > 0 ORDER BY incorrectCount DESC")
    fun getWordsNeedingPractice(): Flow<List<WordProgressEntity>>

    @Query("SELECT * FROM word_progress WHERE word = :word LIMIT 1")
    suspend fun getWordByName(word: String): WordProgressEntity?

    @Query("DELETE FROM word_progress")
    suspend fun deleteAllProgress()
}
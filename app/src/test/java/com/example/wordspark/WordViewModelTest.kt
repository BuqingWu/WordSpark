package com.example.wordspark

import com.example.wordspark.data.NetworkResult
import com.example.wordspark.data.WordProgressEntity
import com.example.wordspark.data.WordRepository
import com.example.wordspark.viewmodel.WordViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Non-GUI unit tests verifying ViewModel business logic, quiz scoring, and privacy reset.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class WordViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepository: FakeWordRepository
    private lateinit var viewModel: WordViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeWordRepository()
        viewModel = WordViewModel(fakeRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialLoad_populatesSeedWordsAndQuizOptions() = runTest {
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertEquals(2, state.allWords.size)
        assertEquals("apple", state.currentWord?.word)
        assertEquals(2, state.quizOptions.size)
    }

    @Test
    fun submitCorrectAnswer_updatesStatisticsAndMastery() = runTest {
        advanceUntilIdle()
        val current = viewModel.uiState.value.currentWord!!

        viewModel.selectQuizOption(current.meaning)
        viewModel.submitQuizAnswer()
        advanceUntilIdle()

        val stateAfterFirst = viewModel.uiState.value
        assertTrue(stateAfterFirst.isAnswerSubmitted)
        assertEquals(true, stateAfterFirst.isLastAnswerCorrect)
        assertEquals(1, stateAfterFirst.totalCorrectCount)
        assertEquals(100, stateAfterFirst.accuracyPercentage)
    }

    @Test
    fun submitIncorrectAnswer_addsWordToWeakWordsList() = runTest {
        advanceUntilIdle()
        val current = viewModel.uiState.value.currentWord!!
        val wrongOption = viewModel.uiState.value.quizOptions.first { it != current.meaning }

        viewModel.selectQuizOption(wrongOption)
        viewModel.submitQuizAnswer()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(false, state.isLastAnswerCorrect)
        assertEquals(1, state.weakWords.size)
        assertEquals(current.word, state.weakWords.first().word)
    }

    @Test
    fun accessibilityAndDifficultySettings_updateUiStateCorrectly() = runTest {
        advanceUntilIdle()

        viewModel.toggleLargeText(true)
        viewModel.toggleTextOnlyMode(true)
        viewModel.selectDifficulty("Medium")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isLargeTextEnabled)
        assertTrue(state.isTextOnlyModeEnabled)
        assertEquals("Medium", state.selectedDifficulty)
        assertEquals(1, state.filteredWords.size)
        assertEquals("curious", state.currentWord?.word)
    }

    @Test
    fun clearAllRecords_resetsScoresAndWeakWords() = runTest {
        advanceUntilIdle()
        val current = viewModel.uiState.value.currentWord!!
        val wrongOption = viewModel.uiState.value.quizOptions.first { it != current.meaning }

        viewModel.selectQuizOption(wrongOption)
        viewModel.submitQuizAnswer()
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.weakWords.size)

        viewModel.clearAllRecords()
        advanceUntilIdle()

        val resetState = viewModel.uiState.value
        assertEquals(0, resetState.totalCorrectCount)
        assertEquals(0, resetState.totalIncorrectCount)
        assertTrue(resetState.weakWords.isEmpty())
    }

    private class FakeWordRepository : WordRepository {
        private val wordsFlow = MutableStateFlow<List<WordProgressEntity>>(emptyList())

        override fun getAllWordProgress(): Flow<List<WordProgressEntity>> = wordsFlow

        override fun getWordsNeedingPractice(): Flow<List<WordProgressEntity>> {
            return wordsFlow.map { list -> list.filter { it.incorrectCount > 0 } }
        }

        override suspend fun ensureSeedWordsInitialized() {
            if (wordsFlow.value.isEmpty()) {
                wordsFlow.value = seedList()
            }
        }

        override suspend fun syncWordFromApi(
            word: String,
            difficulty: String
        ): NetworkResult<WordProgressEntity> {
            val item = WordProgressEntity(
                word = word,
                meaning = "Synced meaning for $word",
                example = "Example with $word",
                phonetic = "/$word/",
                audioUrl = "",
                difficulty = difficulty
            )
            wordsFlow.value = wordsFlow.value + item
            return NetworkResult.Success(item)
        }

        override suspend fun recordQuizAnswer(word: String, isCorrect: Boolean) {
            wordsFlow.value = wordsFlow.value.map { entity ->
                if (entity.word == word) {
                    val newCorrect = if (isCorrect) entity.correctCount + 1 else entity.correctCount
                    val newIncorrect = if (!isCorrect) entity.incorrectCount + 1 else entity.incorrectCount
                    entity.copy(
                        correctCount = newCorrect,
                        incorrectCount = newIncorrect,
                        isMastered = newCorrect >= 2 && newCorrect > newIncorrect
                    )
                } else {
                    entity
                }
            }
        }

        override suspend fun resetAllLearningRecords() {
            wordsFlow.value = seedList()
        }

        private fun seedList(): List<WordProgressEntity> = listOf(
            WordProgressEntity(
                word = "apple",
                meaning = "A round fruit.",
                example = "She ate an apple.",
                phonetic = "/apple/",
                audioUrl = "",
                difficulty = "Easy"
            ),
            WordProgressEntity(
                word = "curious",
                meaning = "Eager to learn.",
                example = "A curious cat.",
                phonetic = "/curious/",
                audioUrl = "",
                difficulty = "Medium"
            )
        )
    }
}
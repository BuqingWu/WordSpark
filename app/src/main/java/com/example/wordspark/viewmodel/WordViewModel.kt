package com.example.wordspark.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordspark.data.NetworkResult
import com.example.wordspark.data.WordProgressEntity
import com.example.wordspark.data.WordRepository
import com.example.wordspark.data.asResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel coordinating vocabulary learning, quizzes, statistics, and ethical settings.
 */
class WordViewModel(
    private val wordRepository: WordRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WordUiState(isLoading = true))
    val uiState: StateFlow<WordUiState> = _uiState.asStateFlow()

    init {
        initializeAndObserveWords()
    }

    private fun initializeAndObserveWords() {
        viewModelScope.launch {
            wordRepository.ensureSeedWordsInitialized()
        }

        viewModelScope.launch {
            wordRepository.getAllWordProgress().asResult().collect { result ->
                when (result) {
                    is NetworkResult.Success -> {
                        val words = result.data
                        _uiState.update { state ->
                            val safeIndex = if (words.isEmpty()) 0 else state.currentWordIndex.coerceIn(0, (state.filteredWords.size - 1).coerceAtLeast(0))
                            val updatedState = state.copy(
                                isLoading = false,
                                allWords = words,
                                currentWordIndex = safeIndex
                            )
                            val options = if (updatedState.quizOptions.isEmpty() && updatedState.currentWord != null) {
                                buildQuizOptions(updatedState.currentWord!!, words)
                            } else {
                                updatedState.quizOptions
                            }
                            updatedState.copy(quizOptions = options)
                        }
                    }
                    is NetworkResult.Error -> {
                        _uiState.update {
                            it.copy(isLoading = false, statusMessage = result.error)
                        }
                    }
                }
            }
        }

        viewModelScope.launch {
            wordRepository.getWordsNeedingPractice().collect { weakList ->
                _uiState.update { it.copy(weakWords = weakList) }
            }
        }
    }

    fun selectDifficulty(difficulty: String) {
        _uiState.update { state ->
            val tempState = state.copy(
                selectedDifficulty = difficulty,
                currentWordIndex = 0,
                selectedOption = null,
                isAnswerSubmitted = false,
                isLastAnswerCorrect = null
            )
            val newOptions = tempState.currentWord?.let {
                buildQuizOptions(it, tempState.allWords)
            } ?: emptyList()
            tempState.copy(quizOptions = newOptions)
        }
    }

    fun toggleLargeText(enabled: Boolean) {
        _uiState.update { it.copy(isLargeTextEnabled = enabled) }
    }

    fun toggleTextOnlyMode(enabled: Boolean) {
        _uiState.update { it.copy(isTextOnlyModeEnabled = enabled) }
    }

    fun selectQuizOption(option: String) {
        if (_uiState.value.isAnswerSubmitted) return
        _uiState.update { it.copy(selectedOption = option) }
    }

    fun submitQuizAnswer() {
        val currentState = _uiState.value
        val activeWord = currentState.currentWord ?: return
        val chosen = currentState.selectedOption ?: return
        if (currentState.isAnswerSubmitted) return

        val isCorrect = chosen == activeWord.meaning
        _uiState.update {
            it.copy(
                isAnswerSubmitted = true,
                isLastAnswerCorrect = isCorrect
            )
        }

        viewModelScope.launch {
            wordRepository.recordQuizAnswer(activeWord.word, isCorrect)
        }
    }

    fun nextWord() {
        _uiState.update { state ->
            val list = state.filteredWords
            if (list.isEmpty()) return@update state
            val nextIndex = (state.currentWordIndex + 1) % list.size
            val nextWordItem = list[nextIndex]
            state.copy(
                currentWordIndex = nextIndex,
                selectedOption = null,
                isAnswerSubmitted = false,
                isLastAnswerCorrect = null,
                quizOptions = buildQuizOptions(nextWordItem, state.allWords),
                statusMessage = null
            )
        }
    }

    fun lookupAndAddWord(rawWord: String, difficulty: String = "Easy") {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, statusMessage = null) }
            when (val result = wordRepository.syncWordFromApi(rawWord, difficulty)) {
                is NetworkResult.Success -> {
                    _uiState.update { state ->
                        val updatedList = state.filteredWords
                        val targetIndex = updatedList.indexOfFirst {
                            it.word.equals(result.data.word, ignoreCase = true)
                        }.coerceAtLeast(0)
                        state.copy(
                            isLoading = false,
                            currentWordIndex = targetIndex,
                            selectedOption = null,
                            isAnswerSubmitted = false,
                            isLastAnswerCorrect = null,
                            quizOptions = buildQuizOptions(result.data, state.allWords),
                            statusMessage = "Synced word: ${result.data.word}"
                        )
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, statusMessage = result.error)
                    }
                }
            }
        }
    }

    fun clearAllRecords() {
        viewModelScope.launch {
            wordRepository.resetAllLearningRecords()
            _uiState.update { state ->
                state.copy(
                    currentWordIndex = 0,
                    selectedOption = null,
                    isAnswerSubmitted = false,
                    isLastAnswerCorrect = null,
                    statusMessage = "All local learning records have been deleted."
                )
            }
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    private fun buildQuizOptions(
        targetWord: WordProgressEntity,
        pool: List<WordProgressEntity>
    ): List<String> {
        val distractors = pool
            .filter { !it.word.equals(targetWord.word, ignoreCase = true) }
            .map { it.meaning }
            .distinct()
            .shuffled()
            .take(2)
        return (distractors + targetWord.meaning).shuffled()
    }
}
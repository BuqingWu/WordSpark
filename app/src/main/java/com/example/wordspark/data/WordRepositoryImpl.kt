package com.example.wordspark.data

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * Concrete implementation of WordRepository coordinating Retrofit API and Room DAO.
 */
class WordRepositoryImpl(
    private val dictionaryApi: DictionaryApi,
    private val wordProgressDao: WordProgressDao,
    private val ioDispatcher: CoroutineDispatcher
) : WordRepository {

    override fun getAllWordProgress(): Flow<List<WordProgressEntity>> {
        return wordProgressDao.getAllProgress()
    }

    override fun getWordsNeedingPractice(): Flow<List<WordProgressEntity>> {
        return wordProgressDao.getWordsNeedingPractice()
    }

    override suspend fun ensureSeedWordsInitialized() {
        withContext(ioDispatcher) {
            val existing = wordProgressDao.getAllProgress().first()
            if (existing.isEmpty()) {
                wordProgressDao.insertAllWords(defaultStarterWords())
            }
        }
    }

    override suspend fun syncWordFromApi(
        word: String,
        difficulty: String
    ): NetworkResult<WordProgressEntity> {
        return withContext(ioDispatcher) {
            val normalizedWord = word.trim().lowercase()
            if (normalizedWord.isEmpty()) {
                return@withContext NetworkResult.Error("Word cannot be empty")
            }

            try {
                val response = dictionaryApi.getWordDetails(normalizedWord)
                if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                    val apiEntry = response.body()!!.first()
                    val firstMeaning = apiEntry.meanings.firstOrNull()
                    val firstDefinition = firstMeaning?.definitions?.firstOrNull()
                    val resolvedMeaning = firstDefinition?.definition
                        ?: "A common English vocabulary word."
                    val resolvedExample = firstDefinition?.example
                        ?: "We can use the word ${apiEntry.word} in a daily sentence."
                    val resolvedPhonetic = apiEntry.phonetic
                        ?: apiEntry.phonetics.firstOrNull { !it.text.isNullOrBlank() }?.text
                        ?: "/${apiEntry.word}/"
                    val resolvedAudio = apiEntry.phonetics
                        .firstOrNull { !it.audio.isNullOrBlank() }
                        ?.audio
                        ?: ""

                    val existing = wordProgressDao.getWordByName(apiEntry.word)
                    val updatedEntity = WordProgressEntity(
                        word = apiEntry.word,
                        meaning = resolvedMeaning,
                        example = resolvedExample,
                        phonetic = resolvedPhonetic,
                        audioUrl = resolvedAudio,
                        difficulty = existing?.difficulty ?: difficulty,
                        correctCount = existing?.correctCount ?: 0,
                        incorrectCount = existing?.incorrectCount ?: 0,
                        isMastered = existing?.isMastered ?: false
                    )
                    wordProgressDao.insertWord(updatedEntity)
                    NetworkResult.Success(updatedEntity)
                } else {
                    NetworkResult.Error("Word not found in dictionary service")
                }
            } catch (e: Exception) {
                NetworkResult.Error(e.message ?: "Network connection unavailable")
            }
        }
    }

    override suspend fun recordQuizAnswer(word: String, isCorrect: Boolean) {
        withContext(ioDispatcher) {
            val existing = wordProgressDao.getWordByName(word) ?: return@withContext
            val newCorrect = if (isCorrect) existing.correctCount + 1 else existing.correctCount
            val newIncorrect = if (!isCorrect) existing.incorrectCount + 1 else existing.incorrectCount
            val mastered = newCorrect >= 2 && newCorrect > newIncorrect

            wordProgressDao.updateWord(
                existing.copy(
                    correctCount = newCorrect,
                    incorrectCount = newIncorrect,
                    isMastered = mastered
                )
            )
        }
    }

    override suspend fun resetAllLearningRecords() {
        withContext(ioDispatcher) {
            wordProgressDao.deleteAllProgress()
            wordProgressDao.insertAllWords(defaultStarterWords())
        }
    }

    private fun defaultStarterWords(): List<WordProgressEntity> {
        return listOf(
            WordProgressEntity(
                word = "apple",
                meaning = "A round fruit with red, yellow, or green skin and firm white flesh.",
                example = "She ate a crisp red apple for lunch.",
                phonetic = "/ˈæp.əl/",
                audioUrl = "",
                difficulty = "Easy"
            ),
            WordProgressEntity(
                word = "bridge",
                meaning = "A structure built over a river, road, or railway to allow people and vehicles to cross.",
                example = "We walked across the wooden bridge over the stream.",
                phonetic = "/brɪdʒ/",
                audioUrl = "",
                difficulty = "Easy"
            ),
            WordProgressEntity(
                word = "planet",
                meaning = "A large round object in space that moves around a star such as the sun.",
                example = "Earth is the third planet from the sun.",
                phonetic = "/ˈplæn.ɪt/",
                audioUrl = "",
                difficulty = "Easy"
            ),
            WordProgressEntity(
                word = "library",
                meaning = "A building or room containing collections of books for people to read or borrow.",
                example = "Students visit the school library every Friday afternoon.",
                phonetic = "/ˈlaɪ.brər.i/",
                audioUrl = "",
                difficulty = "Easy"
            ),
            WordProgressEntity(
                word = "curious",
                meaning = "Eager to know or learn something new about the world.",
                example = "The curious puppy explored every corner of the garden.",
                phonetic = "/ˈkjʊə.ri.əs/",
                audioUrl = "",
                difficulty = "Medium"
            ),
            WordProgressEntity(
                word = "discover",
                meaning = "To find something or learn about something for the first time.",
                example = "Scientists work hard to discover new medicines.",
                phonetic = "/dɪˈskʌv.ər/",
                audioUrl = "",
                difficulty = "Medium"
            ),
            WordProgressEntity(
                word = "harmony",
                meaning = "A state of peaceful agreement and cooperation among people.",
                example = "The classmates worked together in harmony on their art project.",
                phonetic = "/ˈhɑː.mə.ni/",
                audioUrl = "",
                difficulty = "Medium"
            ),
            WordProgressEntity(
                word = "observe",
                meaning = "To watch someone or something carefully in order to learn information.",
                example = "We use a telescope to observe the stars at night.",
                phonetic = "/əbˈzɜːv/",
                audioUrl = "",
                difficulty = "Medium"
            )
        )
    }
}
package com.example.wordspark.data

import kotlinx.serialization.Serializable

/**
 * Data transfer objects mapping responses from the Free Dictionary API.
 * Used to retrieve word definitions, example sentences, and audio pronunciations.
 */
@Serializable
data class WordApiResponse(
    val word: String,
    val phonetic: String? = null,
    val phonetics: List<PhoneticDto> = emptyList(),
    val meanings: List<MeaningDto> = emptyList()
)

@Serializable
data class PhoneticDto(
    val text: String? = null,
    val audio: String? = null
)

@Serializable
data class MeaningDto(
    val partOfSpeech: String = "",
    val definitions: List<DefinitionDto> = emptyList()
)

@Serializable
data class DefinitionDto(
    val definition: String = "",
    val example: String? = null
)


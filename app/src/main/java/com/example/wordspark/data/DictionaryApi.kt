package com.example.wordspark.data

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Retrofit API service interface for fetching English word details.
 * Base URL: https://api.dictionaryapi.dev/api/v2/entries/en/
 */
interface DictionaryApi {
    @GET("{word}")
    suspend fun getWordDetails(
        @Path("word") word: String
    ): Response<List<WordApiResponse>>
}
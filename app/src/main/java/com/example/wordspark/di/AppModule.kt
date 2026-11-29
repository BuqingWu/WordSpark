package com.example.wordspark.di

import androidx.room.Room
import com.example.wordspark.data.DictionaryApi
import com.example.wordspark.data.WordDatabase
import com.example.wordspark.data.WordRepository
import com.example.wordspark.data.WordRepositoryImpl
import com.example.wordspark.viewmodel.WordViewModel
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit

/**
 * Koin dependency injection module wiring Retrofit, Room, Repository, and ViewModel.
 */
val appModule = module {

    single { Dispatchers.IO }

    single {
        val json = Json { ignoreUnknownKeys = true }
        Retrofit.Builder()
            .baseUrl("https://api.dictionaryapi.dev/api/v2/entries/en/")
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    single {
        get<Retrofit>().create(DictionaryApi::class.java)
    }

    single {
        Room.databaseBuilder(
            androidContext(),
            WordDatabase::class.java,
            "wordspark-database"
        ).build()
    }

    single {
        get<WordDatabase>().wordProgressDao()
    }

    single<WordRepository> {
        WordRepositoryImpl(
            dictionaryApi = get(),
            wordProgressDao = get(),
            ioDispatcher = get()
        )
    }

    viewModel {
        WordViewModel(wordRepository = get())
    }
}
package com.example.wordspark.data

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * App-private Room database storing local vocabulary records.
 */
@Database(
    entities = [WordProgressEntity::class],
    version = 1,
    exportSchema = true
)
abstract class WordDatabase : RoomDatabase() {
    abstract fun wordProgressDao(): WordProgressDao
}
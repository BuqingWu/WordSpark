package com.example.wordspark

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.wordspark.navigation.AppNavigation
import com.example.wordspark.ui.theme.WordSparkTheme

/**
 * Main entry point Activity hosting the Jetpack Compose navigation graph.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WordSparkTheme {
                AppNavigation()
            }
        }
    }
}
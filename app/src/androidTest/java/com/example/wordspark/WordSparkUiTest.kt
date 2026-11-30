package com.example.wordspark

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.wordspark.data.WordProgressEntity
import com.example.wordspark.ui.theme.WordSparkTheme
import com.example.wordspark.viewmodel.WordUiState
import com.example.wordspark.views.ActivityScreen
import com.example.wordspark.views.LandingScreen
import com.example.wordspark.views.SettingsScreen
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Compose UI tests verifying core screen rendering, accessibility feedback, and privacy controls.
 */
class WordSparkUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleWord = WordProgressEntity(
        word = "apple",
        meaning = "A round fruit with red or green skin.",
        example = "She ate a crisp apple.",
        phonetic = "/apple/",
        audioUrl = "",
        difficulty = "Easy"
    )

    @Test
    fun landingScreen_displaysWelcomeAndPrivacyNotice() {
        composeTestRule.setContent {
            WordSparkTheme {
                LandingScreen(
                    uiState = WordUiState(allWords = listOf(sampleWord)),
                    onStartPractice = {},
                    onNavigateToStats = {},
                    onNavigateToSettings = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Welcome to WordSpark").assertIsDisplayed()
        composeTestRule.onNodeWithText("Start Vocabulary Practice").assertIsDisplayed()
        composeTestRule.onNodeWithText(
            "Privacy First: No real-name login required. Your quiz records stay privately on this device."
        ).assertIsDisplayed()
    }

    @Test
    fun activityScreen_displaysMultimodalFeedbackAfterAnswerSubmission() {
        val submittedState = WordUiState(
            allWords = listOf(sampleWord),
            quizOptions = listOf(
                sampleWord.meaning,
                "A large round object in space."
            ),
            selectedOption = sampleWord.meaning,
            isAnswerSubmitted = true,
            isLastAnswerCorrect = true
        )

        composeTestRule.setContent {
            WordSparkTheme {
                ActivityScreen(
                    uiState = submittedState,
                    onSelectOption = {},
                    onSubmitAnswer = {},
                    onNextWord = {},
                    onLookupWord = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Apple").assertIsDisplayed()
        composeTestRule.onNodeWithText(
            "Correct! Great job understanding \"apple\"."
        ).assertIsDisplayed()
    }

    @Test
    fun settingsScreen_deleteButtonTriggersConfirmationAndResetsRecords() {
        var resetTriggered = false

        composeTestRule.setContent {
            WordSparkTheme {
                SettingsScreen(
                    uiState = WordUiState(allWords = listOf(sampleWord)),
                    onSelectDifficulty = {},
                    onToggleLargeText = {},
                    onToggleTextOnlyMode = {},
                    onClearAllRecords = { resetTriggered = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Delete All Learning Records").performClick()
        composeTestRule.onNodeWithText("Delete Learning Records?").assertIsDisplayed()
        composeTestRule.onNodeWithText("Delete").performClick()

        assertTrue(resetTriggered)
    }
}
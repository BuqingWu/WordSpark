package com.example.wordspark.views

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wordspark.viewmodel.WordUiState

/**
 * Activity Screen supporting accessible flashcard study, API lookup, and multi-modal quizzes.
 */
@Composable
fun ActivityScreen(
    uiState: WordUiState,
    onSelectOption: (String) -> Unit,
    onSubmitAnswer: () -> Unit,
    onNextWord: () -> Unit,
    onLookupWord: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pronunciationHelper = remember { PronunciationHelper(context) }

    DisposableEffect(Unit) {
        onDispose {
            pronunciationHelper.release()
        }
    }

    var searchWordInput by remember { mutableStateOf("") }
    val wordFontSize = if (uiState.isLargeTextEnabled) 34.sp else 28.sp
    val bodyFontSize = if (uiState.isLargeTextEnabled) 18.sp else 15.sp

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchWordInput,
                onValueChange = { searchWordInput = it },
                label = { Text("Fetch new word via Dictionary API") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            FilledTonalButton(
                onClick = {
                    if (searchWordInput.isNotBlank()) {
                        onLookupWord(searchWordInput)
                        searchWordInput = ""
                    }
                },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 56.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CloudDownload,
                    contentDescription = "Fetch word from online dictionary"
                )
            }
        }

        AnimatedVisibility(visible = uiState.isLoading) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
            }
        }

        uiState.statusMessage?.let { message ->
            Text(
                text = message,
                fontSize = bodyFontSize,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }

        val currentWord = uiState.currentWord
        if (currentWord == null) {
            Text(
                text = "No words available for the selected difficulty filter.",
                fontSize = bodyFontSize
            )
        } else {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = currentWord.word.replaceFirstChar { it.uppercase() },
                                fontSize = wordFontSize,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(
                                text = "${currentWord.phonetic}  |  Level: ${currentWord.difficulty}",
                                fontSize = bodyFontSize,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (!uiState.isTextOnlyModeEnabled) {
                            FilledTonalButton(
                                onClick = {
                                    pronunciationHelper.speakWord(
                                        word = currentWord.word,
                                        audioUrl = currentWord.audioUrl
                                    )
                                },
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Play pronunciation"
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Listen", fontSize = bodyFontSize)
                            }
                        }
                    }

                    if (uiState.isTextOnlyModeEnabled) {
                        Text(
                            text = "Text-only accessible mode active: Read the example sentence below.",
                            fontSize = bodyFontSize,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Text(
                        text = "Example: \"${currentWord.example}\"",
                        fontSize = bodyFontSize,
                        fontStyle = FontStyle.Italic
                    )
                }
            }

            Text(
                text = "Quick Check: Choose the matching meaning",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() }
            )

            uiState.quizOptions.forEach { option ->
                val isSelected = uiState.selectedOption == option
                val borderColor = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                }
                val containerColor = if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surface
                }

                OutlinedCard(
                    onClick = { onSelectOption(option) },
                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
                    colors = CardDefaults.outlinedCardColors(containerColor = containerColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minWidth = 48.dp, minHeight = 56.dp)
                        .semantics {
                            stateDescription = if (isSelected) "Selected" else "Not selected"
                        }
                ) {
                    Text(
                        text = option,
                        fontSize = bodyFontSize,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            AnimatedVisibility(visible = uiState.isAnswerSubmitted) {
                val isCorrect = uiState.isLastAnswerCorrect == true
                val feedbackContainer = if (isCorrect) {
                    MaterialTheme.colorScheme.tertiaryContainer
                } else {
                    MaterialTheme.colorScheme.errorContainer
                }
                val feedbackContent = if (isCorrect) {
                    MaterialTheme.colorScheme.onTertiaryContainer
                } else {
                    MaterialTheme.colorScheme.onErrorContainer
                }

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.elevatedCardColors(containerColor = feedbackContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = if (isCorrect) "Correct answer" else "Incorrect answer",
                            tint = feedbackContent,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isCorrect) {
                                "Correct! Great job understanding \"${currentWord.word}\"."
                            } else {
                                "Try again next time! Correct meaning: ${currentWord.meaning}"
                            },
                            fontSize = bodyFontSize,
                            fontWeight = FontWeight.SemiBold,
                            color = feedbackContent
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onSubmitAnswer,
                    enabled = uiState.selectedOption != null && !uiState.isAnswerSubmitted,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                ) {
                    Text(text = "Check Answer", fontSize = bodyFontSize)
                }

                FilledTonalButton(
                    onClick = onNextWord,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                ) {
                    Text(text = "Next Word", fontSize = bodyFontSize)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Go to next word"
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}
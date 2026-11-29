package com.example.wordspark.views

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Plays word pronunciation from remote dictionary audio URLs with offline TextToSpeech fallback.
 * Requires no microphone permission, adhering to least-privilege privacy principles.
 */
class PronunciationHelper(context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private var textToSpeech: TextToSpeech? = null
    private var isTtsReady = false

    init {
        textToSpeech = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.language = Locale.US
                isTtsReady = true
            }
        }
    }

    fun speakWord(word: String, audioUrl: String) {
        if (audioUrl.isNotBlank()) {
            try {
                mediaPlayer?.release()
                val normalizedUrl = if (audioUrl.startsWith("//")) "https:$audioUrl" else audioUrl
                mediaPlayer = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    setDataSource(normalizedUrl)
                    setOnPreparedListener { it.start() }
                    setOnErrorListener { _, _, _ ->
                        speakWithTts(word)
                        true
                    }
                    prepareAsync()
                }
                return
            } catch (_: Exception) {
                speakWithTts(word)
                return
            }
        }
        speakWithTts(word)
    }

    private fun speakWithTts(word: String) {
        if (isTtsReady) {
            textToSpeech?.speak(word, TextToSpeech.QUEUE_FLUSH, null, "word_pronunciation")
        }
    }

    fun release() {
        mediaPlayer?.release()
        mediaPlayer = null
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
    }
}
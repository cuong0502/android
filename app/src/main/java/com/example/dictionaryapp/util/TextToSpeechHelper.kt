package com.example.dictionaryapp.util

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.*

object TextToSpeechHelper {
    private var textToSpeech: TextToSpeech? = null

    fun speak(context: Context, text: String, locale: Locale = Locale.US) {
        if (textToSpeech == null) {
            textToSpeech = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    textToSpeech?.language = locale
                    textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
                }
            }
        } else {
            textToSpeech?.language = locale
            textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    fun shutdown() {
        textToSpeech?.shutdown()
        textToSpeech = null
    }
}
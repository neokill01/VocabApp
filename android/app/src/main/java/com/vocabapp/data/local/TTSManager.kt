package com.vocabapp.data.local

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TTSManager
    @Inject
    constructor() {
        private var tts: TextToSpeech? = null
        private var isInitialized = false

        fun init(context: Context) {
            tts =
                TextToSpeech(context) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        tts?.language = Locale.US
                        isInitialized = true
                    }
                }
        }

        fun speak(text: String) {
            if (isInitialized) {
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tts_${System.currentTimeMillis()}")
            }
        }

        fun shutdown() {
            tts?.stop()
            tts?.shutdown()
            tts = null
            isInitialized = false
        }
    }

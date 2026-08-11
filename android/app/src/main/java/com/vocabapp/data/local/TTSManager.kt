package com.vocabapp.data.local

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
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
            Log.d("TTSManager", "Initializing TTS...")
            try {
                tts =
                    TextToSpeech(context) { status ->
                        Log.d("TTSManager", "TTS init callback: status=$status (SUCCESS=$status)")
                        when (status) {
                            TextToSpeech.SUCCESS -> {
                                val langResult = tts?.setLanguage(Locale.US)
                                Log.d("TTSManager", "Language set: $langResult")
                                isInitialized = true
                                Log.d("TTSManager", "TTS ready!")
                            }
                            TextToSpeech.ERROR -> {
                                Log.e("TTSManager", "TTS init error, retrying with default engine...")
                                retryInit(context)
                            }
                            else -> {
                                Log.e("TTSManager", "TTS init unknown status: $status")
                                retryInit(context)
                            }
                        }
                    }
            } catch (e: Exception) {
                Log.e("TTSManager", "TTS init exception", e)
            }
        }

        private fun retryInit(context: Context) {
            try {
                // 尝试使用默认引擎重新初始化
                val intent = android.content.Intent(TextToSpeech.Engine.ACTION_CHECK_TTS_DATA)
                val activities = context.packageManager.queryIntentActivities(intent, 0)
                Log.d("TTSManager", "Available TTS engines: ${activities.size}")

                tts?.shutdown()
                tts = TextToSpeech(context) { status ->
                    Log.d("TTSManager", "Retry TTS init: status=$status")
                    if (status == TextToSpeech.SUCCESS) {
                        tts?.setLanguage(Locale.US)
                        isInitialized = true
                        Log.d("TTSManager", "TTS ready after retry!")
                    }
                }
            } catch (e: Exception) {
                Log.e("TTSManager", "Retry failed", e)
            }
        }

        fun speak(text: String) {
            Log.d("TTSManager", "speak('$text'), initialized=$isInitialized")
            if (!isInitialized) {
                Log.w("TTSManager", "TTS not ready, attempting init...")
                return
            }
            try {
                val result = tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tts_${System.currentTimeMillis()}")
                Log.d("TTSManager", "speak result: $result")
            } catch (e: Exception) {
                Log.e("TTSManager", "speak failed", e)
            }
        }

        fun shutdown() {
            tts?.stop()
            tts?.shutdown()
            tts = null
            isInitialized = false
        }
    }

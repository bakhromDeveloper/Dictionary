package uz.bakhrom.dictionary.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import android.widget.Toast
import uz.bakhrom.dictionary.R
import java.util.Locale

/** Pronounces English words with the system text-to-speech engine. */
class Speaker(private val context: Context) {
    private var ready = false
    private val tts = TextToSpeech(context.applicationContext) { status ->
        ready = status == TextToSpeech.SUCCESS
    }

    fun speak(word: String) {
        val available = ready && tts.setLanguage(Locale.US) >= TextToSpeech.LANG_AVAILABLE
        if (available) {
            tts.speak(word, TextToSpeech.QUEUE_FLUSH, null, word)
        } else {
            Toast.makeText(context, R.string.speech_unavailable, Toast.LENGTH_SHORT).show()
        }
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}

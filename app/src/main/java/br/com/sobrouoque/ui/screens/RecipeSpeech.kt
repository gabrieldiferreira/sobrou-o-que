package br.com.sobrouoque.ui.screens

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

@Composable
internal fun rememberRecipeSpeech(): RecipeSpeech {
    val context = LocalContext.current
    val speech = remember(context) { RecipeSpeech() }
    DisposableEffect(speech) {
        speech.connect(context)
        onDispose { speech.close() }
    }
    return speech
}

/** Usa as vozes em português do Android, incluindo a opção local quando a rede falha. */
internal class RecipeSpeech {
    var isReady by mutableStateOf(false)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>("Preparando a voz…")
        private set

    private val main = Handler(Looper.getMainLooper())
    private var engine: TextToSpeech? = null
    private var preferred: Voice? = null
    private var offline: Voice? = null
    private var requestId = 0
    private var playingId: String? = null
    private var currentText = ""
    private var triedOffline = false

    fun connect(context: Context) {
        engine = TextToSpeech(context) { status ->
            main.post {
                val tts = engine ?: return@post
                if (status == TextToSpeech.SUCCESS) {
                    val voices = tts.voices.orEmpty()
                        .filter { it.locale.language == "pt" }
                        .filterNot { !it.isNetworkConnectionRequired &&
                            TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED in it.features.orEmpty() }
                        .sortedWith(
                            compareByDescending<Voice> { it.locale.country == "BR" }
                                .thenByDescending { it.quality }
                                .thenByDescending { it.isNetworkConnectionRequired }
                        )
                    preferred = voices.firstOrNull()
                    offline = voices.firstOrNull { !it.isNetworkConnectionRequired }
                    isReady = preferred != null
                    tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) = Unit

                        override fun onDone(utteranceId: String?) {
                            main.post { if (utteranceId != null && utteranceId == playingId) finish() }
                        }

                        @Deprecated("Required by the Android TTS listener")
                        override fun onError(utteranceId: String?) {
                            main.post { if (utteranceId != null && utteranceId == playingId) retryOffline() }
                        }
                    })
                }
                message = if (isReady) null else "Instale uma voz em português nas configurações do Android."
            }
        }
    }

    fun play(text: String) {
        if (!isReady) return
        currentText = text
        triedOffline = preferred == offline
        message = null
        if (!speak(preferred)) retryOffline()
    }

    private fun speak(voice: Voice?): Boolean {
        val tts = engine ?: return false
        if (voice == null || tts.setVoice(voice) != TextToSpeech.SUCCESS) return false
        val id = (++requestId).toString()
        playingId = id
        isPlaying = tts.speak(currentText, TextToSpeech.QUEUE_FLUSH, null, id) == TextToSpeech.SUCCESS
        return isPlaying
    }

    private fun retryOffline() {
        if (!triedOffline) {
            triedOffline = true
            if (speak(offline)) return
        }
        finish()
        message = "Não foi possível ler a receita. Confira a voz em português e tente novamente."
    }

    private fun finish() {
        playingId = null
        isPlaying = false
    }

    fun stop() {
        finish()
        engine?.stop()
    }

    fun close() {
        stop()
        engine?.shutdown()
        engine = null
    }
}

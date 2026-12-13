package br.com.sobrouoque.ui.screens

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaDataSource
import android.media.MediaPlayer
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import br.com.sobrouoque.data.EdgeRecipeSpeech
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

@Composable
internal fun rememberRecipeSpeech(): RecipeSpeech {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val speech = remember(context, scope) { RecipeSpeech(scope) }
    DisposableEffect(speech) {
        speech.connect(context)
        onDispose { speech.close() }
    }
    return speech
}

/** Tenta a voz Francisca do edge-tts e usa o TTS do aparelho quando necessário. */
internal class RecipeSpeech(private val scope: CoroutineScope) {
    var isReady by mutableStateOf(EdgeRecipeSpeech.isEnabled)
        private set
    var isPreparing by mutableStateOf(false)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(if (isReady) null else "Preparando a voz…")
        private set

    private val main = Handler(Looper.getMainLooper())
    private val androidInitialized = CompletableDeferred<Unit>()
    private var engine: TextToSpeech? = null
    private var preferred: Voice? = null
    private var offline: Voice? = null
    private var requestId = 0
    private var playingId: String? = null
    private var currentText = ""
    private var triedOffline = false
    private var request: Job? = null
    private var player: MediaPlayer? = null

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
                if (!EdgeRecipeSpeech.isEnabled) {
                    isReady = preferred != null
                    message = if (isReady) null else "Instale uma voz em português nas configurações do Android."
                }
                androidInitialized.complete(Unit)
            }
        }
    }

    fun play(text: String) {
        if (!isReady || isPreparing || isPlaying) return
        currentText = text
        message = null
        if (!EdgeRecipeSpeech.isEnabled) {
            playWithAndroid()
            return
        }

        isPreparing = true
        request = scope.launch {
            try {
                playAudio(EdgeRecipeSpeech.synthesize(text))
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                withTimeoutOrNull(2_000) { androidInitialized.await() }
                playFallback()
            }
        }
    }

    private fun playAudio(audio: ByteArray) {
        val media = MediaPlayer()
        player = media
        media.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        media.setDataSource(object : MediaDataSource() {
            override fun getSize(): Long = audio.size.toLong()
            override fun close() = Unit

            override fun readAt(position: Long, buffer: ByteArray, offset: Int, size: Int): Int {
                if (size == 0) return 0
                if (position >= audio.size) return -1
                val start = position.toInt()
                val count = minOf(size, audio.size - start)
                audio.copyInto(buffer, offset, start, start + count)
                return count
            }
        })
        media.setOnPreparedListener {
            if (player === it) {
                try {
                    it.start()
                    message = "Voz Francisca · edge-tts"
                    isPlaying = true
                    isPreparing = false
                } catch (_: IllegalStateException) {
                    playFallback()
                }
            }
        }
        media.setOnCompletionListener { if (player === it) stop() }
        media.setOnErrorListener { failed, _, _ ->
            if (player === failed) playFallback()
            true
        }
        media.prepareAsync()
    }

    private fun playFallback() {
        releasePlayer()
        isPreparing = false
        message = "Lendo com a voz do Android."
        playWithAndroid()
    }

    private fun playWithAndroid() {
        triedOffline = preferred == offline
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

    private fun releasePlayer() {
        val media = player
        player = null
        media?.release()
    }

    fun stop() {
        request?.cancel()
        request = null
        isPreparing = false
        releasePlayer()
        finish()
        engine?.stop()
    }

    fun close() {
        stop()
        engine?.shutdown()
        engine = null
    }
}

package br.com.sobrouoque.data

import android.text.TextUtils
import br.com.sobrouoque.BuildConfig
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible

internal object MicrosoftRecipeSpeech {
    private val region = BuildConfig.MICROSOFT_SPEECH_REGION.lowercase()
    private val key = BuildConfig.MICROSOFT_SPEECH_KEY

    val isConfigured = key.isNotBlank() && region.matches(Regex("[a-z0-9]+"))

    suspend fun synthesize(text: String): ByteArray = runInterruptible(Dispatchers.IO) {
        val ssml = """
            <speak version="1.0" xmlns="http://www.w3.org/2001/10/synthesis" xml:lang="pt-BR">
                <voice name="pt-BR-FranciscaNeural">${TextUtils.htmlEncode(text)}</voice>
            </speak>
        """.trimIndent().toByteArray(Charsets.UTF_8)

        val endpoint = URL("https://$region.tts.speech.microsoft.com/cognitiveservices/v1")
        val connection = endpoint.openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.instanceFollowRedirects = false
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.doOutput = true
            connection.setRequestProperty("Ocp-Apim-Subscription-Key", key)
            connection.setRequestProperty("Content-Type", "application/ssml+xml")
            connection.setRequestProperty("X-Microsoft-OutputFormat", "audio-24khz-48kbitrate-mono-mp3")
            connection.setRequestProperty("User-Agent", "SobrouOQue")
            connection.setFixedLengthStreamingMode(ssml.size)
            connection.outputStream.use { it.write(ssml) }
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("O Azure Speech não retornou áudio.")
            }
            connection.inputStream.use { it.readBytes() }
        } finally {
            connection.disconnect()
        }
    }
}

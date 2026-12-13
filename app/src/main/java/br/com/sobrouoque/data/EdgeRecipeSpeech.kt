package br.com.sobrouoque.data

import br.com.sobrouoque.BuildConfig
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible

internal object EdgeRecipeSpeech {
    val isEnabled = BuildConfig.DEBUG

    suspend fun synthesize(text: String): ByteArray = runInterruptible(Dispatchers.IO) {
        val content = text.toByteArray(Charsets.UTF_8)
        val endpoint = URL("http://127.0.0.1:8765/speech")
        val connection = endpoint.openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.instanceFollowRedirects = false
            connection.connectTimeout = 1_000
            connection.readTimeout = 15_000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "text/plain; charset=utf-8")
            connection.setFixedLengthStreamingMode(content.size)
            connection.outputStream.use { it.write(content) }
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("O edge-tts não retornou áudio.")
            }
            connection.inputStream.use { it.readBytes() }
        } finally {
            connection.disconnect()
        }
    }
}

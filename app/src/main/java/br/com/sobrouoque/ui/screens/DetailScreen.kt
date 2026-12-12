package br.com.sobrouoque.ui.screens


import androidx.compose.animation.core.RepeatMode
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.sobrouoque.domain.Recipe
import br.com.sobrouoque.ui.components.SobrouScaffold
import br.com.sobrouoque.ui.components.TitleCream
import br.com.sobrouoque.ui.theme.SobrouOQueTheme
import java.util.Locale

/**
 * Tela 6 — detail/{recipeId}
 * Responsável: @marinaferreiradev (feat/recipes-ui)
 * Prancha: docs/telas/06-detail.png
 *
 * HOJE: o botão de áudio lê título, ingredientes e modo de preparo em voz alta (TTS pt-BR).
 * O áudio para no "Concluir", quando a leitura termina e ao sair da tela.
 */
@Composable
fun DetailScreen(
    recipe: Recipe,
    onBack: () -> Unit,
    onFinishClick: () -> Unit
) {
    var isFavorite by remember { mutableStateOf(recipe.isFavorite) }
    var isPlaying by remember { mutableStateOf(false)}
    var isTtsReady by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val tts = remember {
        TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isTtsReady = true
            }
        }
    }
    LaunchedEffect(isTtsReady) {
        if (isTtsReady) {
            val resultado = tts.setLanguage(Locale("pt", "BR"))
            if (resultado == TextToSpeech.LANG_MISSING_DATA || resultado == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setLanguage(Locale("pt"))
            }
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    isPlaying = false
                }
                override fun onError(utteranceId: String?) {
                    isPlaying = false
                }
            })
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    SobrouScaffold(
        title = null,
        onBack = onBack,
        actions = {
            // [2] Favoritar
            IconToggleButton(checked = isFavorite, onCheckedChange = { isFavorite = it /* TODO: Room */ }) {
                Icon(
                    if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Favoritar",
                    tint = TitleCream
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(20.dp))

            // [3] Título + [4] tempo
            Text(recipe.title, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(4.dp))
            AssistChip(onClick = {}, label = { Text("${recipe.prepTimeMinutes} min") })

            Spacer(Modifier.height(12.dp))

            // [5] Player de áudio (TTS)
            AudioPlayerPill(isPlaying = isPlaying, onToggle = {
                if (isTtsReady) {
                    isPlaying = !isPlaying
                    if (isPlaying) {
                        val textoParaLer = "${recipe.title}. Ingredientes: ${recipe.ingredients.joinToString(", ")}. Modo de preparo: ${recipe.instructions.joinToString(". ")}"
                        tts.speak(textoParaLer, TextToSpeech.QUEUE_FLUSH, null, "receita")
                    } else {
                        tts.stop()
                    }
                }
            })

            Spacer(Modifier.height(24.dp))

            // [6] Ingredientes
            Text("Ingredientes", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            recipe.ingredients.forEach { item ->
                Text("•  $item", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 8.dp, bottom = 2.dp))
            }

            Spacer(Modifier.height(24.dp))

            // [7] Modo de preparo
            Text("Modo de Preparo", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            recipe.instructions.forEachIndexed { i, step ->
                Text("${i + 1}. $step", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 8.dp, bottom = 6.dp))
            }

            Spacer(Modifier.height(16.dp))
        }

        // [8] Concluir
        Button(
            onClick = {
                isPlaying = false
                tts.stop()
                onFinishClick()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Concluir", style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun AudioPlayerPill(isPlaying: Boolean, onToggle: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledIconButton(onClick = onToggle, shape = CircleShape) {
                Icon(
                    if (isPlaying) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (isPlaying) "Parar áudio" else "Ouvir receita"
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                if (isPlaying) "Lendo receita..." else "Ouvir receita",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            SoundWave(animate = isPlaying)
            Spacer(Modifier.width(12.dp))
        }
    }
}

/** Ondinha de áudio: barras que sobem e descem enquanto toca. */
@Composable
private fun SoundWave(animate: Boolean) {
    val transition = rememberInfiniteTransition(label = "wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "phase"
    )
    val base = listOf(0.4f, 0.8f, 0.5f, 1f, 0.6f, 0.9f, 0.45f, 0.7f)
    Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
        base.forEachIndexed { i, h ->
            val factor = if (animate) (if (i % 2 == 0) phase else 1f - phase) * 0.6f + 0.4f else 1f
            Box(
                Modifier
                    .width(3.dp)
                    .height((24 * h * factor).dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DetailScreenPreview() {
    SobrouOQueTheme { DetailScreen(recipe = SampleData.recipes.first(), onBack = {}, onFinishClick = {}) }
}

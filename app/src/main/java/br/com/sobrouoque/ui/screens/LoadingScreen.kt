package br.com.sobrouoque.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.sobrouoque.domain.Ingredient
import br.com.sobrouoque.ui.theme.SobrouOQueTheme
import kotlinx.coroutines.delay

/**
 * Tela 3 — loading
 * Responsável: @marinaferreiradev (feat/recipes-ui)
 * Prancha: docs/telas/03-loading.png
 *
 * HOJE: chama findIngredients() (por enquanto dados de exemplo) e, se der certo, chama onFinished().
 *       Se der erro, guarda a mensagem em errorMessage.
 * TODO: receber a IA real (@Lira95) pela navegação e mostrar o erro na tela (aguardando OK do design).
 */
@Composable
fun LoadingScreen(
    onFinished: () -> Unit,
    findIngredients: suspend () -> Result<List<Ingredient>> = {
        delay(2000)
        Result.success(SampleData.ingredients)
    }
) {
    var step by remember { mutableIntStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        findIngredients()
            .onSuccess {
                step = 1
                delay(1500)
                onFinished()
            }
            .onFailure { erro ->
                errorMessage = erro.message ?: "Não foi possível identificar os ingredientes."
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // [1] Indicador
        CircularProgressIndicator(
            modifier = Modifier.size(88.dp),
            strokeWidth = 8.dp,
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.primaryContainer
        )

        Spacer(Modifier.height(40.dp))

        // [2] e [3] Textos que trocam com animação
        AnimatedContent(
            targetState = step,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "loadingText"
        ) { current ->
            Text(
                text = if (current == 0) "Procurando ingredientes\nna sua geladeira..."
                else "Pensando em receitas\nrápidas...",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun LoadingScreenPreview() {
    SobrouOQueTheme { LoadingScreen(onFinished = {}) }
}

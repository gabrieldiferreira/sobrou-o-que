package br.com.sobrouoque.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.sobrouoque.R
import br.com.sobrouoque.ui.components.TitleCream
import br.com.sobrouoque.ui.theme.SobrouOQueTheme

/**
 * Tela 1 — welcome
 * Responsável: @gabrieldiferreira (feat/local-storage)
 * Prancha: docs/telas/01-welcome.png
 */
@Composable
fun WelcomeScreen(
    onStartClick: () -> Unit,
    onMyRecipesClick: () -> Unit
) {
    val green = MaterialTheme.colorScheme.primary
    val cream = MaterialTheme.colorScheme.background

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(green)
    ) {
        // [2] Fundo creme com "onda" na parte de baixo
        Canvas(modifier = Modifier.fillMaxSize()) {
            val top = size.height * 0.45f
            val wave = Path().apply {
                moveTo(0f, top + 40f)
                quadraticTo(size.width / 2f, top - 60f, size.width, top + 40f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(wave, color = cream)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(48.dp))

            // [1] Título
            Text(
                text = "Sobrou o Quê?",
                style = MaterialTheme.typography.headlineLarge,
                color = TitleCream
            )

            Spacer(Modifier.height(40.dp))

            // [3] Mascote
            Image(
                painter = painterResource(R.drawable.mascote_geladeira),
                contentDescription = "Mascote geladeira",
                modifier = Modifier.size(width = 160.dp, height = 210.dp)
            )

            Spacer(Modifier.weight(1f))

            // [4] Frase
            Text(
                text = "Evite o desperdício e crie receitas rápidas com o que você já tem em casa.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(Modifier.height(32.dp))

            // [5] Botão Começar
            Button(
                onClick = onStartClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Começar", style = MaterialTheme.typography.labelLarge)
            }

            // [6] Link Minhas Receitas
            TextButton(onClick = onMyRecipesClick) {
                Text(
                    "Minhas Receitas",
                    textDecoration = TextDecoration.Underline,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun WelcomeScreenPreview() {
    SobrouOQueTheme { WelcomeScreen(onStartClick = {}, onMyRecipesClick = {}) }
}

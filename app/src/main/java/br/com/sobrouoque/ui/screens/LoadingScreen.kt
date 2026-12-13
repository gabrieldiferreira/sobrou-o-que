package br.com.sobrouoque.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import br.com.sobrouoque.ui.theme.SobrouOQueTheme

@Composable
fun <T> LoadingScreen(
    message: String,
    errorMessage: String,
    load: suspend () -> Result<T>,
    onFinished: (T) -> Unit,
    onBack: () -> Unit
) {
    var attempt by remember { mutableIntStateOf(0) }
    var hasError by remember { mutableStateOf(false) }

    LaunchedEffect(attempt) {
        load().onSuccess(onFinished).onFailure { hasError = true }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!hasError) {
            CircularProgressIndicator(
                modifier = Modifier.size(88.dp),
                strokeWidth = 8.dp,
                trackColor = MaterialTheme.colorScheme.primaryContainer
            )
        }
        Text(
            text = if (hasError) errorMessage else message,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        if (hasError) {
            Button(onClick = {
                hasError = false
                attempt += 1
            }) {
                Text("Tentar novamente")
            }
        }
        TextButton(onClick = onBack) { Text(if (hasError) "Voltar" else "Cancelar") }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoadingScreenPreview() {
    SobrouOQueTheme {
        LoadingScreen("Procurando ingredientes...", "", { Result.success(Unit) }, {}, {})
    }
}

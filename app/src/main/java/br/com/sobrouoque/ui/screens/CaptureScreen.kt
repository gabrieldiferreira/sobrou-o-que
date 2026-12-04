package br.com.sobrouoque.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.sobrouoque.ui.components.TitleCream
import br.com.sobrouoque.ui.theme.SobrouOQueTheme

/**
 * Tela 2 — capture
 * Responsável: @Allyson1990 (feat/camera-capture)
 * Prancha: docs/telas/02-capture.png
 *
 * HOJE: os botões só SIMULAM que uma foto foi escolhida.
 * TODO (@Allyson1990):
 *  - Câmera:  rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview())
 *  - Galeria: rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia())
 *  - Guardar o Bitmap, mostrar com Image(bitmap = it.asImageBitmap()) ou AsyncImage (Coil)
 *  - Otimizar (redimensionar para ~1024px e comprimir) antes de mandar para a IA
 */
@Composable
fun CaptureScreen(
    onBack: () -> Unit,
    onAnalyzeClick: () -> Unit
) {
    // TODO: trocar por um Bitmap? de verdade
    var hasPhoto by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // [1] + [2] Barra superior
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .statusBarsPadding()
                .height(72.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledIconButton(
                onClick = onBack,
                modifier = Modifier.size(44.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
            Spacer(Modifier.width(16.dp))
            Text("Sobrou o Quê?", style = MaterialTheme.typography.titleLarge, color = TitleCream)
        }

        // [3] Área da foto + [4] texto sobreposto
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                .background(Color(0xFF3A3F3C)),
            contentAlignment = Alignment.Center
        ) {
            if (hasPhoto) {
                // TODO: mostrar a foto real aqui
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Foto selecionada (simulação)", color = Color.White)
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Filled.Kitchen,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.4f),
                        modifier = Modifier.size(96.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Tire uma foto ou\nescolha da galeria",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                // [5] Câmera
                FilledTonalIconButton(
                    onClick = { hasPhoto = true /* TODO: abrir câmera */ },
                    modifier = Modifier.size(width = 88.dp, height = 60.dp),
                    shape = CircleShape
                ) {
                    Icon(Icons.Filled.PhotoCamera, contentDescription = "Tirar foto", modifier = Modifier.size(30.dp))
                }
                // [6] Galeria
                FilledTonalIconButton(
                    onClick = { hasPhoto = true /* TODO: abrir galeria */ },
                    modifier = Modifier.size(width = 88.dp, height = 60.dp),
                    shape = CircleShape
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = "Escolher da galeria", modifier = Modifier.size(30.dp))
                }
            }

            Spacer(Modifier.height(20.dp))

            // [7] Analisar (desabilitado sem foto)
            Button(
                onClick = onAnalyzeClick,
                enabled = hasPhoto,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Analisar Geladeira", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CaptureScreenPreview() {
    SobrouOQueTheme { CaptureScreen(onBack = {}, onAnalyzeClick = {}) }
}

package br.com.sobrouoque.ui.screens

import android.content.ActivityNotFoundException
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.core.graphics.drawable.toBitmap
import br.com.sobrouoque.ui.components.TitleCream
import br.com.sobrouoque.ui.theme.SobrouOQueTheme
import coil.imageLoader
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.request.SuccessResult
import coil.size.Precision
import coil.size.Scale
import java.io.File
import kotlinx.coroutines.launch

@Composable
fun CaptureScreen(
    photo: Bitmap?,
    onBack: () -> Unit,
    onPhotoSelected: (Bitmap) -> Unit,
    onAnalyzeClick: () -> Unit,
    onExampleClick: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cameraFile = remember(context) { File(context.cacheDir, "camera/fridge.jpg") }
    val cameraUri = remember(cameraFile) {
        FileProvider.getUriForFile(context, "${context.packageName}.photos", cameraFile)
    }
    var isReading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun readPhoto(uri: Uri) {
        isReading = true
        errorMessage = null
        scope.launch {
            try {
                val request = ImageRequest.Builder(context)
                    .data(uri)
                    .size(1280)
                    .scale(Scale.FIT)
                    .precision(Precision.EXACT)
                    .allowHardware(false)
                    .memoryCachePolicy(CachePolicy.DISABLED)
                    .build()
                val result = context.imageLoader.execute(request)
                if (result is SuccessResult) {
                    onPhotoSelected(result.drawable.toBitmap())
                } else {
                    errorMessage = "Não foi possível abrir essa foto. Escolha outra."
                }
            } finally {
                isReading = false
                if (uri == cameraUri) cameraFile.delete()
            }
        }
    }

    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { readPhoto(it) }
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { taken ->
        if (taken) readPhoto(cameraUri) else cameraFile.delete()
    }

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
            if (photo != null) {
                Image(
                    bitmap = photo.asImageBitmap(),
                    contentDescription = "Foto selecionada",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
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
            errorMessage?.let {
                Text(it, color = Color.White, textAlign = TextAlign.Center, modifier = Modifier.padding(bottom = 8.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                // [5] Câmera
                FilledTonalIconButton(
                    onClick = {
                        cameraFile.parentFile?.mkdirs()
                        try {
                            camera.launch(cameraUri)
                        } catch (_: ActivityNotFoundException) {
                            errorMessage = "Câmera indisponível. Escolha uma foto da galeria."
                        }
                    },
                    enabled = !isReading,
                    modifier = Modifier.size(width = 88.dp, height = 60.dp),
                    shape = CircleShape
                ) {
                    Icon(Icons.Filled.PhotoCamera, contentDescription = "Tirar foto", modifier = Modifier.size(30.dp))
                }
                // [6] Galeria
                FilledTonalIconButton(
                    onClick = {
                        gallery.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isReading,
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
                enabled = photo != null && !isReading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(if (isReading) "Abrindo foto..." else "Analisar Geladeira")
            }
            TextButton(onClick = onExampleClick, enabled = !isReading) {
                Text("Usar exemplo", color = Color.White)
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CaptureScreenPreview() {
    SobrouOQueTheme {
        CaptureScreen(null, onBack = {}, onPhotoSelected = {}, onAnalyzeClick = {}, onExampleClick = {})
    }
}

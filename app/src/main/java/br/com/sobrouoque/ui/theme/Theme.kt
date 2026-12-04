package br.com.sobrouoque.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SobrouColorScheme = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = Color.White,
    primaryContainer = GreenContainer,
    onPrimaryContainer = OnGreenContainer,
    secondary = TerracottaSecondary,
    onSecondary = Color.White,
    secondaryContainer = TerracottaContainer,
    onSecondaryContainer = OnTerracottaContainer,
    background = CreamBackground,
    onBackground = TextDark,
    surface = CreamBackground,
    onSurface = TextDark,
    surfaceVariant = SurfaceVariantCream,
    onSurfaceVariant = OutlineSoft,
    outline = OutlineSoft,
    error = ErrorRed
)

/**
 * Tema do app. Por enquanto só existe a versão clara (identidade visual fixa),
 * sem cores dinâmicas do Android 12+, para manter a paleta natural.
 */
@Composable
fun SobrouOQueTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SobrouColorScheme,
        typography = Typography,
        content = content
    )
}

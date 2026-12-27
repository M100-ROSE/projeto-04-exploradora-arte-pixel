package com.example.pixelapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Cores auxiliares (fora do ColorScheme) usadas em xadrez, avisos e realces.
val XadrezClaro = Color(0xFFE9E4F5)
val XadrezEscuro = Color(0xFFCBC3DD)
val AvisoFundo = Color(0xFF4A3810)
val AvisoConteudo = Color(0xFFFFE3A1)
val AvisoBorda = Color(0xFFB58A2B)
val SucessoFundo = Color(0xFF12403A)
val SucessoConteudo = Color(0xFFB6F5EA)

private val EsquemaEscuro = darkColorScheme(
    primary = Color(0xFFB794F6),
    onPrimary = Color(0xFF1B1033),
    primaryContainer = Color(0xFF3A2A5E),
    onPrimaryContainer = Color(0xFFE9DDFF),
    secondary = Color(0xFF5EEAD4),
    onSecondary = Color(0xFF00332C),
    secondaryContainer = Color(0xFF124A42),
    onSecondaryContainer = Color(0xFFB6F5EA),
    tertiary = Color(0xFFF9A8D4),
    onTertiary = Color(0xFF3B0A24),
    tertiaryContainer = Color(0xFF5A2342),
    onTertiaryContainer = Color(0xFFFFD8EA),
    background = Color(0xFF100E17),
    onBackground = Color(0xFFECE6F5),
    surface = Color(0xFF17141F),
    onSurface = Color(0xFFECE6F5),
    surfaceVariant = Color(0xFF262233),
    onSurfaceVariant = Color(0xFFC9C1D9),
    surfaceContainer = Color(0xFF1C1926),
    surfaceContainerHigh = Color(0xFF262233),
    surfaceContainerHighest = Color(0xFF302B3F),
    surfaceContainerLow = Color(0xFF17141F),
    outline = Color(0xFF8E86A3),
    outlineVariant = Color(0xFF3C364D),
    error = Color(0xFFFF8A8A),
    onError = Color(0xFF3B0A0A),
    errorContainer = Color(0xFF5A1A1A),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color(0xFF000000),
)

@Composable
fun PixelAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaEscuro,
        content = content,
    )
}

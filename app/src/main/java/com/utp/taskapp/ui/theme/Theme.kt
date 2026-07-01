package com.utp.taskapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Paleta: Indigo profundo + Teal acento + superficies neutras cálidas
val IndigoPrimary = Color(0xFF3D5AFE)
val IndigoContainer = Color(0xFFE8EAFF)
val TealAccent = Color(0xFF00BFA5)
val ErrorRed = Color(0xFFD32F2F)

val EsquemaClaro = lightColorScheme(
    primary = IndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = IndigoContainer,
    onPrimaryContainer = Color(0xFF001480),
    secondary = TealAccent,
    onSecondary = Color.White,
    background = Color(0xFFF6F7FB),
    onBackground = Color(0xFF1A1C2E),
    surface = Color.White,
    onSurface = Color(0xFF1A1C2E),
    surfaceVariant = Color(0xFFEEEFF8),
    onSurfaceVariant = Color(0xFF44475A),
    error = ErrorRed,
    outline = Color(0xFFBDBEC8)
)

val EsquemaOscuro = darkColorScheme(
    primary = Color(0xFF8C9EFF),
    onPrimary = Color(0xFF00118A),
    primaryContainer = Color(0xFF1A2FBD),
    onPrimaryContainer = Color(0xFFDDE1FF),
    secondary = Color(0xFF64FFDA),
    onSecondary = Color(0xFF003D2E),
    background = Color(0xFF12131F),
    onBackground = Color(0xFFE3E4F0),
    surface = Color(0xFF1C1D2E),
    onSurface = Color(0xFFE3E4F0),
    surfaceVariant = Color(0xFF282940),
    onSurfaceVariant = Color(0xFFC5C6D8),
    error = Color(0xFFFF8A80),
    outline = Color(0xFF50526A)
)

@Composable
fun TaskAppTheme(
    oscuro: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val esquemaColores = if (oscuro) EsquemaOscuro else EsquemaClaro

    MaterialTheme(
        colorScheme = esquemaColores,
        content = content
    )
}

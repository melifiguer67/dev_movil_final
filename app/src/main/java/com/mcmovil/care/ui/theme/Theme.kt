package com.mcmovil.care.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EsquemaClaro = lightColorScheme(
    primary = AzulPrimario,
    onPrimary = SobreAzul,
    primaryContainer = AzulContenedor,
    onPrimaryContainer = SobreAzulContenedor,
    secondary = VerdeSecundario,
    onSecondary = SobreVerde,
    secondaryContainer = VerdeContenedor,
    onSecondaryContainer = SobreVerdeContenedor,
    tertiary = NaranjaTerciario,
    onTertiary = SobreNaranja,
    tertiaryContainer = NaranjaContenedor,
    onTertiaryContainer = SobreNaranjaContenedor,
    background = FondoClaro,
    onBackground = TextoClaro,
    surface = FondoClaro,
    onSurface = TextoClaro,
    surfaceVariant = SuperficieVariante,
    onSurfaceVariant = TextoVariante,
    outline = BordeClaro
)

private val EsquemaOscuro = darkColorScheme(
    primary = AzulPrimarioOscuro,
    onPrimary = SobreAzulOscuro,
    primaryContainer = AzulContenedorOscuro,
    onPrimaryContainer = SobreAzulContenedorOscuro,
    secondary = VerdeSecundarioOscuro,
    onSecondary = SobreVerdeOscuro,
    secondaryContainer = VerdeContenedorOscuro,
    onSecondaryContainer = SobreVerdeContenedorOscuro,
    tertiary = NaranjaTerciarioOscuro,
    onTertiary = SobreNaranjaOscuro,
    tertiaryContainer = NaranjaContenedorOscuro,
    onTertiaryContainer = SobreNaranjaContenedorOscuro,
    background = FondoOscuro,
    onBackground = TextoOscuro,
    surface = FondoOscuro,
    onSurface = TextoOscuro,
    surfaceVariant = SuperficieVarianteOscura,
    onSurfaceVariant = TextoVarianteOscuro,
    outline = BordeOscuro
)

// Tema Material 3 de la app: elige claro u oscuro según la configuración del celular
@Composable
fun MCmovilCareTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) EsquemaOscuro else EsquemaClaro,
        typography = Typography,
        content = content
    )
}
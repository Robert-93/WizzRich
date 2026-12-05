package it.wizzrich.finanze.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val SchemaChiaro = lightColorScheme(
    primary = BluPrimario,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6EAF8),
    onPrimaryContainer = BluPrimario,
    secondary = VerdeOk,
    onSecondary = Color.White,
    secondaryContainer = VerdeContenitore,
    onSecondaryContainer = Color(0xFF0D3B24),
    tertiary = AmbraAttenzione,
    onTertiary = Color.White,
    tertiaryContainer = AmbraContenitore,
    error = RossoAllarme,
    errorContainer = RossoContenitore,
    background = GrigioSfondoChiaro,
    onBackground = Color(0xFF1A1F1C),
    surface = Color.White,
    onSurface = Color(0xFF1A1F1C),
    surfaceVariant = Color(0xFFE4EBE6),
    onSurfaceVariant = Color(0xFF414843),
)

private val SchemaScuro = darkColorScheme(
    primary = BluPrimarioChiaro,
    onPrimary = Color(0xFF00304A),
    primaryContainer = BluPrimario,
    onPrimaryContainer = Color(0xFFD6EAF8),
    secondary = VerdeOkChiaro,
    onSecondary = Color(0xFF00391C),
    secondaryContainer = Color(0xFF1B4332),
    onSecondaryContainer = VerdeContenitore,
    tertiary = Color(0xFFFFB74D),
    onTertiary = Color(0xFF4A2C00),
    tertiaryContainer = Color(0xFF5D3A00),
    error = Color(0xFFEF9A9A),
    errorContainer = Color(0xFF5C1515),
    background = GrigioSfondoScuro,
    onBackground = Color(0xFFE4EBE6),
    surface = GrigioSuperficieScura,
    onSurface = Color(0xFFE4EBE6),
    surfaceVariant = Color(0xFF2A3530),
    onSurfaceVariant = Color(0xFFC0C9C3),
)

enum class TemaApp {
    SISTEMA,
    CHIARO,
    SCURO,
}

@Composable
fun FinanzeTheme(
    tema: TemaApp = TemaApp.SISTEMA,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val scuroSistema = isSystemInDarkTheme()
    val scuro = when (tema) {
        TemaApp.SISTEMA -> scuroSistema
        TemaApp.CHIARO -> false
        TemaApp.SCURO -> true
    }
    val schema = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (scuro) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        scuro -> SchemaScuro
        else -> SchemaChiaro
    }

    MaterialTheme(
        colorScheme = schema,
        typography = FinanzeTypography,
        content = content,
    )
}

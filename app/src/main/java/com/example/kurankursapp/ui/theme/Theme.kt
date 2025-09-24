package com.example.kurankursapp.ui.theme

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

// Palet 1 – Klasik İslami Huzur
// Primary: #2E7D32 (Koyu Yeşil)
// Secondary: #A5D6A7 (Açık Yeşil) -> Bu renk yerine daha belirgin bir ikincil renk seçildi.
// Background: #F8F9FA (Çok Açık Gri) -> Göz yormaması için saf beyaz yerine.
// Accent: #FFC107 (Altın/Amber Sarısı) -> tertiary
// Text: #212121 (Koyu gri)
// Error: #B00020 (Kırmızı)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF2E7D32),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF002106),

    secondary = Color(0xFF52634F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD5E8CF),
    onSecondaryContainer = Color(0xFF101F10),

    tertiary = Color(0xFFB8860B), // Daha koyu, belirgin altın rengi
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE082),
    onTertiaryContainer = Color(0xFF2C1A00),

    error = Color(0xFFB00020),
    onError = Color.White,
    errorContainer = Color(0xFFFDE7E9),
    onErrorContainer = Color(0xFF410002),

    background = Color(0xFFF8F9FA),
    onBackground = Color(0xFF1A1C19),

    surface = Color(0xFFF8F9FA),
    onSurface = Color(0xFF1A1C19),

    surfaceVariant = Color(0xFFDEE5D9),
    onSurfaceVariant = Color(0xFF424940),

    outline = Color(0xFF72796F)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8BC34A), // Koyu temada daha canlı bir yeşil
    onPrimary = Color(0xFF00390A),
    primaryContainer = Color(0xFF005313),
    onPrimaryContainer = Color(0xFF9EF68E),

    secondary = Color(0xFFB9CCB4),
    onSecondary = Color(0xFF253424),
    secondaryContainer = Color(0xFF3B4B39),
    onSecondaryContainer = Color(0xFFD5E8CF),

    tertiary = Color(0xFFFFD700), // Altın rengi koyu temada öne çıkar
    onTertiary = Color(0xFF4A2F00),
    tertiaryContainer = Color(0xFF694500),
    onTertiaryContainer = Color(0xFFFFE082),

    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),

    background = Color(0xFF121212),
    onBackground = Color(0xFFE2E3DD),

    surface = Color(0xFF1A1C19),
    onSurface = Color(0xFFE2E3DD),

    surfaceVariant = Color(0xFF424940),
    onSurfaceVariant = Color(0xFFC2C9BD),

    outline = Color(0xFF8C9388)
)

@Composable
fun KuranKursAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Tutarlı marka renkleri için dynamicColor kapalı
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
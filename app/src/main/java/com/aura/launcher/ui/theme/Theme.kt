package com.aura.launcher.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.aura.launcher.data.MaterialPalette
import com.aura.launcher.data.ThemeMode

private val LavenderLight = lightColorScheme(
    primary = Color(0xFF6750A4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEADDFF),
    onPrimaryContainer = Color(0xFF21005D),
    secondary = Color(0xFF625B71),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8DEF8),
    onSecondaryContainer = Color(0xFF1D192B),
    tertiary = Color(0xFF7D5260),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD8E4),
    onTertiaryContainer = Color(0xFF31111D),
    surface = Color(0xFFFEF7FF),
    onSurface = Color(0xFF1D1B20),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF49454F),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F2FA),
    surfaceContainer = Color(0xFFF3EDF7),
    surfaceContainerHigh = Color(0xFFECE6F0),
    surfaceContainerHighest = Color(0xFFE6E0E9),
    outlineVariant = Color(0xFFCAC4D0)
)

private val LavenderDark = darkColorScheme(
    primary = Color(0xFFD0BCFF),
    onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF4F378B),
    onPrimaryContainer = Color(0xFFEADDFF),
    secondary = Color(0xFFCCC2DC),
    onSecondary = Color(0xFF332D41),
    secondaryContainer = Color(0xFF4A4458),
    onSecondaryContainer = Color(0xFFE8DEF8),
    tertiary = Color(0xFFEFB8C8),
    onTertiary = Color(0xFF492532),
    tertiaryContainer = Color(0xFF633B48),
    onTertiaryContainer = Color(0xFFFFD8E4),
    surface = Color(0xFF141218),
    onSurface = Color(0xFFE6E0E9),
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCAC4D0),
    surfaceContainerLowest = Color(0xFF0F0D13),
    surfaceContainerLow = Color(0xFF1D1B20),
    surfaceContainer = Color(0xFF211F26),
    surfaceContainerHigh = Color(0xFF2B2930),
    surfaceContainerHighest = Color(0xFF36343B),
    outlineVariant = Color(0xFF49454F)
)

private val SageLight = lightColorScheme(
    primary = Color(0xFF3E6A52),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC0F0D3),
    onPrimaryContainer = Color(0xFF002112),
    secondary = Color(0xFF4F6355),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD1E8D7),
    onSecondaryContainer = Color(0xFF0C1F14),
    tertiary = Color(0xFF3B6470),
    tertiaryContainer = Color(0xFFBEEAF7),
    onTertiaryContainer = Color(0xFF001F26),
    surface = Color(0xFFF6FBF6),
    onSurface = Color(0xFF171D19),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F5F0),
    surfaceContainer = Color(0xFFEAEFEA),
    surfaceContainerHigh = Color(0xFFE4EAE4),
    surfaceContainerHighest = Color(0xFFDFE4DF),
    onSurfaceVariant = Color(0xFF414942),
    outlineVariant = Color(0xFFC0C9C0)
)

private val SageDark = darkColorScheme(
    primary = Color(0xFFA4D4B7),
    onPrimary = Color(0xFF0D3826),
    primaryContainer = Color(0xFF26503B),
    onPrimaryContainer = Color(0xFFC0F0D3),
    secondary = Color(0xFFB6CCBB),
    secondaryContainer = Color(0xFF384B3E),
    onSecondaryContainer = Color(0xFFD1E8D7),
    tertiary = Color(0xFFA3CDDB),
    tertiaryContainer = Color(0xFF214C57),
    onTertiaryContainer = Color(0xFFBEEAF7),
    surface = Color(0xFF101511),
    onSurface = Color(0xFFDFE4DF),
    surfaceContainerLowest = Color(0xFF0B0F0C),
    surfaceContainerLow = Color(0xFF181D19),
    surfaceContainer = Color(0xFF1C211D),
    surfaceContainerHigh = Color(0xFF262C27),
    surfaceContainerHighest = Color(0xFF313732),
    onSurfaceVariant = Color(0xFFC0C9C0),
    outlineVariant = Color(0xFF414942)
)

private val OceanLight = lightColorScheme(
    primary = Color(0xFF1F6396),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCBE6FF),
    onPrimaryContainer = Color(0xFF001E31),
    secondary = Color(0xFF4F606F),
    secondaryContainer = Color(0xFFD2E4F6),
    onSecondaryContainer = Color(0xFF0B1D2A),
    tertiary = Color(0xFF63597C),
    tertiaryContainer = Color(0xFFE9DDFF),
    onTertiaryContainer = Color(0xFF1F1635),
    surface = Color(0xFFF6FAFE),
    onSurface = Color(0xFF171C20),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F4F8),
    surfaceContainer = Color(0xFFEAEFF3),
    surfaceContainerHigh = Color(0xFFE4E9ED),
    surfaceContainerHighest = Color(0xFFDEE3E7),
    onSurfaceVariant = Color(0xFF41484E),
    outlineVariant = Color(0xFFC1C7CE)
)

private val OceanDark = darkColorScheme(
    primary = Color(0xFF91CDFF),
    onPrimary = Color(0xFF003351),
    primaryContainer = Color(0xFF004B74),
    onPrimaryContainer = Color(0xFFCBE6FF),
    secondary = Color(0xFFB7C9DA),
    secondaryContainer = Color(0xFF384957),
    onSecondaryContainer = Color(0xFFD2E4F6),
    tertiary = Color(0xFFCDC0E9),
    tertiaryContainer = Color(0xFF4B4263),
    onTertiaryContainer = Color(0xFFE9DDFF),
    surface = Color(0xFF0F1418),
    onSurface = Color(0xFFDEE3E7),
    surfaceContainerLowest = Color(0xFF0A0F13),
    surfaceContainerLow = Color(0xFF171C20),
    surfaceContainer = Color(0xFF1B2024),
    surfaceContainerHigh = Color(0xFF252A2F),
    surfaceContainerHighest = Color(0xFF30353A),
    onSurfaceVariant = Color(0xFFC1C7CE),
    outlineVariant = Color(0xFF41484E)
)

private val TerracottaLight = lightColorScheme(
    primary = Color(0xFF9C4330),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDAD2),
    onPrimaryContainer = Color(0xFF3D0600),
    secondary = Color(0xFF775750),
    secondaryContainer = Color(0xFFFFDAD2),
    onSecondaryContainer = Color(0xFF2C1510),
    tertiary = Color(0xFF705C2E),
    tertiaryContainer = Color(0xFFFBE0A6),
    onTertiaryContainer = Color(0xFF251A00),
    surface = Color(0xFFFFF8F6),
    onSurface = Color(0xFF231917),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFF0ED),
    surfaceContainer = Color(0xFFFCEAE6),
    surfaceContainerHigh = Color(0xFFF6E4E0),
    surfaceContainerHighest = Color(0xFFF0DEDA),
    onSurfaceVariant = Color(0xFF53433F),
    outlineVariant = Color(0xFFD8C2BC)
)

private val TerracottaDark = darkColorScheme(
    primary = Color(0xFFFFB4A3),
    onPrimary = Color(0xFF5F1507),
    primaryContainer = Color(0xFF7D2C1B),
    onPrimaryContainer = Color(0xFFFFDAD2),
    secondary = Color(0xFFE7BDB3),
    secondaryContainer = Color(0xFF5D3F39),
    onSecondaryContainer = Color(0xFFFFDAD2),
    tertiary = Color(0xFFDEC48C),
    tertiaryContainer = Color(0xFF564419),
    onTertiaryContainer = Color(0xFFFBE0A6),
    surface = Color(0xFF1A110F),
    onSurface = Color(0xFFF0DEDA),
    surfaceContainerLowest = Color(0xFF140C0A),
    surfaceContainerLow = Color(0xFF231917),
    surfaceContainer = Color(0xFF271D1B),
    surfaceContainerHigh = Color(0xFF322825),
    surfaceContainerHighest = Color(0xFF3D3230),
    onSurfaceVariant = Color(0xFFD8C2BC),
    outlineVariant = Color(0xFF53433F)
)

private val AmberLight = lightColorScheme(
    primary = Color(0xFF8C5B00),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDEA8),
    onPrimaryContainer = Color(0xFF2D1600),
    secondary = Color(0xFF705B3E),
    secondaryContainer = Color(0xFFFCDDB9),
    onSecondaryContainer = Color(0xFF271904),
    tertiary = Color(0xFF52634F),
    tertiaryContainer = Color(0xFFD5E8CE),
    onTertiaryContainer = Color(0xFF101F0F),
    surface = Color(0xFFFFF8F2),
    onSurface = Color(0xFF201B14),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAF2E8),
    surfaceContainer = Color(0xFFF4ECE2),
    surfaceContainerHigh = Color(0xFFEEE6DC),
    surfaceContainerHighest = Color(0xFFE8E1D6),
    onSurfaceVariant = Color(0xFF4F4539),
    outlineVariant = Color(0xFFD2C4B4)
)

private val AmberDark = darkColorScheme(
    primary = Color(0xFFFFBA46),
    onPrimary = Color(0xFF4B2E00),
    primaryContainer = Color(0xFF6B4400),
    onPrimaryContainer = Color(0xFFFFDEA8),
    secondary = Color(0xFFDEC29E),
    secondaryContainer = Color(0xFF574429),
    onSecondaryContainer = Color(0xFFFCDDB9),
    tertiary = Color(0xFFB9CCB3),
    tertiaryContainer = Color(0xFF3B4B39),
    onTertiaryContainer = Color(0xFFD5E8CE),
    surface = Color(0xFF18120C),
    onSurface = Color(0xFFE8E1D6),
    surfaceContainerLowest = Color(0xFF120D08),
    surfaceContainerLow = Color(0xFF201B14),
    surfaceContainer = Color(0xFF251F18),
    surfaceContainerHigh = Color(0xFF2F2922),
    surfaceContainerHighest = Color(0xFF3B342C),
    onSurfaceVariant = Color(0xFFD2C4B4),
    outlineVariant = Color(0xFF4F4539)
)

private val AuraTypography = Typography(
    displayLarge = TextStyle(fontSize = 54.sp, lineHeight = 58.sp, fontWeight = FontWeight.Light, letterSpacing = (-1.5).sp),
    displayMedium = TextStyle(fontSize = 40.sp, lineHeight = 44.sp, fontWeight = FontWeight.Normal, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun AuraLauncherTheme(
    themeMode: ThemeMode,
    palette: MaterialPalette,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val colorScheme: ColorScheme = if (palette == MaterialPalette.DYNAMIC && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        when (palette) {
            MaterialPalette.DYNAMIC, MaterialPalette.LAVENDER -> if (darkTheme) LavenderDark else LavenderLight
            MaterialPalette.SAGE -> if (darkTheme) SageDark else SageLight
            MaterialPalette.OCEAN -> if (darkTheme) OceanDark else OceanLight
            MaterialPalette.TERRACOTTA -> if (darkTheme) TerracottaDark else TerracottaLight
            MaterialPalette.AMBER -> if (darkTheme) AmberDark else AmberLight
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AuraTypography,
        content = content
    )
}

package com.example.f1project.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.f1project.R

// KOLORY ZESPOŁÓW

val teamColors = mapOf(
    "mercedes"     to Color(0xFF00D2BE),
    "ferrari"      to Color(0xFFDC0000),
    "red_bull"     to Color(0xFF0600EF),
    "mclaren"      to Color(0xFFFF8700),
    "alpine"       to Color(0xFF0090FF),
    "rb"           to Color(0xFF0032FF),
    "sauber"       to Color(0xFF00FF00),
    "aston_martin" to Color(0xFF006F62),
    "williams"     to Color(0xFF005AFF),
    "haas"         to Color(0xFFB6BABD)
)

// KOLORY PODIUM

object PodiumColors {
    @Composable
    fun forPosition(position: Int?): Color? {
        val lightSurface = MaterialTheme.colorScheme.surface.luminance() > 0.5f
        return when (position) {
            1 -> if (lightSurface) Color(0xFF785800) else Color(0xFFF1C85C)
            2 -> if (lightSurface) Color(0xFF485765) else Color(0xFFC6D0DA)
            3 -> if (lightSurface) Color(0xFF854623) else Color(0xFFE9AD82)
            else -> null
        }
    }
}

// Dwie palety o wspólnym grafitowym tle kart i czerwonym akcencie marki.
object F1Brand {
    val carbon = Color(0xFF1B1C1E)
    val carbonElevated = Color(0xFF282A2D)
    val carbonHigh = Color(0xFF33363A)
    val carbonLine = Color(0xFF55595F)
    val racingRed = Color(0xFFFF6A6B)
    val racingRedDim = Color(0xFF48272A)
    val silver = Color(0xFFBFC2C5)
    val chalk = Color(0xFFF6F5F3)
}

private val DarkColorScheme = darkColorScheme(
    primary                = F1Brand.racingRed,
    onPrimary              = Color(0xFF320C0E),
    primaryContainer       = F1Brand.racingRedDim,
    onPrimaryContainer     = Color(0xFFFFDDDB),
    secondary              = F1Brand.silver,
    onSecondary            = F1Brand.carbon,
    secondaryContainer     = F1Brand.carbonHigh,
    onSecondaryContainer   = F1Brand.chalk,
    background             = F1Brand.carbon,
    onBackground           = F1Brand.chalk,
    surface                = F1Brand.carbonElevated,
    onSurface              = F1Brand.chalk,
    surfaceContainer       = F1Brand.carbonElevated,
    surfaceContainerHigh   = F1Brand.carbonHigh,
    surfaceContainerHighest = F1Brand.carbonHigh,
    surfaceContainerLow    = F1Brand.carbon,
    surfaceContainerLowest = F1Brand.carbon,
    surfaceVariant         = F1Brand.carbonHigh,
    onSurfaceVariant       = F1Brand.silver,
    outline                = F1Brand.carbonLine,
    outlineVariant         = Color(0xFF42454A),
    error                  = Color(0xFFFFB4AB),
    onError                = Color(0xFF490006),
)

private val LightColorScheme = lightColorScheme(
    primary                = Color(0xFFA52229),
    onPrimary              = Color.White,
    primaryContainer       = Color(0xFFFBE1E0),
    onPrimaryContainer     = Color(0xFF58151A),
    secondary              = Color(0xFF51565D),
    onSecondary            = Color.White,
    secondaryContainer     = Color(0xFFE8E9EA),
    onSecondaryContainer   = F1Brand.carbon,
    background             = Color(0xFFF4F4F2),
    onBackground           = F1Brand.carbon,
    surface                = Color.White,
    onSurface              = F1Brand.carbon,
    surfaceContainer       = Color.White,
    surfaceContainerHigh   = Color(0xFFECECEE),
    surfaceContainerHighest = Color(0xFFECECEE),
    surfaceContainerLow    = Color(0xFFF4F4F2),
    surfaceContainerLowest = Color(0xFFF4F4F2),
    surfaceVariant         = Color(0xFFECECEE),
    onSurfaceVariant       = Color(0xFF53575D),
    outline                = Color(0xFF787D82),
    outlineVariant         = Color(0xFFD9DADD),
    error                  = Color(0xFFAA1B21),
    onError                = Color.White,
)

// TYPOGRAFIA

private val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage   = "com.google.android.gms",
    certificates      = R.array.com_google_android_gms_fonts_certs
)

private val robotoCondensed = GoogleFont("Roboto Condensed")

private val F1FontFamily = FontFamily(
    Font(googleFont = robotoCondensed, fontProvider = provider),
    Font(
        googleFont = robotoCondensed,
        fontProvider = provider,
        weight = FontWeight.Bold
    )
)

private val F1Typography = Typography(
    displayLarge = TextStyle(
        fontFamily   = F1FontFamily,
        fontWeight   = FontWeight.Bold,
        fontSize     = 48.sp,
        lineHeight   = 52.sp,
        letterSpacing = (-0.5).sp
    ),
    displayMedium = TextStyle(
        fontFamily   = F1FontFamily,
        fontWeight   = FontWeight.Bold,
        fontSize     = 36.sp,
        lineHeight   = 40.sp,
        letterSpacing = (-0.3).sp
    ),
    displaySmall = TextStyle(
        fontFamily   = F1FontFamily,
        fontWeight   = FontWeight.Bold,
        fontSize     = 30.sp,
        lineHeight   = 34.sp
    ),
    headlineLarge = TextStyle(
        fontFamily   = F1FontFamily,
        fontWeight   = FontWeight.Bold,
        fontSize     = 28.sp,
        lineHeight   = 32.sp
    ),
    headlineMedium = TextStyle(
        fontFamily   = F1FontFamily,
        fontWeight   = FontWeight.Bold,
        fontSize     = 24.sp,
        lineHeight   = 28.sp
    ),
    headlineSmall = TextStyle(
        fontFamily   = F1FontFamily,
        fontWeight   = FontWeight.Bold,
        fontSize     = 20.sp,
        lineHeight   = 24.sp
    ),
    titleLarge = TextStyle(
        fontFamily   = F1FontFamily,
        fontWeight   = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 25.sp
    ),
    titleMedium = TextStyle(
        fontFamily   = F1FontFamily,
        fontWeight   = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily   = F1FontFamily,
        fontWeight   = FontWeight.Bold,
        fontSize     = 13.sp,
        lineHeight   = 17.sp
    ),
    bodyLarge = TextStyle(
        fontFamily   = FontFamily.SansSerif,
        fontWeight   = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 23.sp
    ),
    bodyMedium = TextStyle(
        fontFamily   = FontFamily.SansSerif,
        fontWeight   = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily   = FontFamily.SansSerif,
        fontWeight   = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily    = FontFamily.SansSerif,
        fontWeight    = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.4.sp
    ),
    labelMedium = TextStyle(
        fontFamily    = FontFamily.SansSerif,
        fontWeight    = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.3.sp
    ),
    labelSmall = TextStyle(
        fontFamily    = FontFamily.SansSerif,
        fontWeight    = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.15.sp
    )
)

// WYMIARY — wszystkie dp w jednym miejscu

object F1Dimens {
    // Odstępy
    val spacingXs: Dp   = 4.dp
    val spacingS: Dp    = 8.dp
    val spacingM: Dp    = 14.dp
    val spacingL: Dp    = 16.dp
    val spacingXl: Dp   = 24.dp
    val spacingXxl: Dp  = 32.dp

    // Karty — płaski, minimalistyczny styl: prawie zero elevation, oparcie o kontrast powierzchni
    val cardPaddingH: Dp      = 16.dp
    val cardPaddingV: Dp      = 14.dp
    val cardElevation: Dp     = 0.dp
    val cardElevationHigh: Dp = 1.dp
    val cardCornerRadius: Dp  = 16.dp
    val cardCornerRadiusS: Dp = 12.dp

    // Elementy
    val teamBarWidth: Dp      = 4.dp
    val positionColumnWidth: Dp = 44.dp
    val iconSize: Dp          = 22.dp
    val dividerThickness: Dp  = 1.dp

    // Listy
    val listPaddingV: Dp      = 20.dp
    val listItemSpacing: Dp   = 10.dp

    // TopBar

    // Widget (używane w F1Widget.kt)

    // Paddingów offset dla linii czasów w wynikach
    val timesRowStartPadding: Dp = 63.dp

    // Responsywność — szerokość treści na dużych ekranach (tablety/foldy)
    val maxContentWidth: Dp   = 640.dp
}

// FLAGI NARODOWOŚCI

private val nationalityToCode = mapOf(
    "American"      to "US", "Argentine"     to "AR", "Australian"    to "AU",
    "Austrian"      to "AT", "Belgian"       to "BE", "Brazilian"     to "BR",
    "British"       to "GB", "Canadian"      to "CA", "Chinese"       to "CN",
    "Colombian"     to "CO", "Czech"         to "CZ", "Danish"        to "DK",
    "Dutch"         to "NL", "Finnish"       to "FI", "French"        to "FR",
    "German"        to "DE", "Hungarian"     to "HU", "Indian"        to "IN",
    "Indonesian"    to "ID", "Irish"         to "IE", "Italian"       to "IT",
    "Japanese"      to "JP", "Malaysian"     to "MY", "Mexican"       to "MX",
    "Monegasque"    to "MC", "New Zealander" to "NZ", "Polish"        to "PL",
    "Portuguese"    to "PT", "Russian"       to "RU", "South African" to "ZA",
    "Spanish"       to "ES", "Swedish"       to "SE", "Swiss"         to "CH",
    "Thai"          to "TH", "Uruguayan"     to "UY", "Venezuelan"    to "VE"
)

private val alpha3ToAlpha2 = mapOf(
    "AUT" to "AT", "ARG" to "AR", "AUS" to "AU", "BEL" to "BE",
    "BRA" to "BR", "CAN" to "CA", "CHN" to "CN", "COL" to "CO",
    "CZE" to "CZ", "DEN" to "DK", "FIN" to "FI", "FRA" to "FR",
    "GBR" to "GB", "GER" to "DE", "HUN" to "HU", "IND" to "IN",
    "INA" to "ID", "IRL" to "IE", "ITA" to "IT", "JPN" to "JP",
    "MAL" to "MY", "MEX" to "MX", "MON" to "MC", "NED" to "NL",
    "NZL" to "NZ", "POL" to "PL", "POR" to "PT", "RSA" to "ZA",
    "RUS" to "RU", "ESP" to "ES", "SWE" to "SE", "SUI" to "CH",
    "THA" to "TH", "URU" to "UY", "USA" to "US", "VEN" to "VE"
)

fun getFlag(nationality: String): String {
    val code = when (nationality.length) {
        2 -> nationality.uppercase()
        3 -> alpha3ToAlpha2[nationality.uppercase()]
        else -> nationalityToCode[nationality]
    } ?: return ""
    if (code.length != 2 || code.any { it !in 'A'..'Z' }) return ""
    return code.map { char -> String(Character.toChars(0x1F1E6 + (char - 'A'))) }.joinToString("")
}

// MOTYW GŁÓWNY

@Composable
fun F1ProjectTheme(
    isDarkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (isDarkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !isDarkTheme
                    isAppearanceLightNavigationBars = !isDarkTheme
                }
            }
        }
    }

    CompositionLocalProvider(LocalF1WindowSize provides windowSize()) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography  = F1Typography,
            content     = content
        )
    }
}

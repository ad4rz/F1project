package com.example.f1project.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Color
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

object F1DarkColors {
    val primary = F1Brand.racingRed
    val onPrimary = Color(0xFF320C0E)
    val primaryContainer = F1Brand.racingRedDim
    val onPrimaryContainer = Color(0xFFFFDDDB)
    val secondary = F1Brand.silver
    val onSecondary = F1Brand.carbon
    val secondaryContainer = F1Brand.carbonHigh
    val onSecondaryContainer = F1Brand.chalk
    val background = F1Brand.carbon
    val onBackground = F1Brand.chalk
    val surface = F1Brand.carbonElevated
    val onSurface = F1Brand.chalk
    val surfaceVariant = F1Brand.carbonHigh
    val onSurfaceVariant = F1Brand.silver
    val outline = F1Brand.carbonLine
    val outlineVariant = Color(0xFF42454A)
    val error = Color(0xFFFFB4AB)
    val onError = Color(0xFF490006)
}

object F1LightColors {
    val primary = Color(0xFFA52229)
    val onPrimary = Color.White
    val primaryContainer = Color(0xFFFBE1E0)
    val onPrimaryContainer = Color(0xFF58151A)
    val secondary = Color(0xFF51565D)
    val onSecondary = Color.White
    val secondaryContainer = Color(0xFFE8E9EA)
    val onSecondaryContainer = F1Brand.carbon
    val background = Color(0xFFF4F4F2)
    val onBackground = F1Brand.carbon
    val surface = Color.White
    val onSurface = F1Brand.carbon
    val surfaceVariant = Color(0xFFECECEE)
    val onSurfaceVariant = Color(0xFF53575D)
    val outline = Color(0xFF787D82)
    val outlineVariant = Color(0xFFD9DADD)
    val error = Color(0xFFAA1B21)
    val onError = Color.White
}

private val DarkColorScheme = darkColorScheme(
    primary                = F1DarkColors.primary,
    onPrimary              = F1DarkColors.onPrimary,
    primaryContainer       = F1DarkColors.primaryContainer,
    onPrimaryContainer     = F1DarkColors.onPrimaryContainer,
    secondary              = F1DarkColors.secondary,
    onSecondary            = F1DarkColors.onSecondary,
    secondaryContainer     = F1DarkColors.secondaryContainer,
    onSecondaryContainer   = F1DarkColors.onSecondaryContainer,
    background             = F1DarkColors.background,
    onBackground           = F1DarkColors.onBackground,
    surface                = F1DarkColors.surface,
    onSurface              = F1DarkColors.onSurface,
    surfaceContainer       = F1DarkColors.surface,
    surfaceContainerHigh   = F1DarkColors.surfaceVariant,
    surfaceContainerHighest = F1DarkColors.surfaceVariant,
    surfaceContainerLow    = F1DarkColors.background,
    surfaceContainerLowest = F1DarkColors.background,
    surfaceVariant         = F1DarkColors.surfaceVariant,
    onSurfaceVariant       = F1DarkColors.onSurfaceVariant,
    outline                = F1DarkColors.outline,
    outlineVariant         = F1DarkColors.outlineVariant,
    error                  = F1DarkColors.error,
    onError                = F1DarkColors.onError,
)

private val LightColorScheme = lightColorScheme(
    primary                = F1LightColors.primary,
    onPrimary              = F1LightColors.onPrimary,
    primaryContainer       = F1LightColors.primaryContainer,
    onPrimaryContainer     = F1LightColors.onPrimaryContainer,
    secondary              = F1LightColors.secondary,
    onSecondary            = F1LightColors.onSecondary,
    secondaryContainer     = F1LightColors.secondaryContainer,
    onSecondaryContainer   = F1LightColors.onSecondaryContainer,
    background             = F1LightColors.background,
    onBackground           = F1LightColors.onBackground,
    surface                = F1LightColors.surface,
    onSurface              = F1LightColors.onSurface,
    surfaceContainer       = F1LightColors.surface,
    surfaceContainerHigh   = F1LightColors.surfaceVariant,
    surfaceContainerHighest = F1LightColors.surfaceVariant,
    surfaceContainerLow    = F1LightColors.background,
    surfaceContainerLowest = F1LightColors.background,
    surfaceVariant         = F1LightColors.surfaceVariant,
    onSurfaceVariant       = F1LightColors.onSurfaceVariant,
    outline                = F1LightColors.outline,
    outlineVariant         = F1LightColors.outlineVariant,
    error                  = F1LightColors.error,
    onError                = F1LightColors.onError,
)

// TYPOGRAFIA

private val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage   = "com.google.android.gms",
    certificates      = R.array.com_google_android_gms_fonts_certs
)

private val robotoCondensed = GoogleFont("Roboto Condensed")

val F1FontFamily = FontFamily(
    Font(googleFont = robotoCondensed, fontProvider = provider),
    Font(
        googleFont = robotoCondensed,
        fontProvider = provider,
        weight = FontWeight.Bold
    )
)

val F1Typography = Typography(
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

// Alias dla kompatybilności wstecznej z istniejącym kodem
val Typography = F1Typography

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
    val positionBadgeSize: Dp = 38.dp
    val positionColumnWidth: Dp = 44.dp
    val iconSize: Dp          = 22.dp
    val dividerThickness: Dp  = 1.dp

    // Listy
    val listPaddingH: Dp      = 16.dp
    val listPaddingV: Dp      = 20.dp
    val listItemSpacing: Dp   = 10.dp

    // TopBar
    val topBarElevation: Dp   = 0.dp

    // Widget (używane w F1Widget.kt)
    val widgetPadding: Dp     = 12.dp
    val widgetBarWidth: Dp    = 3.dp
    val widgetBarHeight: Dp   = 14.dp

    // Paddingów offset dla linii czasów w wynikach
    val timesRowStartPadding: Dp = 63.dp

    // Responsywność — szerokość treści na dużych ekranach (tablety/foldy)
    val maxContentWidth: Dp   = 640.dp
}

// FLAGI NARODOWOŚCI

val nationalityToCode = mapOf(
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

val alpha3ToAlpha2 = mapOf(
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

val driverAcronymToCountry = mapOf(
    "VER" to "NL", "NOR" to "GB", "LEC" to "MC", "PIA" to "AU",
    "SAI" to "ES", "RUS" to "GB", "HAM" to "GB", "ANT" to "GB",
    "ALO" to "ES", "STR" to "CA", "GAS" to "FR", "OCO" to "FR",
    "ALB" to "TH", "COL" to "FR", "TSU" to "JP", "HAD" to "NZ",
    "HUL" to "DE", "BEA" to "AU", "BOR" to "BR", "DOO" to "AU",
    "LAW" to "NZ", "MAG" to "DK", "ZHO" to "CN", "BOT" to "FI",
    "PER" to "MX", "DEV" to "NL", "SAR" to "US", "MSC" to "DE",
    "VET" to "DE", "RAI" to "FI", "KUB" to "PL"
)

fun countryCodeToFlag(code: String): String {
    if (code.length != 2) return ""
    return code.uppercase().map { char ->
        String(Character.toChars(0x1F1E6 + (char - 'A')))
    }.joinToString("")
}

fun getFlag(nationality: String): String {
    if (nationality.isBlank()) return ""
    if (nationality.length == 2) return countryCodeToFlag(nationality)
    if (nationality.length == 3) {
        val driverCountry = driverAcronymToCountry[nationality.uppercase()]
        if (driverCountry != null) return countryCodeToFlag(driverCountry)
        val alpha2 = alpha3ToAlpha2[nationality.uppercase()]
        if (alpha2 != null) return countryCodeToFlag(alpha2)
    }
    val alpha2 = nationalityToCode[nationality]
    if (alpha2 != null) return countryCodeToFlag(alpha2)
    return ""
}

val nationalityFlags: Map<String, String> by lazy {
    nationalityToCode.mapValues { (_, code) -> countryCodeToFlag(code) }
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

    CompositionLocalProvider(LocalF1WindowSize provides rememberF1WindowSize()) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography  = F1Typography,
            content     = content
        )
    }
}

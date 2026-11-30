package com.example.f1project.ui.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp

// KLASY SZEROKOŚCI OKNA
// Pozwalają całej aplikacji dostosować odstępy, liczbę kolumn
// i maksymalną szerokość treści do proporcji oraz rozdzielczości
// ekranu — telefon, duży telefon, tablet, fold.

enum class F1WindowSize { COMPACT, MEDIUM, EXPANDED }

@Composable
fun rememberF1WindowSize(): F1WindowSize {
    val widthDp = LocalConfiguration.current.screenWidthDp
    return when {
        widthDp < 600 -> F1WindowSize.COMPACT   // typowy telefon, pion
        widthDp < 840 -> F1WindowSize.MEDIUM    // duży telefon / telefon poziomo / mały tablet
        else -> F1WindowSize.EXPANDED           // tablet / fold rozłożony
    }
}

val LocalF1WindowSize = staticCompositionLocalOf { F1WindowSize.COMPACT }

/** Poziomy margines ekranu skalowany do szerokości okna. */
val F1WindowSize.screenPaddingH: Dp
    get() = when (this) {
        F1WindowSize.COMPACT -> F1Dimens.spacingL   // 16dp
        F1WindowSize.MEDIUM -> F1Dimens.spacingXl    // 24dp
        F1WindowSize.EXPANDED -> F1Dimens.spacingXxl // 32dp
    }

/** Liczba kolumn siatki (np. wyniki, klasyfikacja w widoku kafelkowym) dopasowana do szerokości. */
val F1WindowSize.gridColumns: Int
    get() = when (this) {
        F1WindowSize.COMPACT -> 1
        F1WindowSize.MEDIUM -> 2
        F1WindowSize.EXPANDED -> 3
    }

/**
 * Kontener, który powinien opakowywać treść każdego ekranu.
 * Na telefonie zachowuje się jak zwykły Box na pełną szerokość.
 * Na większych ekranach (tablet, fold, telefon w poziomie) wyśrodkowuje
 * treść i ogranicza jej maksymalną szerokość, tak aby proporcje
 * elementów (karty, listy, typografia) pozostały czytelne niezależnie
 * od rozdzielczości i proporcji ekranu.
 */
@Composable
fun ResponsiveScreen(
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    windowSize: F1WindowSize = LocalF1WindowSize.current,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = if (windowSize == F1WindowSize.EXPANDED) F1Dimens.maxContentWidth else Dp.Unspecified)
                .fillMaxSize(),
            contentAlignment = contentAlignment,
            content = content
        )
    }
}

/** Zestaw paddingów dla list/kolumn, spójny z bieżącą klasą szerokości okna. */
@Composable
fun rememberResponsiveContentPadding(vertical: Dp = F1Dimens.listPaddingV): PaddingValues {
    val windowSize = LocalF1WindowSize.current
    return PaddingValues(
        horizontal = windowSize.screenPaddingH,
        vertical = vertical
    )
}

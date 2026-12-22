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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class F1WindowSize { COMPACT, MEDIUM, EXPANDED }

@Composable
internal fun windowWidth(): Dp =
    with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }

@Composable
internal fun windowSize(): F1WindowSize {
    val width = windowWidth()
    return when {
        width < 600.dp -> F1WindowSize.COMPACT   // typowy telefon, pion
        width < 840.dp -> F1WindowSize.MEDIUM    // duży telefon / telefon poziomo / mały tablet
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

/** Na dużych ekranach listy i karty pozostają wyśrodkowane. */
@Composable
fun ResponsiveScreen(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = if (LocalF1WindowSize.current == F1WindowSize.EXPANDED) F1Dimens.maxContentWidth else Dp.Unspecified)
                .fillMaxSize(),
            content = content
        )
    }
}

@Composable
fun responsiveContentPadding() = PaddingValues(
    horizontal = LocalF1WindowSize.current.screenPaddingH,
    vertical = F1Dimens.listPaddingV
)

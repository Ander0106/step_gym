package com.step_gym.app.core.diseno

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.step_gym.app.R

/** Figtree va dentro de la app (un solo archivo con todos los grosores). Licencia en assets/licencias. */
@OptIn(ExperimentalTextApi::class)
private val Figtree = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map {
        Font(R.font.figtree, it, variationSettings = FontVariation.Settings(FontVariation.weight(it.weight)))
    },
)

/** Sin la separación extra de Material: Figtree no la necesita y descuadra el texto justificado. */
private fun TextStyle.figtree() = copy(fontFamily = Figtree, letterSpacing = 0.sp)

internal val Letra = Typography().run {
    copy(
        displayLarge = displayLarge.figtree(),
        displayMedium = displayMedium.figtree(),
        displaySmall = displaySmall.figtree(),
        headlineLarge = headlineLarge.figtree(),
        headlineMedium = headlineMedium.figtree(),
        headlineSmall = headlineSmall.figtree(),
        titleLarge = titleLarge.figtree(),
        titleMedium = titleMedium.figtree(),
        titleSmall = titleSmall.figtree(),
        bodyLarge = bodyLarge.figtree(),
        bodyMedium = bodyMedium.figtree(),
        bodySmall = bodySmall.figtree(),
        labelLarge = labelLarge.figtree(),
        labelMedium = labelMedium.figtree(),
        labelSmall = labelSmall.figtree(),
    )
}

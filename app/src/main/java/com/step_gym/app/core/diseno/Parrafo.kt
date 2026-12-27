package com.step_gym.app.core.diseno

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign

/**
 * Texto de varias líneas, parejo a los dos lados. Corta palabras con guion para no dejar huecos.
 * Con letra grande entran pocas palabras por línea y los huecos molestan al leer: ahí va a la izquierda.
 */
@Composable
fun Parrafo(
    texto: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
) {
    val parejo = LocalDensity.current.fontScale <= 1.3f
    Text(
        texto,
        modifier,
        color = color,
        style = if (parejo) {
            style.copy(
                textAlign = TextAlign.Justify,
                hyphens = Hyphens.Auto,
                lineBreak = LineBreak.Paragraph,
                // Los guiones siguen las sílabas del español aunque el teléfono esté en otro idioma.
                localeList = LocaleList("es"),
            )
        } else {
            style
        },
    )
}

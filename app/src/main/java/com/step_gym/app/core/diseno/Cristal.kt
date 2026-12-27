package com.step_gym.app.core.diseno

import android.os.Build
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Vidrio: luz que entra por arriba a la izquierda, borde brillante y una sombra corta. */
private fun Modifier.vidrio(forma: Shape, relleno: Brush, cristal: Cristal, altura: Dp): Modifier = this
    .shadow(altura, forma, clip = false, ambientColor = cristal.sombra, spotColor = cristal.sombra)
    .background(relleno, forma)
    .border(1.dp, Brush.linearGradient(cristal.brillo), forma)

@Composable
internal fun Modifier.cristalTarjeta(forma: Shape = MaterialTheme.shapes.large): Modifier {
    val cristal = LocalCristal.current
    return vidrio(forma, Brush.linearGradient(cristal.tarjeta), cristal, 3.dp)
}

/** Para piezas chicas: botones secundarios, opciones y los botones + y −. */
@Composable
internal fun Modifier.cristalPieza(forma: Shape): Modifier {
    val cristal = LocalCristal.current
    return vidrio(forma, Brush.linearGradient(cristal.pieza), cristal, 2.dp)
}

/** Teñido con el color elegido. El texto va con [Cristal.sobreBoton]. */
@Composable
internal fun Modifier.cristalBoton(forma: Shape): Modifier {
    val cristal = LocalCristal.current
    return vidrio(forma, Brush.verticalGradient(cristal.boton), cristal, 3.dp)
}

/** Lo que se ve detrás de la barra. Null si el teléfono no puede desenfocar. */
private val LocalDetras = compositionLocalOf<GraphicsLayer?> { null }

/** Al llegar a algo con el teclado o un lector de pantalla, no lo deja tapado por la barra. */
@OptIn(ExperimentalFoundationApi::class)
private class SobreLaBarra(private val alto: Float) : BringIntoViewSpec {
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float =
        super.calculateScrollDistance(offset, size, containerSize - alto)
}

/** Pantalla con la barra flotando sobre el contenido. Quien la usa deja lugar abajo con el margen. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PantallaConBarra(barra: @Composable () -> Unit, contenido: @Composable (PaddingValues) -> Unit) {
    val detras = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) rememberGraphicsLayer() else null
    val fondo = MaterialTheme.colorScheme.background
    CompositionLocalProvider(LocalDetras provides detras) {
        Scaffold(bottomBar = barra) { margen ->
            val alto = with(LocalDensity.current) { margen.calculateBottomPadding().toPx() }
            val libre = remember(alto) { SobreLaBarra(alto) }
            Box(
                Modifier.fillMaxSize().drawWithContent {
                    if (detras == null) {
                        drawContent()
                    } else {
                        detras.record {
                            drawRect(fondo)
                            this@drawWithContent.drawContent()
                        }
                        drawLayer(detras)
                    }
                },
            ) {
                CompositionLocalProvider(LocalBringIntoViewSpec provides libre) { contenido(margen) }
            }
        }
    }
}

/** Desenfoca lo que pasa por detrás. Antes de Android 12 no se puede: la barra va casi opaca. */
@Composable
internal fun Modifier.cristalBarra(forma: Shape): Modifier {
    val cristal = LocalCristal.current
    val detras = LocalDetras.current
    val borroso = if (detras != null) rememberGraphicsLayer() else null
    var lugar by remember { mutableStateOf(Offset.Zero) }
    val tinte: Color = cristal.barra.copy(alpha = if (detras != null) 0.72f else 0.96f)
    return this
        .onGloballyPositioned { lugar = it.positionInRoot() }
        .clip(forma)
        .drawBehind {
            if (detras != null && borroso != null) {
                val radio = 14.dp.toPx()
                borroso.renderEffect = BlurEffect(radio, radio, TileMode.Clamp)
                borroso.record { translate(-lugar.x, -lugar.y) { drawLayer(detras) } }
                drawLayer(borroso)
            }
            drawRect(tinte)
        }
        .border(1.dp, Brush.linearGradient(cristal.brillo), forma)
}

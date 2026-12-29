package com.step_gym.app.pantallas.hoy

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/** Mueve con el dedo un renglón de la lista, después de mantenerlo presionado. */
class Arrastre(private val lista: LazyListState, private val alcance: CoroutineScope, private val paso: Float) {
    /** El renglón de arriba (-1) o de abajo (1) con el que puede cambiar de lugar. */
    internal var vecino: (id: String, sentido: Int) -> String? = { _, _ -> null }
    internal var intercambiar: (id: String, sentido: Int) -> Unit = { _, _ -> }
    internal var alSoltar: () -> Unit = {}

    /** El renglón levantado. Null si no hay ninguno. */
    var id by mutableStateOf<String?>(null)
        private set

    /** Dónde lo lleva el dedo. No cambia aunque la lista se mueva por debajo. */
    private var arriba by mutableFloatStateOf(0f)
    private var acomodo: Job? = null

    private fun renglon(id: String?) = lista.layoutInfo.visibleItemsInfo.find { it.key == id }

    /** Distancia entre el dedo y el lugar que ocupa en la lista. */
    fun corrimiento(): Float = renglon(id)?.let { arriba - it.offset } ?: 0f

    internal fun levantar(y: Float): Boolean {
        val enLista = y + lista.layoutInfo.viewportStartOffset
        val tocado = lista.layoutInfo.visibleItemsInfo.find { enLista >= it.offset && enLista < it.offset + it.size }
        val nuevo = tocado?.key as? String ?: return false
        if (vecino(nuevo, -1) == null && vecino(nuevo, 1) == null) return false
        acomodo?.cancel()
        arriba = tocado.offset.toFloat()
        id = nuevo
        return true
    }

    internal fun mover(dy: Float) {
        if (id == null) return
        arriba += dy
        revisar()
    }

    /** Cambia de lugar al pasar la mitad del vecino. */
    internal fun revisar() {
        val id = id ?: return
        val propio = renglon(id) ?: return
        for (sentido in listOf(-1, 1)) {
            val otro = renglon(vecino(id, sentido)) ?: continue
            // Si no coincide, la lista todavía no se redibujó desde el cambio anterior.
            if (otro.index != propio.index + sentido) continue
            val mitad = otro.offset + otro.size / 2f
            val paso = if (sentido < 0) arriba < mitad else arriba + propio.size > mitad
            if (!paso) continue
            // La lista sigue al primer renglón visible: sin esto se correría junto con él.
            if (minOf(propio.index, otro.index) <= lista.firstVisibleItemIndex) {
                lista.requestScrollToItem(lista.firstVisibleItemIndex, lista.firstVisibleItemScrollOffset)
            }
            intercambiar(id, sentido)
            return
        }
    }

    internal fun soltar() {
        val soltado = id ?: return
        alSoltar()
        acomodo = alcance.launch {
            animate(corrimiento(), 0f, animationSpec = tween(150)) { valor, _ ->
                renglon(soltado)?.let { arriba = it.offset + valor }
            }
            id = null
        }
    }

    /** Cuánto debe avanzar la lista si el renglón llegó a un borde y todavía puede seguir. */
    internal fun avance(): Float {
        val id = id ?: return 0f
        val alto = renglon(id)?.size ?: return 0f
        val fin = lista.layoutInfo.viewportEndOffset - lista.layoutInfo.afterContentPadding
        return when {
            arriba < 0 && vecino(id, -1) != null -> -paso
            arriba + alto > fin && vecino(id, 1) != null -> paso
            else -> 0f
        }
    }
}

@Composable
fun recordarArrastre(
    lista: LazyListState,
    vecino: (id: String, sentido: Int) -> String?,
    intercambiar: (id: String, sentido: Int) -> Unit,
    alSoltar: () -> Unit,
): Arrastre {
    val alcance = rememberCoroutineScope()
    val paso = with(LocalDensity.current) { 6.dp.toPx() }
    val arrastre = remember(lista, paso) { Arrastre(lista, alcance, paso) }
    SideEffect {
        arrastre.vecino = vecino
        arrastre.intercambiar = intercambiar
        arrastre.alSoltar = alSoltar
    }
    LaunchedEffect(arrastre) {
        snapshotFlow { arrastre.avance() }.collectLatest { avance ->
            while (avance != 0f && lista.scrollBy(avance) != 0f) {
                arrastre.revisar()
                withFrameNanos { }
            }
        }
    }
    return arrastre
}

/** Va en la lista y no en cada renglón: al cambiar de lugar, el renglón perdería el dedo. */
@Composable
fun Modifier.arrastrable(arrastre: Arrastre): Modifier {
    val vibracion = LocalHapticFeedback.current
    return pointerInput(arrastre) {
        detectDragGesturesAfterLongPress(
            onDragStart = { if (arrastre.levantar(it.y)) vibracion.performHapticFeedback(HapticFeedbackType.LongPress) },
            onDragEnd = arrastre::soltar,
            onDragCancel = arrastre::soltar,
            onDrag = { _, cambio -> arrastre.mover(cambio.y) },
        )
    }
}

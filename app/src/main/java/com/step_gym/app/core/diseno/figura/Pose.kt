package com.step_gym.app.core.diseno.figura

import androidx.compose.ui.geometry.Offset

/** Coordenadas "x y x y…" sobre un lienzo de unos 300 × 190. */
internal class Pose(
    cabeza: String,
    torso: String,
    pierna: String,
    brazo: String,
    val accesorio: Accesorio? = null,
    otraPierna: String? = null,
    otroBrazo: String? = null,
) {
    val cabeza = puntos(cabeza).single()
    val torso = puntos(torso)
    val pierna = puntos(pierna)
    val brazo = puntos(brazo)
    val otraPierna = otraPierna?.let(::puntos)
    val otroBrazo = otroBrazo?.let(::puntos)
}

internal sealed interface Accesorio
internal class Plataforma(val x: Float) : Accesorio
internal class Rodillo(val x: Float, val y: Float) : Accesorio
internal class Mancuerna(val x: Float, val y: Float, val vertical: Boolean = false) : Accesorio

/** Agarre en ([x], [y]) unido a la polea de la máquina. */
internal class Cable(val x: Float, val y: Float, val poleaX: Float, val poleaY: Float) : Accesorio
internal class Varios(vararg val partes: Accesorio) : Accesorio

internal class Dibujo(val equipo: String, val poses: List<Pose>, val principal: Int = 0)

private fun puntos(texto: String) =
    texto.split(' ').map { it.toFloat() }.chunked(2) { (x, y) -> Offset(x, y) }

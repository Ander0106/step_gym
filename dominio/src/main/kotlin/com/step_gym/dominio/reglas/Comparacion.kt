package com.step_gym.dominio.reglas

import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.Serie
import kotlin.math.abs

sealed interface Comparacion {
    data object PrimeraVez : Comparacion
    data object Igual : Comparacion
    data class CambioPeso(val diferencia: Peso, val subio: Boolean) : Comparacion

    /** Diferencia total de repeticiones o segundos. */
    data class CambioValor(val diferencia: Int, val subio: Boolean) : Comparacion
}

/** Compara primero el peso más alto. Si es el mismo, el total de repeticiones o segundos. */
fun comparar(hoy: List<Serie>, antes: List<Serie>?): Comparacion {
    if (antes.isNullOrEmpty()) return Comparacion.PrimeraVez
    val pesoHoy = hoy.mapNotNull { it.peso }.maxByOrNull { it.centesimas }
    val pesoAntes = antes.mapNotNull { it.peso }.maxByOrNull { it.centesimas }
    if (pesoHoy != null && pesoAntes != null) {
        val cambio = pesoHoy.centesimas - pesoAntes.en(pesoHoy.unidad).centesimas
        if (cambio != 0) return Comparacion.CambioPeso(Peso(abs(cambio), pesoHoy.unidad), cambio > 0)
    }
    val cambio = hoy.sumOf { it.valor } - antes.sumOf { it.valor }
    return if (cambio == 0) Comparacion.Igual else Comparacion.CambioValor(abs(cambio), cambio > 0)
}

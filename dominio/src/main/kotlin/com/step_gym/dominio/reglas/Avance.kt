package com.step_gym.dominio.reglas

import com.step_gym.dominio.modelo.Marca
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.UnidadPeso
import java.time.LocalDate

/** Mejor serie de un día. */
data class Punto(val fecha: LocalDate, val peso: Peso?, val valor: Int)

/** [puntos] va del más antiguo al más reciente. */
data class Avance(val ejercicioId: String, val puntos: List<Punto>)

/** Mejor serie de cada día por ejercicio. Primero los que más días se hicieron. */
fun avances(marcas: List<Marca>, unidad: UnidadPeso): List<Avance> =
    marcas.groupBy { it.ejercicioId }
        .map { (id, deEste) ->
            val puntos = deEste.groupBy { it.fecha }.toSortedMap().map { (fecha, delDia) ->
                delDia.map { Punto(fecha, it.peso?.en(unidad), it.valor) }
                    .maxWith(compareBy({ it.peso?.centesimas ?: 0 }, { it.valor }))
            }
            Avance(id, puntos)
        }
        .sortedWith(compareByDescending<Avance> { it.puntos.size }.thenByDescending { it.puntos.last().fecha })

/** Descarta errores de escritura, como 624 en vez de 62,4. No opina sobre el peso de nadie. */
fun pesoCorporalPosible(peso: Peso): Boolean = peso.centesimas in when (peso.unidad) {
    UnidadPeso.KG -> 2_000..40_000
    UnidadPeso.LB -> 4_400..88_000
}

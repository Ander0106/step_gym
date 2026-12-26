package com.step_gym.dominio.reglas

import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.modelo.EjercicioSesion
import com.step_gym.dominio.modelo.Esfuerzo
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.Registro
import com.step_gym.dominio.modelo.UnidadPeso

data class Valores(val peso: Peso?, val valor: Int)

/** Por qué se sugieren esos números. La pantalla lo explica con palabras. */
enum class Motivo {
    PRIMERA_VEZ,

    /** Completó dos veces seguidas con el mismo peso y le sobraba. */
    SUBIR,

    /** Completó una vez: si lo repite, la próxima sube. */
    CONFIRMAR,

    /** Completó, pero sin que le sobrara nada. */
    CONSOLIDAR,

    /** Le faltaron repeticiones o series. */
    COMPLETAR,

    /** Le faltaron y además llegó al límite. */
    ALIVIAR,

    /** Sin peso: ya llega al objetivo. */
    SUMAR,

    /** Sin peso: todavía no llega. */
    MANTENER,
}

data class Sugerencia(val valores: Valores, val motivo: Motivo)

/** Sesiones anteriores que mira la regla. */
const val SESIONES_PARA_SUGERIR = 2

private const val PESO_MAXIMO = 999_900

/**
 * Regla de progresión, sección 4 de docs/plan.md. [historial] va del más reciente al más antiguo.
 * Es una propuesta: un entrenador debe validarla.
 */
fun sugerir(ejercicio: Ejercicio, valorObjetivo: Int, historial: List<Registro>, unidad: UnidadPeso): Sugerencia {
    val ultima = historial.getOrNull(0)?.takeIf { it.series.isNotEmpty() }
    if (!ejercicio.usaPeso) return sugerirSinPeso(ejercicio, ultima)

    val peso = ultima?.series?.last()?.peso?.en(unidad)
    if (ultima == null || peso == null) {
        val inicial = Peso(ejercicio.pesoInicial ?: 0, UnidadPeso.KG).en(unidad)
        return Sugerencia(Valores(inicial, valorObjetivo), Motivo.PRIMERA_VEZ)
    }
    val completa = ultima.completo(unidad)
    val alLimite = ultima.esfuerzo == Esfuerzo.LIMITE
    val anterior = historial.getOrNull(1)
    val dosSeguidas = completa && anterior != null && anterior.completo(unidad) &&
        anterior.series.first().peso?.en(unidad) == peso
    return when {
        !completa && alLimite -> Sugerencia(Valores(peso, ultima.series.last().valor), Motivo.ALIVIAR)
        !completa -> Sugerencia(Valores(peso, valorObjetivo), Motivo.COMPLETAR)
        alLimite -> Sugerencia(Valores(peso, valorObjetivo), Motivo.CONSOLIDAR)
        dosSeguidas -> {
            val mas = (peso.centesimas + ejercicio.pasoEn(unidad)).coerceAtMost(PESO_MAXIMO)
            Sugerencia(Valores(Peso(mas, unidad), valorObjetivo), Motivo.SUBIR)
        }
        else -> Sugerencia(Valores(peso, valorObjetivo), Motivo.CONFIRMAR)
    }
}

private fun sugerirSinPeso(ejercicio: Ejercicio, ultima: Registro?): Sugerencia {
    if (ultima == null) return Sugerencia(Valores(null, ejercicio.valorInicial), Motivo.PRIMERA_VEZ)
    val completa = ultima.completo(UnidadPeso.INICIAL)
    return Sugerencia(
        Valores(null, ultima.series.maxOf { it.valor }),
        if (completa) Motivo.SUMAR else Motivo.MANTENER,
    )
}

/** Hizo todas las series, llegó al objetivo en cada una y no cambió de peso. */
private fun Registro.completo(unidad: UnidadPeso): Boolean =
    series.size >= seriesObjetivo &&
        series.all { it.valor >= valorObjetivo && it.peso?.en(unidad) == series.first().peso?.en(unidad) }

/** Con qué números aparece la próxima serie: los de la serie anterior de hoy o, si es la primera, los sugeridos. */
fun valoresIniciales(enSesion: EjercicioSesion, sugerencia: Sugerencia, unidad: UnidadPeso): Valores =
    enSesion.series.lastOrNull()?.let { Valores(it.peso?.en(unidad), it.valor) } ?: sugerencia.valores

/** Al cambiar de ejercicio se conserva el objetivo si se miden igual. Si no, vale el del catálogo. */
fun objetivoAlReemplazar(actual: Ejercicio, nuevo: Ejercicio, valorObjetivo: Int): Int =
    if (actual.medicion == nuevo.medicion) valorObjetivo else nuevo.valorObjetivo

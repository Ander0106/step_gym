package com.step_gym.dominio.reglas

import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.modelo.EjercicioSesion
import com.step_gym.dominio.modelo.Esfuerzo
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.Registro
import com.step_gym.dominio.modelo.UnidadPeso
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class Valores(val peso: Peso?, val valor: Int)

/** Por qué se sugieren esos números. La pantalla lo explica con palabras. */
enum class Motivo {
    PRIMERA_VEZ,

    /** Completó dos veces seguidas con el mismo peso y le sobraba. */
    SUBIR,

    /** Completó con repeticiones de más en todas las series: sube sin esperar otra sesión. */
    SOBRAR,

    /** Completó una vez: si lo repite, la próxima sube. */
    CONFIRMAR,

    /** Completó, pero sin que le sobrara nada. */
    CONSOLIDAR,

    /** Le faltaron repeticiones o series. */
    COMPLETAR,

    /** Le faltaron y además llegó al límite. */
    ALIVIAR,

    /** Le faltaron repeticiones dos veces seguidas con el mismo peso. */
    BAJAR,

    /** Estuvo un tiempo sin entrenar: vuelve con menos. */
    VOLVER,

    /** Sin peso: ya llega al objetivo. */
    SUMAR,

    /** Sin peso: todavía no llega. */
    MANTENER,
}

data class Sugerencia(val valores: Valores, val motivo: Motivo)

/** Sesiones anteriores que mira la regla. */
const val SESIONES_PARA_SUGERIR = 2

private const val PESO_MAXIMO = 999_900

/** Repeticiones de más en cada serie que muestran que el peso quedó liviano. Un entrenador debe confirmarlo. */
private const val REPETICIONES_DE_MAS = 2

/** Días sin entrenar desde los que se baja, y cuánto por ciento. Un entrenador debe confirmarlos. */
const val DIAS_DE_PAUSA = 14
private const val DIAS_DE_PAUSA_LARGA = 28
private const val BAJA_POR_PAUSA = 10
private const val BAJA_POR_PAUSA_LARGA = 20

/**
 * El mayor hueco sin entrenar nada desde la última vez que hizo un ejercicio ([desde]). No basta
 * contar los días de ese ejercicio: con pocos días por semana tarda en repetirse sin que haya pausa.
 */
fun diasDePausa(desde: LocalDate, entrenados: Collection<LocalDate>, hoy: LocalDate): Int =
    (entrenados.filter { it > desde && it < hoy } + desde + hoy).sorted()
        .zipWithNext { a, b -> ChronoUnit.DAYS.between(a, b) }.max().toInt()

private fun bajaPorPausa(dias: Int) = when {
    dias >= DIAS_DE_PAUSA_LARGA -> BAJA_POR_PAUSA_LARGA
    dias >= DIAS_DE_PAUSA -> BAJA_POR_PAUSA
    else -> 0
}

/**
 * Regla de progresión, sección 4 de docs/plan.md. [historial] va del más reciente al más antiguo.
 * [pausa] son los días de [diasDePausa]. Es una propuesta: un entrenador debe validarla.
 */
fun sugerir(
    ejercicio: Ejercicio,
    valorObjetivo: Int,
    historial: List<Registro>,
    unidad: UnidadPeso,
    pausa: Int = 0,
): Sugerencia {
    val baja = bajaPorPausa(pausa)
    val ultima = historial.getOrNull(0)?.takeIf { it.series.isNotEmpty() }
    if (!ejercicio.usaPeso) return sugerirSinPeso(ejercicio, ultima, baja)

    val peso = ultima?.series?.last()?.peso?.en(unidad)
    if (ultima == null || peso == null) {
        val inicial = Peso(ejercicio.pesoInicial ?: 0, UnidadPeso.KG).en(unidad)
        return Sugerencia(Valores(inicial, valorObjetivo), Motivo.PRIMERA_VEZ)
    }
    if (baja > 0) {
        // Baja a un peso que exista en el gimnasio, sin quedar en cero.
        val paso = ejercicio.pasoEn(unidad)
        val menos = peso.centesimas * (100 - baja) / 100 / paso * paso
        val centesimas = menos.coerceAtLeast(minOf(paso, peso.centesimas))
        return Sugerencia(Valores(Peso(centesimas, unidad), valorObjetivo), Motivo.VOLVER)
    }
    val completa = ultima.completo(unidad)
    val alLimite = ultima.esfuerzo == Esfuerzo.LIMITE
    val anterior = historial.getOrNull(1)
    val dosSeguidas = completa && anterior != null && anterior.completo(unidad) &&
        anterior.series.first().peso?.en(unidad) == peso
    // Lo anotado ya dice cuánto costó: no hace falta preguntarlo.
    val leSobro = completa && ultima.series.all { it.valor >= ultima.valorObjetivo + REPETICIONES_DE_MAS }
    val noLlego = ultima.quedoCorto(peso, unidad) && anterior?.quedoCorto(peso, unidad) == true
    return when {
        !completa && (alLimite || noLlego) -> {
            // Mejor completar con un poco menos que repetir un peso que no pudo.
            val menos = peso.centesimas - ejercicio.pasoEn(unidad)
            if (menos > 0) {
                Sugerencia(Valores(Peso(menos, unidad), valorObjetivo), if (noLlego) Motivo.BAJAR else Motivo.ALIVIAR)
            } else {
                Sugerencia(Valores(peso, valorObjetivo), Motivo.COMPLETAR)
            }
        }
        !completa -> Sugerencia(Valores(peso, valorObjetivo), Motivo.COMPLETAR)
        alLimite -> Sugerencia(Valores(peso, valorObjetivo), Motivo.CONSOLIDAR)
        dosSeguidas || leSobro -> {
            val mas = (peso.centesimas + ejercicio.pasoEn(unidad)).coerceAtMost(PESO_MAXIMO)
            Sugerencia(Valores(Peso(mas, unidad), valorObjetivo), if (dosSeguidas) Motivo.SUBIR else Motivo.SOBRAR)
        }
        else -> Sugerencia(Valores(peso, valorObjetivo), Motivo.CONFIRMAR)
    }
}

private fun sugerirSinPeso(ejercicio: Ejercicio, ultima: Registro?, baja: Int): Sugerencia {
    if (ultima == null) return Sugerencia(Valores(null, ejercicio.valorInicial), Motivo.PRIMERA_VEZ)
    val marca = ultima.series.maxOf { it.valor }
    if (baja > 0) {
        return Sugerencia(Valores(null, (marca * (100 - baja) / 100).coerceAtLeast(1)), Motivo.VOLVER)
    }
    val completa = ultima.completo(UnidadPeso.INICIAL)
    return Sugerencia(
        Valores(null, marca),
        if (completa) Motivo.SUMAR else Motivo.MANTENER,
    )
}

/** Hizo todas las series, llegó al objetivo en cada una y no cambió de peso. */
private fun Registro.completo(unidad: UnidadPeso): Boolean =
    series.size >= seriesObjetivo &&
        series.all { it.valor >= valorObjetivo && it.peso?.en(unidad) == series.first().peso?.en(unidad) }

/** Hizo todo con [peso] y en alguna serie no llegó al objetivo. Dejar series sin hacer no cuenta: pudo faltarle tiempo. */
private fun Registro.quedoCorto(peso: Peso, unidad: UnidadPeso): Boolean =
    series.all { it.peso?.en(unidad) == peso } && series.any { it.valor < valorObjetivo }

/** Con qué números aparece la próxima serie: los de la serie anterior de hoy o, si es la primera, los sugeridos. */
fun valoresIniciales(enSesion: EjercicioSesion, sugerencia: Sugerencia, unidad: UnidadPeso): Valores =
    enSesion.series.lastOrNull()?.let { Valores(it.peso?.en(unidad), it.valor) } ?: sugerencia.valores

/** Al cambiar de ejercicio se conserva el objetivo si se miden igual. Si no, vale el del catálogo. */
fun objetivoAlReemplazar(actual: Ejercicio, nuevo: Ejercicio, valorObjetivo: Int): Int =
    if (actual.medicion == nuevo.medicion) valorObjetivo else nuevo.valorObjetivo

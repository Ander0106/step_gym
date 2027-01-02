package com.step_gym.app.core

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.step_gym.app.R
import com.step_gym.dominio.modelo.Medicion
import com.step_gym.dominio.modelo.Musculo
import com.step_gym.dominio.modelo.Objetivo
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.Serie
import com.step_gym.dominio.modelo.UnidadPeso
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** La app está solo en español. */
val IDIOMA: Locale = Locale.forLanguageTag("es")

private val FECHA = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", IDIOMA)
private val FECHA_CORTA = DateTimeFormatter.ofPattern("d MMM", IDIOMA)

private val HORA = DateTimeFormatter.ofPattern("H:mm", IDIOMA)

fun textoHora(ahora: Long): String = Instant.ofEpochMilli(ahora).atZone(ZoneId.systemDefault()).format(HORA)

fun textoFecha(fecha: LocalDate): String = fecha.format(FECHA)

fun textoFechaCorta(fecha: LocalDate): String = fecha.format(FECHA_CORTA)

val Objetivo.nombre: Int
    @StringRes get() = when (this) {
        Objetivo.PONERME_EN_FORMA -> R.string.objetivo_forma
        Objetivo.GANAR_MUSCULO -> R.string.objetivo_musculo
        Objetivo.BAJAR_DE_PESO -> R.string.objetivo_peso
    }

/** Unidad elegida en Ajustes. Lo guardado no se convierte: solo cambia cómo se muestra. */
val LocalUnidad = staticCompositionLocalOf { UnidadPeso.INICIAL }

@Composable
fun textoPeso(peso: Peso): String = peso.en(LocalUnidad.current).let {
    stringResource(if (it.unidad == UnidadPeso.KG) R.string.peso_kg else R.string.peso_lb, it.texto())
}

/** "40 kg × 12", "12 rep." o "25 s". */
@Composable
fun textoSerie(serie: Serie, medicion: Medicion): String = when (medicion) {
    Medicion.PESO_REPETICIONES -> serie.peso?.let { stringResource(R.string.serie_peso, textoPeso(it), serie.valor) }
        ?: stringResource(R.string.serie_repeticiones, serie.valor)
    Medicion.REPETICIONES -> stringResource(R.string.serie_repeticiones, serie.valor)
    Medicion.SEGUNDOS -> stringResource(R.string.serie_segundos, serie.valor)
}

/** Resume un ejercicio: "40 kg · 12, 12, 10 repeticiones" si el peso no cambió. */
@Composable
fun textoSeries(series: List<Serie>, medicion: Medicion): String {
    val unidad = LocalUnidad.current
    val peso = series.firstOrNull()?.peso?.en(unidad)
    if (medicion == Medicion.PESO_REPETICIONES && peso != null && series.all { it.peso?.en(unidad) == peso }) {
        val valores = series.joinToString { it.valor.toString() }
        val repeticiones = pluralStringResource(R.plurals.repeticiones, series.sumOf { it.valor }, valores)
        return stringResource(R.string.unir, textoPeso(peso), repeticiones)
    }
    return series.map { textoSerie(it, medicion) }.joinToString(" · ")
}

@get:StringRes
val Musculo.nombre: Int
    get() = when (this) {
        Musculo.CUADRICEPS -> R.string.musculo_cuadriceps
        Musculo.GLUTEOS -> R.string.musculo_gluteos
        Musculo.ADUCTORES -> R.string.musculo_aductores
        Musculo.FEMORALES -> R.string.musculo_femorales
        Musculo.PANTORRILLAS -> R.string.musculo_pantorrillas
        Musculo.ABDOMEN -> R.string.musculo_abdomen
        Musculo.PECHO -> R.string.musculo_pecho
        Musculo.ESPALDA -> R.string.musculo_espalda
        Musculo.HOMBROS -> R.string.musculo_hombros
        Musculo.BICEPS -> R.string.musculo_biceps
        Musculo.TRICEPS -> R.string.musculo_triceps
    }

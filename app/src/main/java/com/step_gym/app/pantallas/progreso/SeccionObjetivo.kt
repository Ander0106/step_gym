package com.step_gym.app.pantallas.progreso

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.step_gym.app.R
import com.step_gym.app.core.diseno.BotonPrincipal
import com.step_gym.app.core.diseno.HojaOpciones
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.cristalTarjeta
import com.step_gym.app.core.diseno.letraGrande
import com.step_gym.app.core.nombre
import com.step_gym.app.core.textoPeso
import com.step_gym.dominio.modelo.Objetivo
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.reglas.AvanceObjetivo
import kotlin.math.abs

/** Responde "¿voy bien?" con una frase. En verde solo cuando avanza: si no, lo dice sin regañar. */
@Composable
internal fun SeccionObjetivo(
    objetivo: Objetivo,
    avance: AvanceObjetivo,
    alCambiar: (Objetivo) -> Unit,
    alMedir: () -> Unit,
) {
    var eligiendo by rememberSaveable { mutableStateOf(false) }
    Column(
        Modifier.fillMaxWidth().cristalTarjeta().padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(MaterialTheme.colorScheme.onSurfaceVariant)) {
                        append(stringResource(R.string.objetivo_tuyo))
                    }
                    append(" ")
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(stringResource(objetivo.nombre)) }
                },
                Modifier.weight(1f).semantics { heading() },
                style = MaterialTheme.typography.bodyMedium,
            )
            val leido = stringResource(R.string.objetivo_cambiar_leer)
            TextButton({ eligiendo = true }, Modifier.semantics { contentDescription = leido }) {
                Text(stringResource(R.string.objetivo_cambiar))
            }
        }
        when (avance) {
            is AvanceObjetivo.Constante -> Constante(avance)
            is AvanceObjetivo.Fuerza -> Fuerza(avance)
            is AvanceObjetivo.PesoCorporal -> PesoCorporal(avance, alMedir)
        }
    }
    if (eligiendo) {
        HojaOpciones(
            stringResource(R.string.inicio_objetivo),
            stringResource(R.string.objetivo_cambiar_ayuda),
            Objetivo.entries.map { it to stringResource(it.nombre) },
            objetivo,
            alCambiar,
        ) { eligiendo = false }
    }
}

@Composable
private fun Frase(texto: String, bien: Boolean) = Text(
    texto,
    color = if (bien) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface,
    fontWeight = FontWeight.SemiBold,
    style = MaterialTheme.typography.titleLarge,
)

@Composable
private fun Constante(avance: AvanceObjetivo.Constante) {
    val estaSemana = stringResource(R.string.objetivo_esta_semana, avance.estaSemana, avance.plan)
    val total = avance.semanas.size
    if (total == 0) {
        Frase(estaSemana, bien = avance.estaSemana >= avance.plan)
        Suave(stringResource(R.string.objetivo_semana_en_curso))
        return
    }
    val cumplidas = avance.cumplidas
    Frase(
        if (cumplidas == 0) {
            stringResource(R.string.objetivo_sin_cumplir)
        } else {
            pluralStringResource(R.plurals.objetivo_cumplidas, total, cumplidas, total)
        },
        bien = cumplidas * 2 >= total,
    )
    val esquema = MaterialTheme.colorScheme
    // La frase ya lo dice.
    Row(Modifier.fillMaxWidth().clearAndSetSemantics {}) {
        avance.semanas.forEach { dias ->
            val cumplio = dias >= avance.plan
            Column(
                Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    Modifier.size(30.dp).background(if (cumplio) esquema.tertiary else esquema.surfaceVariant, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (cumplio) Icon(Iconos.Check, null, Modifier.size(16.dp), tint = esquema.onTertiary)
                }
                Text(
                    stringResource(R.string.objetivo_dias, minOf(dias, avance.plan), avance.plan),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
    Suave(if (cumplidas == 0) stringResource(R.string.objetivo_plan_alto, avance.plan) else estaSemana)
}

@Composable
private fun Fuerza(avance: AvanceObjetivo.Fuerza) {
    val (subieron, total) = avance
    if (total == 0) {
        Frase(stringResource(R.string.objetivo_pronto), bien = false)
        Suave(stringResource(R.string.objetivo_pronto_fuerza))
        return
    }
    Frase(
        if (subieron == 0) {
            stringResource(R.string.objetivo_sin_subir)
        } else {
            pluralStringResource(R.plurals.objetivo_mas_fuerte, total, subieron, total)
        },
        bien = subieron > 0,
    )
    val esquema = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(total) {
            Box(
                Modifier
                    .weight(1f)
                    .height(9.dp)
                    .background(if (it < subieron) esquema.tertiary else esquema.surfaceVariant, CircleShape),
            )
        }
    }
    Suave(stringResource(if (subieron == 0) R.string.objetivo_sin_subir_texto else R.string.objetivo_periodo))
}

@Composable
private fun PesoCorporal(avance: AvanceObjetivo.PesoCorporal, alMedir: () -> Unit) {
    val semanas = avance.semanas
    if (semanas.size < 2) {
        val sinDatos = semanas.isEmpty()
        Frase(stringResource(if (sinDatos) R.string.objetivo_sin_peso else R.string.objetivo_pronto), bien = false)
        if (sinDatos) BotonPrincipal(stringResource(R.string.objetivo_anotar_peso), alMedir)
        Suave(stringResource(if (sinDatos) R.string.objetivo_una_vez else R.string.objetivo_pronto_peso))
        return
    }
    val cambio = avance.cambio
    val cuanto = textoPeso(Peso(abs(cambio), semanas.first().second.unidad))
    val duracion = avance.duracion
    Frase(
        when {
            cambio < 0 -> pluralStringResource(R.plurals.objetivo_bajaste, duracion, cuanto, duracion)
            cambio > 0 -> pluralStringResource(R.plurals.objetivo_subiste, duracion, cuanto, duracion)
            else -> stringResource(R.string.objetivo_peso_igual)
        },
        bien = cambio < 0,
    )
    LineaSemanal(semanas.map { it.second })
    Suave(stringResource(if (cambio > 0) R.string.objetivo_peso_varia else R.string.objetivo_promedio))
}

/** Un punto por semana, cada uno sobre su número. */
@Composable
private fun LineaSemanal(pesos: List<Peso>) {
    val esquema = MaterialTheme.colorScheme
    val menor = pesos.minOf { it.centesimas }
    val mayor = pesos.maxOf { it.centesimas }
    Column(Modifier.fillMaxWidth().clearAndSetSemantics {}) {
        Canvas(Modifier.fillMaxWidth().height(52.dp)) {
            val margen = 8.dp.toPx()
            val lugares = pesos.mapIndexed { i, peso ->
                val alto = if (mayor == menor) 0.5f else (mayor - peso.centesimas).toFloat() / (mayor - menor)
                Offset(size.width * (i + 0.5f) / pesos.size, margen + (size.height - margen * 2) * alto)
            }
            lugares.zipWithNext { a, b -> drawLine(esquema.primary, a, b, 3.dp.toPx(), StrokeCap.Round) }
            lugares.forEachIndexed { i, lugar ->
                drawCircle(esquema.primary, (if (i == lugares.lastIndex) 6.dp else 4.dp).toPx(), lugar)
            }
        }
        Row {
            pesos.forEachIndexed { i, peso ->
                val ultimo = i == pesos.lastIndex
                // Con letra grande solo entran el primero y el último.
                Text(
                    if (letraGrande() && i > 0 && !ultimo) "" else peso.texto(),
                    Modifier.weight(1f),
                    color = if (ultimo) esquema.onSurface else esquema.onSurfaceVariant,
                    fontWeight = if (ultimo) FontWeight.SemiBold else null,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

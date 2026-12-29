package com.step_gym.app.pantallas.entrenamiento

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.step_gym.app.R
import com.step_gym.app.core.LocalUnidad
import com.step_gym.app.core.diseno.BotonPaso
import com.step_gym.app.core.diseno.CampoNumero
import com.step_gym.app.core.diseno.Parrafo
import com.step_gym.app.core.diseno.Tarjeta
import com.step_gym.app.core.diseno.figura.FiguraEjercicio
import com.step_gym.app.pantallas.entrenamiento.EntrenamientoEstado.Entrenando
import com.step_gym.dominio.modelo.ConteoPeso
import com.step_gym.dominio.modelo.UnidadPeso

/** Un arco por serie: verde la hecha, del color elegido la que toca. */
@Composable
internal fun Anillo(estado: Entrenando, modifier: Modifier = Modifier) {
    val esquema = MaterialTheme.colorScheme
    val lado = if (LocalConfiguration.current.screenHeightDp < 700) 150.dp else 204.dp
    // Con letra grande el texto no cabe dentro del anillo y va debajo.
    val letraGrande = LocalDensity.current.fontScale > 1.3f
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(lado), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val grosor = 7.dp.toPx()
                val vuelta = 360f / estado.seriesObjetivo
                repeat(estado.seriesObjetivo) { i ->
                    drawArc(
                        color = when {
                            i + 1 == estado.corrigiendo -> esquema.primary
                            i < estado.series.size -> esquema.tertiary
                            i == estado.series.size && estado.corrigiendo == null -> esquema.primary
                            else -> esquema.outlineVariant
                        },
                        startAngle = -90f + i * vuelta + 8f,
                        sweepAngle = vuelta - 16f,
                        useCenter = false,
                        topLeft = Offset(grosor / 2, grosor / 2),
                        size = Size(size.width - grosor, size.height - grosor),
                        style = Stroke(grosor, cap = StrokeCap.Round),
                    )
                }
            }
            Column(Modifier.padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                FiguraEjercicio(
                    estado.ejercicio.id,
                    Modifier.fillMaxWidth().height(lado * 0.52f),
                    animada = true,
                    musculo = estado.ejercicio.musculos.first(),
                )
                if (!letraGrande) TextoSerie(estado)
            }
        }
        if (letraGrande) TextoSerie(estado)
    }
}

@Composable
private fun TextoSerie(estado: Entrenando) {
    Text(
        when {
            estado.corrigiendo != null ->
                stringResource(R.string.entreno_corrigiendo, estado.corrigiendo)
            estado.completo -> stringResource(R.string.entreno_series_listas, estado.series.size)
            else -> stringResource(R.string.entreno_serie, estado.numeroSerie, estado.seriesObjetivo)
        },
        Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.bodyMedium,
    )
}

/** Cuántas series hacer de este ejercicio. */
@Composable
internal fun CantidadSeries(estado: Entrenando, alMover: (Int) -> Unit, modifier: Modifier = Modifier) {
    val nombre = stringResource(R.string.entreno_series)
    val total = estado.seriesObjetivo
    val leido = pluralStringResource(R.plurals.entreno_cantidad_series, total, total)
    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            nombre.replaceFirstChar(Char::uppercase),
            Modifier.weight(1f).clearAndSetSemantics {},
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        BotonPaso(
            "−",
            stringResource(R.string.entreno_bajar, nombre),
            Modifier.widthIn(min = 56.dp),
            activo = total > estado.seriesPosibles.first,
        ) { alMover(-1) }
        Text(
            total.toString(),
            Modifier.widthIn(min = 40.dp).semantics {
                contentDescription = leido
                liveRegion = LiveRegionMode.Polite
            },
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        BotonPaso(
            "+",
            stringResource(R.string.entreno_subir, nombre),
            Modifier.widthIn(min = 56.dp),
            activo = total < estado.seriesPosibles.last,
        ) { alMover(1) }
    }
}

@Composable
internal fun CamposSerie(
    estado: Entrenando,
    alEscribirPeso: (String) -> Unit,
    alEscribirValor: (String) -> Unit,
    alMoverPeso: (Int) -> Unit,
    alMoverValor: (Int) -> Unit,
    alMoverSeries: (Int) -> Unit,
) {
    val ejercicio = estado.ejercicio
    val enLibras = LocalUnidad.current == UnidadPeso.LB
    val porMano = ejercicio.conteoPeso == ConteoPeso.POR_MANO
    val peso: @Composable (Modifier) -> Unit = {
        CampoNumero(
            etiqueta = stringResource(
                when {
                    enLibras && porMano -> R.string.entreno_libras_mano
                    enLibras -> R.string.entreno_libras
                    porMano -> R.string.entreno_kilos_mano
                    else -> R.string.entreno_kilos
                },
            ),
            texto = estado.peso,
            alEscribir = alEscribirPeso,
            alMover = alMoverPeso,
            teclado = KeyboardType.Decimal,
            modifier = it,
        )
    }
    val valor: @Composable (Modifier) -> Unit = {
        CampoNumero(
            etiqueta = stringResource(
                if (ejercicio.esTiempo) R.string.entreno_segundos else R.string.entreno_repeticiones,
            ),
            texto = estado.valor,
            alEscribir = alEscribirValor,
            alMover = alMoverValor,
            teclado = KeyboardType.Number,
            modifier = it,
        )
    }
    Tarjeta {
        when {
            !ejercicio.usaPeso -> valor(Modifier.fillMaxWidth())
            // Con letra grande las dos columnas no caben una al lado de la otra.
            LocalDensity.current.fontScale > 1.3f -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                peso(Modifier.fillMaxWidth())
                valor(Modifier.fillMaxWidth())
            }
            else -> Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                peso(Modifier.weight(1f))
                valor(Modifier.weight(1f))
            }
        }
        // Al corregir se cambia una serie, no cuántas son.
        if (estado.corrigiendo == null) CantidadSeries(estado, alMoverSeries, Modifier.padding(top = 14.dp))
        estado.error?.let {
            Parrafo(
                stringResource(
                    when (it) {
                        ErrorSerie.PESO -> R.string.entreno_error_peso
                        ErrorSerie.VALOR -> R.string.entreno_error_valor
                        ErrorSerie.GUARDAR -> R.string.entreno_error_guardar
                    },
                ),
                Modifier.padding(top = 10.dp).semantics { liveRegion = LiveRegionMode.Assertive },
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

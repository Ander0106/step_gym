package com.step_gym.app.pantallas.entrenamiento

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.LocalUnidad
import com.step_gym.app.core.diseno.BotonPaso
import com.step_gym.app.core.diseno.CAPSULA
import com.step_gym.app.core.diseno.FilaNumero
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.Parrafo
import com.step_gym.app.core.diseno.Tarjeta
import com.step_gym.app.core.diseno.figura.FiguraEjercicio
import com.step_gym.app.core.diseno.fondoGrupo
import com.step_gym.app.core.textoSerie
import com.step_gym.app.pantallas.entrenamiento.EntrenamientoEstado.Entrenando
import com.step_gym.dominio.modelo.ConteoPeso
import com.step_gym.dominio.modelo.UnidadPeso
import kotlinx.coroutines.flow.StateFlow

/**
 * Un arco por serie: verde la hecha, del color elegido la que toca. Al descansar, la cuenta ocupa el lugar del
 * dibujo: así nada de la pantalla se mueve. Un texto dice en qué etapa está: haciendo ejercicio o descansando.
 */
@Composable
internal fun Anillo(
    estado: Entrenando,
    descanso: StateFlow<Int>,
    alAlargar: () -> Unit,
    alSaltar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val esquema = MaterialTheme.colorScheme
    val segundos by descanso.collectAsStateWithLifecycle()
    val lado = if (LocalConfiguration.current.screenHeightDp < 700) 172.dp else 208.dp
    // Con letra grande el texto no cabe dentro del anillo y va debajo.
    val letra = LocalDensity.current.fontScale
    val letraGrande = letra > 1.3f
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
            when {
                segundos == 0 -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    FiguraEjercicio(
                        estado.ejercicio.id,
                        // Abajo el anillo se angosta: con letra algo más grande, el dibujo cede lugar a los textos.
                        Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(lado * if (letra > 1.1f) 0.44f else 0.52f),
                        animada = true,
                        musculo = estado.ejercicio.musculos.first(),
                    )
                    if (!letraGrande) TextoSerie(estado, descansando = false)
                }
                letraGrande -> Cuenta(segundos, MaterialTheme.typography.headlineLarge)
                else -> Column(Modifier.padding(top = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Cuenta(segundos, MaterialTheme.typography.displayMedium)
                    TextoSerie(estado, descansando = true)
                    OpcionesDescanso(alAlargar, alSaltar)
                }
            }
        }
        if (letraGrande) {
            TextoSerie(estado, descansando = segundos > 0)
            if (segundos > 0) OpcionesDescanso(alAlargar, alSaltar)
        }
    }
}

@Composable
private fun Cuenta(segundos: Int, letra: TextStyle) {
    val leido = stringResource(R.string.descanso_restante, segundos)
    Text(
        "%d:%02d".format(segundos / 60, segundos % 60),
        Modifier.clearAndSetSemantics { contentDescription = leido },
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        softWrap = false,
        style = letra,
    )
}

@Composable
private fun OpcionesDescanso(alAlargar: () -> Unit, alSaltar: () -> Unit) {
    Row {
        listOf(
            Triple(R.string.descanso_mas, R.string.descanso_mas_leer, alAlargar),
            Triple(R.string.descanso_saltar, R.string.descanso_saltar_leer, alSaltar),
        ).forEach { (texto, leer, accion) ->
            val leido = stringResource(leer)
            TextButton(
                accion,
                Modifier.semantics { contentDescription = leido },
                contentPadding = PaddingValues(horizontal = 12.dp),
            ) { Text(stringResource(texto)) }
        }
    }
}

@Composable
private fun TextoSerie(estado: Entrenando, descansando: Boolean) {
    val serie = when {
        estado.corrigiendo != null -> stringResource(R.string.entreno_corrigiendo, estado.corrigiendo)
        estado.completo -> pluralStringResource(R.plurals.otra_serie_titulo, estado.series.size, estado.series.size)
        else -> stringResource(R.string.entreno_serie, estado.numeroSerie, estado.seriesObjetivo)
    }
    val soloDescansa = descansando && estado.corrigiendo == null && !estado.completo
    if (!descansando && estado.corrigiendo == null && !estado.completo) {
        Text(
            stringResource(R.string.entreno_haciendo),
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
    Text(
        // La ficha marcada ya muestra cuál sigue. Con TalkBack se dice.
        if (soloDescansa) stringResource(R.string.descanso_titulo) else serie,
        Modifier.semantics {
            liveRegion = LiveRegionMode.Polite
            if (soloDescansa) contentDescription = serie
        },
        color = if (soloDescansa) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.bodyMedium,
    )
}

/** Cuántas series son: − y + a los costados, como en kilos y repeticiones, y las fichas en el medio. */
@Composable
internal fun SeccionSeries(estado: Entrenando, alCorregir: (numero: Int) -> Unit, alMover: (Int) -> Unit) {
    val total = estado.seriesObjetivo
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(stringResource(R.string.entreno_series), style = MaterialTheme.typography.bodyMedium)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            val boton = Modifier.widthIn(min = 48.dp)
            // Al llegar al tope se apagan, sin moverse de lugar. No se quita una serie ya hecha.
            BotonPaso("−", stringResource(R.string.entreno_quitar_serie), boton, total > estado.seriesPosibles.first) {
                alMover(-1)
            }
            FichasSeries(estado, alCorregir, Modifier.weight(1f))
            BotonPaso("+", stringResource(R.string.entreno_sumar_serie), boton, total < estado.seriesPosibles.last) {
                alMover(1)
            }
        }
    }
}

/** Una ficha por serie. Tocar una hecha la corrige. */
@Composable
private fun FichasSeries(estado: Entrenando, alCorregir: (numero: Int) -> Unit, modifier: Modifier) {
    val esquema = MaterialTheme.colorScheme
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)) {
        estado.series.forEach { serie ->
            val medicion = estado.ejercicio.medicion
            val leido = stringResource(R.string.entreno_serie_hecha, serie.numero, textoSerie(serie, medicion))
            val peso = serie.peso?.en(LocalUnidad.current)?.texto()
            Ficha(
                marcada = estado.corrigiendo == serie.numero,
                fondo = esquema.tertiary.copy(alpha = 0.24f).compositeOver(esquema.background),
                modifier = Modifier
                    .clip(CAPSULA)
                    .clickable(
                        onClickLabel = stringResource(R.string.entreno_corregir),
                        role = Role.Button,
                    ) { alCorregir(serie.numero) }
                    .clearAndSetSemantics {
                        contentDescription = leido
                        role = Role.Button
                        onClick { alCorregir(serie.numero); true }
                    },
            ) {
                // Sin peso queda un solo número: el visto lo distingue de las que faltan.
                if (peso == null) Icon(Iconos.Check, contentDescription = null, Modifier.size(16.dp))
                Text(
                    if (peso == null) textoSerie(serie, medicion) else stringResource(R.string.serie_corta, peso, serie.valor),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
        (estado.numeroSerie..estado.seriesObjetivo).forEach { numero ->
            Ficha(
                marcada = numero == estado.numeroSerie && estado.corrigiendo == null,
                fondo = fondoGrupo(esquema),
                // El anillo ya dice qué serie toca.
                modifier = Modifier.clearAndSetSemantics {},
            ) { Text(numero.toString(), style = MaterialTheme.typography.labelLarge) }
        }
    }
}

/** Se ve de 38 y responde en 48. */
@Composable
private fun Ficha(marcada: Boolean, fondo: Color, modifier: Modifier, contenido: @Composable RowScope.() -> Unit) {
    Box(modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp), contentAlignment = Alignment.Center) {
        val borde = if (marcada) MaterialTheme.colorScheme.primary else Color.Transparent
        Row(
            Modifier
                .background(fondo, CAPSULA)
                .border(2.dp, borde, CAPSULA)
                .sizeIn(minWidth = 38.dp, minHeight = 38.dp)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            content = contenido,
        )
    }
}

@Composable
internal fun CamposSerie(
    estado: Entrenando,
    alEscribirPeso: (String) -> Unit,
    alEscribirValor: (String) -> Unit,
    alMoverPeso: (Int) -> Unit,
    alMoverValor: (Int) -> Unit,
) {
    val ejercicio = estado.ejercicio
    val enLibras = LocalUnidad.current == UnidadPeso.LB
    val porMano = ejercicio.conteoPeso == ConteoPeso.POR_MANO
    Tarjeta(margen = 14.dp) {
        if (ejercicio.usaPeso) {
            FilaNumero(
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
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
        FilaNumero(
            etiqueta = stringResource(
                if (ejercicio.esTiempo) R.string.entreno_segundos else R.string.entreno_repeticiones,
            ),
            texto = estado.valor,
            alEscribir = alEscribirValor,
            alMover = alMoverValor,
            teclado = KeyboardType.Number,
            detalle = stringResource(R.string.entreno_meta, estado.valorObjetivo),
        )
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

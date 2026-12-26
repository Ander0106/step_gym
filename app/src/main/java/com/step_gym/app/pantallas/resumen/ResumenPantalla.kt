package com.step_gym.app.pantallas.resumen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.diseno.BotonPrincipal
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.LocalRopa
import com.step_gym.app.core.diseno.Titulo
import com.step_gym.app.core.diseno.figura.FiguraCelebrando
import com.step_gym.app.core.diseno.figura.FiguraEjercicio
import com.step_gym.app.core.textoPeso
import com.step_gym.app.core.textoSeries
import com.step_gym.dominio.reglas.Comparacion

@Composable
fun ResumenPantalla(
    alVolver: () -> Unit,
    alSeguir: () -> Unit,
    viewModel: ResumenViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        estado?.let { resumen ->
            Column(Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding()) {
                Festejo(resumen)
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Titulo(stringResource(R.string.resumen_hecho))
                    resumen.lineas.forEach { Linea(it) }
                    BotonPrincipal(stringResource(R.string.listo), alVolver, Modifier.padding(top = 8.dp))
                    TextButton({ viewModel.seguir(alSeguir) }, Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text(stringResource(R.string.resumen_seguir))
                    }
                }
            }
        }
    }
}

@Composable
private fun Festejo(resumen: ResumenEstado) {
    val esquema = MaterialTheme.colorScheme
    val ropa = LocalRopa.current.copy(camiseta = esquema.background)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
            .background(esquema.primary)
            .statusBarsPadding()
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CompositionLocalProvider(LocalRopa provides ropa) {
            FiguraCelebrando(Modifier.fillMaxWidth().height(170.dp))
        }
        Text(
            stringResource(R.string.resumen_titulo),
            Modifier.semantics { heading() },
            color = esquema.onPrimary,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Row(Modifier.fillMaxWidth()) {
            val ejercicios = resumen.lineas.size
            Dato(ejercicios.toString(), pluralStringResource(R.plurals.resumen_ejercicios, ejercicios), Modifier.weight(1f))
            Dato(
                resumen.series.toString(),
                pluralStringResource(R.plurals.resumen_series, resumen.series),
                Modifier.weight(1f),
            )
            Dato(resumen.minutos.toString(), stringResource(R.string.resumen_minutos), Modifier.weight(1f))
        }
    }
}

@Composable
private fun Dato(numero: String, nombre: String, modifier: Modifier) {
    val color = MaterialTheme.colorScheme.onPrimary
    Column(modifier.semantics(mergeDescendants = true) {}, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(numero, color = color, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
        Text(nombre, color = color, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
    }
}

@Composable
private fun Linea(linea: LineaResumen) {
    val esquema = MaterialTheme.colorScheme
    val mejoro = when (val c = linea.comparacion) {
        is Comparacion.CambioPeso -> c.subio
        is Comparacion.CambioValor -> c.subio
        else -> false
    }
    Surface(color = esquema.surfaceContainer, shape = MaterialTheme.shapes.large) {
        Row(
            Modifier.fillMaxWidth().padding(10.dp).semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier.size(74.dp, 56.dp).clip(MaterialTheme.shapes.medium).background(esquema.surfaceVariant),
            ) { FiguraEjercicio(linea.ejercicio.id, Modifier.fillMaxSize().padding(4.dp)) }
            Column(Modifier.weight(1f)) {
                Text(linea.ejercicio.nombre, fontWeight = FontWeight.Bold)
                Text(
                    textoComparacion(linea.comparacion, linea.ejercicio.esTiempo),
                    color = if (mejoro) esquema.tertiary else esquema.onSurface,
                )
                Text(
                    textoSeries(linea.series, linea.ejercicio.medicion),
                    color = esquema.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            if (mejoro) Icon(Iconos.Subio, contentDescription = null, tint = esquema.tertiary)
        }
    }
}

@Composable
private fun textoComparacion(c: Comparacion, esTiempo: Boolean): String = when (c) {
    Comparacion.PrimeraVez -> stringResource(R.string.resumen_primera_vez)
    Comparacion.Igual -> stringResource(R.string.resumen_igual)
    is Comparacion.CambioPeso ->
        stringResource(if (c.subio) R.string.resumen_subio else R.string.resumen_bajo, textoPeso(c.diferencia))
    is Comparacion.CambioValor -> pluralStringResource(
        when {
            esTiempo && c.subio -> R.plurals.resumen_mas_segundos
            esTiempo -> R.plurals.resumen_menos_segundos
            c.subio -> R.plurals.resumen_mas_repeticiones
            else -> R.plurals.resumen_menos_repeticiones
        },
        c.diferencia,
        c.diferencia,
    )
}

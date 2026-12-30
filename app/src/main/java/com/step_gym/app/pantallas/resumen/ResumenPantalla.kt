package com.step_gym.app.pantallas.resumen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.diseno.BotonPrincipal
import com.step_gym.app.core.diseno.figura.FiguraCelebrando
import com.step_gym.app.core.diseno.letraGrande

@Composable
fun ResumenPantalla(
    alVolver: () -> Unit,
    alSeguir: () -> Unit,
    viewModel: ResumenViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        estado?.let { ContenidoResumen(it, alVolver) { viewModel.seguir(alSeguir) } }
    }
}

/** Primero lo que mejoró. "Listo" queda fijo abajo. */
@Composable
internal fun ContenidoResumen(resumen: ResumenEstado, alVolver: () -> Unit, alSeguir: () -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Column(Modifier.navigationBarsPadding().padding(start = 18.dp, top = 10.dp, end = 18.dp)) {
                BotonPrincipal(stringResource(R.string.listo), alVolver)
                TextButton(alSeguir, Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.resumen_seguir))
                }
            }
        },
    ) { margen ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(margen)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Festejo(resumen)
            if (resumen.todoNuevo) Text(stringResource(R.string.resumen_primera_vez))
            val mejores = resumen.mejores
            if (mejores.isNotEmpty()) {
                LineasHechas(stringResource(R.string.resumen_mejoraste, mejores.size), mejores)
            }
            if (resumen.otras.isNotEmpty()) {
                val titulo = if (mejores.isEmpty()) R.string.resumen_hecho else R.string.resumen_tambien
                LineasHechas(stringResource(titulo), resumen.otras)
            }
        }
    }
}

/** La figura a la izquierda y, al lado, lo que hizo. Con letra grande va debajo. */
@Composable
private fun Festejo(resumen: ResumenEstado) {
    if (letraGrande()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            FiguraCelebrando(Modifier.size(110.dp, 150.dp))
            Logro(resumen)
        }
    } else {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            FiguraCelebrando(Modifier.size(110.dp, 150.dp))
            Logro(resumen, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Logro(resumen: ResumenEstado, modifier: Modifier = Modifier) {
    val ejercicios = resumen.lineas.size
    val datos = listOf(
        ejercicios to pluralStringResource(R.plurals.resumen_ejercicios, ejercicios),
        resumen.series to pluralStringResource(R.plurals.resumen_series, resumen.series),
        resumen.minutos.toInt() to stringResource(R.string.resumen_minutos),
    )
    val numero = SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            stringResource(R.string.resumen_titulo),
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            buildAnnotatedString {
                datos.forEachIndexed { i, (cantidad, nombre) ->
                    if (i > 0) append(", ")
                    withStyle(numero) { append(cantidad.toString()) }
                    // Si no entra en un renglón, el número baja junto con su nombre.
                    append("\u00A0" + nombre)
                }
            },
            fontSize = 19.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

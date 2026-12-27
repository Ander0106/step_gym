package com.step_gym.app.pantallas.elegir

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.diseno.BotonPrincipal
import com.step_gym.app.core.diseno.ColorAviso
import com.step_gym.app.core.diseno.FilaOpcion
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.Parrafo
import com.step_gym.app.core.diseno.Tarjeta
import com.step_gym.app.core.diseno.Titulo
import com.step_gym.app.core.diseno.figura.CuerpoZona
import com.step_gym.dominio.modelo.Zona

@Composable
fun ElegirPantalla(alVolver: () -> Unit, alEntrenar: () -> Unit, viewModel: ElegirViewModel = hiltViewModel()) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    estado?.let { Contenido(it, alVolver, viewModel::elegir) { viewModel.empezar(alEntrenar) } }
}

@Composable
private fun Contenido(
    estado: ElegirEstado,
    alVolver: () -> Unit,
    alElegir: (Zona) -> Unit,
    alEmpezar: () -> Unit,
) {
    val suave = MaterialTheme.colorScheme.onSurfaceVariant
    val nombre = stringResource(estado.zona.nombre)
    Scaffold(
        topBar = {
            IconButton(alVolver, Modifier.statusBarsPadding().padding(horizontal = 8.dp).size(48.dp)) {
                Icon(Iconos.Volver, contentDescription = stringResource(R.string.volver))
            }
        },
        bottomBar = {
            BotonPrincipal(
                stringResource(R.string.elegir_entrenar, nombre.lowercase()),
                alEmpezar,
                Modifier.navigationBarsPadding().padding(horizontal = 18.dp, vertical = 10.dp),
            )
        },
    ) { margen ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(margen)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                stringResource(R.string.elegir_titulo),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Con letra grande el dibujo le quitaría lugar a los nombres.
                if (LocalDensity.current.fontScale <= 1.3f) {
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(MaterialTheme.shapes.large)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(vertical = 14.dp),
                    ) {
                        CuerpoZona(estado.zona, Modifier.fillMaxSize())
                    }
                }
                Column(
                    Modifier.weight(1f).selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Zona.entries.forEach { zona ->
                        FilaOpcion(stringResource(zona.nombre), zona == estado.zona, { alElegir(zona) })
                    }
                }
            }
            if (estado.reciente) {
                Tarjeta { Parrafo(stringResource(R.string.elegir_reciente, nombre.lowercase()), color = ColorAviso) }
            }
            Tarjeta {
                Titulo(stringResource(R.string.elegir_ejercicios), Modifier.padding(bottom = 6.dp))
                estado.ejercicios.forEach {
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Text(it.nombre, Modifier.weight(1f))
                        Text("${it.series} ${pluralStringResource(R.plurals.resumen_series, it.series)}", color = suave)
                    }
                }
            }
            Parrafo(
                stringResource(if (estado.cuentaParaElPlan) R.string.elegir_cuenta else R.string.elegir_no_cuenta),
                color = suave,
            )
        }
    }
}

private val Zona.nombre: Int
    get() = when (this) {
        Zona.PECHO -> R.string.zona_pecho
        Zona.ESPALDA -> R.string.zona_espalda
        Zona.HOMBROS -> R.string.zona_hombros
        Zona.BRAZOS -> R.string.zona_brazos
        Zona.PIERNAS -> R.string.zona_piernas
        Zona.ABDOMEN -> R.string.zona_abdomen
    }

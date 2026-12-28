package com.step_gym.app.pantallas.ajustes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.LocalUnidad
import com.step_gym.app.core.diseno.ColorAviso
import com.step_gym.app.core.diseno.FilaEnlace
import com.step_gym.app.core.diseno.FilaInterruptor
import com.step_gym.app.core.diseno.Opciones
import com.step_gym.app.core.diseno.PantallaConBarra
import com.step_gym.app.core.diseno.Parrafo
import com.step_gym.app.core.diseno.Tarjeta
import com.step_gym.app.core.diseno.cristalBoton
import com.step_gym.app.core.privado.rememberIdentidad
import com.step_gym.app.pantallas.ajustes.AjustesViewModel
import com.step_gym.dominio.modelo.ModoApp
import com.step_gym.dominio.modelo.UnidadPeso
import com.step_gym.dominio.reglas.Descanso

@Composable
fun AjustesPantalla(
    barra: @Composable () -> Unit,
    alAbrirPlan: () -> Unit,
    alAbrirColor: () -> Unit,
    alAbrirRecordatorio: () -> Unit,
    alAbrirDatos: () -> Unit,
    viewModel: AjustesViewModel = hiltViewModel(),
) {
    val bloquear by viewModel.bloquearFotos.collectAsStateWithLifecycle()
    val descanso by viewModel.descanso.collectAsStateWithLifecycle()
    val modo by viewModel.modo.collectAsStateWithLifecycle()
    val identidad = rememberIdentidad()
    var intento by rememberSaveable { mutableStateOf(false) }
    // Activado pero sin PIN ni huella en el teléfono no protege nada: se avisa.
    val sinBloqueo = (bloquear || intento) && !identidad.disponible()
    PantallaConBarra(barra) { margen ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(top = margen.calculateTopPadding())
                .verticalScroll(rememberScrollState())
                // El contenido pasa por detrás de la barra, pero lo último queda por encima.
                .padding(bottom = margen.calculateBottomPadding())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                stringResource(R.string.hoy_ajustes),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
            )
            FilaEnlace(stringResource(R.string.hoy_mi_plan), alAbrirPlan)
            FilaEnlace(stringResource(R.string.recordatorio_titulo), alAbrirRecordatorio)
            Tarjeta {
                Text(stringResource(R.string.modo_titulo))
                Opciones(
                    opciones = listOf(
                        ModoApp.CLARO to stringResource(R.string.modo_claro),
                        ModoApp.OSCURO to stringResource(R.string.modo_oscuro),
                        ModoApp.SISTEMA to stringResource(R.string.modo_sistema),
                    ),
                    elegida = modo,
                    alElegir = viewModel::elegir,
                    modifier = Modifier.padding(vertical = 10.dp),
                )
                Parrafo(stringResource(R.string.modo_texto), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FilaEnlace(stringResource(R.string.color_de_la_app), alAbrirColor) {
                Box(Modifier.size(26.dp).cristalBoton(CircleShape))
            }
            Tarjeta {
                Text(stringResource(R.string.ajustes_descanso))
                Opciones(
                    opciones = Descanso.OPCIONES.map { it to stringResource(R.string.ajustes_descanso_segundos, it) },
                    elegida = descanso,
                    alElegir = viewModel::elegirDescanso,
                    modifier = Modifier.padding(vertical = 10.dp),
                )
                Parrafo(
                    stringResource(R.string.ajustes_descanso_texto),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Tarjeta {
                Text(stringResource(R.string.unidad_de_peso))
                Opciones(
                    opciones = listOf(
                        UnidadPeso.KG to stringResource(R.string.unidad_kilos),
                        UnidadPeso.LB to stringResource(R.string.unidad_libras),
                    ),
                    elegida = LocalUnidad.current,
                    alElegir = viewModel::elegir,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }
            Tarjeta {
                FilaInterruptor(
                    stringResource(R.string.ajustes_bloquear),
                    bloquear,
                    { activar ->
                        intento = activar
                        // Quitar el bloqueo también pide confirmar: si no, no protegería nada.
                        if (!activar || identidad.disponible()) identidad.confirmar { viewModel.bloquearFotos(activar) }
                    },
                )
                Parrafo(
                    stringResource(if (sinBloqueo) R.string.ajustes_sin_bloqueo else R.string.ajustes_bloquear_texto),
                    color = if (sinBloqueo) ColorAviso else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FilaEnlace(stringResource(R.string.datos_titulo), alAbrirDatos)
        }
    }
}

package com.step_gym.app.pantallas.entrenamiento

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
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
import com.step_gym.app.core.diseno.BotonIcono
import com.step_gym.app.core.diseno.BotonPrincipal
import com.step_gym.app.core.diseno.BotonSecundario
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.Parrafo
import com.step_gym.app.core.diseno.letraGrande
import com.step_gym.app.pantallas.entrenamiento.EntrenamientoEstado.Entrenando
import com.step_gym.dominio.modelo.Equipo

private enum class Dialogo { TERMINAR, DESCARTAR, NOTA, OPCIONES }

@Composable
fun EntrenamientoPantalla(
    alSalir: () -> Unit,
    alTerminar: (sesionId: String) -> Unit,
    alVerEjercicio: (id: String) -> Unit,
    viewModel: EntrenamientoViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val salir by rememberUpdatedState(alSalir)
    val terminar by rememberUpdatedState(alTerminar)
    var ofrecerOtra by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.eventos.collect {
            when (it) {
                is EntrenamientoEvento.Terminado -> terminar(it.sesionId)
                EntrenamientoEvento.Descartado -> salir()
                is EntrenamientoEvento.EjercicioListo -> if (it.puedeOtra) ofrecerOtra = true else salir()
            }
        }
    }
    LaunchedEffect(estado is EntrenamientoEstado.SinSesion) {
        if (estado is EntrenamientoEstado.SinSesion) salir()
    }
    PedirNotificaciones()

    (estado as? Entrenando)?.let {
        Contenido(it, viewModel, alSalir, alVerEjercicio)
        if (ofrecerOtra) {
            HojaOtraSerie(
                hechas = it.series.size,
                alSumar = {
                    ofrecerOtra = false
                    viewModel.otraSerie()
                },
                alVolver = {
                    ofrecerOtra = false
                    alSalir()
                },
            )
        }
    }
}

/** Para avisar el fin del descanso con la pantalla apagada. Sin el permiso, el teléfono solo vibra. */
@Composable
private fun PedirNotificaciones() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    var pedido by rememberSaveable { mutableStateOf(false) }
    val pedir = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (!pedido) {
            pedido = true
            pedir.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

@Composable
private fun Contenido(
    estado: Entrenando,
    viewModel: EntrenamientoViewModel,
    alSalir: () -> Unit,
    alVerEjercicio: (String) -> Unit,
) {
    var dialogo by rememberSaveable { mutableStateOf<Dialogo?>(null) }
    var menu by rememberSaveable { mutableStateOf(false) }
    val foco = LocalFocusManager.current

    Scaffold(
        topBar = {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val color = MaterialTheme.colorScheme.onSurface
                BotonIcono(Iconos.Volver, stringResource(R.string.volver), color, alSalir)
                Text(
                    stringResource(R.string.entreno_posicion, estado.posicion, estado.totalEjercicios),
                    Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                )
                BotonIcono(Iconos.Opciones, stringResource(R.string.entreno_mas_opciones), color) { menu = true }
            }
        },
        bottomBar = {
            BarraInferior(
                estado = estado,
                alGuardar = {
                    foco.clearFocus()
                    viewModel.guardarSerie()
                },
                alCancelar = viewModel::dejarDeCorregir,
                alVolver = alSalir,
            )
        },
    ) { margen ->
        // Cada ejercicio empieza arriba, aunque el anterior se haya quedado a mitad de la lista.
        key(estado.ejercicio.id) {
            val desplazamiento = rememberScrollState()
            // Al corregir, los números quedan a la vista aunque se haya bajado hasta la lista.
            LaunchedEffect(estado.corrigiendo) {
                if (estado.corrigiendo != null) desplazamiento.animateScrollTo(0)
            }
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(margen)
                    .verticalScroll(desplazamiento)
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Anillo(
                    estado,
                    viewModel.descanso,
                    viewModel::alargarDescanso,
                    viewModel::saltarDescanso,
                    Modifier.align(Alignment.CenterHorizontally),
                )
                Text(
                    estado.ejercicio.nombre,
                    Modifier.fillMaxWidth().semantics { heading() },
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                )
                Guia(estado)
                if (estado.muestraCampos) {
                    CamposSerie(
                        estado = estado,
                        alEscribirPeso = viewModel::escribirPeso,
                        alEscribirValor = viewModel::escribirValor,
                        alMoverPeso = viewModel::moverPeso,
                        alMoverValor = viewModel::moverValor,
                    )
                }
                // Con letra grande no va abajo: taparía media pantalla.
                if (letraGrande()) AyudaPrimeraSerie(estado)
                SeccionSeries(estado, viewModel::corregir, viewModel::moverSeries)
                FlowRow(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                ) {
                    TextButton({ alVerEjercicio(estado.ejercicio.id) }) { Text(stringResource(R.string.entreno_como)) }
                    if (estado.opciones.isNotEmpty()) {
                        val sinEquipo = estado.ejercicio.equipo == Equipo.NINGUNO
                        TextButton({ dialogo = Dialogo.OPCIONES }) {
                            Text(stringResource(if (sinEquipo) R.string.opciones_otra else R.string.opciones_ocupada))
                        }
                    }
                }
            }
        }
    }

    if (menu) {
        MenuEntrenamiento(
            estado = estado,
            alAnotar = { dialogo = Dialogo.NOTA },
            alMover = viewModel::mover,
            alTerminar = { dialogo = Dialogo.TERMINAR },
            alCerrar = { menu = false },
        )
    }

    when (dialogo) {
        null -> Unit
        Dialogo.NOTA -> DialogoNota(
            nota = estado.nota,
            alGuardar = {
                dialogo = null
                viewModel.guardarNota(it)
            },
            alCerrar = { dialogo = null },
        )
        Dialogo.OPCIONES -> DialogoOpciones(
            opciones = estado.opciones,
            alElegir = {
                dialogo = null
                viewModel.reemplazar(it)
            },
            alCerrar = { dialogo = null },
        )
        else -> DialogoCierre(
            descartar = dialogo == Dialogo.DESCARTAR,
            vacia = estado.sesionVacia,
            alSeguir = { dialogo = null },
            alTerminar = {
                dialogo = null
                viewModel.terminar()
            },
            alPedirDescartar = { dialogo = Dialogo.DESCARTAR },
            alDescartar = {
                dialogo = null
                viewModel.descartar()
            },
        )
    }
}

/** Fija abajo: "Serie lista" siempre queda al alcance del pulgar. */
@Composable
private fun BarraInferior(
    estado: Entrenando,
    alGuardar: () -> Unit,
    alCancelar: () -> Unit,
    alVolver: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.navigationBarsPadding().imePadding().padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            when {
                estado.corrigiendo != null -> {
                    val cancelar = stringResource(R.string.cancelar)
                    val guardar = stringResource(R.string.entreno_guardar_cambio)
                    if (LocalDensity.current.fontScale > 1.3f) {
                        BotonSecundario(cancelar, alCancelar, Modifier.fillMaxWidth())
                        BotonPrincipal(guardar, alGuardar)
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BotonSecundario(cancelar, alCancelar, Modifier.weight(1f))
                            BotonPrincipal(guardar, alGuardar, Modifier.weight(1.6f))
                        }
                    }
                }
                !estado.completo -> {
                    if (!letraGrande()) AyudaPrimeraSerie(estado)
                    BotonPrincipal(stringResource(R.string.entreno_serie_lista), alGuardar, icono = Iconos.Check)
                }
                else -> BotonPrincipal(stringResource(R.string.entreno_volver_lista), alVolver)
            }
        }
    }
}

/** Antes de la primera serie de cada entrenamiento: qué hacer y cuándo empieza el descanso. */
@Composable
private fun AyudaPrimeraSerie(estado: Entrenando) {
    if (!estado.sesionVacia) return
    val meta = estado.valorObjetivo
    Text(
        pluralStringResource(
            if (estado.ejercicio.esTiempo) R.plurals.entreno_ayuda_segundos else R.plurals.entreno_ayuda_repeticiones,
            meta,
            meta,
        ),
        Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun DialogoCierre(
    descartar: Boolean,
    vacia: Boolean,
    alSeguir: () -> Unit,
    alTerminar: () -> Unit,
    alPedirDescartar: () -> Unit,
    alDescartar: () -> Unit,
) {
    val (titulo, texto) = when {
        descartar -> R.string.entreno_dialogo_descartar to R.string.entreno_dialogo_descartar_texto
        vacia -> R.string.entreno_dialogo_vacio to R.string.entreno_dialogo_vacio_texto
        else -> R.string.entreno_dialogo_terminar to R.string.entreno_dialogo_terminar_texto
    }
    AlertDialog(
        onDismissRequest = alSeguir,
        title = { Text(stringResource(titulo)) },
        text = { Parrafo(stringResource(texto)) },
        confirmButton = {
            if (!descartar && !vacia) {
                TextButton(alTerminar) { Text(stringResource(R.string.entreno_guardar_terminar)) }
            }
            TextButton(alSeguir) { Text(stringResource(R.string.entreno_seguir)) }
        },
        dismissButton = {
            // Sin series no hay nada que perder: basta con esta confirmación.
            TextButton(if (descartar || vacia) alDescartar else alPedirDescartar) {
                Text(stringResource(R.string.entreno_descartar), color = MaterialTheme.colorScheme.error)
            }
        },
    )
}

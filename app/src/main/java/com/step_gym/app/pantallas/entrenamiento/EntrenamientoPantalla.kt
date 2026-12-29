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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.diseno.BotonPrincipal
import com.step_gym.app.core.diseno.BotonSecundario
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.Parrafo
import com.step_gym.app.core.diseno.Tarjeta
import com.step_gym.app.core.textoSerie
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
    val descanso by viewModel.descanso.collectAsStateWithLifecycle()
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
        Contenido(it, descanso, viewModel, alSalir, alVerEjercicio)
        if (ofrecerOtra) {
            DialogoOtraSerie(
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

/** Las series ya están guardadas: cualquiera de las dos respuestas las conserva. */
@Composable
private fun DialogoOtraSerie(hechas: Int, alSumar: () -> Unit, alVolver: () -> Unit) {
    AlertDialog(
        onDismissRequest = alVolver,
        title = { Text(stringResource(R.string.otra_serie_titulo)) },
        text = { Parrafo(pluralStringResource(R.plurals.otra_serie_texto, hechas, hechas)) },
        confirmButton = { TextButton(alSumar) { Text(stringResource(R.string.otra_serie_si)) } },
        dismissButton = { TextButton(alVolver) { Text(stringResource(R.string.otra_serie_no)) } },
        // Un segundo toque en "Serie lista" cae afuera: no debe responder por la persona.
        properties = DialogProperties(dismissOnClickOutside = false),
    )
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
    descanso: Int,
    viewModel: EntrenamientoViewModel,
    alSalir: () -> Unit,
    alVerEjercicio: (String) -> Unit,
) {
    var dialogo by rememberSaveable { mutableStateOf<Dialogo?>(null) }
    val foco = LocalFocusManager.current

    Scaffold(
        topBar = {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = alSalir, Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.entreno_salir))
                }
                Text(
                    stringResource(R.string.entreno_posicion, estado.posicion, estado.totalEjercicios),
                    Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                )
                TextButton(onClick = { dialogo = Dialogo.TERMINAR }, Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.entreno_terminar))
                }
            }
        },
        bottomBar = {
            BarraInferior(
                estado = estado,
                descanso = descanso,
                alGuardar = {
                    foco.clearFocus()
                    viewModel.guardarSerie()
                },
                alCancelar = viewModel::dejarDeCorregir,
                alVolver = alSalir,
                alAlargar = viewModel::alargarDescanso,
                alSaltar = viewModel::saltarDescanso,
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
                Anillo(estado, Modifier.align(Alignment.CenterHorizontally))
                Text(
                    estado.ejercicio.nombre,
                    Modifier.fillMaxWidth().semantics { heading() },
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
                        alMoverSeries = viewModel::moverSeries,
                    )
                } else {
                    // También al completar, por si quiere hacer una más.
                    Tarjeta { CantidadSeries(estado, viewModel::moverSeries) }
                }
                SeriesHechas(estado, viewModel::corregir)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (estado.opciones.isNotEmpty()) {
                        val sinEquipo = estado.ejercicio.equipo == Equipo.NINGUNO
                        BotonSecundario(
                            stringResource(if (sinEquipo) R.string.opciones_otra else R.string.opciones_ocupada),
                            { dialogo = Dialogo.OPCIONES },
                            Modifier.weight(1f),
                        )
                    }
                    BotonSecundario(
                        stringResource(if (estado.nota == null) R.string.nota else R.string.nota_editar),
                        { dialogo = Dialogo.NOTA },
                        Modifier.weight(1f),
                    )
                }
                BotonSecundario(
                    stringResource(R.string.entreno_como),
                    { alVerEjercicio(estado.ejercicio.id) },
                    Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (estado.posicion > 1) {
                        BotonSecundario(
                            stringResource(R.string.entreno_anterior),
                            { viewModel.mover(-1) },
                            Modifier.weight(1f),
                        )
                    }
                    if (!estado.completo && estado.siguiente != null) {
                        BotonSecundario(
                            stringResource(R.string.entreno_pasar),
                            { viewModel.mover(1) },
                            Modifier.weight(1f),
                        )
                    }
                }
            }
        }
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

@Composable
private fun SeriesHechas(estado: Entrenando, alCorregir: (numero: Int) -> Unit) {
    estado.series.forEach { serie ->
        Row(
            Modifier.fillMaxWidth().padding(start = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(Iconos.Check, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
            Text(
                stringResource(
                    R.string.entreno_serie_hecha,
                    serie.numero,
                    textoSerie(serie, estado.ejercicio.medicion),
                ),
                Modifier.weight(1f),
            )
            val leido = stringResource(R.string.entreno_corregir_serie, serie.numero)
            TextButton({ alCorregir(serie.numero) }, Modifier.heightIn(min = 48.dp)) {
                Text(
                    stringResource(
                        if (estado.corrigiendo == serie.numero) R.string.entreno_corrigiendo_esta else R.string.entreno_corregir,
                    ),
                    Modifier.semantics { contentDescription = leido },
                )
            }
        }
    }
}

/** Fija abajo: "Serie lista" siempre queda al alcance del pulgar. */
@Composable
private fun BarraInferior(
    estado: Entrenando,
    descanso: Int,
    alGuardar: () -> Unit,
    alCancelar: () -> Unit,
    alVolver: () -> Unit,
    alAlargar: () -> Unit,
    alSaltar: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.navigationBarsPadding().imePadding().padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (descanso > 0) BarraDescanso(descanso, alAlargar, alSaltar)
            when {
                estado.corrigiendo != null -> {
                    BotonSecundario(stringResource(R.string.cancelar), alCancelar, Modifier.fillMaxWidth())
                    BotonPrincipal(stringResource(R.string.entreno_guardar_cambio), alGuardar, icono = Iconos.Check)
                }
                !estado.completo ->
                    BotonPrincipal(stringResource(R.string.entreno_serie_lista), alGuardar, icono = Iconos.Check)
                else -> BotonPrincipal(stringResource(R.string.entreno_volver_lista), alVolver)
            }
        }
    }
}

@Composable
private fun BarraDescanso(segundos: Int, alAlargar: () -> Unit, alSaltar: () -> Unit) {
    val leido = stringResource(R.string.descanso_restante, segundos)
    val mas = stringResource(R.string.descanso_mas_leer)
    // Con letra grande los botones bajan a la línea siguiente.
    FlowRow(
        Modifier.fillMaxWidth(),
        itemVerticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            "%d:%02d".format(segundos / 60, segundos % 60),
            Modifier.weight(1f).clearAndSetSemantics { contentDescription = leido },
            maxLines = 1,
            softWrap = false,
            style = MaterialTheme.typography.headlineMedium,
        )
        BotonSecundario(
            stringResource(R.string.descanso_mas),
            alAlargar,
            Modifier.semantics { contentDescription = mas },
        )
        BotonSecundario(stringResource(R.string.descanso_saltar), alSaltar)
    }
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

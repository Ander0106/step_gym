package com.step_gym.app.pantallas.hoy

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.IDIOMA
import com.step_gym.app.core.diseno.BotonIcono
import com.step_gym.app.core.diseno.BotonPrincipal
import com.step_gym.app.core.diseno.BotonSecundario
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.PantallaConBarra
import com.step_gym.app.core.diseno.Parrafo
import com.step_gym.app.core.diseno.Tarjeta
import com.step_gym.app.core.diseno.Titulo
import com.step_gym.app.core.diseno.cristalTarjeta
import com.step_gym.app.core.diseno.figura.FiguraEjercicio
import com.step_gym.app.core.diseno.figura.FiguraMusculo
import com.step_gym.app.core.diseno.fondoGrupo
import com.step_gym.app.core.diseno.letraGrande
import com.step_gym.app.core.textoFecha
import com.step_gym.app.core.textoSeries
import com.step_gym.app.pantallas.elegir.nombre
import com.step_gym.app.pantallas.elegir.nombresDe
import com.step_gym.dominio.modelo.Grupo
import java.time.LocalDate
import kotlinx.coroutines.flow.StateFlow

@Composable
fun HoyPantalla(
    barra: @Composable () -> Unit,
    alEntrenar: () -> Unit,
    alVerResumen: (sesionId: String) -> Unit,
    alVerEjercicio: (id: String) -> Unit,
    alElegirMusculo: (manana: Boolean) -> Unit,
    alSubirNivel: () -> Unit,
    alFaltarPlan: () -> Unit,
    viewModel: HoyViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val pasado by viewModel.pasado.collectAsStateWithLifecycle()
    // Al salir y volver queda elegido hoy, salvo que siga planificando mañana.
    LifecycleStartEffect(viewModel) {
        onStopOrDispose { viewModel.alSalir() }
    }
    val faltarPlan by rememberUpdatedState(alFaltarPlan)
    LaunchedEffect(estado?.sinPlan) {
        if (estado?.sinPlan == true) faltarPlan()
    }
    PantallaConBarra(barra) { margen ->
        estado?.takeUnless { it.sinPlan }?.let { actual ->
            Contenido(
                estado = actual,
                pasado = pasado,
                margen = margen,
                alElegirDia = viewModel::elegirDia,
                alVolverAHoy = viewModel::volverAHoy,
                alPlanificar = viewModel::planificarManana,
                descanso = viewModel.descanso,
                alEmpezar = { viewModel.empezar(alEntrenar) },
                alAbrir = { id -> viewModel.abrir(id, alEntrenar) },
                alTerminar = { viewModel.terminar(alVerResumen) },
                alVerResumen = alVerResumen,
                alVerEjercicio = { id ->
                    viewModel.conservarDia()
                    alVerEjercicio(id)
                },
                alElegirMusculo = {
                    viewModel.conservarDia()
                    alElegirMusculo(actual.manana != null)
                },
                alSubirNivel = alSubirNivel,
                alPosponerNivel = viewModel::posponerNivel,
                alQuitar = viewModel::quitar,
                alOrdenar = viewModel::ordenar,
                alGuardar = viewModel::guardar,
                alRestaurar = viewModel::restaurar,
            )
        }
    }
}

@Composable
private fun Contenido(
    estado: HoyEstado,
    pasado: DiaPasado?,
    margen: PaddingValues,
    alElegirDia: (LocalDate) -> Unit,
    alVolverAHoy: () -> Unit,
    alPlanificar: () -> Unit,
    descanso: StateFlow<Int>,
    alEmpezar: () -> Unit,
    alAbrir: (ejercicioId: String) -> Unit,
    alTerminar: () -> Unit,
    alVerResumen: (String) -> Unit,
    alVerEjercicio: (String) -> Unit,
    alElegirMusculo: () -> Unit,
    alSubirNivel: () -> Unit,
    alPosponerNivel: () -> Unit,
    alQuitar: (List<String>) -> Unit,
    alOrdenar: (List<String>) -> Unit,
    alGuardar: () -> Unit,
    alRestaurar: () -> Unit,
) {
    var editando by rememberSaveable(estado.manana) { mutableStateOf(false) }
    // Atrás vuelve un paso: cierra la edición, después el otro día, y solo desde hoy sale de la app.
    BackHandler(enabled = pasado != null || estado.manana != null, onBack = alVolverAHoy)
    BackHandler(enabled = editando) { editando = false }
    // El orden que se ve mientras se arrastra. Al soltar se guarda y vuelve en el estado.
    var orden by remember(estado.paradas) { mutableStateOf(estado.paradas) }
    val bloques = orden.bloques()
    val actualId = estado.actual?.let { estado.paradas.getOrNull(it)?.ejercicio?.id }
    val fondo = fondoGrupo(MaterialTheme.colorScheme)
    val lista = rememberLazyListState()
    fun guardarOrden() = alOrdenar(orden.map { it.ejercicio.id })
    fun mover(id: String, sentido: Int) {
        orden = orden.moviendo(id, sentido)
        guardarOrden()
    }
    val arrastre = recordarArrastre(
        lista = lista,
        vecino = { id, sentido -> orden.vecino(id, sentido)?.ejercicio?.id },
        intercambiar = { id, sentido -> orden = orden.moviendo(id, sentido) },
        alSoltar = ::guardarOrden,
    )
    // Al volver con un ejercicio recién completado, la lista va hasta ahí: se ve hecho y, debajo, el que sigue.
    // Al terminar el entrenamiento vuelve arriba, donde lo dice.
    val hechos = estado.paradas.count { it.completo }
    var hechosVistos by rememberSaveable { mutableStateOf(hechos) }
    LaunchedEffect(hechos, estado.manana) {
        // Mirar mañana no cuenta como cambio en lo de hoy.
        if (estado.manana != null) return@LaunchedEffect
        val antes = hechosVistos
        hechosVistos = hechos
        if (hechos < antes && !estado.enCurso) lista.scrollToItem(0)
        if (hechos <= antes) return@LaunchedEffect
        val toca = estado.actual ?: estado.paradas.lastIndex
        val anterior = (toca - 1).takeIf { estado.actual != null && estado.paradas.getOrNull(it)?.completo == true }
        lista.animateScrollToItem(estado.paradas.renglon(anterior ?: toca))
    }
    LazyColumn(
        Modifier.fillMaxSize().padding(top = margen.calculateTopPadding()).arrastrable(arrastre),
        state = lista,
        userScrollEnabled = arrastre.id == null,
        // El contenido pasa por detrás de la barra, pero lo último queda por encima.
        // Los grupos salen un poco hacia los costados, para no angostar los ejercicios.
        contentPadding = PaddingValues(
            start = 18.dp - MARGEN_GRUPO,
            top = 18.dp,
            end = 18.dp - MARGEN_GRUPO,
            bottom = 18.dp + margen.calculateBottomPadding(),
        ),
    ) {
        item {
            Column(Modifier.padding(horizontal = MARGEN_GRUPO), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Encabezado(estado, pasado)
                Semanas(estado.semanas, pasado?.fecha ?: estado.manana) {
                    editando = false
                    alElegirDia(it)
                }
                if (pasado != null || estado.manana != null) {
                    BotonSecundario(stringResource(R.string.hoy_volver), alVolverAHoy, Modifier.fillMaxWidth())
                }
                if (pasado != null) return@Column
                // Con letra grande el botón baja a la línea siguiente.
                if (estado.terminadaHoy == null) FlowRow(
                    Modifier.fillMaxWidth(),
                    itemVerticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val cantidad = estado.paradas.size
                    Text(
                        if (cantidad == 0) "" else "$cantidad ${pluralStringResource(R.plurals.resumen_ejercicios, cantidad)}",
                        Modifier.weight(1f).semantics { heading() },
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    AccionTexto(Iconos.Mas, stringResource(R.string.hoy_agregar), alElegirMusculo)
                    AccionTexto(
                        if (editando) Iconos.Check else Iconos.Lapiz,
                        stringResource(if (editando) R.string.hoy_editar_listo else R.string.hoy_editar),
                    ) { editando = !editando }
                }
                val dias = estado.diasPlan
                if (estado.manana != null) {
                    Text(
                        stringResource(R.string.hoy_manana_ayuda),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else if (estado.terminadaHoy == null && dias != null && estado.diasHechos >= dias) {
                    Text(
                        stringResource(R.string.hoy_semana_cumplida),
                        color = MaterialTheme.colorScheme.tertiary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                if (editando) {
                    Text(
                        stringResource(R.string.hoy_mover_ayuda),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                estado.pausa?.let {
                    Tarjeta {
                        Titulo(stringResource(R.string.hoy_vuelta))
                        Parrafo(stringResource(R.string.hoy_vuelta_texto, it), Modifier.padding(top = 4.dp))
                    }
                }
                if (estado.proponerNivel) {
                    Tarjeta {
                        Titulo(stringResource(R.string.subir_titulo))
                        Parrafo(stringResource(R.string.subir_texto), Modifier.padding(top = 4.dp))
                        BotonPrincipal(
                            stringResource(R.string.subir_ver),
                            alSubirNivel,
                            Modifier.padding(vertical = 10.dp),
                        )
                        BotonSecundario(
                            stringResource(R.string.subir_ahora_no),
                            alPosponerNivel,
                            Modifier.fillMaxWidth(),
                        )
                    }
                }
                estado.hechoHoy.find { it.id == estado.terminadaHoy }?.let {
                    OpcionesAlTerminar(it, estado.sigue, { alVerResumen(it.id) }, alPlanificar)
                }
            }
        }
        if (pasado != null) {
            hechos(pasado.entrenamientos, conTotal = true)
            return@LazyColumn
        }
        if (estado.terminadaHoy != null) {
            // Si fue uno solo, sus series y minutos ya están arriba.
            hechos(estado.hechoHoy, conTotal = estado.hechoHoy.size > 1)
            return@LazyColumn
        }
        if (estado.paradas.isEmpty()) {
            item {
                Box(Modifier.padding(MARGEN_GRUPO, 18.dp, MARGEN_GRUPO, 0.dp)) {
                    Tarjeta {
                        Titulo(stringResource(R.string.libre_armar, estado.rutina))
                        Parrafo(stringResource(R.string.hoy_libre_texto), Modifier.padding(vertical = 8.dp))
                        BotonPrincipal(stringResource(R.string.hoy_libre_elegir), alElegirMusculo)
                    }
                }
            }
        }
        bloques.forEachIndexed { b, bloque ->
            item(key = "grupo-$b") {
                val sobran = bloque.filterNot { it.fija }.map { it.ejercicio.id }
                Box(
                    Modifier
                        .padding(top = 14.dp)
                        .background(fondo, RoundedCornerShape(topStart = ESQUINA, topEnd = ESQUINA))
                        .padding(horizontal = MARGEN_GRUPO)
                        .padding(top = 8.dp),
                ) {
                    CabeceraGrupo(
                        nombre = stringResource(bloque.first().ejercicio.grupo.nombre),
                        grupo = bloque.first().ejercicio.grupo,
                        cantidad = bloque.size,
                        // Siempre queda al menos un ejercicio.
                        alQuitar = { alQuitar(sobran) }
                            .takeIf { editando && sobran.size > 1 && sobran.size < orden.size },
                    )
                }
            }
            itemsIndexed(bloque, key = { _, parada -> parada.ejercicio.id }) { i, parada ->
                val id = parada.ejercicio.id
                val ultima = i == bloque.lastIndex
                val levantada = arrastre.id == id
                // Cada renglón pinta su parte del fondo, y juntos se ven como un solo bloque por músculo.
                Column(
                    Modifier
                        .then(
                            if (levantada) {
                                Modifier.zIndex(1f)
                            } else {
                                Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null)
                            },
                        )
                        .background(
                            fondo,
                            if (ultima) RoundedCornerShape(bottomStart = ESQUINA, bottomEnd = ESQUINA) else RectangleShape,
                        )
                        .padding(horizontal = MARGEN_GRUPO)
                        .padding(bottom = if (ultima) 8.dp else 0.dp),
                ) {
                    ParadaCamino(
                        parada = parada,
                        alQuitar = { if (arrastre.id == null) alQuitar(listOf(id)) }
                            .takeIf { editando && !parada.fija && orden.size > 1 },
                        editando = editando,
                        actual = id == actualId && !editando,
                        subtitulo = if (estado.enCurso) {
                            stringResource(R.string.entreno_posicion, orden.indexOf(parada) + 1, orden.size)
                        } else {
                            stringResource(R.string.hoy_primer_ejercicio)
                        },
                        boton = stringResource(
                            if (estado.enCurso && parada.fija) R.string.hoy_continuar else R.string.hoy_empezar,
                        ),
                        descanso = descanso,
                        primera = i == 0,
                        ultima = ultima,
                        // Al soltar un renglón levantado no se abre nada.
                        alEmpezar = { if (arrastre.id == null) alEmpezar() },
                        alAbrir = {
                            when {
                                arrastre.id != null -> Unit
                                parada.completo && !editando -> alAbrir(id)
                                else -> alVerEjercicio(id)
                            }
                        },
                        alSubir = { mover(id, -1) }.takeIf { i > 0 },
                        alBajar = { mover(id, 1) }.takeIf { !ultima },
                        modifier = if (levantada) {
                            Modifier
                                .graphicsLayer {
                                    translationY = arrastre.corrimiento()
                                    shadowElevation = 8.dp.toPx()
                                    shape = RoundedCornerShape(ESQUINA)
                                    clip = true
                                }
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        } else {
                            Modifier
                        },
                    )
                }
            }
        }
        if (estado.porTerminar && !editando) {
            item {
                Box(Modifier.padding(MARGEN_GRUPO, 18.dp, MARGEN_GRUPO, 0.dp)) {
                    Tarjeta {
                        Titulo(stringResource(R.string.hoy_todo_listo))
                        BotonPrincipal(
                            stringResource(R.string.entreno_terminar_todo),
                            alTerminar,
                            Modifier.padding(top = 10.dp),
                        )
                    }
                }
            }
        }
        if (editando) {
            item {
                Box(Modifier.padding(MARGEN_GRUPO, 18.dp, MARGEN_GRUPO, 0.dp)) {
                    Guardado(estado, alGuardar, alRestaurar)
                }
            }
        }
    }
}

/** Acción secundaria, sin fondo: no compite con "Empezar". */
@Composable
private fun AccionTexto(icono: ImageVector, texto: String, alTocar: () -> Unit) {
    TextButton(
        alTocar,
        Modifier.heightIn(min = 48.dp),
        contentPadding = PaddingValues(horizontal = 6.dp),
    ) {
        Icon(icono, contentDescription = null, Modifier.size(18.dp))
        Text(texto, Modifier.padding(start = 6.dp), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
    }
}

/** Si hubo más de un entrenamiento, cada uno lleva como título lo que trabajó. */
private fun LazyListScope.hechos(entrenamientos: List<EntrenamientoHecho>, conTotal: Boolean) {
    items(entrenamientos, key = { it.id }) {
        Box(Modifier.padding(MARGEN_GRUPO, 18.dp, MARGEN_GRUPO, 0.dp)) {
            val titulo = if (entrenamientos.size > 1) nombresDe(it.grupos) else stringResource(R.string.hoy_lo_que_hiciste)
            Hecho(it, titulo, conTotal)
        }
    }
}

/** Los ejercicios seguidos del mismo músculo. */
private fun List<Parada>.bloques(): List<List<Parada>> = fold(emptyList()) { bloques, parada ->
    val ultimo = bloques.lastOrNull()
    if (ultimo?.last()?.ejercicio?.grupo == parada.ejercicio.grupo) {
        bloques.dropLast(1) + listOf(ultimo.orEmpty() + parada)
    } else {
        bloques + listOf(listOf(parada))
    }
}

/** Lugar en la lista del ejercicio [i]: cuenta lo de arriba y la cabecera de cada músculo. */
private fun List<Parada>.renglon(i: Int): Int = 1 + i + take(i + 1).bloques().size

/** El de arriba (-1) o el de abajo (1), si es del mismo músculo. */
private fun List<Parada>.vecino(id: String, sentido: Int): Parada? {
    val i = indexOfFirst { it.ejercicio.id == id }
    if (i < 0) return null
    return getOrNull(i + sentido)?.takeIf { it.ejercicio.grupo == this[i].ejercicio.grupo }
}

private fun List<Parada>.moviendo(id: String, sentido: Int): List<Parada> {
    if (vecino(id, sentido) == null) return this
    val i = indexOfFirst { it.ejercicio.id == id }
    return toMutableList().apply { add(i + sentido, removeAt(i)) }
}

/** Los cambios valen solo por hoy, salvo que elija guardarlos. */
@Composable
private fun Guardado(estado: HoyEstado, alGuardar: () -> Unit, alRestaurar: () -> Unit) {
    if (estado.paraGuardar == null && !estado.guardada && !estado.paraRestaurar) return
    Tarjeta {
        if (estado.paraGuardar != null) {
            val texto = if (estado.manana == null) R.string.hoy_guardar_texto else R.string.hoy_guardar_texto_manana
            Parrafo(stringResource(texto, estado.paraGuardar))
            BotonPrincipal(stringResource(R.string.hoy_guardar), alGuardar, Modifier.padding(top = 10.dp))
        } else {
            Parrafo(
                stringResource(
                    when {
                        estado.guardada -> R.string.hoy_guardada
                        estado.manana != null -> R.string.hoy_solo_manana
                        else -> R.string.hoy_solo_hoy
                    },
                ),
            )
        }
        if (estado.paraRestaurar) {
            BotonSecundario(
                stringResource(R.string.hoy_restaurar),
                alRestaurar,
                Modifier.fillMaxWidth().padding(top = 10.dp),
            )
        }
    }
}

@Composable
private fun CabeceraGrupo(nombre: String, grupo: Grupo, cantidad: Int, alQuitar: (() -> Unit)?) {
    val esquema = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().heightIn(min = 68.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(COLUMNA), contentAlignment = Alignment.Center) {
            FiguraMusculo(grupo, Modifier.size(62.dp).clip(CircleShape).background(esquema.surfaceVariant))
        }
        Column(Modifier.weight(1f).padding(start = 16.dp)) {
            Text(
                nombre,
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "$cantidad ${pluralStringResource(R.plurals.resumen_ejercicios, cantidad)}",
                color = esquema.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        if (alQuitar != null) {
            TextButton(alQuitar) { Text(stringResource(R.string.hoy_quitar_grupo)) }
        }
    }
}

@Composable
private fun Encabezado(estado: HoyEstado, pasado: DiaPasado?) {
    val hechos = pasado?.entrenamientos ?: estado.hechoHoy
    if (pasado != null || estado.terminadaHoy != null) {
        EncabezadoHecho(estado, pasado?.fecha, hechos.flatMap { it.grupos }.distinct())
        return
    }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(if (estado.manana != null) R.string.hoy_manana else R.string.hoy_saludo),
                Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Racha(estado.semanasSeguidas)
        }
        TituloDia(if (estado.grupos != null) nombresDe(estado.grupos) else estado.rutina)
    }
}

/** Lo que se entrenó y, debajo, cómo va la semana o de qué día es. [pasado] null es hoy. */
@Composable
private fun EncabezadoHecho(estado: HoyEstado, pasado: LocalDate?, grupos: List<Grupo>) {
    val fecha = textoFecha(pasado ?: estado.hoy).replaceFirstChar { it.titlecase(IDIOMA) }
    val titulo = if (grupos.isEmpty()) fecha else nombresDe(grupos)
    val dias = estado.diasPlan
    val detalle = when {
        pasado != null -> if (grupos.isEmpty()) stringResource(R.string.hoy_dia_vacio) else fecha
        dias == null -> stringResource(R.string.hoy_completo)
        estado.diasHechos >= dias -> stringResource(R.string.hoy_semana_cumplida)
        else -> stringResource(R.string.hoy_completo_dias, estado.diasHechos, dias)
    }
    Column {
        // Con letra grande el título necesita todo el ancho.
        if (letraGrande()) {
            Racha(estado.semanasSeguidas)
            TituloDia(titulo)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TituloDia(titulo, Modifier.weight(1f))
                Racha(estado.semanasSeguidas)
            }
        }
        Text(
            detalle,
            color = if (pasado == null) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TituloDia(texto: String, modifier: Modifier = Modifier) {
    Text(
        texto,
        modifier.semantics { heading() },
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun Racha(semanas: Int) {
    if (semanas == 0) return
    Row(
        Modifier.cristalTarjeta(CircleShape).padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Iconos.Racha, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
        Text(
            pluralStringResource(R.plurals.hoy_racha, semanas, semanas),
            Modifier.padding(start = 6.dp),
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun ParadaCamino(
    parada: Parada,
    alQuitar: (() -> Unit)?,
    editando: Boolean,
    actual: Boolean,
    subtitulo: String,
    boton: String,
    descanso: StateFlow<Int>,
    primera: Boolean,
    ultima: Boolean,
    alEmpezar: () -> Unit,
    alAbrir: () -> Unit,
    alSubir: (() -> Unit)?,
    alBajar: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val esquema = MaterialTheme.colorScheme
    val ejercicio = parada.ejercicio
    val estadoTexto = when {
        editando && parada.fija -> stringResource(R.string.hoy_fija)
        parada.completo -> stringResource(R.string.hoy_completado)
        parada.ultimaVez != null ->
            stringResource(R.string.hoy_ultima_vez, textoSeries(parada.ultimaVez.series, ejercicio.medicion))
        else -> stringResource(R.string.hoy_sin_registros)
    }
    Row(
        modifier
            .fillMaxWidth()
            .drawBehind {
                // Línea que une los ejercicios del mismo músculo, de centro a centro.
                val x = COLUMNA.toPx() / 2
                val medio = size.height / 2
                drawLine(
                    color = esquema.outlineVariant,
                    start = Offset(x, if (primera) medio else 0f),
                    end = Offset(x, if (ultima) medio else size.height),
                    strokeWidth = 1.5.dp.toPx(),
                )
            }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val borde = when {
            actual -> esquema.primary
            parada.completo -> esquema.tertiary
            else -> Color.Transparent
        }
        Box(Modifier.width(COLUMNA), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(if (actual) 78.dp else 62.dp)
                    .clip(CircleShape)
                    .background(esquema.background)
                    .border(2.dp, borde, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                FiguraEjercicio(ejercicio.id, Modifier.fillMaxSize().padding(8.dp))
            }
        }
        // Con TalkBack no se puede arrastrar: se mueve desde el menú de acciones.
        val acciones = listOfNotNull(
            alSubir?.let { stringResource(R.string.hoy_mover_arriba) to it },
            alBajar?.let { stringResource(R.string.hoy_mover_abajo) to it },
        ).map { (nombre, accion) -> CustomAccessibilityAction(nombre) { accion(); true } }
        val abrir = Modifier
            .semantics { customActions = acciones }
            .clickable(
                onClickLabel = stringResource(
                    if (parada.completo && !editando) R.string.hoy_ver_series else R.string.hoy_ver_como,
                ),
                onClick = alAbrir,
            )
        if (actual) {
            Tarjeta(Modifier.padding(start = 12.dp), margen = 12.dp) {
                Column(Modifier.fillMaxWidth().then(abrir)) {
                    Text(subtitulo, color = esquema.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    Text(
                        ejercicio.nombre,
                        Modifier.semantics { heading() },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(estadoTexto, color = esquema.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    DescansoEnCurso(descanso)
                }
                BotonPrincipal(boton, alEmpezar, Modifier.padding(top = 8.dp), Iconos.Empezar, compacto = true)
            }
        } else {
            Column(
                Modifier
                    .padding(start = 12.dp)
                    .weight(1f)
                    .clip(MaterialTheme.shapes.medium)
                    .then(abrir)
                    .heightIn(min = 56.dp)
                    .padding(4.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(ejercicio.nombre, fontWeight = FontWeight.SemiBold)
                Text(
                    estadoTexto,
                    color = if (parada.completo) esquema.tertiary else esquema.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            if (alQuitar != null) {
                BotonIcono(
                    Iconos.Menos,
                    stringResource(R.string.elegir_quitar, ejercicio.nombre),
                    esquema.onSurfaceVariant,
                    alQuitar,
                )
            }
        }
    }
}

/** Aparte, para que cada segundo no redibuje toda la lista. */
@Composable
private fun DescansoEnCurso(descanso: StateFlow<Int>) {
    val segundos by descanso.collectAsStateWithLifecycle()
    if (segundos == 0) return
    val leido = stringResource(R.string.descanso_restante, segundos)
    Text(
        stringResource(R.string.hoy_descansa, "%d:%02d".format(segundos / 60, segundos % 60)),
        Modifier.clearAndSetSemantics { contentDescription = leido },
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold,
        style = MaterialTheme.typography.bodyMedium,
    )
}

private val COLUMNA = 80.dp
private val MARGEN_GRUPO = 8.dp
private val ESQUINA = 22.dp

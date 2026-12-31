package com.step_gym.app.pantallas.elegir

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.diseno.BotonIcono
import com.step_gym.app.core.diseno.BotonPrincipal
import com.step_gym.app.core.diseno.ColorAviso
import com.step_gym.app.core.diseno.FilaOpcion
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.Parrafo
import com.step_gym.app.core.diseno.Tarjeta
import com.step_gym.app.core.diseno.Titulo
import com.step_gym.app.core.diseno.figura.CuerpoZona
import com.step_gym.app.core.diseno.figura.FiguraEjercicio
import com.step_gym.app.core.diseno.fondoGrupo
import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.modelo.Equipo
import com.step_gym.dominio.modelo.Musculo
import com.step_gym.dominio.modelo.Zona

@Composable
fun ElegirPantalla(
    alVolver: () -> Unit,
    alAgregar: () -> Unit,
    alVerEjercicio: (id: String) -> Unit,
    viewModel: ElegirViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    estado?.let {
        Contenido(it, alVolver, viewModel::verZona, viewModel::elegir, alVerEjercicio) { viewModel.agregar(alAgregar) }
    }
}

@Composable
private fun Contenido(
    estado: ElegirEstado,
    alVolver: () -> Unit,
    alVerZona: (Zona) -> Unit,
    alElegir: (id: String) -> Unit,
    alVerEjercicio: (id: String) -> Unit,
    alAgregar: () -> Unit,
) {
    val suave = MaterialTheme.colorScheme.onSurfaceVariant
    val nombre = stringResource(estado.zona.nombre)
    // Los grupos empiezan cerrados: así se ve de un vistazo todo lo que hay.
    var abiertos by rememberSaveable { mutableStateOf(listOf<String>()) }
    val alAbrir = { grupo: String -> abiertos = if (grupo in abiertos) abiertos - grupo else abiertos + grupo }
    Scaffold(
        topBar = {
            IconButton(alVolver, Modifier.statusBarsPadding().padding(horizontal = 8.dp).size(48.dp)) {
                Icon(Iconos.Volver, contentDescription = stringResource(R.string.volver))
            }
        },
        bottomBar = {
            Box(Modifier.navigationBarsPadding().padding(horizontal = 18.dp, vertical = 10.dp)) {
                if (estado.elegidos.isEmpty()) {
                    Text(stringResource(R.string.elegir_ayuda), color = suave)
                } else {
                    BotonPrincipal(
                        when {
                            estado.dia != null -> stringResource(R.string.libre_guardar, estado.dia)
                            estado.paraManana -> stringResource(R.string.elegir_agregar_manana)
                            else -> stringResource(R.string.elegir_agregar_hoy)
                        },
                        alAgregar,
                    )
                }
            }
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
                estado.dia?.let { stringResource(R.string.libre_armar, it) } ?: stringResource(R.string.elegir_titulo),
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
                    val marca = stringResource(
                        when {
                            estado.dia != null -> R.string.libre_marca
                            estado.paraManana -> R.string.elegir_marca_manana
                            else -> R.string.elegir_marca
                        },
                    )
                    Zona.entries.forEach { zona ->
                        FilaOpcion(
                            stringResource(zona.nombre),
                            zona == estado.zona,
                            { alVerZona(zona) },
                            marca = marca.takeIf { zona in estado.zonasDeHoy },
                        )
                    }
                }
            }
            Text(stringResource(R.string.elegir_verde), color = suave, style = MaterialTheme.typography.bodyMedium)
            if (estado.reciente) {
                Tarjeta { Parrafo(stringResource(R.string.elegir_reciente, nombre.lowercase()), color = ColorAviso) }
            }
            Tarjeta {
                Titulo(stringResource(R.string.elegir_ejercicios, nombre.lowercase()), Modifier.padding(bottom = 6.dp))
                val unSoloMusculo = estado.ejercicios.size == 1
                estado.ejercicios.forEach { (musculo, ejercicios) ->
                    val grupos = @Composable { modifier: Modifier ->
                        PorEquipo(musculo, ejercicios, abiertos, alAbrir, modifier) {
                            FilaDeZona(it, alVerEjercicio, alElegir)
                        }
                    }
                    if (unSoloMusculo) {
                        grupos(
                            Modifier
                                .padding(top = 8.dp)
                                .background(fondoGrupo(MaterialTheme.colorScheme), MaterialTheme.shapes.large)
                                .padding(horizontal = 10.dp),
                        )
                    } else {
                        BloqueMusculo(stringResource(musculo.titulo), musculo.ubicacion?.let { stringResource(it) }) {
                            grupos(Modifier)
                        }
                    }
                }
            }
            if (estado.elegidos.isNotEmpty()) {
                Tarjeta {
                    Titulo(estado.dia?.let { stringResource(R.string.libre_tu_dia, it) } ?: stringResource(R.string.elegir_elegidos))
                    estado.elegidos.forEach { (grupo, ejercicios) ->
                        BloqueMusculo(stringResource(grupo.nombre)) {
                            ejercicios.forEach { ejercicio ->
                                FilaEjercicio(ejercicio, null, { alVerEjercicio(ejercicio.id) }) {
                                    BotonIcono(
                                        Iconos.Menos,
                                        stringResource(R.string.elegir_quitar, ejercicio.nombre),
                                        suave,
                                    ) { alElegir(ejercicio.id) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Un grupo por equipo, que se abre al tocarlo. Si todo se hace con lo mismo, va la lista directa. */
@Composable
private fun PorEquipo(
    musculo: Musculo,
    ejercicios: List<EjercicioZona>,
    abiertos: List<String>,
    alAbrir: (grupo: String) -> Unit,
    modifier: Modifier,
    fila: @Composable (EjercicioZona) -> Unit,
) {
    val grupos = ejercicios.groupBy { it.ejercicio.equipo }
    if (grupos.size == 1) {
        ejercicios.forEach { fila(it) }
        return
    }
    grupos.forEach { (equipo, delGrupo) ->
        val id = "${musculo.name} ${equipo.name}"
        val abierto = id in abiertos
        Column(modifier.fillMaxWidth()) {
            CabeceraEquipo(equipo, delGrupo, abierto) { alAbrir(id) }
            if (abierto) delGrupo.forEach { fila(it) }
        }
    }
}

@Composable
private fun CabeceraEquipo(equipo: Equipo, ejercicios: List<EjercicioZona>, abierto: Boolean, alTocar: () -> Unit) {
    val esquema = MaterialTheme.colorScheme
    val estado = stringResource(if (abierto) R.string.elegir_grupo_abierto else R.string.elegir_grupo_cerrado)
    val cantidad = pluralStringResource(R.plurals.elegir_en_grupo, ejercicios.size, ejercicios.size)
    // Con el grupo cerrado, dice igual lo que ya está o se eligió.
    val enLaRutina = ejercicios.count { it.lugar == Lugar.EN_LA_RUTINA }
    val elegidos = ejercicios.count { it.lugar == Lugar.ELEGIDO }
    val avisos = listOfNotNull(
        stringResource(R.string.elegir_grupo_rutina, enLaRutina).takeIf { enLaRutina > 0 },
        pluralStringResource(R.plurals.elegir_grupo_elegidos, elegidos, elegidos).takeIf { elegidos > 0 },
    )
    Row(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(
                onClickLabel = stringResource(if (abierto) R.string.elegir_grupo_cerrar else R.string.elegir_grupo_abrir),
                role = Role.Button,
                onClick = alTocar,
            )
            .semantics { stateDescription = estado }
            .heightIn(min = 60.dp)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(40.dp).background(esquema.surfaceVariant, CircleShape),
            contentAlignment = Alignment.Center,
        ) { Icon(equipo.icono, null, Modifier.size(22.dp), tint = esquema.primary) }
        Column(Modifier.weight(1f)) {
            Text(stringResource(equipo.nombre), fontWeight = FontWeight.SemiBold)
            Text(
                enLista(ejercicios.map { it.ejercicio.corto }),
                color = esquema.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            if (avisos.isNotEmpty()) {
                Text(avisos.joinToString(), color = esquema.tertiary, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Text(
            "${ejercicios.size}",
            Modifier.semantics { contentDescription = cantidad },
            color = esquema.onSurfaceVariant,
        )
        Icon(if (abierto) Iconos.Arriba else Iconos.Abajo, null, Modifier.size(22.dp), tint = esquema.onSurfaceVariant)
    }
}

/** Mismo fondo que los grupos de Hoy: junta los ejercicios de un músculo. */
@Composable
private fun BloqueMusculo(nombre: String, ubicacion: String? = null, contenido: @Composable ColumnScope.() -> Unit) {
    val esquema = MaterialTheme.colorScheme
    Column(
        Modifier
            .padding(top = 10.dp)
            .fillMaxWidth()
            .background(fondoGrupo(esquema), MaterialTheme.shapes.large)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(
            nombre,
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        ubicacion?.let { Text(it, color = esquema.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium) }
        contenido()
    }
}

@Composable
private fun FilaDeZona(fila: EjercicioZona, alVerEjercicio: (id: String) -> Unit, alElegir: (id: String) -> Unit) {
    val esquema = MaterialTheme.colorScheme
    val ejercicio = fila.ejercicio
    val lugar = when (fila.lugar) {
        Lugar.EN_LA_RUTINA -> stringResource(R.string.elegir_en_la_rutina)
        Lugar.MAS_ADELANTE -> stringResource(R.string.elegir_mas_adelante)
        Lugar.LIBRE, Lugar.ELEGIDO -> ejercicio.enfoque
    }
    val reciente = fila.reciente?.let {
        stringResource(if (it == Reciente.HOY) R.string.elegir_hecho_hoy else R.string.elegir_hecho_ayer)
    }
    FilaEjercicio(ejercicio, lugar, { alVerEjercicio(ejercicio.id) }, reciente) {
        when (fila.lugar) {
            Lugar.LIBRE -> BotonIcono(
                Iconos.Mas,
                stringResource(R.string.elegir_agregar, ejercicio.nombre),
                esquema.primary,
            ) { alElegir(ejercicio.id) }
            Lugar.ELEGIDO -> BotonIcono(
                Iconos.Check,
                stringResource(R.string.elegir_desmarcar, ejercicio.nombre),
                esquema.primary,
            ) { alElegir(ejercicio.id) }
            // Mismo ancho que un botón, para que los nombres queden alineados.
            Lugar.EN_LA_RUTINA -> Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                Icon(Iconos.Check, null, Modifier.size(22.dp), tint = esquema.tertiary)
            }
            Lugar.MAS_ADELANTE -> Unit
        }
    }
}

/** Al tocarla se abre cómo se hace. */
@Composable
private fun FilaEjercicio(
    ejercicio: Ejercicio,
    detalle: String?,
    alVer: () -> Unit,
    aviso: String? = null,
    accion: @Composable () -> Unit,
) {
    val esquema = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClickLabel = stringResource(R.string.hoy_ver_como), onClick = alVer)
            .heightIn(min = 56.dp)
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(62.dp, 46.dp).clip(MaterialTheme.shapes.medium).background(esquema.surfaceVariant)) {
            FiguraEjercicio(ejercicio.id, Modifier.fillMaxSize().padding(4.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(ejercicio.nombre)
            detalle?.let { Text(it, color = esquema.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium) }
            aviso?.let { Text(it, color = ColorAviso, style = MaterialTheme.typography.bodyMedium) }
        }
        accion()
    }
}

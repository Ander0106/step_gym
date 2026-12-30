package com.step_gym.app.pantallas.ajustes

import androidx.annotation.StringRes
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.diseno.CAPSULA
import com.step_gym.app.core.diseno.Cabecera
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.LocalCristal
import com.step_gym.app.core.diseno.LocalOscuro
import com.step_gym.app.core.diseno.Step_GymTheme
import com.step_gym.app.core.diseno.cristalBoton
import com.step_gym.app.core.diseno.letraGrande
import com.step_gym.app.pantallas.hoy.CaraDia
import com.step_gym.app.pantallas.hoy.DiaSemana
import com.step_gym.dominio.modelo.ColorApp
import java.time.LocalDate

@Composable
fun ColorPantalla(alVolver: () -> Unit, viewModel: AjustesViewModel = hiltViewModel()) {
    val elegido by viewModel.color.collectAsStateWithLifecycle()
    ColorContenido(elegido, viewModel::elegir, alVolver)
}

@Composable
private fun ColorContenido(elegido: ColorApp?, alElegir: (ColorApp) -> Unit, alVolver: () -> Unit) {
    Scaffold(topBar = { Cabecera(stringResource(R.string.color_de_la_app), alVolver) }) { margen ->
        Column(
            Modifier.fillMaxSize().padding(margen).verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Muestra()
            val (vivos, suaves) = ColorApp.entries.partition { it.vivo }
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                Grupo(stringResource(R.string.color_suaves), suaves, elegido, alElegir)
                Grupo(stringResource(R.string.color_vivos), vivos, elegido, alElegir)
            }
        }
    }
}

/** Un pedazo de Hoy con el color elegido, para verlo sin salir. Es solo un dibujo: no se toca ni se lee. */
@Composable
private fun Muestra() {
    val esquema = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxWidth()
            .border(1.dp, esquema.outlineVariant, MaterialTheme.shapes.large)
            .padding(14.dp)
            .clearAndSetSemantics {},
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(Modifier.fillMaxWidth()) {
            DIAS.forEach { (inicial, dia) ->
                CaraDia(dia, inicial, elegido = dia.esHoy, disponible = dia != DIAS.last().second, Modifier.weight(1f))
            }
        }
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("7 ${pluralStringResource(R.plurals.resumen_ejercicios, 7)}", fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Iconos.Mas, contentDescription = null, Modifier.size(18.dp), tint = esquema.primary)
                Text(
                    stringResource(R.string.hoy_agregar),
                    Modifier.padding(start = 6.dp),
                    color = esquema.primary,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
        val sobreBoton = LocalCristal.current.sobreBoton
        Row(
            Modifier.fillMaxWidth().heightIn(min = 48.dp).cristalBoton(CAPSULA),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(Iconos.Empezar, contentDescription = null, Modifier.size(18.dp), tint = sobreBoton)
            Text(
                stringResource(R.string.hoy_empezar),
                Modifier.padding(start = 8.dp),
                color = sobreBoton,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun Grupo(titulo: String, colores: List<ColorApp>, elegido: ColorApp?, alElegir: (ColorApp) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            titulo,
            Modifier.semantics { heading() },
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyMedium,
        )
        // Con letra grande los nombres necesitan más ancho.
        colores.chunked(if (letraGrande()) 2 else 4).forEach { fila ->
            Row(Modifier.fillMaxWidth()) {
                fila.forEach { color ->
                    Opcion(color, activo = color == elegido, Modifier.weight(1f)) { alElegir(color) }
                }
            }
        }
    }
}

@Composable
private fun Opcion(color: ColorApp, activo: Boolean, modifier: Modifier, alElegir: () -> Unit) {
    val esquema = MaterialTheme.colorScheme
    Column(
        modifier
            .clip(MaterialTheme.shapes.medium)
            .selectable(selected = activo, role = Role.RadioButton, onClick = alElegir)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        // Cada opción muestra su propio cristal, en el modo que se está usando.
        Step_GymTheme(color, LocalOscuro.current) {
            Box(
                Modifier
                    .size(64.dp)
                    .border(2.5.dp, if (activo) MaterialTheme.colorScheme.primary else Color.Transparent, CircleShape)
                    .padding(6.dp)
                    .cristalBoton(CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (activo) {
                    Icon(Iconos.Check, contentDescription = null, Modifier.size(24.dp), tint = LocalCristal.current.sobreBoton)
                }
            }
        }
        Text(
            stringResource(color.nombre),
            color = if (activo) esquema.onSurface else esquema.onSurfaceVariant,
            fontWeight = if (activo) FontWeight.SemiBold else null,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

/** Una semana de ejemplo: un día hecho, hoy, mañana y el que sigue. */
private val DIAS = LocalDate.of(2024, 1, 1).let { lunes ->
    listOf(
        "L" to DiaSemana(lunes, entrenado = true, esHoy = false),
        "M" to DiaSemana(lunes.plusDays(1), entrenado = false, esHoy = true),
        "M" to DiaSemana(lunes.plusDays(2), entrenado = false, esHoy = false, futuro = true),
        "J" to DiaSemana(lunes.plusDays(3), entrenado = false, esHoy = false, futuro = true),
    )
}

@get:StringRes
internal val ColorApp.nombre: Int
    get() = when (this) {
        ColorApp.TERRACOTA -> R.string.color_terracota
        ColorApp.AZUL -> R.string.color_azul
        ColorApp.ARENA -> R.string.color_arena
        ColorApp.LAVANDA -> R.string.color_lavanda
        ColorApp.ELECTRICO -> R.string.color_electrico
        ColorApp.VIOLETA -> R.string.color_violeta
        ColorApp.FUCSIA -> R.string.color_fucsia
        ColorApp.LIMA -> R.string.color_lima
    }

@Preview
@Composable
private fun ColorPreview() {
    Step_GymTheme { ColorContenido(ColorApp.INICIAL, {}, {}) }
}

package com.step_gym.app.pantallas.ajustes

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.diseno.Bloque
import com.step_gym.app.core.diseno.Cabecera
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.LocalOscuro
import com.step_gym.app.core.diseno.Step_GymTheme
import com.step_gym.app.core.diseno.cristalBoton
import com.step_gym.dominio.modelo.ColorApp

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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Bloque {
                Column(Modifier.selectableGroup()) {
                    ColorApp.entries.forEachIndexed { i, color ->
                        if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Opcion(color, activo = color == elegido, alElegir = { alElegir(color) })
                    }
                }
            }
            Text(
                stringResource(R.string.color_descripcion),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun Opcion(color: ColorApp, activo: Boolean, alElegir: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .selectable(selected = activo, role = Role.RadioButton, onClick = alElegir)
            .heightIn(min = 64.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Cada opción muestra su propio cristal, en el modo que se está usando.
        Step_GymTheme(color, LocalOscuro.current) { Box(Modifier.size(36.dp).cristalBoton(CircleShape)) }
        Text(stringResource(color.nombre), Modifier.weight(1f))
        if (activo) {
            Icon(Iconos.Check, contentDescription = null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@get:StringRes
internal val ColorApp.nombre: Int
    get() = when (this) {
        ColorApp.TERRACOTA -> R.string.color_terracota
        ColorApp.AZUL -> R.string.color_azul
        ColorApp.ARENA -> R.string.color_arena
    }

@Preview
@Composable
private fun ColorPreview() {
    Step_GymTheme { ColorContenido(ColorApp.INICIAL, {}, {}) }
}

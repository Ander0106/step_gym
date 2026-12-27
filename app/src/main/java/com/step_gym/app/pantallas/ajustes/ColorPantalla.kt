package com.step_gym.app.pantallas.ajustes

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.diseno.BotonPrincipal
import com.step_gym.app.core.diseno.LocalOscuro
import com.step_gym.app.core.diseno.Parrafo
import com.step_gym.app.core.diseno.Step_GymTheme
import com.step_gym.app.core.diseno.cristalBoton
import com.step_gym.app.core.diseno.cristalOpcion
import com.step_gym.dominio.modelo.ColorApp

@Composable
fun ColorPantalla(alVolver: () -> Unit, viewModel: AjustesViewModel = hiltViewModel()) {
    val elegido by viewModel.color.collectAsStateWithLifecycle()
    ColorContenido(elegido, viewModel::elegir, alVolver)
}

@Composable
private fun ColorContenido(elegido: ColorApp?, alElegir: (ColorApp) -> Unit, alVolver: () -> Unit) {
    Scaffold { margen ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(margen)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.color_titulo), style = MaterialTheme.typography.headlineMedium)
            Parrafo(
                stringResource(R.string.color_descripcion),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ColorApp.entries.forEach { color ->
                    Opcion(color, activo = color == elegido, alElegir = { alElegir(color) })
                }
            }
            BotonPrincipal(stringResource(R.string.listo), alVolver)
        }
    }
}

@Composable
private fun Opcion(color: ColorApp, activo: Boolean, alElegir: () -> Unit) {
    val forma = MaterialTheme.shapes.large
    Surface(
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .cristalOpcion(activo)
            .clip(forma)
            .selectable(selected = activo, role = Role.RadioButton, onClick = alElegir),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Cada opción muestra su propio cristal, en el modo que se está usando.
            Step_GymTheme(color, LocalOscuro.current) { Box(Modifier.size(40.dp).cristalBoton(CircleShape)) }
            Column(Modifier.weight(1f)) {
                Text(stringResource(color.nombre), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(color.caracter), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            RadioButton(selected = activo, onClick = null)
        }
    }
}

@get:StringRes
private val ColorApp.nombre: Int
    get() = when (this) {
        ColorApp.TERRACOTA -> R.string.color_terracota
        ColorApp.AZUL -> R.string.color_azul
        ColorApp.ARENA -> R.string.color_arena
    }

@get:StringRes
private val ColorApp.caracter: Int
    get() = when (this) {
        ColorApp.TERRACOTA -> R.string.color_terracota_caracter
        ColorApp.AZUL -> R.string.color_azul_caracter
        ColorApp.ARENA -> R.string.color_arena_caracter
    }

@Preview
@Composable
private fun ColorPreview() {
    Step_GymTheme { ColorContenido(ColorApp.INICIAL, {}, {}) }
}

package com.step_gym.app.core.diseno

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun BotonPrincipal(
    texto: String,
    alTocar: () -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
) {
    Button(
        onClick = alTocar,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        shape = MaterialTheme.shapes.large,
    ) {
        if (icono != null) {
            Icon(icono, contentDescription = null)
            Spacer(Modifier.width(8.dp))
        }
        Text(texto, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
    }
}

@Composable
fun BotonSecundario(texto: String, alTocar: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = alTocar,
        modifier = modifier.heightIn(min = 48.dp),
        shape = MaterialTheme.shapes.large,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
    ) {
        Text(texto, textAlign = TextAlign.Center)
    }
}

@Composable
fun Tarjeta(modifier: Modifier = Modifier, contenido: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
    ) {
        Column(Modifier.padding(16.dp), content = contenido)
    }
}

@Composable
fun Titulo(texto: String, modifier: Modifier = Modifier) {
    Text(texto, modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
}

/** Fila que lleva a otra pantalla. */
@Composable
fun FilaEnlace(texto: String, alTocar: () -> Unit, inicio: @Composable () -> Unit = {}) {
    Surface(
        onClick = alTocar,
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            inicio()
            Text(texto, Modifier.weight(1f))
            Icon(Iconos.Siguiente, contentDescription = null)
        }
    }
}

/** Fila que se enciende o se apaga. */
@Composable
fun FilaInterruptor(texto: String, activo: Boolean, alCambiar: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .toggleable(activo, role = Role.Switch, onValueChange = alCambiar)
            .heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(texto, Modifier.weight(1f))
        Switch(checked = activo, onCheckedChange = null)
    }
}

/** Opción de una lista de la que se elige una. */
@Composable
fun FilaOpcion(texto: String, elegida: Boolean, alElegir: () -> Unit, modifier: Modifier = Modifier) {
    val esquema = MaterialTheme.colorScheme
    Surface(
        color = esquema.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        border = if (elegida) BorderStroke(2.dp, esquema.primary) else null,
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .selectable(elegida, role = Role.RadioButton, onClick = alElegir),
    ) {
        Row(
            Modifier.heightIn(min = 56.dp).padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(texto, Modifier.weight(1f))
            RadioButton(selected = elegida, onClick = null)
        }
    }
}

/** Botones de los que se elige uno. Con letra grande van uno debajo del otro. */
@Composable
fun <T> Opciones(opciones: List<Pair<T, String>>, elegida: T?, alElegir: (T) -> Unit, modifier: Modifier = Modifier) {
    val esquema = MaterialTheme.colorScheme
    val opcion: @Composable (Pair<T, String>, Modifier) -> Unit = { (valor, texto), ancho ->
        val activa = valor == elegida
        Box(
            ancho
                .clip(MaterialTheme.shapes.medium)
                .background(if (activa) esquema.primary else esquema.background)
                .selectable(activa, role = Role.RadioButton) { alElegir(valor) }
                .heightIn(min = 48.dp)
                .padding(horizontal = 6.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                texto,
                color = if (activa) esquema.onPrimary else esquema.onBackground,
                fontWeight = if (activa) FontWeight.Bold else null,
                textAlign = TextAlign.Center,
            )
        }
    }
    if (LocalDensity.current.fontScale > 1.3f) {
        Column(modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            opciones.forEach { opcion(it, Modifier.fillMaxWidth()) }
        }
    } else {
        Row(modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            opciones.forEach { opcion(it, Modifier.weight(1f)) }
        }
    }
}

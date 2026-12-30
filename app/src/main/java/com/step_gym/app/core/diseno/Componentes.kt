package com.step_gym.app.core.diseno

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.step_gym.app.R
import com.step_gym.app.core.diseno.Bloque
import com.step_gym.app.core.diseno.BotonIcono
import com.step_gym.app.core.diseno.BotonPrincipal
import com.step_gym.app.core.diseno.CAPSULA
import com.step_gym.app.core.diseno.Cabecera
import com.step_gym.app.core.diseno.FilaBloque
import com.step_gym.app.core.diseno.FilaInterruptor
import com.step_gym.app.core.diseno.HojaOpciones
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.Tarjeta
import com.step_gym.app.core.diseno.cristalBoton
import com.step_gym.app.core.diseno.letraGrande
import kotlinx.coroutines.launch

internal val CAPSULA = RoundedCornerShape(26.dp)

@Composable
fun BotonPrincipal(
    texto: String,
    alTocar: () -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    compacto: Boolean = false,
) {
    // Sin esto Material lo estira a 48 dp. La zona que responde al toque sigue siendo de 48.
    val minimo = if (compacto) 0.dp else LocalMinimumInteractiveComponentSize.current
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimo) {
        Button(
            onClick = alTocar,
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = if (compacto) 40.dp else 50.dp)
                .cristalBoton(CAPSULA),
            shape = CAPSULA,
            contentPadding = if (compacto) PaddingValues(16.dp, 6.dp) else ButtonDefaults.ContentPadding,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = LocalCristal.current.sobreBoton,
            ),
            elevation = null,
        ) {
            if (icono != null) {
                Icon(icono, contentDescription = null, Modifier.size(if (compacto) 16.dp else 20.dp))
                Spacer(Modifier.width(if (compacto) 6.dp else 8.dp))
            }
            val letra = MaterialTheme.typography
            Text(texto, style = if (compacto) letra.labelLarge else letra.titleMedium, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun BotonSecundario(texto: String, alTocar: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = alTocar,
        modifier = modifier.heightIn(min = 48.dp).cristalPieza(CAPSULA),
        shape = CAPSULA,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        elevation = null,
    ) {
        Text(texto, textAlign = TextAlign.Center)
    }
}

@Composable
fun Tarjeta(modifier: Modifier = Modifier, margen: Dp = 16.dp, contenido: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth().cristalTarjeta(),
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.large,
    ) {
        Column(Modifier.padding(margen), content = contenido)
    }
}

@Composable
fun Titulo(texto: String, modifier: Modifier = Modifier) {
    Text(texto, modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
}

@Composable
fun BotonIcono(icono: ImageVector, descripcion: String, color: Color, alTocar: () -> Unit) {
    IconButton(alTocar, Modifier.size(48.dp)) { Icon(icono, descripcion, Modifier.size(22.dp), tint = color) }
}

/** Arriba de las pantallas que se abren desde otra: volver y el título. */
@Composable
internal fun Cabecera(
    titulo: String,
    alVolver: () -> Unit,
    icono: ImageVector = Iconos.Volver,
    activo: Boolean = true,
) {
    Row(
        Modifier.statusBarsPadding().padding(start = 8.dp, end = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        IconButton(alVolver, Modifier.size(48.dp), enabled = activo) {
            Icon(icono, stringResource(R.string.volver), Modifier.size(22.dp))
        }
        Titulo(titulo)
    }
}

/** Sube desde abajo con las opciones de un ajuste. Al tocar una se aplica y se cierra. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun <T> HojaOpciones(
    titulo: String,
    ayuda: String?,
    opciones: List<Pair<T, String>>,
    elegida: T?,
    alElegir: (T) -> Unit,
    alCerrar: () -> Unit,
) {
    val hoja = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val alcance = rememberCoroutineScope()
    val esquema = MaterialTheme.colorScheme
    ModalBottomSheet(onDismissRequest = alCerrar, sheetState = hoja, dragHandle = null) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, top = 22.dp, end = 24.dp, bottom = 12.dp),
        ) {
            Titulo(titulo)
            ayuda?.let {
                Text(it, Modifier.padding(top = 4.dp), color = esquema.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
            Column(Modifier.padding(top = 10.dp).selectableGroup()) {
                opciones.forEach { (valor, texto) ->
                    val activa = valor == elegida
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(activa, role = Role.RadioButton) {
                                alElegir(valor)
                                alcance.launch { hoja.hide() }.invokeOnCompletion { alCerrar() }
                            }
                            .heightIn(min = 52.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(texto, Modifier.weight(1f), fontWeight = if (activa) FontWeight.SemiBold else null)
                        if (activa) Icon(Iconos.Check, null, Modifier.size(20.dp), tint = esquema.primary)
                    }
                }
            }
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

/** Opción de una lista de la que se elige una. Con [marca] va en verde y la muestra al final. */
@Composable
fun FilaOpcion(
    texto: String,
    elegida: Boolean,
    alElegir: () -> Unit,
    modifier: Modifier = Modifier,
    marca: String? = null,
) {
    Surface(
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
            .fillMaxWidth()
            .cristalOpcion(elegida, marca != null)
            .clip(MaterialTheme.shapes.large)
            .selectable(elegida, role = Role.RadioButton, onClick = alElegir),
    ) {
        Row(
            Modifier.heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(texto, Modifier.weight(1f))
            if (elegida) {
                Icon(
                    Iconos.Check,
                    contentDescription = null,
                    Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            if (marca != null) {
                Text(marca, Modifier.padding(start = 4.dp), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

/** La elegida se tiñe y lleva el borde del color de la app. */
@Composable
internal fun Modifier.cristalOpcion(elegida: Boolean, marcada: Boolean = false): Modifier {
    if (!elegida && !marcada) return cristalTarjeta()
    val esquema = MaterialTheme.colorScheme
    val forma = MaterialTheme.shapes.large
    val tinte = if (marcada) esquema.tertiary.copy(alpha = 0.24f) else esquema.primary.copy(alpha = 0.16f)
    val fondo = background(tinte.compositeOver(esquema.background), forma)
    return if (elegida) fondo.border(1.5.dp, esquema.primary, forma) else fondo
}

/** Botones de los que se elige uno. Con letra grande van uno debajo del otro. */
@Composable
fun <T> Opciones(opciones: List<Pair<T, String>>, elegida: T?, alElegir: (T) -> Unit, modifier: Modifier = Modifier) {
    val sobreBoton = LocalCristal.current.sobreBoton
    val opcion: @Composable (Pair<T, String>, Modifier) -> Unit = { (valor, texto), ancho ->
        val activa = valor == elegida
        Box(
            ancho
                .then(if (activa) Modifier.cristalBoton(CAPSULA) else Modifier.cristalPieza(CAPSULA))
                .clip(CAPSULA)
                .selectable(activa, role = Role.RadioButton) { alElegir(valor) }
                .heightIn(min = 48.dp)
                .padding(horizontal = 6.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                texto,
                color = if (activa) sobreBoton else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (activa) FontWeight.SemiBold else null,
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

/** Renglones agrupados sobre un fondo suave, sin una tarjeta para cada uno. */
@Composable
internal fun Bloque(contenido: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(fondoGrupo(MaterialTheme.colorScheme))
            .padding(horizontal = 14.dp),
        content = contenido,
    )
}

/** Renglón de un [Bloque]. Con letra grande [valor] va debajo. [giro] mueve la flecha; con null no hay. Con [destacado] manda el valor. */
@Composable
internal fun FilaBloque(
    titulo: String,
    valor: String?,
    modifier: Modifier = Modifier,
    detalle: String? = null,
    giro: Float? = 0f,
    color: Color = Color.Unspecified,
    destacado: Boolean = false,
    inicio: @Composable () -> Unit = {},
    fin: @Composable () -> Unit = {},
) {
    val suave = MaterialTheme.colorScheme.onSurfaceVariant
    val alLado = valor != null && !letraGrande()
    val colorValor = if (destacado) MaterialTheme.colorScheme.onSurface else suave
    val grosor = if (destacado) FontWeight.SemiBold else null
    Row(
        modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .heightIn(min = 52.dp)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        inicio()
        // Sin detalle, el que puede ser largo es el valor.
        val ancha = !alLado || detalle != null || destacado
        Column(if (ancha) Modifier.weight(1f) else Modifier) {
            Text(titulo, color = color, fontWeight = if (color == Color.Unspecified) null else FontWeight.SemiBold)
            detalle?.let { Text(it, color = suave, style = MaterialTheme.typography.bodyMedium) }
            if (valor != null && !alLado) Text(valor, color = colorValor, fontWeight = grosor)
        }
        if (valor != null && alLado) {
            Text(
                valor,
                if (ancha) Modifier else Modifier.weight(1f),
                color = colorValor,
                fontWeight = grosor,
                textAlign = TextAlign.End,
            )
        }
        fin()
        if (giro != null) {
            Icon(Iconos.Siguiente, contentDescription = null, Modifier.size(18.dp).rotate(giro), tint = suave)
        }
    }
}

/** Una sola pieza dividida, de la que se elige una parte. Con letra grande van una debajo de otra. */
@Composable
internal fun <T> Segmentos(opciones: List<Pair<T, String>>, elegida: T, alElegir: (T) -> Unit) {
    if (letraGrande()) {
        Opciones(opciones, elegida, alElegir)
        return
    }
    val esquema = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().clip(CAPSULA).background(fondoGrupo(esquema)).selectableGroup()) {
        opciones.forEach { (valor, texto) ->
            val activa = valor == elegida
            Box(
                Modifier
                    .weight(1f)
                    .clip(CAPSULA)
                    .selectable(activa, role = Role.RadioButton) { alElegir(valor) }
                    .padding(4.dp)
                    .then(if (activa) Modifier.background(esquema.primary, CAPSULA) else Modifier)
                    .heightIn(min = 40.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    texto,
                    color = if (activa) esquema.onPrimary else esquema.onSurface,
                    fontWeight = if (activa) FontWeight.SemiBold else FontWeight.Medium,
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Desde aquí lo que iba lado a lado pasa a ir uno debajo del otro. */
@Composable
internal fun letraGrande() = LocalDensity.current.fontScale > 1.3f

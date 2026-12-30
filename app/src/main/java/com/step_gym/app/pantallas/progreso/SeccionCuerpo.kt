package com.step_gym.app.pantallas.progreso

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.step_gym.app.R
import com.step_gym.app.core.LocalUnidad
import com.step_gym.app.core.diseno.Bloque
import com.step_gym.app.core.diseno.BotonIcono
import com.step_gym.app.core.diseno.BotonSecundario
import com.step_gym.app.core.diseno.ColorAviso
import com.step_gym.app.core.diseno.FilaBloque
import com.step_gym.app.core.diseno.GraficoLinea
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.Parrafo
import com.step_gym.app.core.diseno.Tarjeta
import com.step_gym.app.core.privado.FotoPrivada
import com.step_gym.app.core.privado.FotosBloqueadas
import com.step_gym.app.core.textoFecha
import com.step_gym.app.core.textoFechaCorta
import com.step_gym.app.core.textoHora
import com.step_gym.app.core.textoPeso
import com.step_gym.dominio.modelo.MedicionCorporal
import com.step_gym.dominio.modelo.Peso
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Todo lo del cuerpo en un lugar: comparar fotos, el último peso, cómo cambió y el historial. */
@Composable
internal fun SeccionCuerpo(
    estado: ProgresoEstado,
    alDesbloquear: () -> Unit,
    /** Null si el teléfono no tiene bloqueo: ocultarlas no serviría. */
    alOcultar: (() -> Unit)?,
    alMedir: () -> Unit,
    alBorrarPeso: (id: String) -> Unit,
    alBorrarFoto: (id: String) -> Unit,
) {
    val fotos = estado.fotos
    val pesos = estado.pesos
    // Las dos que se comparan. La que está en juego es la que cambia al tocar otra del historial.
    var enJuego by rememberSaveable { mutableStateOf<String?>(null) }
    var fija by rememberSaveable { mutableStateOf<String?>(null) }
    val una = fotos.find { it.id == fija } ?: fotos.firstOrNull { it.id != enJuego }
    val otra = fotos.find { it.id == enJuego } ?: fotos.lastOrNull { it != una }
    val pareja = listOfNotNull(una, otra).distinct().sortedBy(fotos::indexOf)
    val elegir = { foto: MedicionCorporal ->
        if (foto != otra) {
            // Si toca la que estaba fija, pasa a ser la que está en juego.
            fija = (if (foto == una) otra else una)?.id
            enJuego = foto.id
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Encabezado(stringResource(R.string.progreso_cuerpo))
        Bloque {
            FilaBloque(
                stringResource(R.string.progreso_medir),
                null,
                Modifier.clickable(role = Role.Button, onClick = alMedir),
                detalle = stringResource(R.string.progreso_sin_fotos),
                giro = null,
                inicio = { Icon(Iconos.Camara, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                fin = { Icon(Iconos.Mas, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            )
        }
        if (fotos.isEmpty() && pesos.isEmpty() && !estado.fotosBloqueadas) return@Column
        Tarjeta {
            if (fotos.isNotEmpty() || estado.fotosBloqueadas) Suave(stringResource(R.string.progreso_fotos_privadas))
            when {
                estado.fotosBloqueadas -> FotosBloqueadas(alDesbloquear)
                fotos.isNotEmpty() -> Comparar(pareja, otra, elegir, alMedir, sePuedeElegir = fotos.size > 2)
            }
            if (estado.sePuedenOcultar) {
                if (alOcultar == null) {
                    Parrafo(stringResource(R.string.fotos_sin_bloqueo), Modifier.padding(top = 8.dp), color = ColorAviso)
                } else {
                    BotonSecundario(
                        stringResource(R.string.fotos_ocultar),
                        alOcultar,
                        Modifier.fillMaxWidth().padding(top = 10.dp),
                    )
                }
            }
            UltimoPeso(pesos, Modifier.padding(top = 12.dp))
            if (pesos.size > 1) GraficoPeso(pesos)
            val registros = (fotos + pesos).distinctBy { it.id }
                .sortedWith(compareByDescending<MedicionCorporal> { it.fecha }.thenByDescending { it.registradaEn })
            if (registros.isNotEmpty()) {
                Historial(registros, fotos, pareja, elegir, alBorrarPeso, alBorrarFoto)
            }
        }
    }
}

/** Antes y ahora, lado a lado. Con una sola foto, el otro lado invita a tomar la próxima. */
@Composable
private fun Comparar(
    pareja: List<MedicionCorporal>,
    enJuego: MedicionCorporal?,
    alElegir: (MedicionCorporal) -> Unit,
    alMedir: () -> Unit,
    sePuedeElegir: Boolean,
) {
    val esquema = MaterialTheme.colorScheme
    val forma = MaterialTheme.shapes.large
    Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        pareja.forEachIndexed { i, foto ->
            val activa = sePuedeElegir && foto == enJuego
            FotoConDatos(
                foto,
                Modifier
                    .weight(1f)
                    .then(if (activa) Modifier.border(3.dp, esquema.primary, forma) else Modifier)
                    .then(
                        if (sePuedeElegir) {
                            Modifier.clip(forma).semantics { selected = activa }.clickable { alElegir(foto) }
                        } else {
                            Modifier
                        },
                    ),
                rotulo = stringResource(if (i == 0) R.string.fotos_antes else R.string.fotos_ahora),
            )
        }
        if (pareja.size == 1) {
            Column(
                Modifier
                    .weight(1f)
                    .aspectRatio(3f / 4f)
                    .clip(forma)
                    .border(1.5.dp, esquema.outline, forma)
                    .clickable(onClick = alMedir)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(Iconos.Camara, contentDescription = null, tint = esquema.primary)
                Text(
                    stringResource(R.string.fotos_proxima),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
    if (pareja.size == 2) Diferencia(pareja[0], pareja[1], Modifier.padding(top = 10.dp))
    Suave(
        stringResource(
            when {
                pareja.size == 1 -> R.string.fotos_una
                sePuedeElegir -> R.string.fotos_ayuda
                else -> R.string.fotos_dos
            },
        ),
        Modifier.padding(top = 4.dp),
    )
}

/** Se dice cuánto cambió, sin decir si es bueno o malo: eso depende de cada persona. */
@Composable
private fun UltimoPeso(pesos: List<MedicionCorporal>, modifier: Modifier = Modifier) {
    Column(modifier) {
        val ultimo = pesos.lastOrNull()
        val peso = ultimo?.peso
        if (peso == null) return@Column
        Suave(stringResource(R.string.progreso_peso))
        Text(
            textoPeso(peso.en(LocalUnidad.current)),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Suave(textoFecha(ultimo.fecha))
        if (pesos.size > 1) Suave(textoCambio(pesos))
    }
}

@Composable
private fun textoCambio(pesos: List<MedicionCorporal>): String {
    val unidad = LocalUnidad.current
    val (primero, ultimo) = listOf(pesos.first(), pesos.last()).map { it.peso?.en(unidad)?.centesimas ?: 0 }
    val mismoDia = pesos.first().fecha == pesos.last().fecha
    val inicio = if (mismoDia) stringResource(R.string.progreso_primer_peso) else textoFecha(pesos.first().fecha)
    val cambio = ultimo - primero
    if (cambio == 0) return stringResource(R.string.progreso_peso_igual, inicio)
    val signo = if (cambio > 0) "+" else "−"
    return stringResource(R.string.progreso_peso_cambio, signo + textoPeso(Peso(abs(cambio), unidad)), inicio)
}

@Composable
private fun GraficoPeso(pesos: List<MedicionCorporal>) {
    val unidad = LocalUnidad.current
    GraficoLinea(
        pesos.mapNotNull { m -> m.peso?.let { m.registradaEn to it.en(unidad).centesimas } },
        textoCambio(pesos),
        Modifier.fillMaxWidth().padding(top = 12.dp).height(90.dp),
    )
}

/** Cada registro con su foto y su peso. Al tocar uno con foto, entra en la comparación. */
@Composable
private fun Historial(
    registros: List<MedicionCorporal>,
    fotos: List<MedicionCorporal>,
    pareja: List<MedicionCorporal>,
    alElegir: (MedicionCorporal) -> Unit,
    alBorrarPeso: (id: String) -> Unit,
    alBorrarFoto: (id: String) -> Unit,
) {
    var todos by rememberSaveable { mutableStateOf(false) }
    var porBorrar by rememberSaveable { mutableStateOf<String?>(null) }
    val esquema = MaterialTheme.colorScheme
    Text(
        stringResource(R.string.progreso_historial),
        Modifier.padding(top = 16.dp, bottom = 4.dp).semantics { heading() },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
    )
    registros.take(if (todos) registros.size else RECIENTES).forEach { registro ->
        val fecha = momento(registro)
        // Sale de [fotos] y no del registro: así no aparece si están bloqueadas.
        val foto = fotos.find { it.id == registro.id }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier
                    .weight(1f)
                    .clip(MaterialTheme.shapes.medium)
                    .then(
                        if (foto != null && fotos.size > 2) {
                            Modifier.clickable(onClickLabel = stringResource(R.string.fotos_comparar)) { alElegir(foto) }
                        } else {
                            Modifier
                        },
                    )
                    .heightIn(min = 60.dp)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val marco = Modifier.size(39.dp, 52.dp).clip(MaterialTheme.shapes.small)
                val ruta = foto?.foto
                if (ruta == null) {
                    Box(marco.background(esquema.surfaceVariant))
                } else {
                    FotoPrivada(ruta, stringResource(R.string.fotos_leida, fecha), marco, 200)
                }
                Column(Modifier.weight(1f)) {
                    val peso = registro.peso?.let { textoPeso(it.en(LocalUnidad.current)) }
                    Text(peso ?: stringResource(R.string.progreso_solo_foto), fontWeight = FontWeight.SemiBold)
                    Suave(fecha)
                    if (pareja.size == 2 && foto in pareja) {
                        Text(
                            stringResource(if (foto == pareja[0]) R.string.fotos_antes else R.string.fotos_ahora),
                            color = esquema.primary,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
            BotonIcono(
                Iconos.Cerrar,
                stringResource(R.string.progreso_borrar_registro, fecha),
                esquema.onSurfaceVariant,
            ) { porBorrar = registro.id }
        }
    }
    if (registros.size > RECIENTES) {
        TextButton({ todos = !todos }) {
            Text(stringResource(if (todos) R.string.progreso_ver_menos else R.string.progreso_ver_historial))
        }
    }
    registros.find { it.id == porBorrar }?.let { registro ->
        val cerrar = { porBorrar = null }
        BorrarRegistro(
            momento(registro),
            alBorrarPeso = registro.peso?.let { { alBorrarPeso(registro.id).also { cerrar() } } },
            alBorrarFoto = fotos.find { it.id == registro.id }?.let {
                { alBorrarFoto(registro.id).also { cerrar() } }
            },
            alCancelar = cerrar,
        )
    }
}

/** "domingo 27 de diciembre, 21:13": la hora distingue los del mismo día. */
@Composable
private fun momento(medicion: MedicionCorporal) =
    stringResource(R.string.progreso_momento, textoFecha(medicion.fecha), textoHora(medicion.registradaEn))

/** Ofrece borrar solo lo que tiene ese día: el peso, la foto o cualquiera de los dos. */
@Composable
private fun BorrarRegistro(
    fecha: String,
    alBorrarPeso: (() -> Unit)?,
    alBorrarFoto: (() -> Unit)?,
    alCancelar: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = alCancelar,
        title = { Text(stringResource(R.string.progreso_borrar_titulo)) },
        text = { Parrafo(stringResource(R.string.progreso_borrar_texto, fecha)) },
        confirmButton = {
            Column(horizontalAlignment = Alignment.End) {
                listOf(R.string.progreso_borrar_foto to alBorrarFoto, R.string.progreso_borrar_peso to alBorrarPeso)
                    .forEach { (texto, borrar) ->
                        if (borrar != null) {
                            TextButton(borrar) {
                                Text(stringResource(texto), color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                TextButton(alCancelar) { Text(stringResource(R.string.cancelar)) }
            }
        },
    )
}

/** "De 64 kg a 62 kg en 45 días", o solo los días si a alguna le falta el peso. */
@Composable
private fun Diferencia(antes: MedicionCorporal, ahora: MedicionCorporal, modifier: Modifier = Modifier) {
    val dias = ChronoUnit.DAYS.between(antes.fecha, ahora.fecha).toInt()
    val tiempo = pluralStringResource(R.plurals.fotos_dias, dias, dias)
    val unidad = LocalUnidad.current
    val pesoAntes = antes.peso?.en(unidad)
    val pesoAhora = ahora.peso?.en(unidad)
    Text(
        when {
            dias == 0 && (pesoAntes == null || pesoAhora == null || pesoAntes == pesoAhora) ->
                stringResource(R.string.fotos_mismo_dia)
            dias == 0 && pesoAntes != null && pesoAhora != null ->
                stringResource(R.string.fotos_diferencia_dia, textoPeso(pesoAntes), textoPeso(pesoAhora))
            pesoAntes == null || pesoAhora == null -> stringResource(R.string.fotos_entre, tiempo)
            pesoAntes == pesoAhora -> stringResource(R.string.fotos_mismo_peso, textoPeso(pesoAhora), tiempo)
            else -> stringResource(R.string.fotos_diferencia, textoPeso(pesoAntes), textoPeso(pesoAhora), tiempo)
        },
        modifier,
        fontWeight = FontWeight.SemiBold,
    )
}

/** La foto con sus datos encima, sobre un degradado para que se lean con cualquier fondo. */
@Composable
private fun FotoConDatos(medicion: MedicionCorporal, modifier: Modifier, rotulo: String) {
    val ruta = medicion.foto ?: return
    val peso = medicion.peso?.let { textoPeso(it.en(LocalUnidad.current)) }
    val leida = stringResource(R.string.fotos_leida, momento(medicion))
    // Se lee todo junto, y aunque falte el archivo de la foto.
    val descripcion = listOfNotNull(rotulo, leida, peso).joinToString()
    Box(modifier.clip(MaterialTheme.shapes.large).semantics { contentDescription = descripcion }) {
        FotoPrivada(ruta, leida, Modifier.fillMaxWidth().aspectRatio(3f / 4f).clearAndSetSemantics {}, 1_000)
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(Brush.verticalGradient(0f to Color.Transparent, 0.45f to SOMBRA, 1f to SOMBRA))
                .padding(start = 12.dp, end = 12.dp, top = 28.dp, bottom = 10.dp)
                .clearAndSetSemantics {},
        ) {
            Text(rotulo, color = Color.White, style = MaterialTheme.typography.labelLarge)
            peso?.let {
                Text(it, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Text(
                stringResource(
                    R.string.progreso_momento,
                    textoFechaCorta(medicion.fecha),
                    textoHora(medicion.registradaEn),
                ),
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

private const val RECIENTES = 4
private val SOMBRA = Color.Black.copy(alpha = 0.6f)

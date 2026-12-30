package com.step_gym.app.pantallas.plan

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.diseno.Bloque
import com.step_gym.app.core.diseno.BotonIcono
import com.step_gym.app.core.diseno.BotonPrincipal
import com.step_gym.app.core.diseno.BotonSecundario
import com.step_gym.app.core.diseno.ColorAviso
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.Logo
import com.step_gym.app.core.diseno.Opciones
import com.step_gym.app.core.diseno.Tarjeta
import com.step_gym.app.core.diseno.cristalOpcion
import com.step_gym.app.core.diseno.figura.FiguraCelebrando
import com.step_gym.dominio.modelo.Constancia
import com.step_gym.dominio.modelo.Objetivo
import com.step_gym.dominio.reglas.nivelInicial

private enum class Paso { OBJETIVO, EXPERIENCIA, SALUD, PLAN }

/** Primera vez en la app: objetivo, experiencia, cuidado de la salud y plan. */
@Composable
fun InicioPantalla(
    alTerminar: () -> Unit,
    alArmarDia: (rutinaId: String) -> Unit,
    viewModel: PlanViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var paso by rememberSaveable { mutableStateOf(Paso.OBJETIVO) }
    // Lo que respondió, para verlo marcado si vuelve atrás.
    var objetivo by rememberSaveable { mutableStateOf<Objetivo?>(null) }
    var constancia by rememberSaveable { mutableStateOf<Constancia?>(null) }
    var cambio by remember { mutableLongStateOf(-ESPERA_PASO) }
    fun ir(destino: Paso) {
        paso = destino
        cambio = SystemClock.uptimeMillis()
    }
    // La pregunta nueva aparece bajo el dedo: un segundo toque seguido no debe responderla.
    fun responder(accion: () -> Unit) {
        if (SystemClock.uptimeMillis() - cambio >= ESPERA_PASO) accion()
    }
    val volver = { ir(Paso.entries[(paso.ordinal - 1).coerceAtLeast(0)]) }
    BackHandler(enabled = paso != Paso.OBJETIVO, onBack = volver)
    val actual = estado ?: return
    when (paso) {
        Paso.OBJETIVO -> PasoObjetivo(objetivo) {
            responder {
                objetivo = it
                viewModel.elegir(it)
                ir(Paso.EXPERIENCIA)
            }
        }
        Paso.EXPERIENCIA -> PasoExperiencia(
            constancia,
            volver,
            alElegir = { responder { constancia = it } },
            alSeguir = { elegida, domina ->
                responder {
                    constancia = elegida
                    viewModel.elegirNivel(nivelInicial(elegida, domina))
                    ir(Paso.SALUD)
                }
            },
        )
        Paso.SALUD -> PasoSalud(volver) { responder { ir(Paso.PLAN) } }
        Paso.PLAN -> PlanContenido(
            estado = actual,
            boton = stringResource(R.string.inicio_empezar),
            alConfirmar = { responder { viewModel.guardar(alTerminar) } },
            alArmarDia = alArmarDia,
            viewModel = viewModel,
            cabecera = { CabeceraPaso(Paso.PLAN, volver) },
            bienvenida = true,
        )
    }
}

/** Cuánto falta. En el primero no hay a dónde volver. */
@Composable
private fun CabeceraPaso(paso: Paso, alVolver: (() -> Unit)?) {
    val esquema = MaterialTheme.colorScheme
    val leido = stringResource(R.string.inicio_paso, paso.ordinal + 1, Paso.entries.size)
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .heightIn(min = 48.dp)
            .padding(start = if (alVolver == null) 18.dp else 8.dp, end = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (alVolver != null) {
            BotonIcono(Iconos.Volver, stringResource(R.string.volver), esquema.onSurface, alVolver)
        }
        Box(
            Modifier
                .weight(1f)
                .height(4.dp)
                .background(esquema.outlineVariant, CircleShape)
                .semantics { contentDescription = leido },
        ) {
            Box(
                Modifier
                    .fillMaxWidth((paso.ordinal + 1f) / Paso.entries.size)
                    .fillMaxHeight()
                    .background(esquema.primary, CircleShape),
            )
        }
    }
}

@Composable
private fun PasoObjetivo(elegido: Objetivo?, alElegir: (Objetivo) -> Unit) {
    Scaffold(topBar = { CabeceraPaso(Paso.OBJETIVO, alVolver = null) }) { margen ->
        Column(Modifier.fillMaxSize().padding(margen).verticalScroll(rememberScrollState()).padding(18.dp)) {
            Logo(Modifier.align(Alignment.CenterHorizontally).padding(bottom = 12.dp))
            FiguraCelebrando(Modifier.fillMaxWidth().height(170.dp))
            Column(Modifier.padding(top = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TituloPaso(stringResource(R.string.inicio_objetivo))
                Objetivo.entries.forEach { objetivo ->
                    FilaRespuesta(stringResource(objetivo.nombre), null, objetivo == elegido) { alElegir(objetivo) }
                }
            }
        }
    }
}

/**
 * Las respuestas solo sirven para proponer el nivel. Después se puede cambiar en Mi plan.
 * Quien entrena seguido contesta una más antes de avanzar.
 */
@Composable
private fun PasoExperiencia(
    elegida: Constancia?,
    alVolver: () -> Unit,
    alElegir: (Constancia) -> Unit,
    alSeguir: (Constancia, domina: Boolean) -> Unit,
) {
    val desplazamiento = rememberScrollState()
    // La pregunta extra sale al final: con letra grande podría quedar fuera de la vista.
    LaunchedEffect(elegida) {
        if (elegida == Constancia.SEGUIDO) {
            // Espera a que la pregunta tenga su lugar.
            withFrameNanos {}
            desplazamiento.animateScrollTo(desplazamiento.maxValue)
        }
    }
    Scaffold(topBar = { CabeceraPaso(Paso.EXPERIENCIA, alVolver) }) { margen ->
        Column(
            Modifier.fillMaxSize().padding(margen).verticalScroll(desplazamiento).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TituloPaso(stringResource(R.string.experiencia_titulo))
            listOf(
                Triple(Constancia.NADA, R.string.experiencia_nada, R.string.experiencia_nada_detalle),
                Triple(Constancia.A_VECES, R.string.experiencia_a_veces, R.string.experiencia_a_veces_detalle),
                Triple(Constancia.SEGUIDO, R.string.experiencia_seguido, R.string.experiencia_seguido_detalle),
            ).forEach { (opcion, texto, detalle) ->
                FilaRespuesta(stringResource(texto), stringResource(detalle), opcion == elegida) {
                    if (opcion == Constancia.SEGUIDO) alElegir(opcion) else alSeguir(opcion, false)
                }
            }
            if (elegida == Constancia.SEGUIDO) {
                Tarjeta {
                    Text(
                        stringResource(R.string.experiencia_domina),
                        Modifier.padding(bottom = 10.dp).semantics { liveRegion = LiveRegionMode.Polite },
                    )
                    Opciones(
                        listOf(
                            false to stringResource(R.string.experiencia_todavia_no),
                            true to stringResource(R.string.experiencia_si),
                        ),
                        null,
                        { alSeguir(Constancia.SEGUIDO, it) },
                    )
                }
            }
        }
    }
}

/** La respuesta no se guarda: solo sirve para mostrar el consejo. Con "Sí", se lee antes de seguir. */
@Composable
private fun PasoSalud(alVolver: () -> Unit, alSeguir: () -> Unit) {
    var consejo by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = consejo) { consejo = false }
    Scaffold(
        topBar = { CabeceraPaso(Paso.SALUD) { if (consejo) consejo = false else alVolver() } },
        bottomBar = {
            Column(
                Modifier.navigationBarsPadding().padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (consejo) {
                    BotonPrincipal(stringResource(R.string.salud_entendido), alSeguir)
                } else {
                    BotonPrincipal(stringResource(R.string.salud_no), alSeguir)
                    BotonSecundario(stringResource(R.string.salud_si), { consejo = true }, Modifier.fillMaxWidth())
                }
            }
        },
    ) { margen ->
        // Al cambiar a consejo empieza arriba, aunque la lista se haya bajado.
        key(consejo) {
            Column(
                Modifier.fillMaxSize().padding(margen).verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (consejo) {
                    Text(
                        stringResource(R.string.salud_consulta),
                        Modifier.semantics {
                            heading()
                            liveRegion = LiveRegionMode.Polite
                        },
                        color = ColorAviso,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(stringResource(R.string.salud_consulta_texto))
                } else {
                    TituloPaso(stringResource(R.string.salud_pregunta))
                    Bloque {
                        val casos = listOf(R.string.salud_1, R.string.salud_2, R.string.salud_3, R.string.salud_4)
                        casos.forEachIndexed { i, caso ->
                            if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text(stringResource(caso), Modifier.padding(vertical = 13.dp))
                        }
                    }
                }
                Text(
                    stringResource(R.string.salud_no_reemplaza),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Una respuesta que avanza al tocarla. */
@Composable
private fun FilaRespuesta(texto: String, detalle: String?, elegida: Boolean, alTocar: () -> Unit) {
    val suave = MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .cristalOpcion(elegida)
            .clip(MaterialTheme.shapes.large)
            .clickable(role = Role.Button, onClick = alTocar)
            .semantics { selected = elegida },
    ) {
        Row(
            Modifier.heightIn(min = 54.dp).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(texto)
                detalle?.let { Text(it, color = suave, style = MaterialTheme.typography.bodyMedium) }
            }
            Icon(Iconos.Siguiente, contentDescription = null, Modifier.size(18.dp), tint = suave)
        }
    }
}

@Composable
private fun TituloPaso(texto: String) {
    Text(
        texto,
        Modifier.semantics { heading() },
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.SemiBold,
    )
}

private const val ESPERA_PASO = 400L

private val Objetivo.nombre: Int
    get() = when (this) {
        Objetivo.PONERME_EN_FORMA -> R.string.objetivo_forma
        Objetivo.GANAR_MUSCULO -> R.string.objetivo_musculo
        Objetivo.BAJAR_DE_PESO -> R.string.objetivo_peso
        Objetivo.SENTIRME_MEJOR -> R.string.objetivo_mejor
    }

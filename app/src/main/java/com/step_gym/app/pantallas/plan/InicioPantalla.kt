package com.step_gym.app.pantallas.plan

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.diseno.BotonPrincipal
import com.step_gym.app.core.diseno.ColorAviso
import com.step_gym.app.core.diseno.FilaOpcion
import com.step_gym.app.core.diseno.LocalRopa
import com.step_gym.app.core.diseno.Opciones
import com.step_gym.app.core.diseno.Tarjeta
import com.step_gym.app.core.diseno.figura.FiguraCelebrando
import com.step_gym.dominio.modelo.Constancia
import com.step_gym.dominio.modelo.Objetivo
import com.step_gym.dominio.reglas.nivelInicial

private enum class Paso { OBJETIVO, EXPERIENCIA, SALUD, PLAN }

/** Primera vez en la app: objetivo, experiencia, cuidado de la salud y plan. */
@Composable
fun InicioPantalla(alTerminar: () -> Unit, viewModel: PlanViewModel = hiltViewModel()) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var paso by rememberSaveable { mutableStateOf(Paso.OBJETIVO) }
    val volver = { paso = Paso.entries[(paso.ordinal - 1).coerceAtLeast(0)] }
    BackHandler(enabled = paso != Paso.OBJETIVO, onBack = volver)
    val actual = estado ?: return
    when (paso) {
        Paso.OBJETIVO -> PasoObjetivo(actual.elegido.objetivo, viewModel::elegir) { paso = Paso.EXPERIENCIA }
        Paso.EXPERIENCIA -> PasoExperiencia { nivel ->
            viewModel.elegirNivel(nivel)
            paso = Paso.SALUD
        }
        Paso.SALUD -> PasoSalud { paso = Paso.PLAN }
        Paso.PLAN -> PlanContenido(
            estado = actual,
            boton = stringResource(R.string.inicio_empezar),
            alVolver = volver,
            alConfirmar = { viewModel.guardar(alTerminar) },
            viewModel = viewModel,
        )
    }
}

@Composable
private fun PasoObjetivo(elegido: Objetivo, alElegir: (Objetivo) -> Unit, alSeguir: () -> Unit) {
    val esquema = MaterialTheme.colorScheme
    Scaffold(bottomBar = { BotonAbajo(stringResource(R.string.inicio_continuar), alSeguir) }) { margen ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(bottom = margen.calculateBottomPadding())
                .verticalScroll(rememberScrollState()),
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
                    .background(esquema.primary)
                    .statusBarsPadding()
                    .padding(18.dp),
            ) {
                CompositionLocalProvider(LocalRopa provides LocalRopa.current.copy(camiseta = esquema.background)) {
                    FiguraCelebrando(Modifier.fillMaxWidth().height(190.dp))
                }
            }
            Column(Modifier.padding(18.dp).selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TituloPaso(stringResource(R.string.inicio_objetivo))
                Objetivo.entries.forEach { objetivo ->
                    FilaOpcion(stringResource(objetivo.nombre), objetivo == elegido, { alElegir(objetivo) })
                }
            }
        }
    }
}

/** Las respuestas solo sirven para proponer el nivel. Después se puede cambiar en Mi plan. */
@Composable
private fun PasoExperiencia(alSeguir: (nivel: Int) -> Unit) {
    var constancia by rememberSaveable { mutableStateOf<Constancia?>(null) }
    var domina by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val elegida = constancia
    val listo = elegida != null && (elegida != Constancia.SEGUIDO || domina != null)
    Scaffold(
        bottomBar = {
            if (elegida != null && listo) {
                BotonAbajo(stringResource(R.string.inicio_continuar)) {
                    alSeguir(nivelInicial(elegida, domina == true))
                }
            }
        },
    ) { margen ->
        Column(
            Modifier.fillMaxSize().padding(margen).verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TituloPaso(stringResource(R.string.experiencia_titulo))
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(
                    Constancia.NADA to R.string.experiencia_nada,
                    Constancia.A_VECES to R.string.experiencia_a_veces,
                    Constancia.SEGUIDO to R.string.experiencia_seguido,
                ).forEach { (opcion, texto) ->
                    FilaOpcion(stringResource(texto), opcion == elegida, { constancia = opcion })
                }
            }
            if (elegida == Constancia.SEGUIDO) {
                Tarjeta {
                    Text(stringResource(R.string.experiencia_domina), Modifier.padding(bottom = 10.dp))
                    Opciones(
                        listOf(
                            false to stringResource(R.string.experiencia_todavia_no),
                            true to stringResource(R.string.experiencia_si),
                        ),
                        domina,
                        { domina = it },
                    )
                }
            }
        }
    }
}

/** La respuesta no se guarda: solo sirve para mostrar el consejo. */
@Composable
private fun PasoSalud(alSeguir: () -> Unit) {
    var respuesta by rememberSaveable { mutableStateOf<Boolean?>(null) }
    Scaffold(
        bottomBar = {
            if (respuesta != null) {
                val texto = if (respuesta == true) R.string.salud_entendido else R.string.inicio_continuar
                BotonAbajo(stringResource(texto), alSeguir)
            }
        },
    ) { margen ->
        Column(
            Modifier.fillMaxSize().padding(margen).verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TituloPaso(stringResource(R.string.salud_titulo))
            Text(stringResource(R.string.salud_pregunta))
            listOf(R.string.salud_1, R.string.salud_2, R.string.salud_3, R.string.salud_4).forEach {
                Text("• " + stringResource(it))
            }
            Tarjeta {
                Opciones(
                    listOf(false to stringResource(R.string.salud_no), true to stringResource(R.string.salud_si)),
                    respuesta,
                    { respuesta = it },
                )
            }
            if (respuesta == true) {
                Tarjeta {
                    Text(
                        stringResource(R.string.salud_consulta),
                        color = ColorAviso,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(stringResource(R.string.salud_consulta_texto), Modifier.padding(top = 6.dp))
                }
            }
            Text(
                stringResource(R.string.salud_no_reemplaza),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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

@Composable
private fun BotonAbajo(texto: String, alTocar: () -> Unit) {
    BotonPrincipal(
        texto,
        alTocar,
        Modifier.navigationBarsPadding().padding(horizontal = 18.dp, vertical = 10.dp),
    )
}

private val Objetivo.nombre: Int
    get() = when (this) {
        Objetivo.PONERME_EN_FORMA -> R.string.objetivo_forma
        Objetivo.GANAR_MUSCULO -> R.string.objetivo_musculo
        Objetivo.BAJAR_DE_PESO -> R.string.objetivo_peso
        Objetivo.SENTIRME_MEJOR -> R.string.objetivo_mejor
    }

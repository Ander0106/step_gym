package com.step_gym.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.DefaultNavTransitions
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.cristalBarra
import com.step_gym.app.core.diseno.cristalPieza
import com.step_gym.app.core.privado.OcultarEnRecientes
import com.step_gym.app.pantallas.ajustes.AjustesPantalla
import com.step_gym.app.pantallas.ajustes.ColorPantalla
import com.step_gym.app.pantallas.ajustes.RecordatorioPantalla
import com.step_gym.app.pantallas.datos.DatosPantalla
import com.step_gym.app.pantallas.ejercicio.EjercicioPantalla
import com.step_gym.app.pantallas.ejercicio.EjercicioViewModel
import com.step_gym.app.pantallas.elegir.ElegirPantalla
import com.step_gym.app.pantallas.elegir.ElegirViewModel
import com.step_gym.app.pantallas.entrenamiento.EntrenamientoPantalla
import com.step_gym.app.pantallas.hoy.HoyPantalla
import com.step_gym.app.pantallas.medir.MedirPantalla
import com.step_gym.app.pantallas.plan.InicioPantalla
import com.step_gym.app.pantallas.plan.PlanPantalla
import com.step_gym.app.pantallas.plan.PlanViewModel
import com.step_gym.app.pantallas.progreso.ProgresoPantalla
import com.step_gym.app.pantallas.resumen.ResumenPantalla
import com.step_gym.app.pantallas.resumen.ResumenViewModel
import com.step_gym.dominio.modelo.PlanElegido

private object Rutas {
    const val HOY = "hoy"
    const val ENTRENAMIENTO = "entrenamiento"
    const val RESUMEN = "resumen/{${ResumenViewModel.ID}}"
    const val EJERCICIO = "ejercicio/{${EjercicioViewModel.ID}}"
    const val COLOR = "color"
    const val INICIO = "inicio"
    const val PLAN = "plan?${PlanViewModel.NIVEL}={${PlanViewModel.NIVEL}}"
    const val ELEGIR = "elegir?${ElegirViewModel.DIA}={${ElegirViewModel.DIA}}" +
        "&${ElegirViewModel.MANANA}={${ElegirViewModel.MANANA}}"
    const val PROGRESO = "progreso"
    const val MEDIR = "medir"
    const val AJUSTES = "ajustes"
    const val DATOS = "datos"
    const val RECORDATORIO = "recordatorio"

    /** Muestran fotos: no se ven en la lista de apps recientes. */
    val PRIVADAS = setOf(PROGRESO, MEDIR)

    fun plan(nivel: Int) = "plan?${PlanViewModel.NIVEL}=$nivel"
    fun elegirDia(rutinaId: String) = "elegir?${ElegirViewModel.DIA}=$rutinaId"
    fun elegirPara(manana: Boolean) = if (manana) "elegir?${ElegirViewModel.MANANA}=si" else "elegir"
    fun resumen(sesionId: String) = "resumen/$sesionId"
    fun ejercicio(id: String) = "ejercicio/$id"
}

@Composable
fun Navegacion() {
    val control = rememberNavController()
    val actual by control.currentBackStackEntryAsState()
    OcultarEnRecientes(actual?.destination?.route in Rutas.PRIVADAS)
    NavHost(
        control,
        startDestination = Rutas.HOY,
        // Deslizar para volver se ve igual que tocar la flecha. Por defecto la pantalla se encogería.
        predictivePopEnterTransition = { DefaultNavTransitions.enterTransition(this) },
        predictivePopExitTransition = { DefaultNavTransitions.exitTransition(this) },
    ) {
        composable(Rutas.HOY) {
            HoyPantalla(
                barra = { Barra(Rutas.HOY, control) },
                alEntrenar = { control.abrir(Rutas.ENTRENAMIENTO) },
                alVerResumen = { control.abrir(Rutas.resumen(it)) },
                alVerEjercicio = { control.abrir(Rutas.ejercicio(it)) },
                alElegirMusculo = { control.abrir(Rutas.elegirPara(it)) },
                alSubirNivel = { control.abrir(Rutas.plan(PlanElegido.EN_PROGRESO)) },
                alFaltarPlan = { control.reemplazarPor(Rutas.INICIO, Rutas.HOY) },
            )
        }
        composable(Rutas.ENTRENAMIENTO) {
            EntrenamientoPantalla(
                alSalir = control::volverAHoy,
                alTerminar = { id -> control.navigate(Rutas.resumen(id)) { popUpTo(Rutas.HOY) } },
                alVerEjercicio = { control.abrir(Rutas.ejercicio(it)) },
            )
        }
        composable(Rutas.RESUMEN) {
            ResumenPantalla(
                alVolver = control::volverAHoy,
                // La lista muestra qué falta.
                alSeguir = control::volverAHoy,
            )
        }
        composable(Rutas.EJERCICIO) { entrada ->
            EjercicioPantalla(
                alVolver = { control.cerrar(entrada) },
                alVerEjercicio = { control.navigate(Rutas.ejercicio(it)) },
            )
        }
        composable(Rutas.INICIO) {
            InicioPantalla(
                alTerminar = { control.reemplazarPor(Rutas.HOY, Rutas.INICIO) },
                alArmarDia = { control.abrir(Rutas.elegirDia(it)) },
            )
        }
        composable(Rutas.PLAN, listOf(navArgument(PlanViewModel.NIVEL) { nullable = true })) { entrada ->
            PlanPantalla(
                alVolver = { control.cerrar(entrada) },
                alArmarDia = { control.abrir(Rutas.elegirDia(it)) },
            )
        }
        composable(Rutas.PROGRESO) {
            ProgresoPantalla(
                barra = { Barra(Rutas.PROGRESO, control) },
                alMedir = { control.abrir(Rutas.MEDIR) },
            )
        }
        composable(Rutas.MEDIR) { entrada -> MedirPantalla(alVolver = { control.cerrar(entrada) }) }
        composable(Rutas.AJUSTES) {
            AjustesPantalla(
                barra = { Barra(Rutas.AJUSTES, control) },
                alAbrirPlan = { control.abrir("plan") },
                alAbrirColor = { control.abrir(Rutas.COLOR) },
                alAbrirRecordatorio = { control.abrir(Rutas.RECORDATORIO) },
                alAbrirDatos = { control.abrir(Rutas.DATOS) },
            )
        }
        composable(Rutas.RECORDATORIO) { entrada ->
            RecordatorioPantalla(alVolver = { control.cerrar(entrada) })
        }
        composable(Rutas.DATOS) { entrada ->
            DatosPantalla(
                alVolver = { control.cerrar(entrada) },
                // Sin plan guardado, Hoy lleva a la bienvenida.
                alBorrarTodo = { control.navigate(Rutas.HOY) { popUpTo(Rutas.HOY) { inclusive = true } } },
            )
        }
        val argumentos = listOf(ElegirViewModel.DIA, ElegirViewModel.MANANA).map { navArgument(it) { nullable = true } }
        composable(Rutas.ELEGIR, argumentos) { entrada ->
            // Vuelve a Hoy, o al plan si estaba armando un día.
            ElegirPantalla(
                alVolver = { control.cerrar(entrada) },
                alAgregar = { control.cerrar(entrada) },
                alVerEjercicio = { control.abrir(Rutas.ejercicio(it)) },
            )
        }
        composable(Rutas.COLOR) { entrada -> ColorPantalla(alVolver = { control.cerrar(entrada) }) }
    }
}

@Composable
private fun Barra(actual: String, control: NavHostController) {
    val esquema = MaterialTheme.colorScheme
    // Con letra grande la barra se ensancha para que los nombres entren.
    val costado = if (LocalDensity.current.fontScale > 1.3f) 6.dp else 28.dp
    Row(
        Modifier
            .navigationBarsPadding()
            .padding(horizontal = costado, vertical = 10.dp)
            .fillMaxWidth()
            .cristalBarra(CAPSULA_BARRA)
            .padding(5.dp)
            .selectableGroup(),
    ) {
        listOf(
            Triple(Rutas.HOY, Iconos.Casa, R.string.barra_hoy),
            Triple(Rutas.PROGRESO, Iconos.Barras, R.string.progreso_titulo),
            Triple(Rutas.AJUSTES, Iconos.Controles, R.string.hoy_ajustes),
        ).forEach { (ruta, icono, texto) ->
            val elegida = ruta == actual
            Column(
                Modifier
                    .weight(1f)
                    .then(if (elegida) Modifier.cristalPieza(CAPSULA_BARRA) else Modifier)
                    .clip(CAPSULA_BARRA)
                    .selectable(elegida, role = Role.Tab) {
                        control.navigate(ruta) {
                            popUpTo(Rutas.HOY) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                    .heightIn(min = 50.dp)
                    .padding(vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                val color = if (elegida) esquema.onSurface else esquema.onSurfaceVariant
                Icon(icono, null, Modifier.size(22.dp), tint = if (elegida) esquema.primary else color)
                Text(
                    stringResource(texto),
                    color = color,
                    maxLines = 1,
                    softWrap = false,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

private val CAPSULA_BARRA = RoundedCornerShape(32.dp)

/** Solo cierra esa pantalla, aunque se toque dos veces. */
private fun NavHostController.cerrar(entrada: NavBackStackEntry) {
    if (currentBackStackEntry == entrada) popBackStack()
}

private fun NavHostController.abrir(ruta: String) = navigate(ruta) { launchSingleTop = true }

private fun NavHostController.reemplazarPor(ruta: String, anterior: String) = navigate(ruta) {
    popUpTo(anterior) { inclusive = true }
    launchSingleTop = true
}

private fun NavHostController.volverAHoy() {
    popBackStack(Rutas.HOY, inclusive = false)
}

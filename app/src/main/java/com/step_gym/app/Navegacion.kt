package com.step_gym.app

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.privado.OcultarEnRecientes
import com.step_gym.app.pantallas.ajustes.AjustesPantalla
import com.step_gym.app.pantallas.ajustes.ColorPantalla
import com.step_gym.app.pantallas.ajustes.RecordatorioPantalla
import com.step_gym.app.pantallas.datos.DatosPantalla
import com.step_gym.app.pantallas.ejercicio.EjercicioPantalla
import com.step_gym.app.pantallas.ejercicio.EjercicioViewModel
import com.step_gym.app.pantallas.elegir.ElegirPantalla
import com.step_gym.app.pantallas.entrenamiento.EntrenamientoPantalla
import com.step_gym.app.pantallas.hoy.HoyPantalla
import com.step_gym.app.pantallas.medir.MedirPantalla
import com.step_gym.app.pantallas.plan.InicioPantalla
import com.step_gym.app.pantallas.plan.PlanPantalla
import com.step_gym.app.pantallas.plan.PlanViewModel
import com.step_gym.app.pantallas.progreso.FotosPantalla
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
    const val ELEGIR = "elegir"
    const val PROGRESO = "progreso"
    const val MEDIR = "medir"
    const val FOTOS = "fotos"
    const val AJUSTES = "ajustes"
    const val DATOS = "datos"
    const val RECORDATORIO = "recordatorio"

    /** Muestran fotos: no se ven en la lista de apps recientes. */
    val PRIVADAS = setOf(PROGRESO, MEDIR, FOTOS)

    fun plan(nivel: Int) = "plan?${PlanViewModel.NIVEL}=$nivel"
    fun resumen(sesionId: String) = "resumen/$sesionId"
    fun ejercicio(id: String) = "ejercicio/$id"
}

@Composable
fun Navegacion() {
    val control = rememberNavController()
    val actual by control.currentBackStackEntryAsState()
    OcultarEnRecientes(actual?.destination?.route in Rutas.PRIVADAS)
    NavHost(control, startDestination = Rutas.HOY) {
        composable(Rutas.HOY) {
            HoyPantalla(
                barra = { Barra(Rutas.HOY, control) },
                alEntrenar = { control.abrir(Rutas.ENTRENAMIENTO) },
                alVerResumen = { control.abrir(Rutas.resumen(it)) },
                alVerEjercicio = { control.abrir(Rutas.ejercicio(it)) },
                alElegirMusculo = { control.abrir(Rutas.ELEGIR) },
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
                alSeguir = { control.navigate(Rutas.ENTRENAMIENTO) { popUpTo(Rutas.HOY) } },
            )
        }
        composable(Rutas.EJERCICIO) { entrada ->
            EjercicioPantalla(
                alVolver = { control.cerrar(entrada) },
                alVerEjercicio = { control.navigate(Rutas.ejercicio(it)) },
            )
        }
        composable(Rutas.INICIO) {
            InicioPantalla(alTerminar = { control.reemplazarPor(Rutas.HOY, Rutas.INICIO) })
        }
        composable(Rutas.PLAN, listOf(navArgument(PlanViewModel.NIVEL) { nullable = true })) { entrada ->
            PlanPantalla(alVolver = { control.cerrar(entrada) })
        }
        composable(Rutas.PROGRESO) {
            ProgresoPantalla(
                barra = { Barra(Rutas.PROGRESO, control) },
                alMedir = { control.abrir(Rutas.MEDIR) },
                alVerFotos = { control.abrir(Rutas.FOTOS) },
            )
        }
        composable(Rutas.MEDIR) { entrada -> MedirPantalla(alVolver = { control.cerrar(entrada) }) }
        composable(Rutas.FOTOS) { entrada -> FotosPantalla(alVolver = { control.cerrar(entrada) }) }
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
        composable(Rutas.ELEGIR) {
            ElegirPantalla(
                alVolver = control::volverAHoy,
                alEntrenar = { control.navigate(Rutas.ENTRENAMIENTO) { popUpTo(Rutas.HOY) } },
            )
        }
        composable(Rutas.COLOR) { entrada -> ColorPantalla(alVolver = { control.cerrar(entrada) }) }
    }
}

@Composable
private fun Barra(actual: String, control: NavHostController) {
    val esquema = MaterialTheme.colorScheme
    NavigationBar(containerColor = esquema.surfaceContainer) {
        listOf(
            Triple(Rutas.HOY, Iconos.Casa, R.string.barra_hoy),
            Triple(Rutas.PROGRESO, Iconos.Barras, R.string.progreso_titulo),
            Triple(Rutas.AJUSTES, Iconos.Controles, R.string.hoy_ajustes),
        ).forEach { (ruta, icono, texto) ->
            NavigationBarItem(
                selected = ruta == actual,
                onClick = {
                    control.navigate(ruta) {
                        popUpTo(Rutas.HOY) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(icono, contentDescription = null) },
                label = { Text(stringResource(texto)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = esquema.onPrimary,
                    indicatorColor = esquema.primary,
                    selectedTextColor = esquema.onSurface,
                ),
            )
        }
    }
}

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

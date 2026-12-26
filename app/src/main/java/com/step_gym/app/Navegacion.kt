package com.step_gym.app

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.step_gym.app.pantallas.ajustes.ColorPantalla
import com.step_gym.app.pantallas.ejercicio.EjercicioPantalla
import com.step_gym.app.pantallas.ejercicio.EjercicioViewModel
import com.step_gym.app.pantallas.entrenamiento.EntrenamientoPantalla
import com.step_gym.app.pantallas.hoy.HoyPantalla
import com.step_gym.app.pantallas.resumen.ResumenPantalla
import com.step_gym.app.pantallas.resumen.ResumenViewModel

private object Rutas {
    const val HOY = "hoy"
    const val ENTRENAMIENTO = "entrenamiento"
    const val RESUMEN = "resumen/{${ResumenViewModel.ID}}"
    const val EJERCICIO = "ejercicio/{${EjercicioViewModel.ID}}"
    const val COLOR = "color"

    fun resumen(sesionId: String) = "resumen/$sesionId"
    fun ejercicio(id: String) = "ejercicio/$id"
}

@Composable
fun Navegacion() {
    val control = rememberNavController()
    NavHost(control, startDestination = Rutas.HOY) {
        composable(Rutas.HOY) {
            HoyPantalla(
                alEntrenar = { control.abrir(Rutas.ENTRENAMIENTO) },
                alVerResumen = { control.abrir(Rutas.resumen(it)) },
                alVerEjercicio = { control.abrir(Rutas.ejercicio(it)) },
                alAbrirColor = { control.abrir(Rutas.COLOR) },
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
                // Solo cierra esta pantalla, aunque se toque dos veces.
                alVolver = { if (control.currentBackStackEntry == entrada) control.popBackStack() },
                alVerEjercicio = { control.navigate(Rutas.ejercicio(it)) },
            )
        }
        composable(Rutas.COLOR) { ColorPantalla(alVolver = control::volverAHoy) }
    }
}

private fun NavHostController.abrir(ruta: String) = navigate(ruta) { launchSingleTop = true }

private fun NavHostController.volverAHoy() {
    popBackStack(Rutas.HOY, inclusive = false)
}

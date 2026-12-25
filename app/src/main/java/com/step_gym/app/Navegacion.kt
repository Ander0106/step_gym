package com.step_gym.app

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.step_gym.app.pantallas.ajustes.ColorPantalla
import com.step_gym.app.pantallas.hoy.HoyPantalla

private object Rutas {
    const val HOY = "hoy"
    const val COLOR = "color"
}

@Composable
fun Navegacion() {
    val control = rememberNavController()
    NavHost(control, startDestination = Rutas.HOY) {
        composable(Rutas.HOY) {
            HoyPantalla(alAbrirColor = { control.navigate(Rutas.COLOR) { launchSingleTop = true } })
        }
        composable(Rutas.COLOR) {
            ColorPantalla(alVolver = { control.popBackStack(Rutas.HOY, inclusive = false) })
        }
    }
}

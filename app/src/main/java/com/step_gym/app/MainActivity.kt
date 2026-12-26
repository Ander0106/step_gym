package com.step_gym.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.core.LocalUnidad
import com.step_gym.app.core.diseno.Step_GymTheme
import com.step_gym.app.pantallas.ajustes.AjustesViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // La app siempre es oscura: los íconos de las barras del sistema van claros.
        val barras = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = barras, navigationBarStyle = barras)
        setContent {
            val viewModel: AjustesViewModel = hiltViewModel()
            val color by viewModel.color.collectAsStateWithLifecycle()
            val unidad by viewModel.unidad.collectAsStateWithLifecycle()
            // Hasta leer lo guardado se ve solo el fondo, para no mostrar otro color un instante.
            val colorElegido = color ?: return@setContent
            val unidadElegida = unidad ?: return@setContent
            CompositionLocalProvider(LocalUnidad provides unidadElegida) {
                Step_GymTheme(colorElegido) { Navegacion() }
            }
        }
    }
}

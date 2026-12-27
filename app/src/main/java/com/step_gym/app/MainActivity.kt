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
import androidx.lifecycle.lifecycleScope
import com.step_gym.app.core.LocalUnidad
import com.step_gym.app.core.diseno.Step_GymTheme
import com.step_gym.app.core.privado.BloqueoFotos
import com.step_gym.app.pantallas.ajustes.AjustesViewModel
import com.step_gym.dominio.contrato.AvisoRecordatorio
import com.step_gym.dominio.contrato.PreferenciasRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var bloqueo: BloqueoFotos
    @Inject lateinit var preferencias: PreferenciasRepository
    @Inject lateinit var recordatorio: AvisoRecordatorio

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // La app siempre es oscura: los íconos de las barras del sistema van claros.
        val barras = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = barras, navigationBarStyle = barras)
        // Android borra los avisos si se fuerza la detención de la app o se pasan los datos a otro teléfono.
        lifecycleScope.launch { preferencias.recordatorio.first()?.let(recordatorio::programar) }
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

    override fun onStop() {
        super.onStop()
        // Al salir de la app las fotos se vuelven a bloquear. Girar la pantalla no cuenta.
        if (!isChangingConfigurations) bloqueo.cerrar()
    }
}

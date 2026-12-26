package com.step_gym.app.core.diseno

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp
import com.step_gym.dominio.modelo.ColorApp

private val Formas = Shapes(
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun Step_GymTheme(color: ColorApp = ColorApp.INICIAL, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalRopa provides ropaDe(color)) {
        MaterialTheme(colorScheme = esquemaDe(color), shapes = Formas, content = content)
    }
}

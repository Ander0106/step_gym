package com.step_gym.app.core.diseno

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.step_gym.dominio.modelo.ColorApp
import com.step_gym.dominio.modelo.ModoApp

private val Formas = Shapes(
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
)

internal val LocalOscuro = staticCompositionLocalOf { true }

@Composable
fun Step_GymTheme(
    color: ColorApp = ColorApp.INICIAL,
    oscuro: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalOscuro provides oscuro,
        LocalRopa provides ropaDe(color, oscuro),
        LocalCristal provides cristalDe(color, oscuro),
    ) {
        MaterialTheme(esquemaDe(color, oscuro), shapes = Formas, typography = Letra, content = content)
    }
}

@Composable
fun ModoApp.esOscuro(): Boolean = when (this) {
    ModoApp.CLARO -> false
    ModoApp.OSCURO -> true
    ModoApp.SISTEMA -> isSystemInDarkTheme()
}

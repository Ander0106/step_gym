package com.step_gym.app.pantallas.hoy

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.step_gym.app.R
import com.step_gym.app.core.diseno.Step_GymTheme

/** Pantalla base. La rutina del día se agrega en la etapa 1. */
@Composable
fun HoyPantalla(alAbrirColor: () -> Unit) {
    Scaffold { margen ->
        Column(
            modifier = Modifier.fillMaxSize().padding(margen).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
            Text(
                stringResource(R.string.hoy_vacio),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = alAbrirColor, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                Text(stringResource(R.string.color_de_la_app))
            }
        }
    }
}

@Preview
@Composable
private fun HoyPreview() {
    Step_GymTheme { HoyPantalla {} }
}

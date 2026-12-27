package com.step_gym.app.pantallas.ajustes

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.IDIOMA
import com.step_gym.app.core.diseno.CAPSULA
import com.step_gym.app.core.diseno.ColorAviso
import com.step_gym.app.core.diseno.FilaEnlace
import com.step_gym.app.core.diseno.FilaInterruptor
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.LocalCristal
import com.step_gym.app.core.diseno.Parrafo
import com.step_gym.app.core.diseno.Tarjeta
import com.step_gym.app.core.diseno.Titulo
import com.step_gym.app.core.diseno.cristalBoton
import com.step_gym.app.core.diseno.cristalPieza
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle

@Composable
fun RecordatorioPantalla(alVolver: () -> Unit, viewModel: RecordatorioViewModel = hiltViewModel()) {
    val recordatorio by viewModel.recordatorio.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var negado by rememberSaveable { mutableStateOf(false) }
    var eligiendoHora by rememberSaveable { mutableStateOf(false) }
    val actual = recordatorio ?: return
    val pedir = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { permitido ->
        negado = !permitido
        if (permitido) viewModel.cambiar(actual.copy(activo = true))
    }
    val hora = horaVisible(actual.hora)
    Scaffold(
        topBar = {
            IconButton(alVolver, Modifier.statusBarsPadding().padding(horizontal = 8.dp).size(48.dp)) {
                Icon(Iconos.Volver, contentDescription = stringResource(R.string.volver))
            }
        },
    ) { margen ->
        Column(
            Modifier.fillMaxSize().padding(margen).verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                stringResource(R.string.recordatorio_titulo),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Tarjeta {
                FilaInterruptor(
                    stringResource(R.string.recordatorio_activar),
                    actual.activo,
                    { activar ->
                        negado = false
                        when {
                            !activar || NotificationManagerCompat.from(context).areNotificationsEnabled() ->
                                viewModel.cambiar(actual.copy(activo = activar))
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                                pedir.launch(Manifest.permission.POST_NOTIFICATIONS)
                            else -> negado = true
                        }
                    },
                )
                Parrafo(
                    stringResource(R.string.recordatorio_texto),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (negado) {
                    Parrafo(
                        stringResource(R.string.recordatorio_sin_permiso),
                        Modifier.padding(top = 10.dp).semantics { liveRegion = LiveRegionMode.Polite },
                        color = ColorAviso,
                    )
                    TextButton({
                        context.startActivity(
                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                        )
                    }) { Text(stringResource(R.string.medir_abrir_ajustes)) }
                }
            }
            if (actual.activo) {
                Tarjeta {
                    Titulo(stringResource(R.string.recordatorio_dias))
                    Dias(actual.dias) { dia ->
                        val dias = if (dia in actual.dias) actual.dias - dia else actual.dias + dia
                        viewModel.cambiar(actual.copy(dias = dias))
                    }
                    if (actual.dias.isEmpty()) {
                        Parrafo(
                            stringResource(R.string.recordatorio_sin_dias),
                            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                            color = ColorAviso,
                        )
                    }
                }
                FilaEnlace(stringResource(R.string.recordatorio_hora, hora), { eligiendoHora = true })
            }
        }
    }
    if (eligiendoHora) {
        ElegirHora(
            actual.hora,
            alCancelar = { eligiendoHora = false },
            alElegir = {
                eligiendoHora = false
                viewModel.cambiar(actual.copy(hora = it))
            },
        )
    }
}

@Composable
private fun Dias(elegidos: Set<DayOfWeek>, alTocar: (DayOfWeek) -> Unit) {
    FlowRow(
        Modifier.padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DayOfWeek.entries.forEach { dia ->
            val activo = dia in elegidos
            val leido = dia.getDisplayName(TextStyle.FULL, IDIOMA)
            Box(
                Modifier
                    .then(if (activo) Modifier.cristalBoton(CAPSULA) else Modifier.cristalPieza(CAPSULA))
                    .clip(CAPSULA)
                    .toggleable(activo, role = Role.Checkbox) { alTocar(dia) }
                    .semantics { contentDescription = leido }
                    .sizeIn(minWidth = 60.dp, minHeight = 48.dp)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    leido.take(3).replaceFirstChar { it.uppercase() },
                    Modifier.clearAndSetSemantics {},
                    color = if (activo) LocalCristal.current.sobreBoton else MaterialTheme.colorScheme.onSurface,
                    fontWeight = if (activo) FontWeight.SemiBold else null,
                )
            }
        }
    }
}

/** Se escribe con el teclado: el reloj circular es más difícil de usar con lector de pantalla. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ElegirHora(actual: LocalTime, alCancelar: () -> Unit, alElegir: (LocalTime) -> Unit) {
    val estado = rememberTimePickerState(actual.hour, actual.minute, DateFormat.is24HourFormat(LocalContext.current))
    AlertDialog(
        onDismissRequest = alCancelar,
        title = { Text(stringResource(R.string.recordatorio_elegir_hora)) },
        text = { TimeInput(estado) },
        confirmButton = {
            TextButton({ alElegir(LocalTime.of(estado.hour, estado.minute)) }) {
                Text(stringResource(R.string.guardar))
            }
        },
        dismissButton = { TextButton(alCancelar) { Text(stringResource(R.string.cancelar)) } },
    )
}

@Composable
private fun horaVisible(hora: LocalTime): String {
    val formato = if (DateFormat.is24HourFormat(LocalContext.current)) "HH:mm" else "h:mm a"
    return hora.format(DateTimeFormatter.ofPattern(formato, IDIOMA))
}

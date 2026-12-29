package com.step_gym.app.core.diseno

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.step_gym.app.R

/** Número grande que se escribe o se mueve con los botones + y −. */
@Composable
fun CampoNumero(
    etiqueta: String,
    texto: String,
    alEscribir: (String) -> Unit,
    alMover: (Int) -> Unit,
    teclado: KeyboardType,
    modifier: Modifier,
) {
    // Al tocar el número se selecciona todo, para reemplazarlo sin borrar.
    var campo by remember { mutableStateOf(TextFieldValue(texto)) }
    val visible = if (campo.text == texto) campo else TextFieldValue(texto, TextRange(texto.length))
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        BasicTextField(
            value = visible,
            onValueChange = {
                campo = it
                if (it.text != texto) alEscribir(it.text)
            },
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = etiqueta }
                .onFocusChanged {
                    if (it.isFocused) campo = TextFieldValue(texto, TextRange(0, texto.length))
                },
            singleLine = true,
            textStyle = MaterialTheme.typography.displayMedium.copy(
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(keyboardType = teclado, imeAction = ImeAction.Done),
        )
        Text(
            etiqueta,
            Modifier.clearAndSetSemantics {},
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BotonPaso("−", stringResource(R.string.entreno_bajar, etiqueta), Modifier.weight(1f)) { alMover(-1) }
            BotonPaso("+", stringResource(R.string.entreno_subir, etiqueta), Modifier.weight(1f)) { alMover(1) }
        }
    }
}

@Composable
internal fun BotonPaso(
    signo: String,
    leido: String,
    modifier: Modifier,
    activo: Boolean = true,
    alTocar: () -> Unit,
) {
    Button(
        onClick = alTocar,
        enabled = activo,
        modifier = modifier.heightIn(min = 48.dp).cristalPieza(CAPSULA).semantics { contentDescription = leido },
        shape = CAPSULA,
        contentPadding = ButtonDefaults.TextButtonContentPadding,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        elevation = null,
    ) {
        Text(signo, Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.titleLarge)
    }
}

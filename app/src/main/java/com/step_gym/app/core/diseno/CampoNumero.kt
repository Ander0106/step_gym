package com.step_gym.app.core.diseno

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.step_gym.app.R
import com.step_gym.app.core.diseno.CAPSULA
import com.step_gym.app.core.diseno.CampoNumero
import com.step_gym.app.core.diseno.letraGrande

/**
 * Número grande entre − y +. Con letra grande los botones van debajo.
 * [pista] se ve gris mientras está vacío. Sin [activo] no hay de dónde partir: solo se escribe.
 */
@Composable
internal fun CampoNumero(
    etiqueta: String,
    texto: String,
    alEscribir: (String) -> Unit,
    alMover: (Int) -> Unit,
    teclado: KeyboardType,
    pista: String,
    activo: Boolean,
) {
    val letra = MaterialTheme.typography.displayMedium
    val menos: @Composable (Modifier) -> Unit = {
        BotonPaso("−", stringResource(R.string.entreno_bajar, etiqueta), it, activo) { alMover(-1) }
    }
    val mas: @Composable (Modifier) -> Unit = {
        BotonPaso("+", stringResource(R.string.entreno_subir, etiqueta), it, activo) { alMover(1) }
    }
    val numero: @Composable (Modifier, TextStyle) -> Unit = { modifier, estilo ->
        Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
            Numero(etiqueta, texto, alEscribir, teclado, estilo, Modifier.fillMaxWidth(), pista)
            Text(etiqueta, Modifier.clearAndSetSemantics {}, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    if (letraGrande()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            numero(Modifier.fillMaxWidth(), letra)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                menos(Modifier.weight(1f))
                mas(Modifier.weight(1f))
            }
        }
    } else {
        Row(Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            menos(Modifier.size(56.dp))
            numero(Modifier.weight(1f), letra.copy(fontSize = 56.sp, lineHeight = 62.sp))
            mas(Modifier.size(56.dp))
        }
    }
}

/** Lo mismo en un renglón: nombre, −, número y +. Con letra grande el nombre va arriba. */
@Composable
fun FilaNumero(
    etiqueta: String,
    texto: String,
    alEscribir: (String) -> Unit,
    alMover: (Int) -> Unit,
    teclado: KeyboardType,
    modifier: Modifier = Modifier,
    detalle: String? = null,
) {
    val letraGrande = LocalDensity.current.fontScale > 1.3f
    val nombre: @Composable (Modifier) -> Unit = {
        val suave = MaterialTheme.colorScheme.onSurfaceVariant
        Column(it) {
            Text(
                etiqueta.replaceFirstChar(Char::uppercase),
                Modifier.clearAndSetSemantics {},
                style = MaterialTheme.typography.bodyMedium,
            )
            detalle?.let { Text(it, color = suave, style = MaterialTheme.typography.bodySmall) }
        }
    }
    Column(modifier) {
        if (letraGrande) nombre(Modifier.fillMaxWidth())
        Row(
            Modifier.fillMaxWidth().heightIn(min = 64.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (!letraGrande) nombre(Modifier.weight(1f))
            val boton = Modifier.widthIn(min = 48.dp)
            BotonPaso("−", stringResource(R.string.entreno_bajar, etiqueta), boton) { alMover(-1) }
            Numero(
                etiqueta,
                texto,
                alEscribir,
                teclado,
                MaterialTheme.typography.displaySmall,
                if (letraGrande) Modifier.weight(1f) else Modifier.width(94.dp),
            )
            BotonPaso("+", stringResource(R.string.entreno_subir, etiqueta), boton) { alMover(1) }
        }
    }
}

@Composable
private fun Numero(
    etiqueta: String,
    texto: String,
    alEscribir: (String) -> Unit,
    teclado: KeyboardType,
    letra: TextStyle,
    modifier: Modifier,
    pista: String? = null,
) {
    // Al tocar el número se selecciona todo, para reemplazarlo sin borrar.
    var campo by remember { mutableStateOf(TextFieldValue(texto)) }
    val visible = if (campo.text == texto) campo else TextFieldValue(texto, TextRange(texto.length))
    BasicTextField(
        value = visible,
        onValueChange = {
            campo = it
            if (it.text != texto) alEscribir(it.text)
        },
        modifier = modifier
            .semantics { contentDescription = etiqueta }
            .onFocusChanged {
                if (it.isFocused) campo = TextFieldValue(texto, TextRange(0, texto.length))
            },
        singleLine = true,
        textStyle = letra.copy(
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.SemiBold,
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(keyboardType = teclado, imeAction = ImeAction.Done),
        decorationBox = { escrito ->
            Box(contentAlignment = Alignment.Center, propagateMinConstraints = true) {
                if (texto.isEmpty() && pista != null) {
                    Text(
                        pista,
                        Modifier.clearAndSetSemantics {},
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold,
                        style = letra,
                    )
                }
                escrito()
            }
        },
    )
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
        modifier = modifier.heightIn(min = 48.dp).cristalPieza(CAPSULA).semantics { contentDescription = leido },
        enabled = activo,
        shape = CAPSULA,
        contentPadding = ButtonDefaults.TextButtonContentPadding,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContainerColor = Color.Transparent,
        ),
        elevation = null,
    ) {
        Text(signo, Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.titleLarge)
    }
}

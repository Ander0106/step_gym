package com.step_gym.app.core.privado

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.step_gym.app.R
import com.step_gym.app.core.diseno.BotonSecundario
import com.step_gym.app.core.diseno.Iconos
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Muestra una foto leída de la carpeta privada, sin copias ni caché fuera de la pantalla. */
@Composable
fun FotoPrivada(ruta: String, leida: String, modifier: Modifier = Modifier, lado: Int = 1_000) {
    val imagen by produceState<ImageBitmap?>(null, ruta, lado) {
        value = withContext(Dispatchers.IO) { leer(lado) { BitmapFactory.decodeFile(ruta, it) } }
    }
    Marco(imagen, leida, modifier)
}

@Composable
fun FotoPrivada(jpeg: ByteArray, leida: String, modifier: Modifier = Modifier) {
    val imagen by produceState<ImageBitmap?>(null, jpeg) {
        value = withContext(Dispatchers.Default) {
            leer(1_000) { BitmapFactory.decodeByteArray(jpeg, 0, jpeg.size, it) }
        }
    }
    Marco(imagen, leida, modifier)
}

@Composable
private fun Marco(imagen: ImageBitmap?, leida: String, modifier: Modifier) {
    Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant)) {
        imagen?.let { Image(it, leida, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
    }
}

/** Primero mide y después lee reducida, para no cargar la foto entera en una miniatura. */
private fun leer(lado: Int, decodificar: (BitmapFactory.Options) -> android.graphics.Bitmap?): ImageBitmap? {
    val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    decodificar(medidas)
    var reduccion = 1
    while (maxOf(medidas.outWidth, medidas.outHeight) / (reduccion * 2) >= lado) reduccion *= 2
    return decodificar(BitmapFactory.Options().apply { inSampleSize = reduccion })?.asImageBitmap()
}

@Composable
fun FotosBloqueadas(alVer: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(Iconos.Candado, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(stringResource(R.string.fotos_bloqueadas), textAlign = TextAlign.Center)
        BotonSecundario(stringResource(R.string.fotos_ver), alVer)
    }
}

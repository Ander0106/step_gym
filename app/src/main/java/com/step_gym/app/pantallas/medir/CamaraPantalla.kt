package com.step_gym.app.pantallas.medir

import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Size
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.step_gym.app.R
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.LocalOscuro
import com.step_gym.app.core.diseno.figura.Silueta
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asExecutor
import kotlinx.coroutines.delay

/**
 * Cámara propia: la foto queda en memoria y nunca pasa por la galería ni por otra app.
 * La silueta ayuda a pararse igual que la vez anterior.
 */
@Composable
fun CamaraPantalla(alTomar: (ByteArray) -> Unit, alCerrar: () -> Unit) {
    val context = LocalContext.current
    val dueno = LocalLifecycleOwner.current
    val vista = LocalView.current
    val tomar by rememberUpdatedState(alTomar)
    var frontal by rememberSaveable { mutableStateOf(false) }
    var conTemporizador by rememberSaveable { mutableStateOf(true) }
    var faltan by remember { mutableIntStateOf(0) }
    var ocupada by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    val camara = remember {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(CameraController.IMAGE_CAPTURE)
            imageCaptureResolutionSelector = ResolutionSelector.Builder()
                .setResolutionStrategy(
                    ResolutionStrategy(Size(1_600, 1_200), ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER),
                )
                .build()
        }
    }
    val fallar = {
        ocupada = false
        error = true
    }
    val alCapturar = object : ImageCapture.OnImageCapturedCallback() {
        override fun onCaptureSuccess(image: ImageProxy) {
            val jpeg = runCatching { image.use { it.aJpeg() } }.getOrNull()
            vista.post { if (jpeg == null) fallar() else tomar(jpeg) }
        }

        override fun onError(exception: ImageCaptureException) {
            vista.post { fallar() }
        }
    }
    val disparar = {
        ocupada = true
        error = false
        // Falla si la cámara todavía no arrancó o la está usando otra app.
        runCatching { camara.takePicture(Dispatchers.Default.asExecutor(), alCapturar) }.onFailure { fallar() }
        Unit
    }
    BackHandler(onBack = alCerrar)
    LaunchedEffect(frontal) {
        val lado = if (frontal) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
        camara.initializationFuture.addListener(
            {
                // Hay teléfonos y tabletas con una sola cámara, o con ninguna disponible.
                runCatching {
                    val otro = if (frontal) CameraSelector.DEFAULT_BACK_CAMERA else CameraSelector.DEFAULT_FRONT_CAMERA
                    listOf(lado, otro).firstOrNull(camara::hasCamera)?.let { camara.cameraSelector = it }
                }.onFailure { fallar() }
            },
            ContextCompat.getMainExecutor(context),
        )
    }
    DisposableEffect(dueno) {
        camara.bindToLifecycle(dueno)
        vista.keepScreenOn = true
        onDispose {
            camara.unbind()
            vista.keepScreenOn = false
        }
    }
    // Sobre la imagen de la cámara los íconos de arriba van siempre claros.
    val ventana = LocalActivity.current?.window
    val claro = !LocalOscuro.current
    DisposableEffect(ventana, claro) {
        val barras = ventana?.let { WindowCompat.getInsetsController(it, vista) }
        barras?.isAppearanceLightStatusBars = false
        onDispose { barras?.isAppearanceLightStatusBars = claro }
    }
    LaunchedEffect(faltan) {
        if (faltan > 0) {
            delay(1_000)
            faltan -= 1
            if (faltan == 0) disparar()
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView({ PreviewView(it).apply { controller = camara } }, Modifier.fillMaxSize())
        Silueta(Modifier.fillMaxSize().statusBarsPadding().padding(top = 56.dp, bottom = 190.dp))
        BotonCamara(
            Iconos.Cerrar,
            stringResource(R.string.camara_cerrar),
            Modifier.statusBarsPadding().padding(12.dp),
            alTocar = alCerrar,
        )
        if (faltan > 0) {
            Text(
                faltan.toString(),
                Modifier.align(Alignment.Center).semantics { liveRegion = LiveRegionMode.Assertive },
                color = Color.White,
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
            )
        }
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding().padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                stringResource(
                    when {
                        error -> R.string.camara_error
                        conTemporizador -> R.string.camara_ayuda_temporizador
                        else -> R.string.camara_ayuda
                    },
                ),
                Modifier.background(Color.Black.copy(alpha = 0.6f), MaterialTheme.shapes.medium).padding(10.dp),
                color = Color.White,
                textAlign = TextAlign.Center,
            )
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val temporizador = stringResource(
                    if (conTemporizador) R.string.camara_con_temporizador else R.string.camara_sin_temporizador,
                )
                BotonCamara(Iconos.Reloj, temporizador, activo = conTemporizador) {
                    conTemporizador = !conTemporizador
                    faltan = 0
                }
                BotonCamara(Iconos.Camara, stringResource(R.string.camara_tomar), activo = true, lado = 76) {
                    when {
                        ocupada -> Unit
                        // Tocar otra vez durante la cuenta la detiene.
                        faltan > 0 -> faltan = 0
                        conTemporizador -> faltan = SEGUNDOS
                        else -> disparar()
                    }
                }
                BotonCamara(Iconos.Girar, stringResource(R.string.camara_girar)) { frontal = !frontal }
            }
        }
    }
}

@Composable
private fun BotonCamara(
    icono: ImageVector,
    leido: String,
    modifier: Modifier = Modifier,
    activo: Boolean = false,
    lado: Int = 56,
    alTocar: () -> Unit,
) {
    val esquema = MaterialTheme.colorScheme
    IconButton(
        alTocar,
        modifier.size(lado.dp).background(if (activo) esquema.primaryContainer else Color.Black.copy(alpha = 0.6f), CircleShape),
    ) {
        Icon(icono, leido, tint = if (activo) esquema.onPrimaryContainer else Color.White)
    }
}

/** Recorta a lo que se veía, endereza y achica. Al volver a comprimir no quedan datos ocultos de la cámara. */
private fun ImageProxy.aJpeg(): ByteArray {
    val visible = cropRect
    val escala = minOf(1f, LADO_MAXIMO / maxOf(visible.width(), visible.height()))
    val cambio = Matrix().apply {
        postRotate(imageInfo.rotationDegrees.toFloat())
        postScale(escala, escala)
    }
    val foto = Bitmap.createBitmap(
        toBitmap(), visible.left, visible.top, visible.width(), visible.height(), cambio, true,
    )
    return ByteArrayOutputStream().also { foto.compress(Bitmap.CompressFormat.JPEG, CALIDAD, it) }.toByteArray()
}

private const val SEGUNDOS = 10
private const val LADO_MAXIMO = 1_600f
private const val CALIDAD = 88

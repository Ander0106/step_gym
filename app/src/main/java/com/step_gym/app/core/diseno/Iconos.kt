package com.step_gym.app.core.diseno

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/** Íconos de línea del diseño. Se tiñen con `Icon`. */
object Iconos {
    val Volver = icono("volver", "M19 12H5M11 6l-6 6 6 6", espejo = true)
    val Check = icono("check", "M5 13l4 4L19 7")
    val Empezar = icono("empezar", "M7 4.5v15l12-7.5z")
    val Subio = icono("subio", "M4 17l6-6 4 4 7-8M15 7h6v6")
    val Racha = icono("racha", "M12 3c1 4 5 5.5 5 10a5 5 0 0 1-10 0c0-2 1-3 2-4 0 2 1 3 2 3 1-2 0-5 1-9z")
    val Siguiente = icono("siguiente", "M9 6l6 6-6 6", espejo = true)

    private fun icono(nombre: String, camino: String, espejo: Boolean = false): ImageVector =
        ImageVector.Builder(nombre, 24.dp, 24.dp, 24f, 24f, autoMirror = espejo)
            .addPath(
                pathData = PathParser().parsePathString(camino).toNodes(),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
}

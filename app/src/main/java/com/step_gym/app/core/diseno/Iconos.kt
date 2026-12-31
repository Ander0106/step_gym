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
    val Anterior = icono("anterior", "M15 6l-6 6 6 6", espejo = true)
    val Siguiente = icono("siguiente", "M9 6l6 6-6 6", espejo = true)

    val Abajo = icono("abajo", "M6 9l6 6 6-6")
    val Arriba = icono("arriba", "M6 15l6-6 6 6")

    val Barra = icono("barra", "M2 12h20M6 7v10M18 7v10M3.500 9.500v5M20.500 9.500v5")
    val Mancuerna = icono("mancuerna", "M8 12h8M8 7v10M16 7v10M4.500 9.500v5M19.500 9.500v5")
    val Polea = icono("polea", "M5 21V4h11M16 4v9M12.500 13h7v4h-7z")
    val Maquina = icono("maquina", "M6 21V4h12v17M9 8h6M9 11.500h6M9 15h6")
    val SinEquipo = icono("sinEquipo", "M4 18h17M5 15l6-4 8-2M19 9v7M7 7h.01")

    val Casa = icono("casa", "M4 11l8-7 8 7v9h-5v-6H9v6H4z")
    val Barras = icono("barras", "M5 20v-6M12 20V4M19 20v-10")
    val Controles = icono("controles", "M4 7h9M17 7h3M15 5v4M4 17h3M11 17h9M9 15v4")
    val Camara = icono("camara", "M4 8h4l1.5-3h5L16 8h4v11H4zM12 16.500a3.500 3.500 0 1 0 0-7 3.500 3.500 0 0 0 0 7z")
    val Girar = icono("girar", "M20 11a8 8 0 0 0-14.500-4L4 9M4 4v5h5M4 13a8 8 0 0 0 14.500 4L20 15M20 20v-5h-5")
    val Reloj = icono("reloj", "M12 21a8 8 0 1 0 0-16 8 8 0 0 0 0 16zM12 9v4l2.500 2M9 2h6")
    val Candado = icono("candado", "M6 11h12v9H6zM8.500 11V8a3.500 3.500 0 0 1 7 0v3")
    val Mas = icono("mas", "M12 5v14M5 12h14")
    val Opciones = icono("opciones", "M5 12h.01M12 12h.01M19 12h.01")
    val Lapiz = icono("lapiz", "M4 20l1-4L16 5l3 3L8 19z")
    val Menos = icono("menos", "M5 12h14")
    val Cerrar = icono("cerrar", "M6 6l12 12M18 6L6 18")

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

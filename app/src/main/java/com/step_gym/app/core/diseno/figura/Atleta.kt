package com.step_gym.app.core.diseno.figura

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import com.step_gym.app.core.diseno.Ropa
import com.step_gym.dominio.modelo.Musculo
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/** [claro] es el de zapatillas y pesas: contrasta con el fondo en los dos modos. */
internal class Colores(val piel: Color, val cabello: Color, val ropa: Ropa, val claro: Color, val maquina: Color) {
    val articulacion = lerp(piel, Color.Black, 0.18f)

    /** Brazo o pierna del otro lado: apenas más oscuro, para que no parezca una sombra. */
    fun alFondo() = Colores(
        oscurecido(piel), cabello, Ropa(oscurecido(ropa.camiseta), oscurecido(ropa.short)), claro, maquina,
    )

    private fun oscurecido(color: Color) = lerp(color, Color.Black, 0.16f)
}

internal val ACTIVO = Color(0xFFF26B1D)
/** Centro del lienzo: ahí se para quien se ve de frente. */
private const val EJE = 150f
private val HUECO = Color(0xFF20252C)
private val CADERA = Color(0xFF8F9AA8)

private val TORSO_LADO = trazo("M-10 7L-9 -14L-13 -44Q-13 -53 -4 -53H6Q14 -52 14 -43L9 -14L10 7Z")
private val TORSO_FRENTE = trazo("M-12 6L-11 -16L-18 -42Q-18 -52 -8 -53H8Q18 -52 18 -42L11 -16L12 6Z")
private val ZAPATILLA = trazo("M-8 -4H4L17 3Q19 8 16 8H-8Z")
private val CARA = trazo("M-9 -8Q-9 -14 0 -14Q10 -14 10 -5L13 0L10 2V6Q9 12 2 12H-3Q-9 10 -9 3Z")
private val PELO_LADO = trazo("M-12 3Q-13 -17 1 -17Q11 -17 11 -8H1L-3 -3V3Z")
private val PELO_FRENTE = trazo("M-12 -3Q-13 -17 0 -17Q13 -17 12 -3L9 -8H-9Z")
private val PELO_ESPALDA = trazo("M-12 -1Q-13 -17 0 -17Q13 -17 12 -1Q8 5 0 5Q-8 5 -12 -1Z")

private val MUSCULO_LADO = mapOf(
    Musculo.PECHO to trazo("M1 -48H8Q13 -46 12.5 -40L11 -30H1Z"),
    Musculo.ESPALDA to trazo("M-2 -48H-8Q-11 -46 -10.5 -40L-7 -18H-2Z"),
    Musculo.ABDOMEN to trazo("M0 -30H10.5L8 -14V-4H0Z"),
    Musculo.GLUTEOS to trazo("M-1 -7H-8Q-14 -4 -13 4Q-11 11 -1 9Z"),
)
private val MUSCULO_FRENTE = mapOf(
    Musculo.PECHO to trazo("M-15 -47H15L13 -31H-13Z"),
    Musculo.ESPALDA to trazo("M-15 -47H15L9 -20H-9Z"),
    Musculo.ABDOMEN to trazo("M-10 -28H10L8 -5H-8Z"),
    Musculo.GLUTEOS to trazo("M-10 -5H-15Q-19 1 -16 9H-9ZM10 -5H15Q19 1 16 9H9Z"),
)

/** Sin [detalle], para las miniaturas, no se dibujan los pernos ni la cara: ahí solo ensucian. */
internal fun DrawScope.atleta(dibujo: Dibujo, t: Float, c: Colores, musculo: Musculo?, detalle: Boolean) {
    val cuerpo = dibujo.cuerpo(t)
    val lado = dibujo.vista == Vista.LADO
    val fondo = if (lado) c.alFondo() else c
    val musculoFondo = if (lado) null else musculo

    fun brazos() {
        if (dibujo.accesorio == Barra) cuerpo.otroBrazo?.let { barra(it.fin, cuerpo.brazo.fin, c.claro) }
        cuerpo.otroBrazo?.let {
            if (!lado) enLaMano(dibujo.accesorio, it.fin, -cuerpo.giro, c)
            brazo(it, fondo, musculoFondo, detalle)
        }
        enLaMano(dibujo.accesorio, cuerpo.brazo.fin, cuerpo.giro, c)
        brazo(cuerpo.brazo, c, musculo, detalle)
    }

    detrasDelCuerpo(dibujo.accesorio, cuerpo, c)
    enLaPierna(dibujo.accesorio, cuerpo.pierna, c)
    if (lado) cuerpo.otroBrazo?.let { brazo(it, fondo, null, detalle) }
    if (dibujo.vista == Vista.ESPALDA) brazos()
    cuerpo.otraPierna?.let {
        if (!lado) enLaPierna(dibujo.accesorio, it, c)
        pierna(it, fondo, musculoFondo, lado, detalle)
    }
    pierna(cuerpo.pierna, c, musculo, lado, detalle)
    torso(cuerpo, c, musculo, lado, detalle)
    cabeza(cuerpo, c, dibujo.vista, detalle)
    when (dibujo.vista) {
        Vista.LADO -> {
            enLaMano(dibujo.accesorio, cuerpo.brazo.fin, cuerpo.giro, c, cuerpo.otroBrazo?.fin)
            brazo(cuerpo.brazo, c, musculo, detalle)
        }
        Vista.FRENTE -> brazos()
        Vista.ESPALDA -> Unit
    }
}

private fun DrawScope.pierna(p: Tramo, c: Colores, musculo: Musculo?, lado: Boolean, detalle: Boolean) {
    val muslo = musculo == Musculo.CUADRICEPS || musculo == Musculo.FEMORALES || musculo == Musculo.ADUCTORES
    hueso(p.medio, p.fin, 13f, 8f, if (musculo == Musculo.PANTORRILLAS) ACTIVO else c.piel)
    hueso(p.inicio, p.medio, 17f, 12f, if (muslo) ACTIVO else c.piel)
    if (!muslo) {
        en(p.inicio, angulo(p.inicio, p.medio)) {
            caja(-4f, -9.5f, (p.medio - p.inicio).getDistance() * 0.5f + 4f, 19f, 4f, c.ropa.short)
        }
    }
    en(p.fin, p.pie) {
        if (lado) {
            drawPath(ZAPATILLA, c.claro)
            if (detalle) caja(-8f, 5.5f, 26f, 2.5f, 1f, c.ropa.camiseta)
        } else {
            caja(-7f, -4f, 14f, 12f, 4f, c.claro)
            if (detalle) caja(-7f, 5.5f, 14f, 2.5f, 1f, c.ropa.camiseta)
        }
    }
    perno(p.medio, 6f, c.articulacion, detalle)
}

private fun DrawScope.brazo(b: Tramo, c: Colores, musculo: Musculo?, detalle: Boolean) {
    val activo = musculo == Musculo.BICEPS || musculo == Musculo.TRICEPS
    hueso(b.medio, b.fin, 10f, 7f, c.piel)
    hueso(b.inicio, b.medio, 12f, 9f, if (activo) ACTIVO else c.piel)
    perno(b.medio, 4.5f, c.articulacion, detalle)
    perno(b.inicio, 9f, if (musculo == Musculo.HOMBROS) ACTIVO else c.ropa.camiseta, detalle)
    drawCircle(c.piel, 5f, b.fin)
}

private fun DrawScope.torso(cuerpo: Cuerpo, c: Colores, musculo: Musculo?, lado: Boolean, detalle: Boolean) {
    en(cuerpo.cadera, cuerpo.torso) {
        drawPath(if (lado) TORSO_LADO else TORSO_FRENTE, c.ropa.camiseta)
        if (lado) caja(-10.5f, -3f, 21f, 11f, 3f, c.ropa.short) else caja(-13f, -3f, 26f, 12f, 3f, c.ropa.short)
        (if (lado) MUSCULO_LADO else MUSCULO_FRENTE)[musculo]?.let {
            drawPath(it, ACTIVO)
            // El borde lo separa de la camiseta cuando las dos son de tono cálido.
            drawPath(it, Color.White, style = Stroke(1.5f, join = StrokeJoin.Round))
        }
    }
    if (lado && detalle) perno(cuerpo.cadera, 5f, CADERA, true)
}

private fun DrawScope.cabeza(cuerpo: Cuerpo, c: Colores, vista: Vista, detalle: Boolean) {
    val giro = cuerpo.cabeza * PI.toFloat() / 180f
    en(cuerpo.hombros + Offset(sin(giro), -cos(giro)) * 20f, cuerpo.cabeza) {
        caja(-5f, 7f, 9f, 9f, 2f, c.articulacion)
        when (vista) {
            Vista.LADO -> {
                drawPath(CARA, c.piel)
                drawPath(PELO_LADO, c.cabello)
                caja(-12f, -9f, 23f, 3.5f, 1f, c.ropa.camiseta)
                if (detalle) caja(5f, -3f, 3f, 4f, 1f, HUECO)
            }
            Vista.FRENTE -> {
                caja(-11f, -14f, 22f, 26f, 9f, c.piel)
                drawPath(PELO_FRENTE, c.cabello)
                caja(-12f, -9f, 24f, 3.5f, 1f, c.ropa.camiseta)
                if (detalle) {
                    caja(-6f, -3f, 3f, 4f, 1f, HUECO)
                    caja(3f, -3f, 3f, 4f, 1f, HUECO)
                    caja(-3f, 5f, 6f, 2f, 1f, HUECO)
                }
            }
            Vista.ESPALDA -> {
                // Orejas y nuca: con pelo oscuro, sin ellas la cabeza se pierde en el fondo.
                caja(-14f, -4f, 28f, 7f, 3f, c.piel)
                caja(-11f, -14f, 22f, 26f, 9f, c.piel)
                drawPath(PELO_ESPALDA, c.cabello)
                caja(-12f, -9f, 24f, 3.5f, 1f, c.ropa.camiseta)
            }
        }
    }
}

private fun DrawScope.enLaMano(accesorio: Accesorio?, mano: Offset, giro: Float, c: Colores, otraMano: Offset? = null) {
    when (accesorio) {
        Mancuerna -> en(mano, giro) {
            caja(-13f, -2.5f, 26f, 5f, 1f, c.claro)
            caja(-19f, -9f, 8f, 18f, 2f, c.claro)
            caja(11f, -9f, 8f, 18f, 2f, c.claro)
        }
        Agarre -> drawCircle(c.claro, 8f, mano)
        BarraDeLado -> {
            discos(mano, 16f, c)
        }
        is Poleas -> {
            val x = if (mano.x > EJE) accesorio.x.toFloat() else 2 * EJE - accesorio.x
            drawLine(c.claro, Offset(x, accesorio.y.toFloat()), mano, 2.5f)
            drawCircle(c.claro, 7f, mano)
        }
        is Cable -> if (otraMano != null) cable(accesorio, mano, otraMano, c)
        Barra, DiscosEnHombros, is Palanca, is RespaldoMovil, Plataforma, PlataformaConDiscos, is Rodillo, is Almohadillas, is CableTobillo, null -> Unit
    }
}

private fun DrawScope.barra(izquierda: Offset, derecha: Offset, color: Color) {
    val centro = (izquierda + derecha) / 2f
    en(centro, 0f) {
        caja(-58f, -2f, 116f, 4f, 2f, color)
        listOf(-1f, 1f).forEach { lado ->
            caja(lado * 44f - 3f, -16f, 6f, 32f, 2f, color)
            caja(lado * 52f - 2.5f, -11f, 5f, 22f, 2f, color)
        }
    }
}

private fun DrawScope.detrasDelCuerpo(accesorio: Accesorio?, cuerpo: Cuerpo, c: Colores) {
    when (accesorio) {
        DiscosEnHombros -> discos(cuerpo.brazo.fin, 20f, c)
        is Palanca -> {
            val eje = Offset(accesorio.x.toFloat(), accesorio.y.toFloat())
            val apoyo = cuerpo.hombros + Offset(-6f, -9f)
            drawLine(c.maquina, apoyo, eje, 7f, StrokeCap.Round)
            drawLine(c.claro, apoyo, apoyo + (eje - apoyo) * 0.3f, 9f, StrokeCap.Round)
            discos(apoyo + (eje - apoyo) * 0.72f, 16f, c)
        }
        is RespaldoMovil -> {
            val giro = cuerpo.torso * PI.toFloat() / 180f
            fun punto(x: Float, y: Float) =
                cuerpo.cadera + Offset(x * cos(giro) - y * sin(giro), x * sin(giro) + y * cos(giro))
            val abajo = punto(-18f, -4f)
            drawLine(c.maquina, abajo, Offset(accesorio.x.toFloat(), accesorio.y.toFloat()), 7f, StrokeCap.Round)
            drawLine(c.maquina, abajo, punto(-40f, -12f), 7f, StrokeCap.Round)
            drawLine(c.claro, abajo, punto(-18f, -52f), 8f, StrokeCap.Round)
            drawLine(c.claro, punto(-18f, -56f), punto(8f, -56f), 8f, StrokeCap.Round)
            discos(punto(-40f, -12f), 16f, c)
        }
        else -> Unit
    }
}

private fun DrawScope.discos(centro: Offset, radio: Float, c: Colores) {
    drawCircle(c.claro, radio, centro)
    drawCircle(c.maquina, radio * 0.7f, centro, style = Stroke(2f))
}

private fun DrawScope.cable(cable: Cable, mano: Offset, otra: Offset, c: Colores) {
    val polea = Offset(cable.x.toFloat(), cable.y.toFloat())
    val medio = (mano + otra) / 2f
    if (cable.agarre == AgarrePolea.BARRA) {
        val sobra = (mano - otra) / (mano - otra).getDistance() * 9f
        drawLine(c.claro, polea, medio, 2.5f)
        drawLine(c.claro, otra - sobra, mano + sobra, 5f, StrokeCap.Round)
        drawCircle(c.alFondo().piel, 5f, otra)
        return
    }
    // El triángulo y la soga cuelgan del cable y se abren hacia las dos manos.
    val gancho = medio + (polea - medio) / (polea - medio).getDistance() * 20f
    val sobra = if (cable.agarre == AgarrePolea.SOGA) 10f else 5f
    val puntas = listOf(otra, mano).map { it + (it - gancho) / (it - gancho).getDistance() * sobra }
    drawLine(c.claro, polea, gancho, 2.5f)
    drawCircle(c.claro, 3.5f, gancho)
    puntas.forEach {
        drawLine(c.claro, gancho, it, 4f, StrokeCap.Round)
        if (cable.agarre == AgarrePolea.SOGA) drawCircle(c.claro, 4.5f, it)
    }
    if (cable.agarre == AgarrePolea.TRIANGULO) drawLine(c.claro, puntas[0], puntas[1], 4f, StrokeCap.Round)
    // La otra mano se cierra sobre el agarre.
    drawCircle(c.alFondo().piel, 5f, otra)
}

private fun DrawScope.enLaPierna(accesorio: Accesorio?, p: Tramo, c: Colores) {
    when (accesorio) {
        Plataforma -> en(p.fin, p.pie) { caja(-20f, 8f, 50f, 8f, 4f, c.claro) }
        PlataformaConDiscos -> en(p.fin, p.pie) {
            caja(-20f, 8f, 50f, 8f, 4f, c.claro)
            caja(2f, 14f, 6f, 16f, 2f, c.maquina)
            discos(Offset(5f, 32f), 14f, c)
        }
        is CableTobillo -> {
            drawLine(c.claro, Offset(accesorio.x.toFloat(), accesorio.y.toFloat()), p.fin, 2.5f)
            drawCircle(c.claro, 7f, p.fin)
        }
        is Almohadillas -> {
            val afuera = if (p.medio.x > EJE) 1 else -1
            en(p.medio + Offset(11f * afuera * accesorio.lado, 0f), 0f) { caja(-3.5f, -13f, 7f, 26f, 3f, c.claro) }
        }
        is Rodillo -> {
            val u = (p.fin - p.medio) / PANTORRILLA
            drawCircle(c.claro, 8f, p.medio + u * 28f + Offset(u.y, -u.x) * (13f * accesorio.lado))
        }
        else -> Unit
    }
}

/** Más ancho en el medio y fino en la punta, como un músculo. */
private fun DrawScope.hueso(a: Offset, b: Offset, ancho1: Float, ancho2: Float, color: Color) {
    val largo = (b - a).getDistance()
    val r1 = ancho1 / 2
    val r2 = ancho2 / 2
    en(a, angulo(a, b)) {
        val forma = Path().apply {
            moveTo(0f, -r1)
            quadraticTo(largo * 0.35f, -r1 - 2.5f, largo, -r2)
            lineTo(largo, r2)
            quadraticTo(largo * 0.35f, r1 + 2.5f, 0f, r1)
            close()
        }
        drawPath(forma, color)
        drawCircle(color, r1, Offset.Zero)
        drawCircle(color, r2, Offset(largo, 0f))
    }
}

private fun DrawScope.perno(centro: Offset, radio: Float, color: Color, detalle: Boolean) {
    drawCircle(color, radio, centro)
    if (detalle) drawCircle(HUECO, minOf(radio * 0.42f, 3f), centro)
}

private fun DrawScope.caja(x: Float, y: Float, ancho: Float, alto: Float, radio: Float, color: Color) =
    drawRoundRect(color, Offset(x, y), Size(ancho, alto), CornerRadius(radio))

private inline fun DrawScope.en(punto: Offset, giro: Float, dibujar: DrawScope.() -> Unit) = withTransform({
    translate(punto.x, punto.y)
    rotate(giro, Offset.Zero)
}) { dibujar() }

private fun angulo(a: Offset, b: Offset) = atan2(b.y - a.y, b.x - a.x) * 180f / PI.toFloat()

internal fun trazo(datos: String) = PathParser().parsePathString(datos).toPath()

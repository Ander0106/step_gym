package com.step_gym.app.core.diseno.figura

import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

internal const val MUSLO = 34f
internal const val PANTORRILLA = 34f
internal const val BRAZO = 26f
internal const val ANTEBRAZO = 24f
internal const val LARGO_TORSO = 46f

/**
 * Brazo o pierna. Los ángulos van en grados: 0 cuelga hacia abajo, 90 apunta a la derecha y 180 hacia arriba.
 * [pie] es el giro de la zapatilla: 0 es apoyada en el suelo.
 */
internal sealed interface Miembro { val pie: Int }

/** Cada hueso con su ángulo. Para lo que gira: curl, patadas, elevaciones. */
internal class Angulos(val primero: Int, val segundo: Int, override val pie: Int = -segundo) : Miembro

/** La mano o el tobillo va a ese punto y el codo o la rodilla se acomoda. [lado] 1 dobla una pierna parada hacia adelante. */
internal class Hasta(val x: Int, val y: Int, val lado: Int, override val pie: Int = 0) : Miembro

/** Codo y mano, o rodilla y tobillo, ya puestos. Solo para lo que se acerca o se aleja de quien mira. */
internal class Puntos(val x1: Int, val y1: Int, val x2: Int, val y2: Int) : Miembro {
    override val pie = 0
}

/** [torso] y [cabeza] en grados: 0 derecho, 90 boca abajo, -90 boca arriba. [giro] es el de la mancuerna. */
internal class Pose(
    val x: Int,
    val y: Int,
    val torso: Int,
    val pierna: Miembro,
    val brazo: Miembro,
    val otraPierna: Miembro? = null,
    val otroBrazo: Miembro? = null,
    val cabeza: Int = torso * 9 / 10,
    val giro: Int = 0,
)

internal enum class Vista { LADO, FRENTE, ESPALDA }

internal sealed interface Accesorio
internal object Mancuerna : Accesorio
internal object Agarre : Accesorio

/** Barra con discos, tomada con las dos manos. Se dibuja de frente: de lado una mano tapa a la otra. */
internal object Barra : Accesorio

/** La misma barra vista de costado: solo se ve el disco. */
internal object BarraDeLado : Accesorio

/** Discos a la altura de los hombros, por detrás del cuerpo: no tapan la cara. */
internal object DiscosEnHombros : Accesorio
internal object Plataforma : Accesorio

/** Brazo con discos que descansa en los hombros y gira en ([x], [y]), delante de la persona. */
internal class Palanca(val x: Int, val y: Int) : Accesorio

/** Respaldo con hombreras y discos que baja con la espalda y gira en ([x], [y]), detrás de la persona. */
internal class RespaldoMovil(val x: Int, val y: Int) : Accesorio
internal object PlataformaConDiscos : Accesorio

/** Un cable por mano, desde las dos columnas. [x] e [y] son de la polea derecha; la otra es su espejo. */
internal class Poleas(val x: Int, val y: Int) : Accesorio

/** Agarre unido a la polea, que está en ([x], [y]). */
internal class Cable(val x: Int, val y: Int, val agarre: AgarrePolea = AgarrePolea.BARRA) : Accesorio

/** Todos se toman con las dos manos: el dibujo tiene que llevar el otro brazo. */
internal enum class AgarrePolea { BARRA, TRIANGULO, SOGA }

/** Cable de una polea, que está en ([x], [y]), enganchado al tobillo. */
internal class CableTobillo(val x: Int, val y: Int) : Accesorio

/** Rodillo de la máquina: [lado] 1 delante del tobillo, -1 detrás. */
internal class Rodillo(val lado: Int) : Accesorio

/** Apoyos de la máquina en las rodillas, de frente: [lado] 1 por fuera, -1 por dentro. */
internal class Almohadillas(val lado: Int) : Accesorio

/** [bajaPrimero]: el ejercicio empieza por la parte lenta, como la sentadilla. */
internal class Dibujo(
    val equipo: String,
    val poses: List<Pose>,
    val accesorio: Accesorio? = null,
    val principal: Int = 0,
    val bajaPrimero: Boolean = false,
    val vista: Vista = Vista.LADO,
)

internal class Tramo(val inicio: Offset, val medio: Offset, val fin: Offset, val pie: Float)

/** Dónde quedó cada parte, lista para dibujar. */
internal class Cuerpo(
    val cadera: Offset,
    val hombros: Offset,
    val torso: Float,
    val cabeza: Float,
    val giro: Float,
    val pierna: Tramo,
    val brazo: Tramo,
    val otraPierna: Tramo?,
    val otroBrazo: Tramo?,
)

/** Cuerpo en el punto [t] del recorrido, de 0 (inicio) a 1 (final). Los huesos no cambian de largo. */
internal fun Dibujo.cuerpo(t: Float): Cuerpo {
    val a = poses.first()
    val b = poses.last()
    val cadera = Offset(mezcla(a.x, b.x, t), mezcla(a.y, b.y, t))
    val torso = mezcla(a.torso, b.torso, t)
    val hombros = cadera - hacia(torso, LARGO_TORSO).let { Offset(-it.x, it.y) }
    val frente = vista != Vista.LADO

    // De frente hay dos hombros y dos caderas; de lado, uno tapa al otro.
    fun separado(centro: Offset, distancia: Float) =
        if (frente) centro + Offset(cos(rad(torso)), sin(rad(torso))) * distancia else centro

    fun pierna(m1: Miembro, m2: Miembro, d: Float) = tramo(separado(cadera, d), m1, m2, t, MUSLO, PANTORRILLA)
    fun brazo(m1: Miembro, m2: Miembro, d: Float) = tramo(separado(hombros, d), m1, m2, t, BRAZO, ANTEBRAZO)
    fun espejo(tramo: Tramo): Tramo {
        fun p(o: Offset) = Offset(2 * cadera.x - o.x, o.y)
        return Tramo(p(tramo.inicio), p(tramo.medio), p(tramo.fin), tramo.pie)
    }

    val pierna = pierna(a.pierna, b.pierna, 8f)
    val brazo = brazo(a.brazo, b.brazo, 14f)
    return Cuerpo(
        cadera, hombros, torso, mezcla(a.cabeza, b.cabeza, t), mezcla(a.giro, b.giro, t), pierna, brazo,
        otraPierna = when {
            a.otraPierna != null && b.otraPierna != null -> pierna(a.otraPierna, b.otraPierna, -8f)
            else -> if (frente) espejo(pierna) else null
        },
        otroBrazo = when {
            a.otroBrazo != null && b.otroBrazo != null -> brazo(a.otroBrazo, b.otroBrazo, -14f)
            else -> if (frente) espejo(brazo) else null
        },
    )
}

private fun tramo(inicio: Offset, a: Miembro, b: Miembro, t: Float, largo1: Float, largo2: Float): Tramo {
    val pie = mezcla(a.pie, b.pie, t)
    return when {
        a is Angulos && b is Angulos -> {
            val medio = inicio + hacia(mezcla(a.primero, b.primero, t), largo1)
            Tramo(inicio, medio, medio + hacia(mezcla(a.segundo, b.segundo, t), largo2), pie)
        }
        a is Hasta && b is Hasta && a.lado == b.lado -> {
            val fin = Offset(mezcla(a.x, b.x, t), mezcla(a.y, b.y, t))
            Tramo(inicio, articulacion(inicio, fin, largo1, largo2, a.lado), fin, pie)
        }
        a is Puntos && b is Puntos -> Tramo(
            inicio,
            Offset(mezcla(a.x1, b.x1, t), mezcla(a.y1, b.y1, t)),
            Offset(mezcla(a.x2, b.x2, t), mezcla(a.y2, b.y2, t)),
            pie,
        )
        else -> error("Las dos poses tienen que definir el brazo o la pierna de la misma forma")
    }
}

/** Codo o rodilla entre dos puntos, sin estirar ninguno de los dos huesos. */
private fun articulacion(a: Offset, b: Offset, largo1: Float, largo2: Float, lado: Int): Offset {
    val d = (b - a).getDistance()
    val u = (b - a) / d
    val k = (largo1 * largo1 - largo2 * largo2 + d * d) / (2 * d)
    val alto = sqrt((largo1 * largo1 - k * k).coerceAtLeast(0f)) * lado
    return a + u * k + Offset(u.y, -u.x) * alto
}

private fun hacia(grados: Float, largo: Float) = Offset(sin(rad(grados)), cos(rad(grados))) * largo
private fun rad(grados: Float) = grados * PI.toFloat() / 180f
private fun mezcla(a: Int, b: Int, t: Float) = a + (b - a) * t

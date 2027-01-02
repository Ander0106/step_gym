package com.step_gym.app.pantallas.elegir

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.step_gym.app.R
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.dominio.modelo.Equipo
import com.step_gym.dominio.modelo.Grupo
import com.step_gym.dominio.modelo.Musculo
import com.step_gym.dominio.modelo.Zona
import com.step_gym.dominio.modelo.grupo

val Zona.nombre: Int
    get() = when (this) {
        Zona.PECHO -> R.string.zona_pecho
        Zona.ESPALDA -> R.string.zona_espalda
        Zona.HOMBROS -> R.string.zona_hombros
        Zona.BRAZOS -> R.string.zona_brazos
        Zona.PIERNAS -> R.string.zona_piernas
        Zona.ABDOMEN -> R.string.zona_abdomen
    }

val Musculo.titulo: Int
    get() = when (this) {
        Musculo.CUADRICEPS -> R.string.grupo_cuadriceps
        Musculo.GLUTEOS -> R.string.grupo_gluteos
        Musculo.ADUCTORES -> R.string.grupo_aductores
        Musculo.FEMORALES -> R.string.grupo_femorales
        Musculo.PANTORRILLAS -> R.string.grupo_pantorrillas
        else -> grupo.nombre
    }

/** Dónde queda, para los nombres que un principiante no suele conocer. */
val Musculo.ubicacion: Int?
    get() = when (this) {
        Musculo.CUADRICEPS -> R.string.grupo_cuadriceps_donde
        Musculo.FEMORALES -> R.string.grupo_femorales_donde
        Musculo.ADUCTORES -> R.string.grupo_aductores_donde
        else -> null
    }

val Grupo.nombre: Int
    get() = when (this) {
        Grupo.PECHO -> R.string.zona_pecho
        Grupo.ESPALDA -> R.string.zona_espalda
        Grupo.HOMBROS -> R.string.zona_hombros
        Grupo.BICEPS -> R.string.grupo_biceps
        Grupo.TRICEPS -> R.string.grupo_triceps
        Grupo.PIERNAS -> R.string.zona_piernas
        Grupo.ABDOMEN -> R.string.zona_abdomen
    }

val Equipo.nombre: Int
    get() = when (this) {
        Equipo.BARRA -> R.string.equipo_barra
        Equipo.MANCUERNAS -> R.string.equipo_mancuernas
        Equipo.POLEA -> R.string.equipo_poleas
        Equipo.MAQUINA -> R.string.equipo_maquinas
        Equipo.NINGUNO -> R.string.equipo_ninguno
    }

val Equipo.icono: ImageVector
    get() = when (this) {
        Equipo.BARRA -> Iconos.Barra
        Equipo.MANCUERNAS -> Iconos.Mancuerna
        Equipo.POLEA -> Iconos.Polea
        Equipo.MAQUINA -> Iconos.Maquina
        Equipo.NINGUNO -> Iconos.SinEquipo
    }

/** "Espalda, bíceps y pecho". */
@Composable
fun nombresDe(grupos: List<Grupo>): String = enLista(grupos.map { stringResource(it.nombre).lowercase() })

/** Junta con comas y una "y", y pone en mayúscula el comienzo. */
@Composable
fun enLista(textos: List<String>): String {
    val nombres = textos.mapIndexed { i, texto -> if (i == 0) texto.replaceFirstChar(Char::uppercase) else texto }
    if (nombres.size < 2) return nombres.joinToString()
    return stringResource(R.string.lista_y, nombres.dropLast(1).joinToString(), nombres.last())
}

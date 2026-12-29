package com.step_gym.app.pantallas.elegir

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.step_gym.app.R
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
        Musculo.FEMORALES -> R.string.grupo_femorales
        Musculo.PANTORRILLAS -> R.string.grupo_pantorrillas
        else -> grupo.nombre
    }

/** Dónde queda, para los nombres que un principiante no suele conocer. */
val Musculo.ubicacion: Int?
    get() = when (this) {
        Musculo.CUADRICEPS -> R.string.grupo_cuadriceps_donde
        Musculo.FEMORALES -> R.string.grupo_femorales_donde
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

/** "Espalda, bíceps y pecho". */
@Composable
fun nombresDe(grupos: List<Grupo>): String {
    val nombres = grupos.mapIndexed { i, grupo ->
        stringResource(grupo.nombre).let { if (i == 0) it else it.lowercase() }
    }
    if (nombres.size < 2) return nombres.joinToString()
    return stringResource(R.string.lista_y, nombres.dropLast(1).joinToString(), nombres.last())
}

package com.step_gym.dominio.modelo

import java.time.LocalDate

/** Lo que la persona registró de su cuerpo un día. [foto] es la ruta del archivo privado. */
data class MedicionCorporal(val fecha: LocalDate, val peso: Peso?, val foto: String?)

/** Una serie terminada, para ver el avance de un ejercicio. */
data class Marca(val ejercicioId: String, val fecha: LocalDate, val peso: Peso?, val valor: Int)

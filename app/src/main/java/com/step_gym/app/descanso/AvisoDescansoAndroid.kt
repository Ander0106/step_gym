package com.step_gym.app.descanso

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import com.step_gym.dominio.contrato.AvisoDescanso
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class AvisoDescansoAndroid @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : AvisoDescanso {

    override fun programar(hasta: Long) {
        val intent = Intent(context, DescansoService::class.java).putExtra(DescansoService.HASTA, hasta)
        // Android lo rechaza si la app ya no está a la vista. La serie está guardada: solo falta el aviso.
        try {
            ContextCompat.startForegroundService(context, intent)
        } catch (e: IllegalStateException) {
            Log.w("Descanso", "No se pudo programar el aviso", e)
        }
    }

    override fun cancelar() {
        context.stopService(Intent(context, DescansoService::class.java))
    }
}

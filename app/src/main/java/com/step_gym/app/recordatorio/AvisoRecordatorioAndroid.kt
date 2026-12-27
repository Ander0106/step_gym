package com.step_gym.app.recordatorio

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.content.getSystemService
import com.step_gym.dominio.contrato.AvisoRecordatorio
import com.step_gym.dominio.modelo.Recordatorio
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject

/**
 * Programa solo el próximo aviso; al sonar se programa el siguiente.
 * Puede llegar unos minutos tarde: la hora exacta necesita un permiso especial que aquí no se justifica.
 */
class AvisoRecordatorioAndroid @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : AvisoRecordatorio {

    override fun programar(recordatorio: Recordatorio) {
        val alarmas = context.getSystemService<AlarmManager>()!!
        val aviso = PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, RecordatorioReceiver::class.java).setAction(RecordatorioReceiver.RECORDAR),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        alarmas.cancel(aviso)
        val cuando = recordatorio.proximo(LocalDateTime.now()) ?: return
        val milisegundos = cuando.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        alarmas.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, milisegundos, aviso)
    }
}

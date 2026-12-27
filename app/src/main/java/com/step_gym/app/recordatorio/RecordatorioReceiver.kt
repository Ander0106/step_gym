package com.step_gym.app.recordatorio

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.getSystemService
import com.step_gym.app.MainActivity
import com.step_gym.app.R
import com.step_gym.dominio.contrato.AvisoRecordatorio
import com.step_gym.dominio.contrato.PreferenciasRepository
import com.step_gym.dominio.contrato.Reloj
import com.step_gym.dominio.contrato.SesionRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Muestra el recordatorio. También lo vuelve a programar al encender el teléfono o cambiar la hora. */
@AndroidEntryPoint
class RecordatorioReceiver : BroadcastReceiver() {
    @Inject lateinit var preferencias: PreferenciasRepository
    @Inject lateinit var sesiones: SesionRepository
    @Inject lateinit var aviso: AvisoRecordatorio
    @Inject lateinit var reloj: Reloj

    override fun onReceive(context: Context, intent: Intent) {
        val pendiente = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val recordatorio = preferencias.recordatorio.first() ?: return@launch
                aviso.programar(recordatorio)
                if (intent.action == RECORDAR && recordatorio.activo && !yaEntreno()) mostrar(context)
            } catch (e: Exception) {
                // Un recordatorio perdido no justifica que la app se cierre con error.
                Log.w("Recordatorio", "No se pudo avisar", e)
            } finally {
                pendiente.finish()
            }
        }
    }

    private suspend fun yaEntreno() =
        sesiones.enCurso.first() != null || sesiones.terminadas.first().any { it.fecha == reloj.hoy() }

    private fun mostrar(context: Context) {
        val avisos = NotificationManagerCompat.from(context)
        if (!avisos.areNotificationsEnabled()) return
        context.getSystemService<NotificationManager>()!!.createNotificationChannel(
            NotificationChannel(
                CANAL,
                context.getString(R.string.recordatorio_titulo),
                NotificationManager.IMPORTANCE_DEFAULT,
            ),
        )
        val abrir = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val notificacion = NotificationCompat.Builder(context, CANAL)
            .setSmallIcon(R.drawable.ic_descanso)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentTitle(context.getString(R.string.recordatorio_aviso))
            .setContentText(context.getString(R.string.recordatorio_aviso_texto))
            .setContentIntent(abrir)
            .setAutoCancel(true)
            .build()
        try {
            avisos.notify(ID, notificacion)
        } catch (e: SecurityException) {
            Log.w("Recordatorio", "Sin permiso de notificaciones", e)
        }
    }

    companion object {
        const val RECORDAR = "com.step_gym.app.RECORDAR"
        private const val CANAL = "recordatorio"
        private const val ID = 3
    }
}

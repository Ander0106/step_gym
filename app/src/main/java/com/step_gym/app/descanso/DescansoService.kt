package com.step_gym.app.descanso

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import com.step_gym.app.MainActivity
import com.step_gym.app.R
import com.step_gym.dominio.reglas.Descanso
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Cuenta el descanso con la pantalla apagada y avisa al terminar.
 * Es un servicio breve: Android permite unos 3 minutos, más que [Descanso.MAXIMO].
 */
class DescansoService : Service() {
    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var espera: Job? = null
    private lateinit var bloqueo: PowerManager.WakeLock

    override fun onCreate() {
        super.onCreate()
        crearCanales()
        bloqueo = getSystemService<PowerManager>()!!
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Step_Gym:descanso")
            .apply { setReferenceCounted(false) }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val hasta = intent?.getLongExtra(HASTA, 0) ?: 0
        val restante = Descanso.restante(hasta, System.currentTimeMillis())
        NotificationManagerCompat.from(this).cancel(ID_FIN)
        val tipo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE
        } else {
            0
        }
        ServiceCompat.startForeground(this, ID_CUENTA, cuenta(hasta), tipo)
        espera?.cancel()
        if (restante == 0L) {
            stopSelf()
            return START_NOT_STICKY
        }
        bloqueo.acquire(restante + 5_000)
        espera = alcance.launch {
            delay(restante)
            avisar()
            stopSelf()
        }
        return START_NOT_STICKY
    }

    override fun onTimeout(startId: Int) = stopSelf()

    override fun onDestroy() {
        alcance.cancel()
        if (bloqueo.isHeld) bloqueo.release()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun avisar() {
        val avisos = NotificationManagerCompat.from(this)
        val permitido = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (permitido && avisos.areNotificationsEnabled()) {
            avisos.notify(ID_FIN, fin())
        } else {
            // Sin permiso de notificaciones queda la vibración.
            getSystemService<Vibrator>()?.vibrate(VibrationEffect.createWaveform(VIBRACION, -1))
        }
    }

    private fun cuenta(hasta: Long): Notification = base(CANAL_CUENTA)
        .setContentTitle(getString(R.string.descanso_titulo))
        .setWhen(hasta)
        .setUsesChronometer(true)
        .setChronometerCountDown(true)
        .setOngoing(true)
        .setSilent(true)
        .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
        .build()

    private fun fin(): Notification = base(CANAL_FIN)
        .setContentTitle(getString(R.string.descanso_fin))
        .setContentText(getString(R.string.descanso_fin_texto))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setTimeoutAfter(60_000)
        .build()

    private fun base(canal: String) = NotificationCompat.Builder(this, canal)
        .setSmallIcon(R.drawable.ic_descanso)
        .setCategory(NotificationCompat.CATEGORY_WORKOUT)
        .setContentIntent(
            PendingIntent.getActivity(
                this,
                0,
                Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE,
            ),
        )

    private fun crearCanales() {
        val cuenta = NotificationChannel(
            CANAL_CUENTA,
            getString(R.string.descanso_canal_cuenta),
            NotificationManager.IMPORTANCE_LOW,
        )
        val fin = NotificationChannel(
            CANAL_FIN,
            getString(R.string.descanso_canal_fin),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            enableVibration(true)
            vibrationPattern = VIBRACION
        }
        getSystemService<NotificationManager>()!!.createNotificationChannels(listOf(cuenta, fin))
    }

    companion object {
        const val HASTA = "hasta"
        private const val ID_CUENTA = 1
        private const val ID_FIN = 2
        private const val CANAL_CUENTA = "descanso_cuenta"
        private const val CANAL_FIN = "descanso_fin"
        private val VIBRACION = longArrayOf(0, 400, 200, 400)
    }
}
